package com.example.levelup;

import com.example.levelup.data.ItemProgress;
import com.example.levelup.progression.LevelCurve;
import com.example.levelup.progression.ProgressionManager;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;

/** Fachada sobre el progreso del objeto: tipos de herramienta, bonus y usos. */
public final class ToolLevel {
    /** Nivel máximo. */
    public static final int MAX_LEVEL = ItemProgress.MAX_LEVEL;
    /** XP que da cada uso (provisional; luego variará por actividad). */
    public static final long XP_PER_USE = 1L;
    /** Mejora por nivel (0.01 = +1% por nivel, +100% en el nivel 100). */
    public static final double BONUS_PER_LEVEL = 0.01;

    private ToolLevel() {}

    public static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES);
    }

    public static boolean isMiner(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);
    }

    public static boolean isUpgradable(ItemStack stack) {
        return !stack.isEmpty() && (isWeapon(stack) || isMiner(stack));
    }

    public static int getLevel(ItemStack stack) {
        return ProgressionManager.get(stack).level();
    }

    public static long getXp(ItemStack stack) {
        return ProgressionManager.get(stack).xp();
    }

    public static long getXpToNext(ItemStack stack) {
        return LevelCurve.xpToNext(getLevel(stack));
    }

    /** Mejora actual como fracción: 0.10 = +10%. */
    public static double getBonus(ItemStack stack) {
        return (getLevel(stack) - 1) * BONUS_PER_LEVEL;
    }

    /** Suma un uso. Devuelve el resultado, o null si no hubo cambio. */
    public static ProgressionManager.Result addUse(ItemStack stack) {
        return ProgressionManager.addXp(stack, XP_PER_USE);
    }
}
