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
        float progress = Math.max(0f, Math.min(1f, reload.getProgress()));
        ctx.fill(0, 0, w, h, 0xFF000000);
        draw(ctx, "title", w / 2 - 100, h / 2 - 30, 0, 200, 40, 400, 400, 80);
        int left = w / 2 - 70, bar = h / 2 + 24;
        ctx.fill(left, bar, left + 140, bar + 1, 0xFF333333);
        ctx.fill(left, bar, left + (int) (140 * progress), bar + 1, 0xFFFFFFFF);
        draw(ctx, "powered", w - 135, h - 24, 0, 130, 20, 260, 260, 40);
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
