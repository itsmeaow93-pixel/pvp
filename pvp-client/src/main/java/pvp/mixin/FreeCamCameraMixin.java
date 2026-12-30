package pvp.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvp.FreeCam;

@Mixin(Camera.class)
public abstract class FreeCamCameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);

    @Inject(method = "update", at = @At("TAIL"))
    private void freeCam(CallbackInfo ci) {
        if (!FreeCam.active) return;
        float t = MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(true);
        setPos(FreeCam.prevX + (FreeCam.x - FreeCam.prevX) * t,
               FreeCam.prevY + (FreeCam.y - FreeCam.prevY) * t,
               FreeCam.prevZ + (FreeCam.z - FreeCam.prevZ) * t);
    }
}
