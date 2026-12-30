package pvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;

public class PvpClient implements ClientModInitializer {
    private boolean wasAttacking = false;
    private final ArrayDeque<Long> clicks = new ArrayDeque<>();
    private KeyBinding zoom;
    private KeyBinding look;
    private KeyBinding freecam;
    private boolean wasDead = false;
    private Integer oldFov = null;
    private boolean introShown = false;

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
        look = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpclient.freelook", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, KeyBinding.Category.MISC));
        freecam = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.pvpclient.freecam", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.getOverlay() == null && mc.currentScreen instanceof TitleScreen) {
                CinemaMenu main = new CinemaMenu();
                mc.setScreen(introShown ? main : new IntroScreen(main));
                introShown = true;
            }
            while (menu.wasPressed()) mc.setScreen(new SettingsScreen());
            autoTotem(mc);
            boolean dead = mc.player != null && mc.player.isDead();
            if (dead && !wasDead) mc.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.ui(
                net.minecraft.sound.SoundEvent.of(Identifier.of("cinemaclient", "death")), 1.0f, 1.0f));
            wasDead = dead;
            zoom(mc);
            while (freecam.wasPressed()) FreeCam.toggle(mc);
            FreeCam.tick(mc);
            if (!FreeCam.active) FreeLook.update(mc, Config.freeLook && look.isPressed());
            else FreeLook.active = true;
        });
        HudElementRegistry.addLast(Identifier.of("pvpclient", "hud"), (ctx, tick) -> drawHud(ctx));
    }

    private void zoom(MinecraftClient mc) {
        if (zoom.isPressed() && oldFov == null) {
            oldFov = mc.options.getFov().getValue();
            mc.options.getFov().setValue(30);
        } else if (!zoom.isPressed() && oldFov != null) {
            mc.options.getFov().setValue(oldFov);
            oldFov = null;
        }
    }

    private int totemDelay = 0;

    private void autoTotem(MinecraftClient mc) {
        if (totemDelay > 0) totemDelay--;
        if (!Config.autoTotem || totemDelay > 0 || mc.player == null || mc.interactionManager == null || !mc.player.isAlive()) return;
        // هم در بازی و هم وقتی اینونتوری باز است
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (!mc.player.getOffHandStack().isEmpty()) return;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int slot = i < 9 ? i + 36 : i;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId,
                    slot, 40, SlotActionType.SWAP, mc.player);
                totemDelay = 3;
                return;
            }
        }
    }

    private int count(MinecraftClient mc, net.minecraft.item.Item item) {
        int n = 0;
        for (int i = 0; i < mc.player.getInventory().size(); i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isOf(item)) n += s.getCount();
        }
        return n;
    }

    private void key(DrawContext ctx, MinecraftClient mc, String name, KeyBinding k, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 18, k.isPressed() ? 0xAAFFFFFF : 0x66000000);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    /** جان بالای سر؛ فقط برای کسانی که مستقیم دیده می‌شوند. */
    private void healthTags(DrawContext ctx, MinecraftClient mc) {
        var camera = mc.gameRenderer.getCamera();
        var eye = ((pvp.mixin.CameraAccessor) camera).cinemaPos();
        float tickDelta = mc.getRenderTickCounter().getTickProgress(true);
        double yaw = Math.toRadians(camera.getYaw()), pitch = Math.toRadians(camera.getPitch());
        double fx = -Math.sin(yaw) * Math.cos(pitch), fy = -Math.sin(pitch), fz = Math.cos(yaw) * Math.cos(pitch);
        double rx = -Math.cos(yaw), rz = -Math.sin(yaw);
        double ux = -rz * fy, uy = rz * fx - rx * fz, uz = rx * fy;
        double fov = mc.options.getFov().getValue() * (mc.player.isSprinting() ? 1.15 : 1.0);
        double focal = ctx.getScaledWindowHeight() / 2.0 / Math.tan(Math.toRadians(fov) / 2);
        for (var entity : mc.world.getEntities()) {
            if (!(entity instanceof net.minecraft.entity.LivingEntity living) || entity == mc.player) continue;
            if (!living.isAlive() || living.isInvisible() || mc.player.squaredDistanceTo(living) > 576 || !mc.player.canSee(living)) continue;
            var p = living.getLerpedPos(tickDelta);
            double dx = p.x - eye.x, dy = p.y + living.getHeight() + 0.75 - eye.y, dz = p.z - eye.z;
            double depth = dx * fx + dy * fy + dz * fz;
            if (depth < 0.1) continue;
            int sx = (int) (ctx.getScaledWindowWidth() / 2.0 + (dx * rx + dz * rz) * focal / depth);
            int sy = (int) (ctx.getScaledWindowHeight() / 2.0 - (dx * ux + dy * uy + dz * uz) * focal / depth);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, "\u2764 " + (int) Math.ceil(living.getHealth())
                + " / " + (int) Math.ceil(living.getMaxHealth()), sx, sy - 9, 0xFFFF5555);
        }
    }

    private void drawHud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.hud || mc.player == null || mc.options.hudHidden) return;

        boolean attacking = mc.options.attackKey.isPressed();
        long now = System.currentTimeMillis();
        if (attacking && !wasAttacking) clicks.add(now);
        wasAttacking = attacking;
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();

        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        int x = Hud.x(0, sw), y = Hud.y(0, sh);
        ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps() + "  CPS: " + clicks.size(), x, y, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, "Totem: " + count(mc, Items.TOTEM_OF_UNDYING), x, y + 11, 0xFFFFD700);
        ctx.drawTextWithShadow(mc.textRenderer, "Arrow: " + count(mc, Items.ARROW), x, y + 22, 0xFFAAAAAA);

        x = Hud.x(1, sw); y = Hud.y(1, sh);
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            ctx.drawItem(stack, x, y);
            ctx.drawStackOverlay(mc.textRenderer, stack, x, y);
            y += 18;
        }

        x = Hud.x(2, sw); y = Hud.y(2, sh);
        key(ctx, mc, "W", mc.options.forwardKey, x + 20, y, 19);
        key(ctx, mc, "A", mc.options.leftKey, x, y + 20, 19);
        key(ctx, mc, "S", mc.options.backKey, x + 20, y + 20, 19);
        key(ctx, mc, "D", mc.options.rightKey, x + 40, y + 20, 19);
        key(ctx, mc, "LMB", mc.options.attackKey, x, y + 40, 29);
        key(ctx, mc, "RMB", mc.options.useKey, x + 30, y + 40, 29);

        if (Config.coords) {
            String pos = String.format("XYZ: %d %d %d  |  %s", mc.player.getBlockX(), mc.player.getBlockY(),
                mc.player.getBlockZ(), mc.player.getHorizontalFacing().asString().toUpperCase(java.util.Locale.ROOT));
            ctx.drawTextWithShadow(mc.textRenderer, pos, Hud.x(3, sw), Hud.y(3, sh), 0xFFFFFFFF);
        }

        if (Config.target) {
            x = Hud.x(4, sw); y = Hud.y(4, sh);
            var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            ctx.drawTextWithShadow(mc.textRenderer, "Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms", x, y, 0xFF9CFF9C);
        }
        if (Config.target) healthTags(ctx, mc);

        if (mc.player.isUsingItem() && mc.player.getActiveItem().isOf(Items.BOW)) {
            int pull = (int) (BowItem.getPullProgress(mc.player.getItemUseTime()) * 100);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, pull + "%", ctx.getScaledWindowWidth() / 2,
                ctx.getScaledWindowHeight() / 2 + 12, pull >= 100 ? 0xFF55FF55 : 0xFFFFFFFF);
        }
    }
}
