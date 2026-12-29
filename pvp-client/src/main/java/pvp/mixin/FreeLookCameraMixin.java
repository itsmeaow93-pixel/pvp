package pvp.mixin;

import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pvp.FreeLook;

@Mixin(Camera.class)
public class FreeLookCameraMixin {
    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float yaw(float yaw) { return FreeLook.active ? yaw + FreeLook.yaw : yaw; }

    @ModifyVariable(method = "setRotation", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float pitch(float pitch) {
        return FreeLook.active ? Math.max(-90f, Math.min(90f, pitch + FreeLook.pitch)) : pitch;
    }
}
