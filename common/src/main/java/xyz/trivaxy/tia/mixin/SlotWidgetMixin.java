package xyz.trivaxy.tia.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.trivaxy.tia.MixinInjects;

// Container screens now draw each slot through a SlotWidget instead of AbstractContainerScreen.renderSlot.
// RETURN instead of TAIL, because the widget returns early for empty slots with a background icon.
@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {

    @Shadow public abstract Slot slot();

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void injectRenderSlotKeepTrack(GuiGraphicsExtractor gui, CallbackInfo ci) {
        MixinInjects.preRenderSlotItem(slot());
    }

    @Inject(method = "extractWidgetRenderState", at = @At("RETURN"))
    private void injectRenderSlotSetAnimation(GuiGraphicsExtractor gui, CallbackInfo ci) {
        MixinInjects.postRenderSlotItem(slot());
    }
}
