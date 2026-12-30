package pvp.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvp.Config;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void crosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.cross == 0 || mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;
        ci.cancel();

        int[] colors = {0xFFFFFFFF, 0xFF55FF55, 0xFF55FFFF, 0xFFFFFF55, 0xFFFF77DD};
        int c = mc.targetedEntity instanceof LivingEntity ? 0xFFFF3333 : colors[Config.crossColor];
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
        switch (Config.cross) {
            case 1 -> {
                ctx.fill(x - 5, y, x - 1, y + 1, c);
                ctx.fill(x + 2, y, x + 6, y + 1, c);
                ctx.fill(x, y - 5, x + 1, y - 1, c);
                ctx.fill(x, y + 2, x + 1, y + 6, c);
            }
            case 2 -> ctx.fill(x - 1, y - 1, x + 1, y + 1, c);
            case 3 -> {
                ctx.fill(x - 4, y - 4, x + 5, y - 3, c);
                ctx.fill(x - 4, y + 4, x + 5, y + 5, c);
                ctx.fill(x - 4, y - 3, x - 3, y + 4, c);
                ctx.fill(x + 4, y - 3, x + 5, y + 4, c);
                ctx.fill(x, y, x + 1, y + 1, c);
            }
            default -> {
                ctx.fill(x - 5, y, x + 6, y + 1, c);
                ctx.fill(x, y + 1, x + 1, y + 6, c);
            }
        }

        float cooldown = mc.player.getAttackCooldownProgress(0f);
        if (cooldown < 1f) {
            ctx.fill(x - 8, y + 10, x + 8, y + 12, 0x88000000);
            ctx.fill(x - 8, y + 10, x - 8 + (int) (16 * cooldown), y + 12, 0xFFFFFFFF);
        }
    }
}
