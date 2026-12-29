package pvp.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Optional;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void cape(CallbackInfoReturnable<SkinTextures> cir) {
        if ((Object) this != MinecraftClient.getInstance().player) return;
        int frame = (int) (System.currentTimeMillis() / 100 % 16);
        AssetInfo.TextureAssetInfo cape = new AssetInfo.TextureAssetInfo(Identifier.of("cinemaclient", "cape/" + frame));
        cir.setReturnValue(cir.getReturnValue().withOverride(SkinTextures.SkinOverride.create(
            Optional.empty(), Optional.of(cape), Optional.empty(), Optional.empty())));
    }
}
