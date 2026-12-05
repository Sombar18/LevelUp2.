package com.example.levelup.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Progreso INDIVIDUAL de un objeto (nivel + XP). Se guarda dentro del
 * ItemStack como componente de datos, por eso viaja con el objeto:
 * cofres, suelo, muerte, cambio de dimensión y guardado del mundo.
 */
public record ItemProgress(int level, long xp) {

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 100;

    public static final ItemProgress DEFAULT = new ItemProgress(MIN_LEVEL, 0L);

    public static final Codec<ItemProgress> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("level").forGetter(ItemProgress::level),
            Codec.LONG.fieldOf("xp").forGetter(ItemProgress::xp)
    ).apply(instance, ItemProgress::new));

    public static final StreamCodec<ByteBuf, ItemProgress> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ItemProgress::level,
            ByteBufCodecs.VAR_LONG, ItemProgress::xp,
            ItemProgress::new
    );

    public boolean isMaxLevel() {
        return level >= MAX_LEVEL;
    }
}
