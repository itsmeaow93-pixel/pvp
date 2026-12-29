package pvp.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.ResourceReload;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.io.InputStream;

@Mixin(SplashOverlay.class)
public class SplashMixin {
    @Shadow @Final private ResourceReload reload;
    @Unique private static boolean cinemaLoaded = false;

    @Inject(method = "render", at = @At("TAIL"))
    private void cinema(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!cinemaLoaded) {
            cinemaLoaded = true;
            load("title");
            load("powered");
            load("digits");
        }
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        long now = System.currentTimeMillis();
        float progress = Math.max(0f, Math.min(1f, reload.getProgress()));
        ctx.fillGradient(0, 0, w, h, 0xFF050507, 0xFF1A1206);

        // ذرات طلایی که بالا می‌روند
        for (int i = 0; i < 60; i++) {
            int x = (i * 97 + 31) % Math.max(1, w);
            int y = h - (int) ((now / (20 + i % 7 * 6) + i * 53L) % Math.max(1, h));
            ctx.fill(x, y, x + 1 + i % 2, y + 1 + i % 2, 0x88FFC850);
        }

        // نوار فیلم متحرک در بالا و پایین
        int shift = (int) (now / 30 % 24);
        ctx.fill(0, 0, w, 18, 0xFF000000);
        ctx.fill(0, h - 18, w, h, 0xFF000000);
        for (int x = -24; x < w + 24; x += 24) {
            ctx.fill(x + shift, 4, x + shift + 12, 14, 0xFFD8B25A);
            ctx.fill(x - shift, h - 14, x - shift + 12, h - 4, 0xFFD8B25A);
        }

        // عنوان با درخشش تپنده
        int glow = (int) (30 + 25 * Math.sin(now / 300.0));
        for (int r = 4; r > 0; r--)
            ctx.fill(w / 2 - 100 - r * 8, h / 2 - 34 - r * 4, w / 2 + 100 + r * 8, h / 2 + 14 + r * 4, (glow / 5) << 24 | 0xFFB830);
        draw(ctx, "title", w / 2 - 100, h / 2 - 30, 0, 200, 40, 400, 400, 80);

        // نوار لودینگ و درصد
        int left = w / 2 - 100, bar = h / 2 + 30, end = left + (int) (200 * progress);
        ctx.fill(left - 1, bar - 1, left + 201, bar + 5, 0xFF5A4820);
        ctx.fill(left, bar, left + 200, bar + 4, 0xFF111111);
        ctx.fill(left, bar, end, bar + 4, 0xFFFFC440);
        ctx.fill(Math.max(left, end - 6), bar, end, bar + 4, 0xFFFFFFFF);

        String percent = (int) (progress * 100) + "%";
        int x = w / 2 - percent.length() * 4;
        for (char c : percent.toCharArray()) {
            int index = c == '%' ? 10 : c - '0';
            draw(ctx, "digits", x, bar + 12, index * 24, 8, 12, 24, 264, 36);
            x += 8;
        }
        draw(ctx, "powered", w - 135, h - 42, 0, 130, 20, 260, 260, 40);
    }

    @Unique
    private static void draw(DrawContext ctx, String name, int x, int y, int u, int w, int h, int regionW, int texW, int texH) {
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("cinemaclient", "splash_" + name),
            x, y, u, 0, w, h, regionW, texH, texW, texH);
    }

    @Unique
    private static void load(String name) {
        try (InputStream in = SplashMixin.class.getResourceAsStream("/assets/cinemaclient/textures/load/" + name + ".png")) {
            NativeImage image = NativeImage.read(in);
            NativeImageBackedTexture texture = new NativeImageBackedTexture(() -> name, image);
            MinecraftClient.getInstance().getTextureManager().registerTexture(Identifier.of("cinemaclient", "splash_" + name), texture);
            texture.upload();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
