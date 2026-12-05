package com.example.levelup;

import com.example.levelup.command.LevelUpCommand;
import com.example.levelup.data.ModComponents;
import com.example.levelup.progression.ProgressionManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LevelUpMod.MOD_ID)
public class LevelUpMod {
    public static final String MOD_ID = "levelup";

    public LevelUpMod(FMLJavaModLoadingContext context) {
        // Registro del componente de datos (bus del mod)
        ModComponents.REGISTER.register(context.getModBusGroup());

        // EventBus 7: los eventos cancelables devuelven boolean (true = cancelar)
        BlockEvent.BreakEvent.BUS.addListener(LevelUpMod::onBlockBreak);
        AttackEntityEvent.BUS.addListener(LevelUpMod::onAttack);
        PlayerEvent.BreakSpeed.BUS.addListener(LevelUpMod::onBreakSpeed);
        LivingHurtEvent.BUS.addListener(LevelUpMod::onHurt);
        // Eventos no cancelables: el listener es void
        ItemTooltipEvent.BUS.addListener(LevelUpMod::onTooltip);
        RegisterCommandsEvent.BUS.addListener(LevelUpCommand::register);
    }

    // ---------- Dar experiencia por uso ----------

    private static boolean onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player.level().isClientSide()) return false;

        ItemStack stack = player.getMainHandItem();
        // Solo cuentan bloques que no se rompen al instante (no flores, antorchas, etc.)
        if (ToolLevel.isMiner(stack)
                && event.getState().getDestroySpeed(event.getLevel(), event.getPos()) > 0f) {
            registerUse(player, stack);
        }
        return false;
    }

    private static boolean onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return false;

        ItemStack stack = player.getMainHandItem();
        if (ToolLevel.isWeapon(stack)) {
            registerUse(player, stack);
        }
        return false;
    }

    private static void registerUse(Player player, ItemStack stack) {
        ProgressionManager.Result result = ToolLevel.addUse(stack);
        if (result == null || !result.leveledUp()) return;

        int newLevel = result.newLevel();
        boolean gotEnchant = false;
        String enchantText = "";
        // Recorre todos los niveles subidos, por si se saltó más de uno
        for (int lvl = result.previousLevel() + 1; lvl <= newLevel; lvl++) {
            for (Milestones.Milestone m : Milestones.at(stack, lvl)) {
                if (Milestones.apply(player, stack, m)) {
                    gotEnchant = true;
                    enchantText = m.enchantment().identifier().getPath() + " " + m.enchantLevel();
                }
            }
        }

        player.level().playSound(null, player.blockPosition(),
                gotEnchant ? SoundEvents.PLAYER_LEVELUP : SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.8f, gotEnchant ? 1.0f : 1.4f);

        String name = stack.getHoverName().getString();
        Component msg = gotEnchant
                ? Component.literal("¡" + name + " nivel " + newLevel + "! Nuevo encantamiento: " + enchantText)
                        .withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.literal(name + " subió al nivel " + newLevel)
                        .withStyle(ChatFormatting.GOLD);
        // 26.x: displayClientMessage ya no existe; el mensaje de barra de acción va por ServerPlayer
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.sendSystemMessage(msg, true);
        }
    }

    // ---------- Mejoras que crecen con cada nivel ----------

    private static boolean onBreakSpeed(PlayerEvent.BreakSpeed event) {
        ItemStack stack = event.getEntity().getMainHandItem();
        if (ToolLevel.isMiner(stack)) {
            double bonus = ToolLevel.getBonus(stack);
            if (bonus > 0) {
                event.setNewSpeed((float) (event.getNewSpeed() * (1.0 + bonus)));
            }
        }
        return false;
    }

    private static boolean onHurt(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player player
                && !player.level().isClientSide()) {
            ItemStack stack = player.getMainHandItem();
            if (ToolLevel.isWeapon(stack)) {
                double bonus = ToolLevel.getBonus(stack);
                if (bonus > 0) {
                    event.setAmount((float) (event.getAmount() * (1.0 + bonus)));
                }
            }
        }
        return false;
    }

    // ---------- Tooltip ----------

    private static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!ToolLevel.isUpgradable(stack)) return;

        int level = ToolLevel.getLevel(stack);
        int bonusPercent = (int) Math.round(ToolLevel.getBonus(stack) * 100);

        event.getToolTip().add(Component.literal("Nivel " + level + "/" + ToolLevel.MAX_LEVEL)
                .withStyle(ChatFormatting.GOLD));

        if (level < ToolLevel.MAX_LEVEL) {
            event.getToolTip().add(Component.literal("XP: " + ToolLevel.getXp(stack)
                    + "/" + ToolLevel.getXpToNext(stack)).withStyle(ChatFormatting.GRAY));
        } else {
            event.getToolTip().add(Component.literal("Nivel máximo").withStyle(ChatFormatting.GREEN));
        }

        if (ToolLevel.isMiner(stack)) {
            event.getToolTip().add(Component.literal("+" + bonusPercent + "% velocidad de minado")
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        if (ToolLevel.isWeapon(stack)) {
            event.getToolTip().add(Component.literal("+" + bonusPercent + "% daño")
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
    }
}
