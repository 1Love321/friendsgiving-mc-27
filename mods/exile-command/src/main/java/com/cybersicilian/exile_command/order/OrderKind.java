package com.cybersicilian.exile_command.order;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** What a unit was told: walk there and hold, hold here, attack that, or go back to its own routine. */
public enum OrderKind implements StringRepresentable {
    MOVE, HOLD, ATTACK, RELEASE;

    public static final Codec<OrderKind> CODEC = StringRepresentable.fromEnum(OrderKind::values);
    public static final StreamCodec<ByteBuf, OrderKind> STREAM_CODEC =
            ByteBufCodecs.idMapper(i -> values()[i], OrderKind::ordinal);

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
