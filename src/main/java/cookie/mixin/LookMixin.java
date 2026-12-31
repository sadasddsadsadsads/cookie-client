package cookie.mixin;

import cookie.Cam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class LookMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void cookie$look(double dx, double dy, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player || !Cam.active()) return;
        Cam.yaw += (float) dx * 0.15f;
        Cam.pitch = Math.max(-90, Math.min(90, Cam.pitch + (float) dy * 0.15f));
        ci.cancel();
    }
}
