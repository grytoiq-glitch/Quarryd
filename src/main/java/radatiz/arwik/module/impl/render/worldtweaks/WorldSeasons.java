package radatiz.arwik.module.impl.render.worldtweaks;

import java.time.LocalDate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.module.impl.render.WorldTweaks;

@Environment(EnvType.CLIENT)
public final class WorldSeasons {
   public static final WorldSeasons INSTANCE = new WorldSeasons();
   public static final long START_MS = System.currentTimeMillis();
   public volatile Season appliedTintSeason;
   public boolean snowTexturesActive;

   public boolean isEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null && wt.isEnabled() && wt.seasonsEnabled.getValue();
   }

   public Season l1l1Il11IlI1Il1l1II1() {
      WorldTweaks wt = WorldTweaks.get();
      if (wt == null) {
         return Season.Il11lIII1l1lI(LocalDate.now().getMonthValue());
      } else {
         int idx = wt.seasonMode.getIndex();
         if (idx < 4) {
            return Season.values()[idx];
         } else if (idx == 4) {
            return Season.Il11lIII1l1lI(LocalDate.now().getMonthValue());
         } else {
            long periodMs = (long)(wt.seasonCycle.getValue() * 60000.0F);
            long slot = (System.currentTimeMillis() - START_MS) / Math.max(periodMs, 1L);
            return Season.values()[(int)Math.floorMod(slot, 4L)];
         }
      }
   }

   public float getCycleProgress() {
      WorldTweaks wt = WorldTweaks.get();
      if (wt != null && wt.seasonMode.getIndex() == 5) {
         long periodMs = Math.max((long)(wt.seasonCycle.getValue() * 60000.0F), 1L);
         return (float)Math.floorMod(System.currentTimeMillis() - START_MS, periodMs) / (float)periodMs;
      } else {
         return 0.5F;
      }
   }

   public boolean active() {
      ClientWorld world = MinecraftClient.getInstance().world;
      return this.isEnabled() && (world == null || world.canHaveWeather());
   }

   public boolean isFoliageEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(0);
   }

   public boolean isFallEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(1);
   }

   public boolean isGroundEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(2);
   }

   public boolean isFirefliesEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(3);
   }

   public boolean isPollenEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(4);
   }

   public boolean isDaylightEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return this.active() && wt != null && wt.isSeasonFeature(5);
   }

   public float getDensity() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null ? wt.seasonDensity.getValue() / 100.0F : 1.0F;
   }

   public Season getTintSeason() {
      return this.appliedTintSeason;
   }

   public Season R2VqfJzy() {
      if (this.isFoliageEnabled()) {
         return this.l1l1Il11IlI1Il1l1II1();
      } else {
         return WorldWeather.INSTANCE.getWinterSnowWeight() > 0.0F ? Season.WINTER : null;
      }
   }

   public void tick() {
      boolean shouldShowSnow = WorldWeather.INSTANCE.getWinterSnowWeight() > 0.0F || this.isFoliageEnabled() && this.l1l1Il11IlI1Il1l1II1() == Season.WINTER;
      if (shouldShowSnow != this.snowTexturesActive) {
         this.snowTexturesActive = shouldShowSnow;
         WinterSnowTextures.enabled = shouldShowSnow;
         MinecraftClient.getInstance().send(() -> WinterSnowTextures.ll1lI11I11l1Il1II(shouldShowSnow));
      }

      Season nextSeason = this.R2VqfJzy();
      if (nextSeason != this.appliedTintSeason) {
         this.appliedTintSeason = nextSeason;
         MinecraftClient.getInstance().send(this::WWfDbw);
      }
   }

   public void WWfDbw() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world != null && mc.worldRenderer != null && mc.gameRenderer != null) {
         mc.world.reloadColor();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         int cx = ChunkSectionPos.getSectionCoord(MathHelper.floor(cam.x));
         int cz = ChunkSectionPos.getSectionCoord(MathHelper.floor(cam.z));
         int dist = mc.options.getClampedViewDistance() + 1;
         mc.worldRenderer.scheduleChunkRenders(cx - dist, mc.world.getBottomSectionCoord(), cz - dist, cx + dist, mc.world.getTopSectionCoord(), cz + dist);
      }
   }
}
