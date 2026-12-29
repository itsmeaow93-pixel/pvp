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
        }
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.fill(0, 0, w, h, 0xFF000000);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("cinemaclient", "splash_title"),
            w / 2 - 100, h / 2 - 30, 0, 0, 200, 40, 400, 80, 400, 80);
        ctx.fill(w / 2 - 100, h / 2 + 24, w / 2 + 100, h / 2 + 27, 0xFF333333);
        ctx.fill(w / 2 - 100, h / 2 + 24, w / 2 - 100 + (int) (200 * reload.getProgress()), h / 2 + 27, 0xFFFFFFFF);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.of("cinemaclient", "splash_powered"),
            w - 135, h - 28, 0, 0, 130, 20, 260, 40, 260, 40);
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
