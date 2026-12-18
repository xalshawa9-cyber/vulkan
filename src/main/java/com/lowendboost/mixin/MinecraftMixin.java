package com.lowendboost.mixin;

import com.lowendboost.Benchmark;
import com.lowendboost.GlInfo;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks the start of every frame (Minecraft.runTick runs once per rendered frame).
 * This is the only place we touch vanilla code in Phase 0/1.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void lowendboost$onFrameStart(boolean renderLevel, CallbackInfo ci) {
        Minecraft self = (Minecraft) (Object) this;
        GlInfo.logOnce();
        Benchmark.onFrame(self);
    }
}
