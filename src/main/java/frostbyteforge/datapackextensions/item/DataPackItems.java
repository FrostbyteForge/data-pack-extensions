package frostbyteforge.datapackextensions.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataPackItems extends SimpleJsonResourceReloadListener<DataPackItems.DataPackItem> {
    public static List<DataPackItem> dataPackItems = new ArrayList<>();

    public DataPackItems() {
        super(DataPackItem.CODEC, FileToIdConverter.json("item"));

        BuiltInRegistries.CREATIVE_MODE_TAB.registryKeySet().forEach(creativeModeTab -> {
            CreativeModeTabEvents.modifyOutputEvent(creativeModeTab).register(output -> {
                dataPackItems.forEach(item -> {
                    Item baseItem = BuiltInRegistries.ITEM.getValue(Identifier.parse(item.base));
                    if (baseItem != Items.AIR && item.creative_categories.contains(creativeModeTab.identifier().getPath())) {
                        ItemStack stack = new ItemStack(baseItem);
                        stack.applyComponents(item.components);
                        output.accept(stack);
                    }
                });
            });
        });
    }

    @Override
    protected void apply(@NonNull Map<Identifier, DataPackItem> preparations, @NonNull ResourceManager manager, @NonNull ProfilerFiller profiler) {
        dataPackItems.clear();

        if (ModConfig.customItemsEnabled) {
            dataPackItems.addAll(preparations.values());
        }
    }

    public static void reloadCreativeTabs() {
        Minecraft client = Minecraft.getInstance();
        if (client.level != null && client.player != null) {
            FeatureFlagSet enabledFeatures = client.player.connection.enabledFeatures();
            boolean hasPermissions = client.player.canUseGameMasterBlocks();
            HolderLookup.Provider registries = client.level.registryAccess();

            CreativeModeTabs.tryRebuildTabContents(FeatureFlagSet.of(), hasPermissions, registries);
            CreativeModeTabs.tryRebuildTabContents(enabledFeatures, hasPermissions, registries);
        }
    }

    public record DataPackItem(
            String base,
            DataComponentPatch components,
            List<String> creative_categories
    ) {
        public static final Codec<DataPackItem> CODEC = RecordCodecBuilder.create(itemInstance -> itemInstance.group(
                Codec.STRING.fieldOf("base").forGetter(DataPackItem::base),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(DataPackItem::components),
                Codec.STRING.listOf().fieldOf("creative_categories").forGetter(DataPackItem::creative_categories)
        ).apply(itemInstance, DataPackItem::new));
    }
}
