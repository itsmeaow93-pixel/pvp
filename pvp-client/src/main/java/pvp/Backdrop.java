package pvp;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class Backdrop {
    public static void draw(DrawContext ctx, int w, int h) {
        long now = System.currentTimeMillis();
        long slide = 6000, fade = 1200;
        int index = (int) (now / slide % 4);
        long time = now % slide;
        ctx.fill(0, 0, w, h, 0xFF000000);
        still(ctx, w, h, index, 1f, 1f + 0.08f * time / slide);
        if (time > slide - fade) still(ctx, w, h, (index + 1) % 4, (time - (slide - fade)) / (float) fade, 1f);
        ctx.fill(0, 0, w, h, 0x77000000);
        ctx.fillGradient(0, h / 2, w, h, 0x00000000, 0xDD000000);
    }

    private static void still(DrawContext ctx, int w, int h, int index, float alpha, float zoom) {
        int dw = (int) (Math.max(w, h * 720 / 736) * zoom);
        int dh = dw * 736 / 720;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("cinemaclient", "textures/menu/" + index + ".png"),
            (w - dw) / 2, (h - dh) / 3, 0, 0, dw, dh, 720, 736, 720, 736, (int) (alpha * 255) << 24 | 0xFFFFFF);
    }
}
