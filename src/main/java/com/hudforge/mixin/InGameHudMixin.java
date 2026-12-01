package com.hudforge.mixin;

import com.hudforge.CrosshairRenderer;
import com.hudforge.EffectsRenderer;
import com.hudforge.HotbarRenderer;
import com.hudforge.StatusBars;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void hudforge$hotbar(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (HotbarRenderer.render(ctx)) ci.cancel();
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void hudforge$crosshair(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (CrosshairRenderer.render(ctx)) ci.cancel();
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void hudforge$effects(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (EffectsRenderer.render(ctx)) ci.cancel();
    }

    @Inject(method = "renderStatusBars", at = @At("HEAD"), require = 0)
    private void hudforge$barsPush(DrawContext ctx, CallbackInfo ci) {
        StatusBars.push(ctx);
    }

    @Inject(method = "renderStatusBars", at = @At("RETURN"), require = 0)
    private void hudforge$barsPop(DrawContext ctx, CallbackInfo ci) {
        StatusBars.pop(ctx);
    }
}
