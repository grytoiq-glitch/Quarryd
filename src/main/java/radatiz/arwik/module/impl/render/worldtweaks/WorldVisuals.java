package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.FogEvent;
import radatiz.arwik.module.impl.render.WorldTweaks;

@Environment(EnvType.CLIENT)
public final class WorldVisuals {
   public static final WorldVisuals INSTANCE = new WorldVisuals();

   public boolean isEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null && wt.isEnabled() && wt.visualsEnabled.getValue();
   }

   public float getLightFactor() {
      WorldTweaks wt = WorldTweaks.get();
      if (this.isEnabled() && wt != null) {
         float v = wt.worldLight.getValue();
         return v > 0.5F ? v / 100.0F : -1.0F;
      } else {
         return -1.0F;
      }
   }

   public float getSaturation() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null ? wt.worldColors.getValue() / 100.0F : 1.0F;
   }

   public float getExposure() {
      return 1.0F;
   }

   public boolean isCustomFogEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null && wt.fogs.getValue();
   }

   public int getFogColor() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null ? wt.getColor() : -16711681;
   }

   public float getFogDistance() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null ? wt.fog.getValue() : 80.0F;
   }

   public float getFogStrength() {
      if (!this.isCustomFogEnabled()) {
         return 0.0F;
      } else {
         float v = 1.0F - Math.clamp((this.getFogDistance() - 10.0F) / 245.0F, 0.0F, 1.0F);
         return 0.35F + 0.6F * v;
      }
   }

   public void onFog(FogEvent event) {
      if (this.isCustomFogEnabled()) {
         event.setDistance(this.getFogDistance());
         event.setColor(this.getFogColor());
         event.cancel();
      }
   }
}
