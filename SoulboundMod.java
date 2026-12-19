package com.example.soulbound;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.player.Player;

import java.util.*;

public class SoulboundMod implements ModInitializer {
    public static final ResourceKey<Enchantment> SOULBOUND = ResourceKey.create(
            Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("soulbound", "soulbound"));

    /** slot index -> saved stack, per player, filled right as the inventory would drop on death */
    public static final Map<UUID, Map<Integer, ItemStack>> SAVED = new HashMap<>();

    public static boolean hasSoulbound(Player player, ItemStack stack) {
        if (stack.isEmpty()) return false;
        var holder = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(SOULBOUND);
        return EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0;
    }

    @Override
    public void onInitialize() {
        // Runs when the player respawns after dying (alive == false)
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            if (alive) return;
            Map<Integer, ItemStack> saved = SAVED.remove(oldPlayer.getUUID());
            if (saved == null) return;
            saved.forEach((slot, stack) -> newPlayer.getInventory().setItem(slot, stack));
        });
    }
}
