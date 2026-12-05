package com.example.levelup.progression;

import com.example.levelup.data.ItemProgress;
import com.example.levelup.data.ModComponents;
import net.minecraft.world.item.ItemStack;

/**
 * Único punto donde se modifica el progreso de un objeto. Lee y escribe el
 * componente del propio ItemStack: la experiencia pertenece al objeto.
 */
public final class ProgressionManager {

    private ProgressionManager() {
    }

    public record Result(int previousLevel, int newLevel, ItemProgress progress) {
        public boolean leveledUp() {
            return newLevel > previousLevel;
        }
    }

    public static ItemProgress get(ItemStack stack) {
        ItemProgress progress = stack.get(ModComponents.PROGRESS.get());
        return progress != null ? progress : ItemProgress.DEFAULT;
    }

    /**
     * Añade XP y sube de nivel las veces necesarias. Devuelve null si no hay
     * cambio (stack vacío, cantidad no positiva o nivel máximo ya alcanzado).
     */
    public static Result addXp(ItemStack stack, long amount) {
        if (stack.isEmpty() || amount <= 0) {
            return null;
        }

        ItemProgress current = get(stack);
        if (current.isMaxLevel()) {
            return null;
        }

        int previousLevel = current.level();
        int level = previousLevel;
        long xp = current.xp() + amount;

        while (level < ItemProgress.MAX_LEVEL && xp >= LevelCurve.xpToNext(level)) {
            xp -= LevelCurve.xpToNext(level);
            level++;
        }
        if (level >= ItemProgress.MAX_LEVEL) {
            level = ItemProgress.MAX_LEVEL;
            xp = 0L;
        }

        ItemProgress updated = new ItemProgress(level, xp);
        stack.set(ModComponents.PROGRESS.get(), updated);
        return new Result(previousLevel, level, updated);
    }
}
