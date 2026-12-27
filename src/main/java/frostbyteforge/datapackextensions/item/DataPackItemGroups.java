package frostbyteforge.datapackextensions.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import frostbyteforge.datapackextensions.config.ModConfig;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DataPackItemGroups extends SimpleJsonResourceReloadListener<DataPackItemGroups.DataPackItemGroup> {
    public static List<DataPackItemGroup> dataPackItemGroups = new ArrayList<>();

    public DataPackItemGroups() {
        super(DataPackItemGroup.CODEC, FileToIdConverter.json("item_group"));
    }

    @Override
    protected void apply(@NonNull Map<Identifier, DataPackItemGroup> preparations, @NonNull ResourceManager manager, @NonNull ProfilerFiller profiler) {
        dataPackItemGroups.clear();

        if (ModConfig.customItemsEnabled) {
            dataPackItemGroups.addAll(preparations.values());
        }
    }

    public record DataPackItemGroup(
            List<String> creative_categories,
            Optional<Integer> weight,
            List<Identifier> items
    ) {
        public static final Codec<DataPackItemGroups.DataPackItemGroup> CODEC = RecordCodecBuilder.create(itemInstance -> itemInstance.group(
                Codec.STRING.listOf().fieldOf("creative_categories").forGetter(DataPackItemGroups.DataPackItemGroup::creative_categories),
                Codec.INT.optionalFieldOf("weight").forGetter(DataPackItemGroups.DataPackItemGroup::weight),
                Identifier.CODEC.listOf().fieldOf("items").forGetter(DataPackItemGroups.DataPackItemGroup::items)
        ).apply(itemInstance, DataPackItemGroups.DataPackItemGroup::new));
    }
}
