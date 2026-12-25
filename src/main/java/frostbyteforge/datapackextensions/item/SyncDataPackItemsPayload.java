package frostbyteforge.datapackextensions.item;

import frostbyteforge.datapackextensions.DataPackExtensions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

import java.util.List;

public record SyncDataPackItemsPayload(List<DataPackItems.DataPackItem> dataPackItems) implements CustomPacketPayload {
    public static final Type<SyncDataPackItemsPayload> TYPE = new Type<>(DataPackExtensions.id("sync_data_pack_items"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncDataPackItemsPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.fromCodecWithRegistries(DataPackItems.DataPackItem.CODEC).apply(ByteBufCodecs.list()),
                    SyncDataPackItemsPayload::dataPackItems,
                    SyncDataPackItemsPayload::new
            );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
