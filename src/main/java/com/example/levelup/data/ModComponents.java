package com.example.levelup.data;

import java.util.function.Supplier;

import com.example.levelup.LevelUpMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.registries.DeferredRegister;

/** Registro de los componentes de datos del mod. */
public final class ModComponents {

    public static final DeferredRegister<DataComponentType<?>> REGISTER =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, LevelUpMod.MOD_ID);

    /** Progreso (nivel + XP) de un objeto individual. */
    public static final Supplier<DataComponentType<ItemProgress>> PROGRESS =
            REGISTER.register("progress", () -> DataComponentType.<ItemProgress>builder()
                    .persistent(ItemProgress.CODEC)
                    .networkSynchronized(ItemProgress.STREAM_CODEC)
                    .build());

    private ModComponents() {
    }
}
