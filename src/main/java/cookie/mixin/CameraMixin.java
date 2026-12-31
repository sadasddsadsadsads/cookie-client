package cookie.mixin;

import cookie.Cam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean thirdPerson;
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void moveBy(float f, float g, float h);

    @Inject(method = "update", at = @At("TAIL"))
    private void cookie$cam(CallbackInfo ci) {
        if (!Cam.active()) return;
        MinecraftClient c = MinecraftClient.getInstance();
        float t = c.getRenderTickCounter().getTickProgress(false);
        setRotation(Cam.yaw, Cam.pitch);
        if (Cam.freecam) {
            var p = Cam.last.lerp(Cam.pos, t);
            setPos(p.x, p.y, p.z);
        } else {
            var p = c.player.getCameraPosVec(t);
            setPos(p.x, p.y, p.z);
            moveBy(-cookie.Config.lookDistance, 0, 0);
        }
        thirdPerson = true; // so you can see yourself
    }
}
