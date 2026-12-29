package frostbyteforge.datapackextensions.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import frostbyteforge.datapackextensions.DataPackExtensions;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundAddEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.commands.data.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.*;
import java.util.stream.Collectors;

@Mixin(EntityDataAccessor.class)
public class EntityDataAccessorMixin {
    @Shadow
    @Final
    private Entity entity;

    @Shadow
    @Final
    private static Logger LOGGER;

    @WrapMethod(
            method = "setData"
    )
   void skipPlayerCheck(CompoundTag tag, Operation<Void> original) {
        if (entity instanceof ServerPlayer player && ModConfig.canModifyPlayerData) {
            UUID uuid = this.entity.getUUID();

            ServerLevel oldLevel = player.level();
            double[] oldPos = {player.getX(), player.getY(), player.getZ()};
            float[] oldRot = {player.getYRot(), player.getXRot()};

            Set<Holder<MobEffect>> oldEffects = new HashSet<>();
            player.getActiveEffects().forEach(effect -> {
                oldEffects.add(effect.getEffect());
            });

            try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(this.entity.problemPath(), LOGGER)) {
                this.entity.load(TagValueInput.create(reporter, this.entity.registryAccess(), tag));
                this.entity.setUUID(uuid);
                this.entity.postDataManipulated();
            }

            double[] pos = {player.getX(), player.getY(), player.getZ()};
            float[] rot = {player.getYRot(), player.getXRot()};

            Optional<String> dimensionTag = tag.getString("Dimension");
            ServerLevel level = dimensionTag.isPresent() ? DataPackExtensions.server.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(dimensionTag.get()))) : player.level();

            tag.getList("Pos").ifPresent(position -> {
                if (position.size() == 3) {
                    pos[0] = position.getDoubleOr(0, player.getX());
                    pos[1] = position.getDoubleOr(1, player.getY());
                    pos[2] = position.getDoubleOr(2, player.getZ());
                }
            });

            tag.getList("Rotation").ifPresent(rotation -> {
                if (rotation.size() == 2) {
                    rot[0] = rotation.getFloatOr(0, player.getYRot());
                    rot[1] = rotation.getFloatOr(1, player.getXRot());
                }
            });

            if (level != null && (!Arrays.equals(oldPos, pos) || !Arrays.equals(oldRot, rot) || !oldLevel.equals(level))) {
                entity.teleportTo(
                        level,
                        pos[0],
                        pos[1],
                        pos[2],
                        Set.of(),
                        rot[0],
                        rot[1],
                        false
                );
            }

            tag.getList("Motion").ifPresent(motion -> {
                if (motion.size() == 3) {
                    entity.setDeltaMovement(
                            motion.getDoubleOr(0, entity.getDeltaMovement().x),
                            motion.getDoubleOr(1, entity.getDeltaMovement().y),
                            motion.getDoubleOr(2, entity.getDeltaMovement().z)
                    );

                    player.connection.send(new ClientboundSetEntityMotionPacket(entity));
                }
            });

            Set<Holder<MobEffect>> newEffects = new HashSet<>();
            player.getActiveEffects().forEach(effect -> {
                newEffects.add(effect.getEffect());
            });

            oldEffects.forEach(effect -> {
                if (!newEffects.contains(effect)) {
                    player.connection.send(new ClientboundRemoveMobEffectPacket(player.getId(), effect));
                }
            });

            player.getActiveEffects().forEach(effect -> {
                player.connection.send(new ClientboundUpdateMobEffectPacket(player.getId(), effect, false));
            });

            player.onUpdateAbilities();
        } else {
            original.call(tag);
        }
    }
}
