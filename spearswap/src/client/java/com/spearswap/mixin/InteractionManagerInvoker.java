package com.spearswap.mixin;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ClientPlayerInteractionManager.class)
public interface InteractionManagerInvoker {
    @Invoker("syncSelectedSlot")
    void spearswap$syncSelectedSlot();
}
