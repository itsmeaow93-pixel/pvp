package pvp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

/** فقط در تک‌نفره کار می‌کند. */
public class FreeCam {
    public static boolean active = false;
    public static double x, y, z, prevX, prevY, prevZ;
    private static Perspective previous;

    public static void toggle(MinecraftClient mc) {
        if (active) { stop(mc); return; }
        if (mc.player == null || !mc.isInSingleplayer()) return;
        previous = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        x = prevX = mc.player.getX();
        y = prevY = mc.player.getEyeY();
        z = prevZ = mc.player.getZ();
        FreeLook.yaw = 0;
        FreeLook.pitch = 0;
        active = true;
    }

    public static void stop(MinecraftClient mc) {
        if (!active) return;
        active = false;
        FreeLook.active = false;
        mc.options.setPerspective(previous);
    }

    public static void tick(MinecraftClient mc) {
        if (!active) return;
        if (mc.player == null || !mc.isInSingleplayer() || !mc.player.isAlive()) { stop(mc); return; }
        prevX = x; prevY = y; prevZ = z;
        if (mc.currentScreen != null) return;
        double yaw = Math.toRadians(mc.player.getYaw() + FreeLook.yaw);
        double speed = mc.options.sprintKey.isPressed() ? 1.6 : 0.6;
        double f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double s = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
        x += (-Math.sin(yaw) * f + Math.cos(yaw) * s) * speed;
        z += (Math.cos(yaw) * f + Math.sin(yaw) * s) * speed;
        y += ((mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0)) * speed;
    }
}
