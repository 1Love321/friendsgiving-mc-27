package com.cybersicilian.exile_tinkers.forge;

import com.cybersicilian.exile.rules.forging.ForgeQuality;
import com.cybersicilian.exile.rules.forging.Temper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Item component {@code exile_tinkers:forged} on a Tinkers part that came off the anvil: its quality grade, its
 * temper (steels only; {@link Temper#SOFT} until quenched, absent for metals that never take one), who forged it and
 * the forging metal row. {@link ForgedTools} carries the grade and temper onto the tool built from it.
 */
public record Forged(ForgeQuality quality, Optional<Temper> temper, String smith, ResourceLocation metal) {
    private static final Codec<ForgeQuality> QUALITY = Codec.STRING.xmap(
            id -> ForgeQuality.byId(id).orElse(ForgeQuality.PLAIN), ForgeQuality::id);
    private static final Codec<Temper> TEMPER = Codec.STRING.xmap(
            id -> Temper.byId(id).orElse(Temper.SOFT), Temper::id);
    private static final StreamCodec<ByteBuf, ForgeQuality> QUALITY_STREAM =
            ByteBufCodecs.VAR_INT.map(i -> ForgeQuality.values()[i], ForgeQuality::ordinal);
    private static final StreamCodec<ByteBuf, Temper> TEMPER_STREAM =
            ByteBufCodecs.VAR_INT.map(i -> Temper.values()[i], Temper::ordinal);

    public static final Codec<Forged> CODEC = RecordCodecBuilder.create(i -> i.group(
            QUALITY.fieldOf("quality").forGetter(Forged::quality),
            TEMPER.optionalFieldOf("temper").forGetter(Forged::temper),
            Codec.STRING.optionalFieldOf("smith", "").forGetter(Forged::smith),
            ResourceLocation.CODEC.fieldOf("metal").forGetter(Forged::metal)
    ).apply(i, Forged::new));
    public static final StreamCodec<ByteBuf, Forged> STREAM = StreamCodec.composite(
            QUALITY_STREAM, Forged::quality,
            ByteBufCodecs.optional(TEMPER_STREAM), Forged::temper,
            ByteBufCodecs.STRING_UTF8, Forged::smith,
            ResourceLocation.STREAM_CODEC, Forged::metal,
            Forged::new);

    public Forged withTemper(Temper t) {
        return new Forged(quality, Optional.of(t), smith, metal);
    }

    public Forged withQuality(ForgeQuality q) {
        return new Forged(q, temper, smith, metal);
    }
}
