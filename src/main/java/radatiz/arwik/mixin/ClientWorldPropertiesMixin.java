package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.module.impl.render.worldtweaks.RealTimeOfDayExt;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;

@Environment(EnvType.CLIENT)
@Mixin(
   value = {Properties.class},
   priority = 1100
)
public abstract class ClientWorldPropertiesMixin implements RealTimeOfDayExt {
   @Shadow
   private long timeOfDay;
   @Unique
   private long nightshift$shown = Long.MIN_VALUE;

   @Inject(
      method = {"setTimeOfDay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightshift$advanceRealTime(long time, CallbackInfo ci) {
      if (this.nightshift$shown != Long.MIN_VALUE && time == this.nightshift$shown + 1L) {
         this.timeOfDay++;
         ci.cancel();
      }
   }

   @Override
   public long nightshift$realTimeOfDay() {
      return this.timeOfDay;
   }

   @ModifyReturnValue(
      method = {"getTimeOfDay"},
      at = {@At("RETURN")}
   )
   private long hookGetTime(long original) {
      float shownHour = WorldWeather.INSTANCE.getShownTimeHour();
      float weight = WorldWeather.INSTANCE.getTimeBlendWeight();
      long shown = original;
      if (shownHour != -1.0F && weight > 0.0F) {
         float wrapped = (shownHour % 24.0F + 24.0F) % 24.0F;
         long targetTicks = (long)((wrapped + 18.0F) % 24.0F * 1000.0F);
         long delta = Math.floorMod(targetTicks - Math.floorMod(original, 24000L) + 12000L, 24000L) - 12000L;
         shown = original + Math.round((double)delta * Math.min(weight, 1.0F));
      }

      this.nightshift$shown = shown;
      return shown;
   }
}
