package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;
import radatiz.arwik.module.impl.render.Gamma;
import radatiz.arwik.module.impl.render.NoRender;
import radatiz.arwik.module.impl.render.worldtweaks.WorldVisuals;

@Environment(EnvType.CLIENT)
@Mixin({LightmapTextureManager.class})
public class LightmapTextureManagerMixin {
   @Redirect(
      method = {"update"},
      at = @At(
         value = "INVOKE",
         target = "Ljava/lang/Double;floatValue()F",
         ordinal = 1
      )
   )
   private float night$getGammaValue(Double instance) {
      float val = instance.floatValue();
      if (Client.get() != null) {
         Gamma module = Client.get().moduleManager().get(Gamma.class);
         if (module != null && module.isEnabled()) {
            return 200.0F;
         }
      }

      float visualsLight = WorldVisuals.INSTANCE.getLightFactor();
      if (visualsLight >= 0.0F) {
         val = Math.max(val, visualsLight * 10.0F);
      }

      return val;
   }

   @Inject(
      method = {"getDarkness"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void removeDarknessEffect(CallbackInfoReturnable<Float> cir) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled() && noRender.ignoreZalupa.getValue()) {
         cir.setReturnValue(0.0F);
      }
   }
}
