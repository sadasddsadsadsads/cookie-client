package cookie.mixin;

import cookie.CustomizeMenu;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class SkinMixin {
    @Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
    private void cookie$skin(CallbackInfoReturnable<SkinTextures> cir) {
        // Changes only what you see, and only your own character
        if (CustomizeMenu.skin != null && (Object) this == MinecraftClient.getInstance().player
                && MinecraftClient.getInstance().isInSingleplayer())
            cir.setReturnValue(CustomizeMenu.skin);
    }
}
