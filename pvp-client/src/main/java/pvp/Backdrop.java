package pvp;

import net.minecraft.client.gui.DrawContext;

public class Backdrop {
    public static void draw(DrawContext ctx, int w, int h) {
        long now = System.currentTimeMillis();
        ctx.fillGradient(0, 0, w, h, 0xFF0B0B0F, 0xFF020203);
        // نور پروژکتور که آرام تکان می‌خورد
        int sway = (int) (Math.sin(now / 2500.0) * w / 8);
        for (int y = 0; y < h; y += 3) {
            int half = 10 + y * w / (h * 3 + 1);
            int alpha = 22 - 18 * y / Math.max(1, h);
            ctx.fill(w * 2 / 3 + sway * y / Math.max(1, h) - half, y, w * 2 / 3 + sway * y / Math.max(1, h) + half, y + 3, alpha << 24 | 0xFFD9A0);
        }
        for (int i = 0; i < 35; i++) {
            int x = (int) ((i * 97 + now / (90 + i % 5 * 30)) % Math.max(1, w));
            int y = (int) ((i * 53 + now / (140 + i % 7 * 20)) % Math.max(1, h));
            ctx.fill(x, y, x + 1, y + 1, 0x66FFE8C0);
        }
        ctx.fill(0, 0, w, 16, 0xFF000000);
        ctx.fill(0, h - 16, w, h, 0xFF000000);
        ctx.fill(0, 16, w, 17, 0xFFB8892E);
        ctx.fill(0, h - 17, w, h - 16, 0xFFB8892E);
    }
}
