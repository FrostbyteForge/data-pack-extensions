package frostbyteforge.datapackextensions.item;

import frostbyteforge.datapackextensions.DataPackExtensions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record SyncDataPackItemsPayload(Map<Identifier, DataPackItems.DataPackItem> dataPackItems, List<DataPackItemGroups.DataPackItemGroup> dataPackItemGroups) implements CustomPacketPayload {
    public static final Type<SyncDataPackItemsPayload> TYPE = new Type<>(DataPackExtensions.id("sync_data_pack_items"));

    public static final StreamCodec<RegistryFriendlyByteBuf, Map<Identifier, DataPackItems.DataPackItem>> ITEMS_CODEC =
            ByteBufCodecs.map(
                    HashMap::new,
                    Identifier.STREAM_CODEC,
                    ByteBufCodecs.fromCodecWithRegistries(DataPackItems.DataPackItem.CODEC)
            );

    public static final StreamCodec<RegistryFriendlyByteBuf, List<DataPackItemGroups.DataPackItemGroup>> GROUPS_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(DataPackItemGroups.DataPackItemGroup.CODEC).apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncDataPackItemsPayload> CODEC =
            StreamCodec.composite(
                    ITEMS_CODEC,
                    SyncDataPackItemsPayload::dataPackItems,
                    GROUPS_CODEC,
                    SyncDataPackItemsPayload::dataPackItemGroups,
                    SyncDataPackItemsPayload::new
            );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
