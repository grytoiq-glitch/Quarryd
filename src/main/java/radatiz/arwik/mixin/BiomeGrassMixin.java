package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import radatiz.arwik.module.impl.render.worldtweaks.Season;
import radatiz.arwik.module.impl.render.worldtweaks.SeasonColors;
import radatiz.arwik.module.impl.render.worldtweaks.WorldSeasons;

@Environment(EnvType.CLIENT)
@Mixin({Biome.class})
public class BiomeGrassMixin {
   @ModifyReturnValue(
      method = {"getGrassColorAt"},
      at = {@At("RETURN")}
   )
   private int nightshift$seasonGrass(int color, double x, double z) {
      Season season = WorldSeasons.INSTANCE.getTintSeason();
      return season == null ? color : SeasonColors.l1I1IlllIlI(season, color, x, z, ((Biome)(Object)this).getTemperature());
   }
}
