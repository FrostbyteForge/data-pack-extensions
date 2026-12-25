package frostbyteforge.datapackextensions.mixin.accessor;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.commands.data.EntityDataAccessor;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.TagValueInput;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.UUID;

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
        if (entity instanceof Player && ModConfig.canModifyPlayerData) {
            UUID uuid = this.entity.getUUID();

            try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(this.entity.problemPath(), LOGGER)) {
                this.entity.load(TagValueInput.create(reporter, this.entity.registryAccess(), tag));
                this.entity.setUUID(uuid);
                this.entity.postDataManipulated();
            }
        } else {
            original.call(tag);
        }
    }
}
