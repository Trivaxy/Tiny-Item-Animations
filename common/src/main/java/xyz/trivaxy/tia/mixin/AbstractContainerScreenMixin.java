package xyz.trivaxy.tia.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.trivaxy.tia.MixinInjects;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {

    @Inject(method = "extractFloatingItem", at = @At(value = "HEAD"))
    private void injectPreRenderFloatingItem(GuiGraphicsExtractor gui, ItemStack $$1, int mouseX, int mouseY, CallbackInfo ci) {
        MixinInjects.preRenderFloatingItem();
    }

    @Inject(method = "extractFloatingItem", at = @At(value = "TAIL"))
    private void injectPostRenderFloatingItem(GuiGraphicsExtractor gui, ItemStack $$1, int mouseX, int mouseY, CallbackInfo ci) {
        MixinInjects.postRenderFloatingItem();
    }
}
