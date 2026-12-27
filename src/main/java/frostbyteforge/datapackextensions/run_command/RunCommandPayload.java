package frostbyteforge.datapackextensions.run_command;

import frostbyteforge.datapackextensions.DataPackExtensions;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

public record RunCommandPayload(String command) implements CustomPacketPayload {
    public static final Type<RunCommandPayload> TYPE = new Type<>(DataPackExtensions.id("run_command_click_event"));

    public static final StreamCodec<ByteBuf, RunCommandPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            RunCommandPayload::command,
            RunCommandPayload::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
