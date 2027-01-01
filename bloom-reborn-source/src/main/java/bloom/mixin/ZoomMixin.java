package bloom.mixin;
import bloom.Bloom;
import bloom.Module;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void bloom$zoom(Camera c, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (Module.ZOOM.on && Bloom.zoomKey.isPressed()) cir.setReturnValue(cir.getReturnValue() / 4.0);
    }
}
