package com.spearswap;

import com.spearswap.mixin.InteractionManagerInvoker;
import com.spearswap.mixin.MinecraftClientInvoker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.function.Predicate;

public class SpearSwapClient implements ClientModInitializer {

    // ===== Timing (in game ticks, 1 tick = 50 ms) =====
    /** Ticks after a spear->mace hit before going back to the spear. -1 = stay on mace. */
    public static final int RETURN_TO_SPEAR_TICKS = 2;
    /** Ticks after a lunge before going back to the slot you were on. */
    public static final int LUNGE_RETURN_TICKS = 3;
    // ==================================================

    public static boolean maceSwapEnabled = true;
    /** Set while the mod itself triggers an attack, so the mace swap doesn't fire on it. */
    public static boolean internalAttack = false;

    private static KeyBinding lungeKey;
    private static KeyBinding toggleKey;

    private static int returnSlot = -1;
    private static int returnTimer = -1;

    private static final Identifier LUNGE = Identifier.ofVanilla("lunge");

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(SpearSwap.MOD_ID, "main"));
        lungeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spearswap.lunge", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.spearswap.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(SpearSwapClient::onTick);
    }

    private static void onTick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null) return;

        while (toggleKey.wasPressed()) {
            maceSwapEnabled = !maceSwapEnabled;
            player.sendMessage(Text.literal("Spear->Mace swap: " + (maceSwapEnabled ? "ON" : "OFF")), true);
        }

        while (lungeKey.wasPressed()) {
            doLungeSwap(client, player);
        }

        if (returnTimer >= 0) {
            if (returnTimer == 0 && returnSlot >= 0) {
                selectSlot(client, player, returnSlot);
                returnSlot = -1;
            }
            returnTimer--;
        }
    }

    /** Called from the mixin right before vanilla handles a left click. */
    public static void onBeforeAttack(MinecraftClient client) {
        if (!maceSwapEnabled || internalAttack) return;
        ClientPlayerEntity player = client.player;
        if (player == null || client.crosshairTarget == null) return;
        if (client.crosshairTarget.getType() != net.minecraft.util.hit.HitResult.Type.ENTITY) return;

        PlayerInventory inv = player.getInventory();
        int current = inv.getSelectedSlot();
        if (!isSpear(inv.getStack(current))) return;

        int maceSlot = findHotbar(inv, s -> s.isOf(Items.MACE));
        if (maceSlot < 0) return;

        // Swap in the same tick as the attack: spear reach, mace hit.
        selectSlot(client, player, maceSlot);
        if (RETURN_TO_SPEAR_TICKS >= 0) {
            returnSlot = current;
            returnTimer = RETURN_TO_SPEAR_TICKS;
        }
    }

    private static void doLungeSwap(MinecraftClient client, ClientPlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        int lungeSlot = findHotbar(inv, SpearSwapClient::hasLunge);
        if (lungeSlot < 0) {
            player.sendMessage(Text.literal("No Lunge spear in hotbar"), true);
            return;
        }
        int previous = inv.getSelectedSlot();

        selectSlot(client, player, lungeSlot);
        internalAttack = true;
        try {
            ((MinecraftClientInvoker) client).spearswap$doAttack();
        } finally {
            internalAttack = false;
        }

        if (previous != lungeSlot) {
            returnSlot = previous;
            returnTimer = LUNGE_RETURN_TICKS;
        }
    }

    private static void selectSlot(MinecraftClient client, ClientPlayerEntity player, int slot) {
        player.getInventory().setSelectedSlot(slot);
        if (client.interactionManager != null) {
            ((InteractionManagerInvoker) client.interactionManager).spearswap$syncSelectedSlot();
        }
    }

    private static int findHotbar(PlayerInventory inv, Predicate<ItemStack> test) {
        for (int i = 0; i < 9; i++) {
            if (test.test(inv.getStack(i))) return i;
        }
        return -1;
    }

    private static boolean isSpear(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_spear");
    }

    private static boolean hasLunge(ItemStack stack) {
        if (!isSpear(stack)) return false;
        for (RegistryEntry<Enchantment> e : stack.getEnchantments().getEnchantments()) {
            if (e.matchesId(LUNGE)) return true;
        }
        return false;
    }
}
