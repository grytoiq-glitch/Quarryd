package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import radatiz.arwik.module.impl.render.worldtweaks.Season;
import radatiz.arwik.module.impl.render.worldtweaks.SeasonColors;
import radatiz.arwik.module.impl.render.worldtweaks.WorldSeasons;

@Environment(EnvType.CLIENT)
@Mixin({BiomeColors.class})
public class BiomeColorsMixin {
   @ModifyReturnValue(
      method = {"method_23791"},
      at = {@At("RETURN")}
   )
   private static int nightshift$seasonFoliage(int color, Biome biome, double x, double z) {
      Season season = WorldSeasons.INSTANCE.getTintSeason();
      return season == null ? color : SeasonColors.II1Il11l111II11IIl(season, color, x, z, biome.getTemperature());
   }

   @ModifyReturnValue(
      method = {"method_68162"},
      at = {@At("RETURN")}
   )
   private static int nightshift$seasonDryFoliage(int color, Biome biome, double x, double z) {
      Season season = WorldSeasons.INSTANCE.getTintSeason();
      return season == null ? color : SeasonColors.II1Il11l111II11IIl(season, color);
   }
}
