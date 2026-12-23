package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SeasonWeatherTable {
   public static final int bap = 0;
   public static final int baq = 1;
   public static final int bar = 2;
   public static final SeasonWeatherTable.II1Il11l111II11IIl[] bas = new SeasonWeatherTable.II1Il11l111II11IIl[]{
      new SeasonWeatherTable.II1Il11l111II11IIl("frost", WeatherPreset.bjl, 0.0F, 0.6F, false, 30.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("snowfall", WeatherPreset.bjl, 1.0F, 1.0F, false, 32.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("heavy_snow", WeatherPreset.bjl, 1.7F, 1.4F, false, 12.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("blizzard", WeatherPreset.bjm, 1.0F, 1.0F, false, 11.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("frost_fog", WeatherPreset.bjq, 0.0F, 0.4F, false, 9.0F, 1)
   };
   public static final SeasonWeatherTable.II1Il11l111II11IIl[] bat = new SeasonWeatherTable.II1Il11l111II11IIl[]{
      new SeasonWeatherTable.II1Il11l111II11IIl("clear", WeatherPreset.bjo, 0.0F, 1.0F, false, 30.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("cloudy", WeatherPreset.bjp, 0.0F, 1.1F, false, 16.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("drizzle", WeatherPreset.bjk, 0.55F, 0.9F, false, 20.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("rain", WeatherPreset.bjj, 1.0F, 1.1F, false, 13.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("thunder", WeatherPreset.bjj, 1.3F, 1.5F, true, 7.0F, 2),
      new SeasonWeatherTable.II1Il11l111II11IIl("fog", WeatherPreset.bjn, 0.0F, 0.5F, false, 9.0F, 1)
   };
   public static final SeasonWeatherTable.II1Il11l111II11IIl[] bau = new SeasonWeatherTable.II1Il11l111II11IIl[]{
      new SeasonWeatherTable.II1Il11l111II11IIl("clear", WeatherPreset.bjo, 0.0F, 0.8F, false, 40.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("heat", WeatherPreset.bjo, 0.0F, 0.4F, false, 12.0F, 2),
      new SeasonWeatherTable.II1Il11l111II11IIl("cloudy", WeatherPreset.bjp, 0.0F, 1.0F, false, 12.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("shower", WeatherPreset.bjj, 1.4F, 1.2F, false, 8.0F, 2),
      new SeasonWeatherTable.II1Il11l111II11IIl("thunder", WeatherPreset.bjj, 1.4F, 1.6F, true, 15.0F, 2),
      new SeasonWeatherTable.II1Il11l111II11IIl("drizzle", WeatherPreset.bjk, 0.4F, 0.7F, false, 5.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("fog", WeatherPreset.bjn, 0.0F, 0.3F, false, 4.0F, 1)
   };
   public static final SeasonWeatherTable.II1Il11l111II11IIl[] bav = new SeasonWeatherTable.II1Il11l111II11IIl[]{
      new SeasonWeatherTable.II1Il11l111II11IIl("clear", WeatherPreset.bjo, 0.0F, 1.1F, false, 16.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("overcast", WeatherPreset.bjp, 0.0F, 1.4F, false, 24.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("drizzle", WeatherPreset.bjk, 0.45F, 1.0F, false, 18.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("rain", WeatherPreset.bjj, 0.9F, 1.3F, false, 20.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("storm", WeatherPreset.bjj, 1.3F, 1.8F, true, 5.0F, 0),
      new SeasonWeatherTable.II1Il11l111II11IIl("fog", WeatherPreset.bjn, 0.0F, 0.5F, false, 17.0F, 1)
   };

   public static SeasonWeatherTable.II1Il11l111II11IIl[] l1lll11l1l(Season var0) {
      return switch (var0) {
         case WINTER -> bas;
         case SPRING -> bat;
         case SUMMER -> bau;
         case AUTUMN -> bav;
      };
   }

   public static String[] lIIl11l111lIIl1ll(Season var0) {
      SeasonWeatherTable.II1Il11l111II11IIl[] var1 = l1lll11l1l(var0);
      String[] var2 = new String[var1.length + 1];
      var2[0] = "module.weather.mode.auto";

      for (int var3 = 0; var3 < var1.length; var3++) {
         var2[var3 + 1] = "module.weather.kind." + var1[var3].key();
      }

      return var2;
   }

   public static SeasonWeatherTable.l1I1IlllIlI IllI1l1l1(Season var0, int var1) {
      SeasonWeatherTable.II1Il11l111II11IIl[] var2 = l1lll11l1l(var0);
      SeasonWeatherTable.II1Il11l111II11IIl var3 = var2[Math.clamp((long)var1, 0, var2.length - 1)];
      long var4 = -1000000L - var0.ordinal() * 100L - var1;
      return new SeasonWeatherTable.l1I1IlllIlI(var3.key(), var3.base(), var3.drops(), var3.wind(), var3.storm(), SeasonColors.lIIl11l111lIIl1ll(var4, 1), var4);
   }

   public static SeasonWeatherTable.l1I1IlllIlI II1Il11l111II11IIl(Season var0, float var1, double var2, float var4) {
      double var5 = Math.max(30.0, var4 * 60.0);
      long var7 = (long)Math.floor(var2 / var5);
      SeasonWeatherTable.II1Il11l111II11IIl[] var9 = l1lll11l1l(var0);
      long var10 = var7 * -7046029254386353131L + var0.ordinal() * 7146057691288625177L;
      float var12 = 0.0F;

      for (SeasonWeatherTable.II1Il11l111II11IIl var16 : var9) {
         var12 += gHOTpKcUsat(var16, var1);
      }

      float var19 = SeasonColors.lIIl11l111lIIl1ll(var10, 0) * var12;
      SeasonWeatherTable.II1Il11l111II11IIl var20 = var9[var9.length - 1];

      for (SeasonWeatherTable.II1Il11l111II11IIl var18 : var9) {
         var19 -= gHOTpKcUsat(var18, var1);
         if (var19 <= 0.0F) {
            var20 = var18;
            break;
         }
      }

      return new SeasonWeatherTable.l1I1IlllIlI(
         var20.key(), var20.base(), var20.drops(), var20.wind(), var20.storm(), SeasonColors.lIIl11l111lIIl1ll(var10, 1), var7
      );
   }

   public static float gHOTpKcUsat(SeasonWeatherTable.II1Il11l111II11IIl var0, float var1) {
      return switch (var0.boost()) {
         case 1 -> var0.weight() * (var1 >= 4.0F && var1 <= 9.5F ? 3.0F : 0.5F);
         case 2 -> var0.weight() * (var1 >= 12.5F && var1 <= 19.5F ? 2.0F : 0.6F);
         default -> var0.weight();
      };
   }

   @Environment(EnvType.CLIENT)
   public record II1Il11l111II11IIl(String key, WeatherPreset base, float drops, float wind, boolean storm, float weight, int boost) {
   }

   @Environment(EnvType.CLIENT)
   public record l1I1IlllIlI(String key, WeatherPreset base, float drops, float wind, boolean storm, float variant, long slot) {
   }
}
