package com.example.timehud.mixin;

import com.example.timehud.TimeHUDMod;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.ScoreObjective; // <-- Правильный класс
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiIngame.class, remap = false)
public class MixinGuiIngame {
    
    // Используем обфусцированное имя func_180475_a и правильный тип ScoreObjective
    @Inject(method = "func_180475_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onRenderScoreboard(ScoreObjective objective, ScaledResolution scaledResolution, CallbackInfo ci) {
        if (TimeHUDMod.isHideScoreboard()) {
            ci.cancel();
        }
    }
}