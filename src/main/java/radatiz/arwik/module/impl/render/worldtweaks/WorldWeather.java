package radatiz.arwik.module.impl.render.worldtweaks;

import com.mojang.blaze3d.systems.RenderSystem;
import java.time.LocalDate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import radatiz.arwik.manager.event_impl.FogEvent;
import radatiz.arwik.module.impl.render.WorldTweaks;
import radatiz.arwik.utils.render.zenith.ZenithColor;
import radatiz.arwik.utils.render.zenith.ZenithImmediateDraw;
import radatiz.arwik.utils.render.zenith.ZenithParticleBatcher;

@Environment(EnvType.CLIENT)
public final class WorldWeather {
   public static final WorldWeather INSTANCE = new WorldWeather();
   public static final long SEED_THUNDER = 118049640925L;
   public static final long START_MS = System.currentTimeMillis();
   public WeatherPreset cachedPreset;
   public WeatherPreset lastBasePreset;
   public float cachedHour = Float.NaN;
   public WeatherPreset.l1I1IlllIlI cachedParams;
   public SkyPreset cachedSkyPreset;
   public float blendDurationMs = 1400.0F;
   public long lastWeatherSlot = Long.MIN_VALUE;
   public WeatherPreset transitionFromBase;
   public WeatherPreset blendFromPreset;
   public long transitionStartMs;
   public WeatherPreset currentRenderedPreset;
   public WeatherPreset blendedPresetCache;
   public WeatherPreset lastBlendedTarget;
   public float lastBlendT = -1.0F;
   public final ZenithParticleBatcher worldBatcher = new ZenithParticleBatcher();
   public final SnowFootprints footprints = new SnowFootprints();
   public final MatrixStack renderStack = new MatrixStack();
   public WeatherCoverGrid coverGrid;
   public ClientWorld trackedWorld;
   public int lastCamX = Integer.MIN_VALUE;
   public int lastCamZ = Integer.MIN_VALUE;
   public long lastCoverStepMs;
   public double[] itemPositions = new double[0];
   public float lastEffectiveFogEnd = Float.NaN;
   public float smoothedMistBase = Float.NaN;
   public long lastMistTimeMs;
   public float prevThunderSeconds = Float.NaN;
   public float glossBaseFade;
   public long glossFadeStartMs = System.currentTimeMillis();
   public float intensityBaseFade;
   public long intensityFadeStartMs = System.currentTimeMillis();
   public long cachedStateTickMs = Long.MIN_VALUE;
   public WeatherPreset cachedStateValue;
   public long cachedIntensityTickMs = Long.MIN_VALUE;
   public float cachedIntensityValue;
   public float cachedPitch = Float.NaN;
   public SeasonWeatherTable.l1I1IlllIlI manualSeasonSlot;
   public Season manualSeasonCache;
   public int manualModeIdx = -1;
   public SeasonWeatherTable.l1I1IlllIlI autoSeasonSlot;
   public Season autoSeasonCache;
   public float autoPeriodCache;
   public boolean activeState;
   public boolean winterSnowApplied;
   public WindSoundInstance roarSound;
   public WindSoundInstance whistleSound;
   public int soundCheckTicks;
   public float prevWindGust;
   public long lastWindGustMs;
   public float rainbowAmount;
   public long lastRainbowMs = System.currentTimeMillis();

   public boolean isEnabled() {
      WorldTweaks wt = WorldTweaks.get();
      return wt != null && wt.isEnabled() && wt.weatherEnabled.getValue();
   }

   public WeatherPreset getCurrentState() {
      long now = System.currentTimeMillis();
      if (now == this.cachedStateTickMs && this.cachedStateValue != null) {
         return this.cachedStateValue;
      } else {
         WeatherPreset base = this.MiotdHhkTb4();
         WeatherPreset out = base;
         if (this.blendFromPreset != null) {
            float t = this.z9uZtknmPfg();
            if (t >= 1.0F) {
               this.blendFromPreset = null;
            } else {
               if (this.blendedPresetCache == null || t != this.lastBlendT || base != this.lastBlendedTarget) {
                  this.blendedPresetCache = WeatherPreset.II1Il11l111II11IIl(this.blendFromPreset, base, t);
                  this.lastBlendT = t;
                  this.lastBlendedTarget = base;
               }

               out = this.blendedPresetCache;
            }
         }

         this.currentRenderedPreset = out;
         this.cachedStateValue = out;
         this.cachedStateTickMs = now;
         return out;
      }
   }

   public WeatherPreset MiotdHhkTb4() {
      WorldTweaks wt = WorldTweaks.get();
      Season activeSeason = this.getActiveSeason();
      SeasonWeatherTable.l1I1IlllIlI slot = this.kiwhzoe0x(wt, activeSeason);
      WeatherPreset base = this.moYjawGGKpm(wt, activeSeason, slot);
      long slotId = slot != null ? slot.slot() : Long.MIN_VALUE;
      if (base != this.transitionFromBase || slotId != this.lastWeatherSlot) {
         boolean smoothAuto = this.Ei5bAy6VB(wt, activeSeason) && this.lastWeatherSlot != Long.MIN_VALUE && slotId != this.lastWeatherSlot;
         if (this.transitionFromBase != null && this.currentRenderedPreset != null && this.activeState && this.getWeatherIntensity() > 0.01F) {
            this.blendFromPreset = this.currentRenderedPreset;
            this.transitionStartMs = System.currentTimeMillis();
            this.blendDurationMs = smoothAuto ? 22000.0F : 1400.0F;
         } else {
            this.blendFromPreset = null;
         }

         this.transitionFromBase = base;
         this.lastWeatherSlot = slotId;
      }

      float rawHour = this.FcidcTW2PDU();
      Season daylightSeason = this.v3SzFuDc();
      float sunHour = daylightSeason == null ? rawHour : Math.round(daylightSeason.I1I1l111lI(rawHour) * 60.0F) / 60.0F;
      float sunElev = daylightSeason == null ? SunCalculator.bhy : daylightSeason.aZK;
      boolean hasSlot = slot != null;
      boolean storm = wt != null && wt.stormLightning.getValue() && (!hasSlot || slot.storm());
      float dropScale = (wt != null ? wt.precipIntensity.getValue() / 100.0F : 1.0F) * (hasSlot ? slot.drops() : 1.0F);
      SkyPreset sky = WorldSky.INSTANCE.resolvePreset(activeSeason, base, rawHour, storm, this.vKzjwIFFw(slot), dropScale);
      boolean fogActive = base == WeatherPreset.bjn || base == WeatherPreset.bjq;
      float wind = (wt != null ? wt.windStrength.getValue() / 100.0F : 1.0F) * (hasSlot ? slot.wind() : 1.0F);
      float windDir = wt != null ? wt.windDirection.getValue() : 315.0F;
      float reflect = wt != null ? wt.surfaceReflect.getValue() / 100.0F : 1.0F;
      float mist = fogActive && wt != null ? wt.weatherMist.getValue() / 100.0F : 1.0F;
      float haze = fogActive && wt != null ? wt.weatherHaze.getValue() / 100.0F : 1.0F;
      float fogRange = fogActive && wt != null ? wt.weatherFogRange.getValue() : -1.0F;
      float blizzard = wt != null ? wt.blizzardIntensity.getValue() / 100.0F : 1.0F;
      float clouds = WorldSky.INSTANCE.getCloudsScale();
      float stars = WorldSky.INSTANCE.getStarsScale();
      WeatherPreset.l1I1IlllIlI params = this.cachedParams;
      boolean paramsChanged = params == null
         || Float.compare(params.drops(), dropScale) != 0
         || Float.compare(params.wind(), wind) != 0
         || Float.compare(params.windAngle(), windDir) != 0
         || Float.compare(params.reflect(), reflect) != 0
         || Float.compare(params.mist(), mist) != 0
         || Float.compare(params.haze(), haze) != 0
         || Float.compare(params.fogDistance(), fogRange) != 0
         || params.lightning() != storm
         || Float.compare(params.blizzard(), blizzard) != 0
         || params.season() != activeSeason
         || Float.compare(params.clouds(), clouds) != 0
         || Float.compare(params.stars(), stars) != 0;
      if (paramsChanged) {
         params = new WeatherPreset.l1I1IlllIlI(dropScale, wind, windDir, reflect, mist, haze, fogRange, storm, blizzard, activeSeason, clouds, stars);
      }

      if (this.cachedPreset == null
         || base != this.lastBasePreset
         || sunHour != this.cachedHour
         || sunElev != this.cachedPitch
         || paramsChanged
         || sky != this.cachedSkyPreset) {
         this.cachedPreset = base.II1Il11l111II11IIl(SunCalculator.IllIIlIlllIIIIl1lIIl(sunHour, sunElev), params, sky);
         this.lastBasePreset = base;
         this.cachedHour = sunHour;
         this.cachedPitch = sunElev;
         this.cachedParams = params;
         this.cachedSkyPreset = sky;
      }

      return this.cachedPreset;
   }

   public float z9uZtknmPfg() {
      if (this.blendFromPreset == null) {
         return 1.0F;
      } else {
         float t = Math.clamp((float)(System.currentTimeMillis() - this.transitionStartMs) / this.blendDurationMs, 0.0F, 1.0F);
         return t * t * (3.0F - 2.0F * t);
      }
   }

   public Season getActiveSeason() {
      WorldSeasons seasons = WorldSeasons.INSTANCE;
      return seasons.active() ? seasons.l1l1Il11IlI1Il1l1II1() : null;
   }

   public Season v3SzFuDc() {
      return WorldSeasons.INSTANCE.isDaylightEnabled() ? WorldSeasons.INSTANCE.l1l1Il11IlI1Il1l1II1() : null;
   }

   public float dZPhLz() {
      Season s = this.v3SzFuDc();
      return s == null ? SunCalculator.bhy : s.aZK;
   }

   public float FcidcTW2PDU() {
      WorldSky sky = WorldSky.INSTANCE;
      if (sky.isCustomTimeEnabled()) {
         return sky.getCustomTime();
      } else {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc.world == null) {
            return 12.0F;
         } else {
            long ticks = Math.floorMod(this.ar9htYB1dS(mc.world), 24000L);
            float hour = ((float)ticks / 1000.0F + 6.0F) % 24.0F;
            return Math.round(hour * 60.0F) / 60.0F;
         }
      }
   }

   public long ar9htYB1dS(ClientWorld world) {
      return world.getLevelProperties() instanceof RealTimeOfDayExt ext ? ext.nightshift$realTimeOfDay() : world.getTimeOfDay();
   }

   public float ilWat9() {
      float h = this.FcidcTW2PDU();
      Season s = this.v3SzFuDc();
      return s == null ? h : Math.round(s.I1I1l111lI(h) * 60.0F) / 60.0F;
   }

   public float vKzjwIFFw(SeasonWeatherTable.l1I1IlllIlI slot) {
      return slot != null ? slot.variant() : SeasonColors.lIIl11l111lIIl1ll((long)Math.floor(this.getElapsedSecondsDouble() / 900.0), 7);
   }

   public SeasonWeatherTable.l1I1IlllIlI nMTvkjJVS() {
      return this.kiwhzoe0x(WorldTweaks.get(), this.getActiveSeason());
   }

   public SeasonWeatherTable.l1I1IlllIlI kiwhzoe0x(WorldTweaks wt, Season s) {
      if (wt == null) {
         return null;
      } else if (s != null) {
         int idx = wt.getSeasonWeatherIndex(s);
         if (idx == 0) {
            return this.ToFxmfUO(wt, s);
         } else {
            if (this.manualSeasonSlot == null || this.manualSeasonCache != s || this.manualModeIdx != idx) {
               this.manualSeasonSlot = SeasonWeatherTable.IllI1l1l1(s, idx - 1);
               this.manualSeasonCache = s;
               this.manualModeIdx = idx;
            }

            return this.manualSeasonSlot;
         }
      } else {
         return wt.weatherMode.getIndex() == 0 ? this.ToFxmfUO(wt, null) : null;
      }
   }

   public SeasonWeatherTable.l1I1IlllIlI ToFxmfUO(WorldTweaks wt, Season s) {
      if (s == null) {
         s = Season.Il11lIII1l1lI(LocalDate.now().getMonthValue());
      }

      float periodMin = wt != null ? wt.weatherPeriod.getValue() : 10.0F;
      double sec = this.getElapsedSecondsDouble();
      long slot = (long)Math.floor(sec / Math.max(30.0, periodMin * 60.0));
      if (this.autoSeasonSlot == null || this.autoSeasonSlot.slot() != slot || this.autoSeasonCache != s || this.autoPeriodCache != periodMin) {
         this.autoSeasonSlot = SeasonWeatherTable.II1Il11l111II11IIl(s, this.FcidcTW2PDU(), sec, periodMin);
         this.autoSeasonCache = s;
         this.autoPeriodCache = periodMin;
      }

      return this.autoSeasonSlot;
   }

   public boolean Ei5bAy6VB(WorldTweaks wt, Season s) {
      if (wt == null) {
         return true;
      } else {
         return s != null ? wt.getSeasonWeatherIndex(s) == 0 : wt.weatherMode.getIndex() == 0;
      }
   }

   public WeatherPreset YInmCD1rCVw() {
      WorldTweaks wt = WorldTweaks.get();
      Season activeSeason = this.getActiveSeason();
      return this.moYjawGGKpm(wt, activeSeason, this.kiwhzoe0x(wt, activeSeason));
   }

   public WeatherPreset moYjawGGKpm(WorldTweaks wt, Season activeSeason, SeasonWeatherTable.l1I1IlllIlI slot) {
      if (!this.isEnabled()) {
         return WeatherPreset.bjo;
      } else if (slot != null) {
         return slot.base();
      } else {
         if (activeSeason == null && wt != null) {
            int modeIdx = wt.weatherMode.getIndex();
            if (modeIdx == 1) {
               return WeatherPreset.bjo;
            }

            if (modeIdx == 3) {
               return wt.snowKind.getIndex() == 1 ? WeatherPreset.bjm : WeatherPreset.bjl;
            }

            if (modeIdx == 4) {
               return WeatherPreset.bjn;
            }
         }

         return wt != null && wt.rainSurface.getIndex() == 0 ? WeatherPreset.bjj : WeatherPreset.bjk;
      }
   }

   public float getElapsedSeconds() {
      return (float)(System.currentTimeMillis() - START_MS) / 1000.0F;
   }

   public double getElapsedSecondsDouble() {
      return (System.currentTimeMillis() - START_MS) / 1000.0;
   }

   public boolean ZyzQQZVsx() {
      ClientWorld world = MinecraftClient.getInstance().world;
      return world != null && world.canHaveWeather();
   }

   public boolean isAnyWorldTweakActive() {
      return this.ZyzQQZVsx() && (this.isEnabled() || WorldSky.INSTANCE.isEnabled() || WorldSeasons.INSTANCE.isEnabled());
   }

   public void BP9wl3Q4() {
      boolean active = this.isAnyWorldTweakActive();
      if (active != this.activeState) {
         long now = System.currentTimeMillis();
         this.intensityBaseFade = this.i8bmYRu();
         this.glossBaseFade = this.kSSkKCblOy();
         this.intensityFadeStartMs = now;
         this.glossFadeStartMs = now;
         this.activeState = active;
         if (active) {
            this.blendFromPreset = null;
            this.transitionFromBase = this.YInmCD1rCVw();
            SeasonWeatherTable.l1I1IlllIlI slot = this.nMTvkjJVS();
            this.lastWeatherSlot = slot != null ? slot.slot() : Long.MIN_VALUE;
            this.prevThunderSeconds = Float.NaN;
         } else {
            if (this.winterSnowApplied) {
               this.winterSnowApplied = false;
               WorldSeasons.INSTANCE.tick();
            }

            this.coverGrid = null;
            this.lastCamX = Integer.MIN_VALUE;
            this.footprints.clear();
            SnowGroundRenderer.Ill111IlI11l(null, 0);
            this.lastEffectiveFogEnd = Float.NaN;
         }
      }
   }

   public float Gh6eFJyS() {
      long now = System.currentTimeMillis();
      if (now == this.cachedIntensityTickMs) {
         return this.cachedIntensityValue;
      } else {
         this.BP9wl3Q4();
         float fade = this.i8bmYRu();
         this.cachedIntensityValue = fade;
         this.cachedIntensityTickMs = now;
         return fade;
      }
   }

   public float i8bmYRu() {
      float target = this.activeState ? 1.0F : 0.0F;
      float t = Math.clamp((float)(System.currentTimeMillis() - this.intensityFadeStartMs) / 900.0F, 0.0F, 1.0F);
      t = t * t * (3.0F - 2.0F * t);
      return this.intensityBaseFade + (target - this.intensityBaseFade) * t;
   }

   public float getWeatherIntensity() {
      return this.Gh6eFJyS();
   }

   public boolean isSkyPassActive() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return this.getWeatherIntensity() > 0.01F && mc.world != null && mc.getFramebuffer() != null;
   }

   public float getGlossFade() {
      this.BP9wl3Q4();
      return this.kSSkKCblOy();
   }

   public float kSSkKCblOy() {
      float target = this.activeState ? 1.0F : 0.0F;
      float dur = target > this.glossBaseFade ? 4500.0F : 14000.0F;
      float t = Math.clamp((float)(System.currentTimeMillis() - this.glossFadeStartMs) / dur, 0.0F, 1.0F);
      return this.glossBaseFade + (target - this.glossBaseFade) * t;
   }

   public float getWinterSnowWeight() {
      return this.winterSnowApplied ? 0.85F : 0.0F;
   }

   public void RVhJ0gDGvSUx() {
      boolean frost = this.isAnyWorldTweakActive() && this.getCurrentState().bjc;
      if (frost != this.winterSnowApplied) {
         this.winterSnowApplied = frost;
         WorldSeasons.INSTANCE.tick();
      }
   }

   public boolean isGlossPassActive() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return this.getGlossFade() > 0.01F && this.getCurrentState().biW > 0.001F && mc.world != null && mc.getFramebuffer() != null;
   }

   public float getFlashIntensity() {
      return wK3L6zzyk(this.getElapsedSeconds(), this.getCurrentState().biG) * this.Gh6eFJyS();
   }

   public static float wK3L6zzyk(float timeSec, float freq) {
      if (freq <= 0.0F) {
         return 0.0F;
      } else {
         int base = (int)Math.floor(timeSec * freq);
         float max = 0.0F;

         for (int i = base - 1; i <= base; i++) {
            float onset = (i + ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, i, 0)) / freq;
            float dt = timeSec - onset;
            if (dt >= 0.0F) {
               float amp = 0.35F + 0.65F * ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, i, 1);
               float pulse = NnWeIkRTxHT(dt, 0.09F) + NnWeIkRTxHT(dt - 0.13F, 0.17F) * 0.65F;
               max = Math.max(max, Math.min(1.0F, pulse) * amp);
            }
         }

         return max;
      }
   }

   public static float NnWeIkRTxHT(float dt, float decay) {
      return dt < 0.0F ? 0.0F : (float)(Math.exp(-dt / decay) * (1.0 - Math.exp(-dt / 0.012)));
   }

   public float getSaturation() {
      return pyZYbpmG(1.0F, this.getCurrentState().biM, this.Gh6eFJyS());
   }

   public void fillGrade(float[] out) {
      float w = this.Gh6eFJyS();
      WeatherPreset state = this.getCurrentState();
      out[0] = pyZYbpmG(1.0F, state.biK[0], w);
      out[1] = pyZYbpmG(1.0F, state.biK[1], w);
      out[2] = pyZYbpmG(1.0F, state.biK[2], w);
      out[3] = pyZYbpmG(1.0F, state.biL, w) * (1.0F + this.getFlashIntensity() * 0.85F);
   }

   public float getShownTimeHour() {
      if (this.getWeatherIntensity() <= 0.001F) {
         return -1.0F;
      } else {
         Season s = this.v3SzFuDc();
         WorldSky sky = WorldSky.INSTANCE;
         if (sky.isCustomTimeEnabled()) {
            return s == null ? sky.getCustomTime() : s.I1I1l111lI(sky.getCustomTime());
         } else {
            return s != null && MinecraftClient.getInstance().world != null ? s.I1I1l111lI(this.FcidcTW2PDU()) : -1.0F;
         }
      }
   }

   public float getTimeBlendWeight() {
      return this.Gh6eFJyS();
   }

   public float getOverriddenRainGradient() {
      float w = this.Gh6eFJyS();
      if (!(w <= 0.01F) && this.isEnabled()) {
         WeatherPreset state = this.getCurrentState();
         return state.biP == 0 ? 0.0F : Math.min(1.0F, state.biQ * w);
      } else {
         return -1.0F;
      }
   }

   public float getOverriddenThunderGradient() {
      float rain = this.getOverriddenRainGradient();
      if (rain < 0.0F) {
         return -1.0F;
      } else {
         return this.getCurrentState().biG > 0.0F ? rain : 0.0F;
      }
   }

   public int getOverriddenPrecipitation() {
      return this.getOverriddenRainGradient() < 0.0F ? -1 : this.getCurrentState().biP;
   }

   public boolean shouldHideVanillaWeather() {
      return this.getOverriddenRainGradient() > 0.0F;
   }

   public boolean onEntityStep(Entity entity, BlockState state) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (entity == mc.player && mc.world != null && !(this.Gh6eFJyS() < 0.5F)) {
         WeatherPreset preset = this.getCurrentState();
         if (preset.bjc) {
            if (!this.kvuaiDgPDTOD(entity)) {
               return false;
            } else {
               BlockSoundGroup sg = BlockSoundGroup.SNOW;
               entity.playSound(sg.getStepSound(), sg.getVolume() * 0.15F, sg.getPitch());
               return true;
            }
         } else if (preset.biP == 1 && this.getGlossFade() > 0.35F && dKBi32o(state) && mc.world.isSkyVisible(entity.getBlockPos())) {
            BlockSoundGroup sg = BlockSoundGroup.WET_GRASS;
            entity.playSound(sg.getStepSound(), sg.getVolume() * 0.15F, sg.getPitch());
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean kvuaiDgPDTOD(Entity entity) {
      MinecraftClient mc = MinecraftClient.getInstance();
      WeatherCoverGrid grid = this.trackedWorld == mc.world ? this.coverGrid : null;
      if (grid == null) {
         return false;
      } else {
         double h = grid.I1lll11Il1l1lIllIll(entity.getX(), entity.getZ());
         return h != Double.NEGATIVE_INFINITY
            && Math.abs(entity.getY() - h) < 0.3
            && SnowGroundRenderer.IIlIlllIIllIl1IlIl1I11I1II(entity.getX(), entity.getZ()) > 0.03F;
      }
   }

   public static boolean dKBi32o(BlockState state) {
      return state.isIn(BlockTags.DIRT) || state.isOf(Blocks.FARMLAND) || state.isOf(Blocks.DIRT_PATH) || state.getSoundGroup() == BlockSoundGroup.GRASS;
   }

   public void tick() {
      this.BP9wl3Q4();
      this.RVhJ0gDGvSUx();
      this.yodzvGhrDZ0K();
      this.uUQC6xnGBRZJ();
   }

   public float getWindSoundStrength() {
      float w = this.Gh6eFJyS();
      if (!(w <= 0.01F) && MinecraftClient.getInstance().world != null) {
         WeatherPreset state = this.getCurrentState();
         float blizzard = Math.min(1.0F, state.bjh * state.bji);
         float windMag = (float)Math.hypot(state.biS, state.biT);
         float windFactor = CeRHdj(0.28F, 0.8F, windMag) * 0.75F;
         return Math.max(blizzard, windFactor) * w;
      } else {
         return 0.0F;
      }
   }

   public float getWindGustFactor() {
      return (float)Math.clamp((WeatherPrecipitationRenderer.ll1l1II1ll1lI1Il(this.getElapsedSecondsDouble()) - 0.26) / 0.92, 0.0, 1.0);
   }

   public void uUQC6xnGBRZJ() {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world != null && mc.getSoundManager() != null) {
         float str = this.getWindSoundStrength();
         if (!(str <= 0.02F)) {
            boolean checkPlaying = ++this.soundCheckTicks >= 20;
            if (checkPlaying) {
               this.soundCheckTicks = 0;
            }

            this.roarSound = this.yVLvFnN(this.roarSound, WindSoundInstance.II1Il11l111II11IIl.ROAR, checkPlaying, mc);
            this.whistleSound = this.yVLvFnN(this.whistleSound, WindSoundInstance.II1Il11l111II11IIl.WHISTLE, checkPlaying, mc);
            this.lJtTMFQlUt(str, mc);
         }
      }
   }

   public WindSoundInstance yVLvFnN(WindSoundInstance inst, WindSoundInstance.II1Il11l111II11IIl type, boolean checkPlaying, MinecraftClient mc) {
      boolean dead = inst != null && !inst.isDone() && checkPlaying && !mc.getSoundManager().isPlaying(inst);
      if (inst == null || inst.isDone() || dead) {
         inst = new WindSoundInstance(type);
         mc.getSoundManager().play(inst);
      }

      return inst;
   }

   public void lJtTMFQlUt(float strength, MinecraftClient mc) {
      float gust = this.getWindGustFactor();
      boolean triggered = this.prevWindGust < 0.8F && gust >= 0.8F;
      this.prevWindGust = gust;
      long now = System.currentTimeMillis();
      if (triggered && now - this.lastWindGustMs >= 4000L && strength >= 0.25F && mc.gameRenderer != null && mc.world != null) {
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         if (mc.world.isSkyVisible(BlockPos.ofFloored(cam))) {
            this.lastWindGustMs = now;
            WeatherPreset state = this.getCurrentState();
            double mag = Math.hypot(state.biS, state.biT);
            double nx = mag > 1.0E-4 ? -state.biS / mag : 1.0;
            double nz = mag > 1.0E-4 ? -state.biT / mag : 0.0;
            double lateral = (ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, (int)(now / 1000L), 5) - 0.5) * 6.0;
            double x = cam.x + nx * 7.0 - nz * lateral;
            double z = cam.z + nz * 7.0 + nx * lateral;
            float pitch = 0.55F + 0.25F * ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, (int)(now / 1000L), 6);
            mc.world
               .playSoundClient(x, cam.y + 1.5, z, SoundEvents.ENTITY_BREEZE_IDLE_AIR, SoundCategory.WEATHER, 0.3F * Math.min(1.0F, strength), pitch, false);
         }
      }
   }

   public void yodzvGhrDZ0K() {
      float sec = this.getElapsedSeconds();
      float prev = this.prevThunderSeconds;
      this.prevThunderSeconds = sec;
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!Float.isNaN(prev) && !(sec <= prev) && !(sec - prev > 2.0F) && mc.world != null && mc.gameRenderer != null) {
         float w = this.Gh6eFJyS();
         float freq = this.getCurrentState().biG;
         if (!(freq <= 0.0F) && !(w < 0.3F)) {
            float maxDelay = 8.163265F;
            int startIdx = (int)Math.floor((prev - maxDelay) * freq) - 1;
            int endIdx = (int)Math.floor(sec * freq);

            for (int i = startIdx; i <= endIdx; i++) {
               float strike = (i + ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, i, 0)) / freq;
               float distNorm = ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, i, 1);
               float heard = strike + pyZYbpmG(2800.0F, 250.0F, distNorm) / 343.0F;
               if (heard > prev && heard <= sec) {
                  this.tz82F5(i, distNorm, w, mc);
               }
            }
         }
      }
   }

   public void tz82F5(int idx, float distNorm, float w, MinecraftClient mc) {
      Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
      double ang = ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, idx, 2) * Math.PI * 2.0;
      double rad = 9.0 - 6.0 * distNorm;
      float vol = (0.45F + 0.55F * distNorm) * Math.min(1.0F, w);
      float pitch = 0.66F + 0.3F * distNorm + (ZenithParticleBatcher.II1Il11l111II11IIl(118049640925L, idx, 3) - 0.5F) * 0.08F;
      mc.world
         .playSoundClient(
            cam.x + Math.cos(ang) * rad,
            cam.y + 3.0,
            cam.z + Math.sin(ang) * rad,
            SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
            SoundCategory.WEATHER,
            vol,
            pitch,
            false
         );
   }

   public float getEffectiveFogEnd(float fallback) {
      return Float.isNaN(this.lastEffectiveFogEnd) ? fallback : this.lastEffectiveFogEnd;
   }

   public void onFog(FogEvent event) {
      if (!WorldVisuals.INSTANCE.isCustomFogEnabled() && event.isAtmospheric()) {
         float w = this.Gh6eFJyS();
         if (!(w <= 0.01F)) {
            WeatherPreset state = this.getCurrentState();
            float initDist = event.getInitialDistance();
            float alphaMult = 1.0F;
            if (initDist > 0.0F) {
               float targetEnd = state.biI > 0.0F ? Math.min(state.biI, initDist) : initDist;
               float easedEnd = pyZYbpmG(targetEnd, initDist, state.biJ);
               float dist = pyZYbpmG(initDist, easedEnd, w);
               float initStart = event.getInitialStart();
               float start = pyZYbpmG(initStart, pyZYbpmG(2.0F, initStart, state.biJ), w);
               event.setDistance(dist);
               event.setRenderDistanceStart(start);
               this.lastEffectiveFogEnd = dist;
               alphaMult = pyZYbpmG(0.9F, 1.0F, CeRHdj(0.55F, 0.9F, dist / initDist));
            } else {
               event.setDistance(state.biI > 0.0F ? state.biI : 0.0F);
            }

            int color = LDaNpNDw1s(event.getInitialColor(), state.biH, w);
            float alpha = ZenithColor.lllIlIlI1lI1111l(color) * pyZYbpmG(1.0F, alphaMult, w);
            event.setColor(Math.clamp((long)(alpha * 255.0F + 0.5F), 0, 255) << 24 | color & 16777215);
            event.cancel();
         }
      }
   }

   public float getBlizzardAmount() {
      float w = this.Gh6eFJyS();
      if (!(w <= 0.01F) && MinecraftClient.getInstance().world != null) {
         WeatherPreset state = this.getCurrentState();
         return state.bjh * state.bji * w;
      } else {
         return 0.0F;
      }
   }

   public float getRainbowAmount() {
      WeatherPreset state = this.currentRenderedPreset;
      if (state != null && WorldSky.INSTANCE.isRainbowEnabled() && !(this.Gh6eFJyS() <= 0.01F)) {
         long now = System.currentTimeMillis();
         float dt = Math.clamp((float)(now - this.lastRainbowMs) / 1000.0F, 0.0F, 1.0F);
         this.lastRainbowMs = now;
         float rain = state.biP == 1 ? state.biQ : 0.0F;
         if (rain > 0.05F) {
            this.rainbowAmount = 1.0F;
         } else {
            this.rainbowAmount = this.rainbowAmount * (float)Math.exp(-dt / 70.0F);
         }

         float sunY = state.bim[1];
         float sunElevMask = CeRHdj(0.02F, 0.12F, sunY) * (1.0F - CeRHdj(0.55F, 0.68F, sunY));
         float cloudClear = 1.0F - Math.clamp(state.bis, 0.0F, 1.0F) * 0.72F;
         float rainClear = rain > 0.05F ? Math.max(0.0F, 1.0F - rain) : 1.0F;
         return Math.clamp(this.rainbowAmount * sunElevMask * cloudClear * rainClear * state.biO * 1.1F, 0.0F, 1.0F);
      } else {
         return 0.0F;
      }
   }

   public boolean shouldRenderWorldPass() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return this.Gh6eFJyS() > 0.01F && mc.world != null && mc.player != null;
   }

   public void renderWorldPass(Matrix4f viewMatrix) {
      if (this.shouldRenderWorldPass()) {
         MinecraftClient mc = MinecraftClient.getInstance();
         float w = this.Gh6eFJyS();
         this.renderStack.loadIdentity();
         this.renderStack.multiplyPositionMatrix(viewMatrix);
         WeatherPreset state = this.getCurrentState();
         Camera cam = mc.getEntityRenderDispatcher().camera;
         Vec3d camPos = cam.getCameraPos();
         WeatherCoverGrid grid = this.jmFJ7PS6(camPos);
         if (grid != null) {
            WorldTweaks wt = WorldTweaks.get();
            float reflectScale = wt != null ? wt.surfaceReflect.getValue() / 100.0F : 1.0F;
            float snowDepthScale = wt != null ? wt.snowDepth.getValue() / 100.0F : 1.0F;
            float elapsed = this.getElapsedSeconds();
            long now = System.currentTimeMillis();
            this.worldBatcher.II1Il11l111II11IIl(cam, 0.0F);
            this.footprints.II1Il11l111II11IIl(mc.world, mc.world.getPlayers(), state, now, grid, camPos.x, camPos.z);
            SnowGroundShader.l1Illl1lllllll1l1l1l1IlI11l1(reflectScale);
            SnowGroundShader.II1Il11l111II11IIl(camPos, state, state.biW);
            if (SnowPreviewMesh.isVisible()) {
               SnowPreviewMesh.II1Il11l111II11IIl(this.worldBatcher);
            } else {
               this.MwruiwR(camPos, state, mc);
               SnowGroundRenderer.II1Il11l111II11IIl(this.worldBatcher, grid, state, w, this.footprints, now, camPos.x, camPos.y, camPos.z, snowDepthScale);
            }

            this.footprints.II1Il11l111II11IIl(this.worldBatcher, state, w, now, camPos.x, camPos.y, camPos.z);
            SeasonParticles.II1Il11l111II11IIl(
               this.worldBatcher,
               grid,
               state,
               this.getActiveSeason(),
               WorldSeasons.INSTANCE.active() ? 1.0F : 0.0F,
               this.getElapsedSecondsDouble(),
               camPos.x,
               camPos.y,
               camPos.z
            );
            if (!this.isGlossPassActive()) {
               WeatherMistRenderer.II1Il11l111II11IIl(this.worldBatcher, grid, state, w, elapsed, camPos.x, camPos.y, camPos.z);
            }

            WeatherPreset from = this.blendFromPreset;
            WeatherPreset to = this.cachedPreset;
            double secD = this.getElapsedSecondsDouble();
            if (from != null && to != null && from.biP != to.biP) {
               float blendT = this.z9uZtknmPfg();
               WeatherPrecipitationRenderer.II1Il11l111II11IIl(this.worldBatcher, grid, from, w * (1.0F - blendT), secD, camPos.x, camPos.y, camPos.z);
               WeatherPrecipitationRenderer.II1Il11l111II11IIl(this.worldBatcher, grid, to, w * blendT, secD, camPos.x, camPos.y, camPos.z);
            } else {
               WeatherPrecipitationRenderer.II1Il11l111II11IIl(this.worldBatcher, grid, state, w, secD, camPos.x, camPos.y, camPos.z);
            }

            ZenithImmediateDraw.l11lIlIIll1III1(null);
            Matrix4fStack mvStack = RenderSystem.getModelViewStack();
            mvStack.pushMatrix();
            mvStack.identity();

            try {
               if (!SnowPreviewMesh.isVisible()) {
                  SnowGroundShader.l1lll11l1l(this.renderStack);
               }

               this.worldBatcher.l1lll11l1l(this.renderStack);
            } finally {
               mvStack.popMatrix();
            }
         }
      }
   }

   public void MwruiwR(Vec3d camPos, WeatherPreset state, MinecraftClient mc) {
      if (state.bjc && mc.world != null) {
         double rad = SnowGroundRenderer.lIIllllI1l1lII1lI1l1l1();
         double minX = camPos.x - rad;
         double maxX = camPos.x + rad;
         double minY = camPos.y - 32.0;
         double maxY = camPos.y + 32.0;
         double minZ = camPos.z - rad;
         double maxZ = camPos.z + rad;
         int count = 0;

         for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof ItemEntity item) {
               double ix = item.getX();
               double iy = item.getY();
               double iz = item.getZ();
               if (ix >= minX && ix <= maxX && iy >= minY && iy <= maxY && iz >= minZ && iz <= maxZ) {
                  int baseIdx = count * 3;
                  if (baseIdx + 3 > this.itemPositions.length) {
                     int newCap = Math.max(baseIdx + 48, this.itemPositions.length * 2);
                     double[] next = new double[Math.min(768, newCap)];
                     System.arraycopy(this.itemPositions, 0, next, 0, this.itemPositions.length);
                     this.itemPositions = next;
                  }

                  this.itemPositions[baseIdx] = ix;
                  this.itemPositions[baseIdx + 1] = iy;
                  this.itemPositions[baseIdx + 2] = iz;
                  if (++count >= 256) {
                     break;
                  }
               }
            }
         }

         SnowGroundRenderer.Ill111IlI11l(this.itemPositions, count);
      } else {
         SnowGroundRenderer.Ill111IlI11l(null, 0);
      }
   }

   public WeatherCoverGrid jmFJ7PS6(Vec3d camPos) {
      ClientWorld world = MinecraftClient.getInstance().world;
      if (world != this.trackedWorld) {
         this.coverGrid = null;
         this.trackedWorld = world;
         this.footprints.clear();
         SnowDisturbanceTracker.l1lI1l1111II111I11l();
         this.smoothedMistBase = Float.NaN;
      }

      if (world == null) {
         return null;
      } else {
         int cx = (int)Math.floor(camPos.x);
         int cz = (int)Math.floor(camPos.z);
         long now = System.currentTimeMillis();
         if (this.coverGrid == null) {
            this.coverGrid = WeatherCoverGrid.II1Il11l111II11IIl(world, cx, cz, 52);
            this.lastCoverStepMs = now;
         } else {
            if (cx != this.lastCamX || cz != this.lastCamZ) {
               this.coverGrid.l1I1IlllIlI(world, cx, cz);
            }

            long steps = (now - this.lastCoverStepMs) / 250L;
            if (steps >= 8L) {
               this.coverGrid.II1Il11l111II11IIl(world, cx, cz);
               this.lastCoverStepMs = now;
            } else if (steps > 0L) {
               for (int i = 0; i < steps; i++) {
                  this.coverGrid.l1IIl11lI(world);
               }

               this.lastCoverStepMs += steps * 250L;
            }
         }

         SnowDisturbanceTracker.II1Il11l111II11IIl(world, this.coverGrid);
         this.lastCamX = cx;
         this.lastCamZ = cz;
         return this.coverGrid;
      }
   }

   public WeatherCoverGrid getActiveCover() {
      return this.trackedWorld == MinecraftClient.getInstance().world && this.Gh6eFJyS() > 0.01F ? this.coverGrid : null;
   }

   public float getMistBase(double camY) {
      MinecraftClient mc = MinecraftClient.getInstance();
      WeatherCoverGrid grid = this.trackedWorld == mc.world ? this.coverGrid : null;
      float target = (float)(camY - 1.6);
      if (grid != null && mc.world != null) {
         double h = grid.l11lllllIIIIIII1II1llI1II(24, mc.world.getBottomY(), mc.world.getTopYInclusive());
         if (h != Double.NEGATIVE_INFINITY) {
            target = (float)h;
         }
      }

      long now = System.currentTimeMillis();
      if (!Float.isNaN(this.smoothedMistBase) && Math.abs(target - this.smoothedMistBase) <= 24.0F) {
         float dt = Math.clamp((float)(now - this.lastMistTimeMs) / 1000.0F, 0.0F, 0.5F);
         this.smoothedMistBase = this.smoothedMistBase + (target - this.smoothedMistBase) * (1.0F - (float)Math.exp(-dt / 2.5F));
      } else {
         this.smoothedMistBase = target;
      }

      this.lastMistTimeMs = now;
      return this.smoothedMistBase;
   }

   public static float pyZYbpmG(float a, float b, float t) {
      return a + (b - a) * Math.clamp(t, 0.0F, 1.0F);
   }

   public static float CeRHdj(float e0, float e1, float x) {
      float t = Math.clamp((x - e0) / (e1 - e0), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   public static int LDaNpNDw1s(int src, int dst, float t) {
      if (src >>> 24 == 0) {
         return dst;
      } else {
         int a = ZkmoQrj(ZenithColor.Il11I1III1l(src), ZenithColor.Il11I1III1l(dst), t);
         int r = ZkmoQrj(ZenithColor.l1Ill111l1ll1IlllIl11(src), ZenithColor.l1Ill111l1ll1IlllIl11(dst), t);
         int g = ZkmoQrj(ZenithColor.l1111l1llIlllllllIllI1I(src), ZenithColor.l1111l1llIlllllllIllI1I(dst), t);
         int b = ZkmoQrj(ZenithColor.I1l1I11I1111l11IIl1II(src), ZenithColor.I1l1I11I1111l11IIl1II(dst), t);
         return a << 24 | r << 16 | g << 8 | b;
      }
   }

   public static int ZkmoQrj(int a, int b, float t) {
      return Math.clamp((long)(a + (b - a) * t + 0.5F), 0, 255);
   }
}
