package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.impl.render.WorldTweaks;

@Environment(EnvType.CLIENT)
public final class WorldSky {
   public static final String[] STYLES = new String[]{
      "auto", "weather", "clear", "cumulus", "cirrus", "overcast", "storm", "golden", "stars", "aurora", "haze", "frosty"
   };
   public static final WorldSky INSTANCE = new WorldSky();

   public boolean isEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null && wt.isEnabled() && wt.skyEnabled.getValue();
   }

   public int getStyleIndex() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null ? wt.skyStyle.getIndex() : 0;
   }

   public SkyPreset resolvePreset(Season season, WeatherPreset weather, float hour, boolean storm, float variant, float drops) {
      int idx = this.isEnabled() ? this.getStyleIndex() : 1;
      if (idx == 1) {
         return null;
      } else {
         return idx == 0 ? SkyPreset.l1I1IlllIlI(season, weather, hour, storm, variant, drops) : SkyPreset.lIl1lllI1IlIl11lI1llllIll(STYLES[idx]);
      }
   }

   public float getCloudsScale() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null ? wt.skyClouds.getValue() / 100.0F : 1.0F;
   }

   public float getStarsScale() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null ? wt.skyStars.getValue() / 100.0F : 1.0F;
   }

   public boolean isRainbowEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null && wt.skyRainbow.getValue();
   }

   public boolean isCustomTimeEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.isEnabled() && wt != null && wt.customTime.getValue();
   }

   public float getCustomTime() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null ? wt.time.getValue() : 12.0F;
   }
}
