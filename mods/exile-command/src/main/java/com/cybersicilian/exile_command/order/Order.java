package com.cybersicilian.exile_command.order;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;

/** A standing order: its kind, the post to walk to or hold, and the mob to attack (ATTACK only). */
public record Order(OrderKind kind, BlockPos post, Optional<UUID> target) {
    public static final Codec<Order> CODEC = RecordCodecBuilder.create(i -> i.group(
            OrderKind.CODEC.fieldOf("kind").forGetter(Order::kind),
            BlockPos.CODEC.fieldOf("post").forGetter(Order::post),
            UUIDUtil.CODEC.optionalFieldOf("target").forGetter(Order::target)).apply(i, Order::new));

    public static Order move(BlockPos to) {
        return new Order(OrderKind.MOVE, to, Optional.empty());
    }

    public static Order hold(BlockPos at) {
        return new Order(OrderKind.HOLD, at, Optional.empty());
    }

    public static Order attack(BlockPos from, UUID target) {
        return new Order(OrderKind.ATTACK, from, Optional.of(target));
    }
}
