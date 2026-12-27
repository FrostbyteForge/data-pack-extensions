package frostbyteforge.datapackextensions.item;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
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
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.ffm.mapping.Mapping;

import java.util.*;

public class DataPackItems extends SimpleJsonResourceReloadListener<DataPackItems.DataPackItem> {
    public static Map<Identifier, DataPackItem> dataPackItems = new HashMap<>();

    public DataPackItems() {
        super(DataPackItem.CODEC, FileToIdConverter.json("item"));
    }

    @Override
    protected void apply(@NonNull Map<Identifier, DataPackItem> preparations, @NonNull ResourceManager manager, @NonNull ProfilerFiller profiler) {
        dataPackItems.clear();

        if (ModConfig.customItemsEnabled) {
            dataPackItems.putAll(preparations);
        }
    }

    public record DataPackItem(
            String base,
            DataComponentPatch components,
            Optional<Integer> weight
    ) {
        public static final Codec<DataPackItem> CODEC = RecordCodecBuilder.create(itemInstance -> itemInstance.group(
                Codec.STRING.fieldOf("base").forGetter(DataPackItem::base),
                DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(DataPackItem::components),
                Codec.INT.optionalFieldOf("weight").forGetter(DataPackItem::weight)
        ).apply(itemInstance, DataPackItem::new));
    }
}
