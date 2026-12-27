package pvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PvpClient implements ClientModInitializer {
    private boolean hadTotem = false;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new SettingsScreen());
            autoTotem(mc);
        });
        HudElementRegistry.addLast(Identifier.of("pvpclient", "hud"), (ctx, tick) -> drawHud(ctx));
    }

    // فقط وقتی توتمِ دست چپ مصرف شد، توتم بعدی رو میاره
    private void autoTotem(MinecraftClient mc) {
        if (mc.player == null || mc.interactionManager == null) { hadTotem = false; return; }
        ItemStack off = mc.player.getOffHandStack();
        if (Config.autoTotem && hadTotem && off.isEmpty() && mc.currentScreen == null) {
            for (int i = 0; i < 36; i++) {
                if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                    int slot = i < 9 ? i + 36 : i;
                    mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                        slot, 40, SlotActionType.SWAP, mc.player);
                    break;
                }
            }
        }
        hadTotem = mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING);
    }

    private void drawHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.hud || mc.player == null || mc.options.hudHidden) return;
        int totems = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
        }
        ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 5, 5, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "Totem: " + totems, 5, 16, 0xFFFFD700);
        int y = 28;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack s = mc.player.getEquippedStack(slot);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, 5, y);
            ctx.drawStackOverlay(mc.textRenderer, s, 5, y);
            y += 18;
        }
    }
}
