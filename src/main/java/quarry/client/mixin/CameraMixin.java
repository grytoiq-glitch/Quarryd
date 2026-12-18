package quarry.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import quarry.client.CamFx;
import quarry.client.Config;

@Environment(EnvType.CLIENT)
@Mixin({Camera.class})
public abstract class CameraMixin {
   @ModifyArgs(method = {"update"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"), require = 0)
   private void quarry$freelook(Args args) {
      if (CamFx.freelook) {
         args.set(0, CamFx.yaw);
         args.set(1, CamFx.pitch);
      }
   }

   @ModifyVariable(method = {"clipToSpace"}, at = @At("HEAD"), argsOnly = true, require = 0)
   private float quarry$dist(float d) {
      return Config.get("camdist") ? d * (float)Config.setting("camdist", "distance") / 4.0F : d;
   }
}
