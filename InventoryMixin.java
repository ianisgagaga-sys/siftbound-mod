package com.example.soulbound.mixin;

import com.example.soulbound.SoulboundMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(Inventory.class)
public abstract class InventoryMixin {
    @Shadow @Final public net.minecraft.world.entity.player.Player player;

    // dropAll is what empties the inventory on death (not called when keepInventory is on)
    @Inject(method = "dropAll", at = @At("HEAD"))
    private void soulbound$save(CallbackInfo ci) {
        if (!(player instanceof ServerPlayer)) return;
        Inventory inv = (Inventory) (Object) this;
        Map<Integer, ItemStack> saved = new HashMap<>();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (SoulboundMod.hasSoulbound(player, stack)) {
                saved.put(i, stack.copy());
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
        if (!saved.isEmpty()) SoulboundMod.SAVED.put(player.getUUID(), saved);
    }
}
