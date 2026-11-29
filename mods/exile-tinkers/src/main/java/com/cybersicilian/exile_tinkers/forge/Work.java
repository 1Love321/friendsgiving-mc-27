package com.cybersicilian.exile_tinkers.forge;

import com.cybersicilian.exile.rules.forging.ForgeMove;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Item component {@code exile_tinkers:work}: a piece part-way through the anvil. It rides on the ingots themselves, so
 * the smith can lift a piece that has gone cold, reheat it and put it back without losing the work.
 *
 * @param part     the part row being made ({@code exile/forging/parts})
 * @param value    the work bar now
 * @param target   where the bar must end
 * @param strikes  strikes so far, a cold strike on a work-hardening metal counting twice
 * @param minMoves the fewest strikes that could have done it, fixed when the work began
 * @param last     the last move struck, empty before the first
 */
public record Work(ResourceLocation part, int value, int target, int strikes, int minMoves, String last) {
    public static final Codec<Work> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("part").forGetter(Work::part),
            Codec.INT.fieldOf("value").forGetter(Work::value),
            Codec.INT.fieldOf("target").forGetter(Work::target),
            Codec.INT.fieldOf("strikes").forGetter(Work::strikes),
            Codec.INT.fieldOf("min_moves").forGetter(Work::minMoves),
            Codec.STRING.optionalFieldOf("last", "").forGetter(Work::last)
    ).apply(i, Work::new));
    public static final StreamCodec<ByteBuf, Work> STREAM = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, Work::part,
            ByteBufCodecs.VAR_INT, Work::value,
            ByteBufCodecs.VAR_INT, Work::target,
            ByteBufCodecs.VAR_INT, Work::strikes,
            ByteBufCodecs.VAR_INT, Work::minMoves,
            ByteBufCodecs.STRING_UTF8, Work::last,
            Work::new);

    public Optional<ForgeMove> lastMove() {
        return ForgeMove.byId(last);
    }

    public boolean started() {
        return strikes > 0;
    }

    /** The work after one strike. */
    public Work struck(ForgeMove move, int value, int weight) {
        return new Work(part, value, target, strikes + weight, minMoves, move.id());
    }
}
