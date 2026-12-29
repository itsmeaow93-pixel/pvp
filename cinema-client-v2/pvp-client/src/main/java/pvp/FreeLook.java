package pvp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;

public class FreeLook {
    public static boolean active = false;
    public static float yaw = 0, pitch = 0;
    private static Perspective previous;

    public static void update(MinecraftClient mc, boolean held) {
        boolean want = held && mc.player != null && mc.currentScreen == null;
        if (want && !active) {
            previous = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            yaw = 0;
            pitch = 0;
        } else if (!want && active) {
            mc.options.setPerspective(previous);
        }
        active = want;
    }
}
