package pvp.mixin;

import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pvp.FreeCam;

@Mixin(KeyboardInput.class)
public abstract class FreeCamInputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void freeze(CallbackInfo ci) {
        if (!FreeCam.active) return;
        this.playerInput = PlayerInput.DEFAULT;
        this.movementVector = Vec2f.ZERO;
    }
}
