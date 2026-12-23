package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import radatiz.arwik.module.impl.render.worldtweaks.RealRainGradientExt;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;

@Environment(EnvType.CLIENT)
@Mixin(
   value = {World.class},
   priority = 900
)
public abstract class WorldMixin implements RealRainGradientExt {
   @Shadow
   protected float lastRainGradient;
   @Shadow
   protected float rainGradient;

   @ModifyReturnValue(
      method = {"getRainGradient"},
      at = {@At("RETURN")}
   )
   private float nightshift$weatherRain(float original) {
      if (!((Object)this instanceof ClientWorld)) {
         return original;
      } else {
         float v = WorldWeather.INSTANCE.getOverriddenRainGradient();
         return v >= 0.0F ? v : original;
      }
   }

   @ModifyReturnValue(
      method = {"getThunderGradient"},
      at = {@At("RETURN")}
   )
   private float nightshift$weatherThunder(float original) {
      if (!((Object)this instanceof ClientWorld)) {
         return original;
      } else {
         float v = WorldWeather.INSTANCE.getOverriddenThunderGradient();
         return v >= 0.0F ? v : original;
      }
   }

   @Override
   public float nightshift$realRainGradient(float tickDelta) {
      return MathHelper.lerp(tickDelta, this.lastRainGradient, this.rainGradient);
   }
}
