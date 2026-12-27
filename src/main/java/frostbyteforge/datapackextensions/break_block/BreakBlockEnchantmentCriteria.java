package frostbyteforge.datapackextensions.break_block;

import frostbyteforge.datapackextensions.DataPackExtensions;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class BreakBlockEnchantmentCriteria {
    public static void init() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            if (level instanceof ServerLevel serverLevel) {
                ItemStack tool = player.getMainHandItem();
                ItemEnchantments enchantments = tool.getEnchantments();

                enchantments.entrySet().forEach(holderEntry -> {
                    int enchantmentLevel = holderEntry.getIntValue();

                    List<ConditionalEffect<EnchantmentEntityEffect>> effects =
                            holderEntry.getKey().value().getEffects(BREAK_BLOCK);

                    if (!effects.isEmpty()) {
                        LootParams lootParams = new LootParams.Builder(serverLevel)
                                .withParameter(LootContextParams.THIS_ENTITY, player)
                                .withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel)
                                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                                .withParameter(LootContextParams.BLOCK_STATE, state)
                                .withParameter(LootContextParams.TOOL, tool)
                                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                                .create(ModLootContextParamSets.BREAK_BLOCK);

                        LootContext context = new LootContext.Builder(lootParams).create(Optional.empty());
                        EnchantedItemInUse itemInUse = new EnchantedItemInUse(tool, EquipmentSlot.MAINHAND, player);

                        effects.forEach(conditionalEffect -> {
                            if (conditionalEffect.matches(context)) {
                                conditionalEffect.effect().apply(serverLevel, enchantmentLevel, itemInUse, player, Vec3.atCenterOf(pos));
                            }
                        });
                    }
                });
            }
            return true;
        });
    }

    public static final DataComponentType<List<ConditionalEffect<EnchantmentEntityEffect>>> BREAK_BLOCK = Registry.register(
            BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
            Identifier.parse("datapackextensions:break_block"),
            DataComponentType.<List<ConditionalEffect<EnchantmentEntityEffect>>>builder()
                    .persistent(ConditionalEffect.codec(EnchantmentEntityEffect.CODEC).listOf())
                    .build()
    );
}
