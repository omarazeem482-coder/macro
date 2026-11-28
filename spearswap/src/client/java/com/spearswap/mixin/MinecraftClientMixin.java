package com.spearswap.mixin;

import com.spearswap.SpearSwapClient;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void spearswap$beforeAttack(CallbackInfoReturnable<Boolean> cir) {
        SpearSwapClient.onBeforeAttack((MinecraftClient) (Object) this);
    }
}
