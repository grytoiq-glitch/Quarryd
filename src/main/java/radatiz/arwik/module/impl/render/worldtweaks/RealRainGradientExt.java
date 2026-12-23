package radatiz.arwik.module.impl.render.worldtweaks;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome.Precipitation;

@Environment(EnvType.CLIENT)
public interface RealRainGradientExt {
   float nightshift$realRainGradient(float var1);

   static boolean shouldOverrideRainCheck() {
      return WorldWeather.INSTANCE.getOverriddenRainGradient() >= 0.0F;
   }

   static boolean isEntityBeingRainedOn(Entity entity) {
      World world = entity.getEntityWorld();
      BlockPos pos = entity.getBlockPos();
      return isRainingAt(world, pos) || isRainingAt(world, BlockPos.ofFloored(pos.getX(), entity.getBoundingBox().maxY, pos.getZ()));
   }

   static boolean isRainingAt(World world, BlockPos pos) {
      if (!world.canHaveWeather() || ((RealRainGradientExt)world).nightshift$realRainGradient(1.0F) <= 0.2F) {
         return false;
      } else if (!world.isSkyVisible(pos)) {
         return false;
      } else {
         return world.getTopPosition(Type.MOTION_BLOCKING, pos).getY() > pos.getY()
            ? false
            : ((Biome)world.getBiome(pos).value()).getPrecipitation(pos, world.getSeaLevel()) == Precipitation.RAIN;
      }
   }
}
