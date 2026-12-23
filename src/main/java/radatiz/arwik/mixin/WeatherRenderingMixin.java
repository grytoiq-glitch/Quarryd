package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WeatherRendering;
import net.minecraft.client.render.state.WeatherRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;

@Environment(EnvType.CLIENT)
@Mixin({WeatherRendering.class})
public class WeatherRenderingMixin {
   @Inject(
      method = {"getPrecipitationAt"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$forcePrecipitation(World world, BlockPos pos, CallbackInfoReturnable<Precipitation> cir) {
      int precip = WorldWeather.INSTANCE.getOverriddenPrecipitation();
      if (precip >= 0) {
         cir.setReturnValue(switch (precip) {
            case 1 -> Precipitation.RAIN;
            case 2 -> Precipitation.SNOW;
            default -> Precipitation.NONE;
         });
      }
   }

   @Inject(
      method = {"buildPrecipitationPieces"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$skipHiddenPieces(World world, int ticks, float partialTicks, Vec3d pos, WeatherRenderState state, CallbackInfo ci) {
      if (WorldWeather.INSTANCE.shouldHideVanillaWeather()) {
         state.clear();
         ci.cancel();
      }
   }
}
