package frostbyteforge.datapackextensions.break_block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frostbyteforge.datapackextensions.DataPackExtensions;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class BreakBlockAdvancementCriteria extends SimpleCriterionTrigger<BreakBlockAdvancementCriteria.BreakBlockTrigger> {
    @Override
    public @NonNull Codec<BreakBlockAdvancementCriteria.BreakBlockTrigger> codec() {
        return BreakBlockTrigger.CODEC;
    }

    public static void init() {
        BreakBlockAdvancementCriteria BREAK_BLOCK = Registry.register(
                BuiltInRegistries.TRIGGER_TYPES,
                Identifier.parse("datapackextensions:break_block"),
                new BreakBlockAdvancementCriteria()
        );

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer serverPlayer && world instanceof ServerLevel serverLevel) {
                BREAK_BLOCK.trigger(
                        serverPlayer,
                        trigger -> trigger.matches(serverLevel, pos, serverPlayer.getMainHandItem())
                );
            }
            return true;
        });
    }

    public record BreakBlockTrigger(
            Optional<Holder<LootItemCondition>> player,
            Optional<BlockPredicate> block,
            Optional<ItemPredicate> tool
    ) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<BreakBlockTrigger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                LootItemCondition.CODEC.optionalFieldOf("player").forGetter(BreakBlockTrigger::player),
                BlockPredicate.CODEC.optionalFieldOf("block").forGetter(BreakBlockTrigger::block),
                ItemPredicate.CODEC.optionalFieldOf("tool").forGetter(BreakBlockTrigger::tool)
        ).apply(instance, BreakBlockTrigger::new));

        public boolean matches(ServerLevel level, BlockPos pos, ItemStack heldTool) {
            if (this.block.isPresent() && !this.block.get().matches(level, pos)) {
                return false;
            }
            return this.tool.isEmpty() || this.tool.get().test(heldTool);
        }
    }
}
