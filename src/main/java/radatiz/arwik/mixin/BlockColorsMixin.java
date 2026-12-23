package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import radatiz.arwik.module.impl.render.worldtweaks.Season;
import radatiz.arwik.module.impl.render.worldtweaks.SeasonColors;
import radatiz.arwik.module.impl.render.worldtweaks.WorldSeasons;

@Environment(EnvType.CLIENT)
@Mixin({BlockColors.class})
public class BlockColorsMixin {
   @ModifyReturnValue(
      method = {"method_1687"},
      at = {@At("RETURN")}
   )
   private static int nightshift$seasonBirch(int color, BlockState state, @Nullable BlockRenderView world, @Nullable BlockPos pos, int tintIndex) {
      Season season = WorldSeasons.INSTANCE.getTintSeason();
      if (season == null) {
         return color;
      } else {
         double x = pos == null ? 0.0 : pos.getX();
         double z = pos == null ? 0.0 : pos.getZ();
         return SeasonColors.II1Il11l111II11IIl(season, color, x, z);
      }
   }

   @ModifyReturnValue(
      method = {"method_1695"},
      at = {@At("RETURN")}
   )
   private static int nightshift$seasonSpruce(int color, BlockState state, @Nullable BlockRenderView world, @Nullable BlockPos pos, int tintIndex) {
      Season season = WorldSeasons.INSTANCE.getTintSeason();
      return season == null ? color : SeasonColors.l1I1IlllIlI(season, color);
   }
}
