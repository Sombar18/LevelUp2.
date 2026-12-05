package com.example.levelup;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** Encantamientos que recibe una herramienta al alcanzar ciertos niveles. */
public final class Milestones {

    public record Milestone(int level, ResourceKey<Enchantment> enchantment, int enchantLevel) {}

    // Para todas las herramientas
    private static final List<Milestone> COMMON = List.of(
            new Milestone(5, Enchantments.UNBREAKING, 1),
            new Milestone(15, Enchantments.UNBREAKING, 2),
            new Milestone(25, Enchantments.UNBREAKING, 3),
            new Milestone(35, Enchantments.MENDING, 1)
    );

    // Espadas
    private static final List<Milestone> SWORD = List.of(
            new Milestone(10, Enchantments.SHARPNESS, 1),
            new Milestone(20, Enchantments.SHARPNESS, 2),
            new Milestone(30, Enchantments.LOOTING, 1),
            new Milestone(40, Enchantments.SHARPNESS, 3),
            new Milestone(50, Enchantments.LOOTING, 2)
    );

    // Pico, hacha, pala y azada
    private static final List<Milestone> MINER = List.of(
            new Milestone(10, Enchantments.EFFICIENCY, 1),
            new Milestone(20, Enchantments.EFFICIENCY, 2),
            new Milestone(30, Enchantments.FORTUNE, 1),
            new Milestone(40, Enchantments.EFFICIENCY, 3),
            new Milestone(50, Enchantments.FORTUNE, 2)
    );

    private Milestones() {}

    /** Hitos que se cumplen exactamente al llegar a este nivel. */
    public static List<Milestone> at(ItemStack stack, int level) {
        List<Milestone> result = new ArrayList<>();
        for (Milestone m : COMMON) {
            if (m.level() == level) result.add(m);
        }
        List<Milestone> specific = stack.is(net.minecraft.tags.ItemTags.SWORDS) ? SWORD : MINER;
        for (Milestone m : specific) {
            if (m.level() == level) result.add(m);
        }
        return result;
    }

    /** Aplica el encantamiento si el ítem aún no lo tiene a ese nivel o más. */
    public static boolean apply(Player player, ItemStack stack, Milestone milestone) {
        Holder<Enchantment> holder = player.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .get(milestone.enchantment())
                .orElse(null);
        if (holder == null) {
            return false;
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(holder, stack) >= milestone.enchantLevel()) {
            return false;
        }
        stack.enchant(holder, milestone.enchantLevel());
        return true;
    }
}
