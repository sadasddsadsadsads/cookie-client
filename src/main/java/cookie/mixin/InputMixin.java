package cookie.mixin;

import cookie.Cam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class InputMixin extends Input {
    @Inject(method = "tick", at = @At("TAIL"))
    private void cookie$stayStill(CallbackInfo ci) {
        if (Cam.freecam && Cam.active()) {
            playerInput = PlayerInput.DEFAULT;
            movementVector = Vec2f.ZERO;
        }
    }
}
