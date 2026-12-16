package de.mari_023.ae2wtlib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.item.ItemStack;

import appeng.util.ReadableNumberConverter;

import de.mari_023.ae2wtlib.wct.CraftingTerminalHandler;

@Mixin(Hud.class)
public class HudMixin {
    @Final
    @Shadow
    private Minecraft minecraft;

    @WrapOperation(method = "extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V"))
    public void restockOverlay(GuiGraphicsExtractor graphics, Font font, ItemStack itemStack, int x, int y,
            Operation<Void> original) {
        String number = ae2wtlib$restockOverlay(itemStack);
        if (number.isEmpty()) {
            original.call(graphics, font, itemStack, x, y);
        } else {
            graphics.itemDecorations(minecraft.font, itemStack, x, y, number);
        }
    }

    @Unique
    private String ae2wtlib$restockOverlay(ItemStack itemStack) {
        if (Minecraft.getInstance().player == null || Minecraft.getInstance().player.isCreative())
            return "";
        CraftingTerminalHandler handler = CraftingTerminalHandler
                .getCraftingTerminalHandler(Minecraft.getInstance().player);
        if (!handler.isRestockEnabled() || !handler.isRestockAble(itemStack))
            return "";
        long amount = handler.getAccessibleAmount(itemStack);
        if (amount <= 1)
            return "";
        String number = ReadableNumberConverter.format(amount, 3);
        if (number.startsWith(","))
            number = 0 + number;
        return number;
    }
}
