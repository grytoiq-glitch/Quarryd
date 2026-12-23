package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.FogEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.render.worldtweaks.Season;
import radatiz.arwik.module.impl.render.worldtweaks.WorldSeasons;
import radatiz.arwik.module.impl.render.worldtweaks.WorldSky;
import radatiz.arwik.module.impl.render.worldtweaks.WorldVisuals;
import radatiz.arwik.module.impl.render.worldtweaks.WorldWeather;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "World Tweaks",
   desc = "Сезоны, погода, небо и визуальные настройки мира",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class WorldTweaks extends Module {
   public static boolean tickerRegistered;
   public static volatile WorldTweaks cachedInstance;
   public final BooleanSetting[] seasonFeatureCache;
   public final ModeSetting section = new ModeSetting(this, "Раздел", "Сезоны", "Погода", "Небо", "Визуал");
   public final BooleanSetting seasonsEnabled = new BooleanSetting(this, "Сезоны", true).setVisible(() -> this.section.is("Сезоны"));
   public final ModeSetting seasonMode = new ModeSetting(this, "Сезон", "Зима", "Весна", "Лето", "Осень", "Календарь", "Цикл")
      .setVisible(() -> this.section.is("Сезоны"));
   public final SliderSetting seasonCycle = new SliderSetting(this, "Цикл сезона (мин)", 20.0F, 2.0F, 120.0F, 1.0F)
      .setVisible(() -> this.section.is("Сезоны") && this.seasonMode.is("Цикл"));
   public final MultiBooleanSetting seasonFeatures = new MultiBooleanSetting(
         this,
         "Эффекты сезона",
         BooleanSetting.of("Листва", true),
         BooleanSetting.of("Листопад", true),
         BooleanSetting.of("Листья на земле", true),
         BooleanSetting.of("Светлячки", true),
         BooleanSetting.of("Пыльца", true),
         BooleanSetting.of("Дневной свет", true)
      )
      .setVisible(() -> this.section.is("Сезоны"));
   public final SliderSetting seasonDensity = new SliderSetting(this, "Плотность сезона", 100.0F, 10.0F, 300.0F, 10.0F)
      .setVisible(() -> this.section.is("Сезоны"));
   public final BooleanSetting weatherEnabled = new BooleanSetting(this, "Погода", true).setVisible(() -> this.section.is("Погода"));
   public final ModeSetting weatherMode = new ModeSetting(this, "Режим погоды", "Авто", "Ясно", "Дождь", "Снег", "Туман")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == null);
   public final ModeSetting winterWeather = new ModeSetting(this, "Погода (Зима)", "Авто", "Мороз", "Снегопад", "Сильный снег", "Метель", "Морозный туман")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == Season.WINTER);
   public final ModeSetting springWeather = new ModeSetting(this, "Погода (Весна)", "Авто", "Ясно", "Пасмурно", "Морось", "Дождь", "Гроза", "Туман")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == Season.SPRING);
   public final ModeSetting summerWeather = new ModeSetting(this, "Погода (Лето)", "Авто", "Ясно", "Жара", "Пасмурно", "Ливень", "Гроза", "Морось", "Туман")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == Season.SUMMER);
   public final ModeSetting autumnWeather = new ModeSetting(this, "Погода (Осень)", "Авто", "Ясно", "Пасмурно", "Морось", "Дождь", "Шторм", "Туман")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == Season.AUTUMN);
   public final ModeSetting snowKind = new ModeSetting(this, "Тип снега", "Снегопад", "Метель")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == null && this.weatherMode.is("Снег"));
   public final SliderSetting blizzardIntensity = new SliderSetting(this, "Сила метели", 100.0F, 20.0F, 200.0F, 5.0F)
      .setVisible(
         () -> this.section.is("Погода") && this.snowKind.is("Метель") && WorldWeather.INSTANCE.getActiveSeason() == null && this.weatherMode.is("Снег")
      );
   public final SliderSetting weatherPeriod = new SliderSetting(this, "Смена погоды (мин)", 10.0F, 1.0F, 60.0F, 1.0F)
      .setVisible(() -> this.section.is("Погода"));
   public final ModeSetting rainSurface = new ModeSetting(this, "Поверхность дождя", "Лужи", "Плёнка")
      .setVisible(() -> this.section.is("Погода") && WorldWeather.INSTANCE.getActiveSeason() == null && this.weatherMode.is("Дождь"));
   public final SliderSetting precipIntensity = new SliderSetting(this, "Интенсивность осадков", 100.0F, 10.0F, 200.0F, 5.0F)
      .setVisible(() -> this.section.is("Погода"));
   public final SliderSetting windStrength = new SliderSetting(this, "Сила ветра", 100.0F, 0.0F, 250.0F, 10.0F).setVisible(() -> this.section.is("Погода"));
   public final SliderSetting windDirection = new SliderSetting(this, "Направление ветра", 315.0F, 0.0F, 345.0F, 15.0F)
      .setVisible(() -> this.section.is("Погода") && this.windStrength.getValue() > 0.0F);
   public final BooleanSetting stormLightning = new BooleanSetting(this, "Молнии и гром", true).setVisible(() -> this.section.is("Погода"));
   public final SliderSetting snowDepth = new SliderSetting(this, "Глубина снега", 100.0F, 20.0F, 250.0F, 5.0F).setVisible(() -> this.section.is("Погода"));
   public final SliderSetting weatherFogRange = new SliderSetting(this, "Дальность дымки", 40.0F, 12.0F, 160.0F, 4.0F)
      .setVisible(() -> this.section.is("Погода"));
   public final SliderSetting weatherMist = new SliderSetting(this, "Стелиться туман", 100.0F, 0.0F, 200.0F, 5.0F).setVisible(() -> this.section.is("Погода"));
   public final SliderSetting weatherHaze = new SliderSetting(this, "Дымка горизонта", 100.0F, 0.0F, 200.0F, 5.0F).setVisible(() -> this.section.is("Погода"));
   public final SliderSetting surfaceReflect = new SliderSetting(this, "Отражения / Блеск", 100.0F, 0.0F, 200.0F, 5.0F)
      .setVisible(() -> this.section.is("Погода"));
   public final BooleanSetting skyEnabled = new BooleanSetting(this, "Небо", true).setVisible(() -> this.section.is("Небо"));
   public final ModeSetting skyStyle = new ModeSetting(
         this, "Стиль неба", "Авто", "Погода", "Ясно", "Кучевые", "Перистые", "Пасмурно", "Гроза", "Золотой", "Звёзды", "Аврора", "Дымка", "Морозное"
      )
      .setVisible(() -> this.section.is("Небо"));
   public final BooleanSetting customTime = new BooleanSetting(this, "Своё время", false).setVisible(() -> this.section.is("Небо"));
   public final SliderSetting time = new SliderSetting(this, "Время", 12.0F, 0.0F, 24.0F, 0.25F)
      .setVisible(() -> this.section.is("Небо") && this.customTime.getValue());
   public final SliderSetting skyClouds = new SliderSetting(this, "Облака", 100.0F, 0.0F, 200.0F, 5.0F).setVisible(() -> this.section.is("Небо"));
   public final SliderSetting skyStars = new SliderSetting(this, "Звёзды", 100.0F, 0.0F, 200.0F, 5.0F).setVisible(() -> this.section.is("Небо"));
   public final BooleanSetting skyRainbow = new BooleanSetting(this, "Радуга", true).setVisible(() -> this.section.is("Небо"));
   public final BooleanSetting visualsEnabled = new BooleanSetting(this, "Визуал мира", true).setVisible(() -> this.section.is("Визуал"));
   public final SliderSetting worldLight = new SliderSetting(this, "Яркость мира", 100.0F, 0.0F, 100.0F, 5.0F).setVisible(() -> this.section.is("Визуал"));
   public final SliderSetting worldColors = new SliderSetting(this, "Насыщенность", 100.0F, 0.0F, 300.0F, 5.0F).setVisible(() -> this.section.is("Визуал"));
   public final BooleanSetting fogs = new BooleanSetting(this, "Свой туман", false).setVisible(() -> this.section.is("Визуал"));
   public final ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой")
      .setVisible(() -> this.section.is("Визуал") && this.fogs.getValue());
   public final ColorSetting tintColor = new ColorSetting(this, "Цвет тумана", -16711681)
      .setVisible(() -> this.section.is("Визуал") && this.fogs.getValue() && this.typeColor.is("Свой"));
   public final SliderSetting fog = new SliderSetting(this, "Дистанция тумана", 80.0F, 10.0F, 255.0F, 5.0F)
      .setVisible(() -> this.section.is("Визуал") && this.fogs.getValue());
   public static final String[] SEASON_FEATURE_KEYS = new String[]{"Листва", "Листопад", "Листья на земле", "Светлячки", "Пыльца", "Дневной свет"};

   public WorldTweaks() {
      cachedInstance = this;
      this.seasonFeatureCache = new BooleanSetting[SEASON_FEATURE_KEYS.length];

      for (int i = 0; i < SEASON_FEATURE_KEYS.length; i++) {
         this.seasonFeatureCache[i] = this.seasonFeatures.get(SEASON_FEATURE_KEYS[i]);
      }

      if (!tickerRegistered) {
         tickerRegistered = true;
         Client.eventHandler().subscribe(new WorldTweaks.PersistentTicker());
      }
   }

   public static WorldTweaks get() {
      WorldTweaks wt = cachedInstance;
      if (wt == null) {
         wt = Instance.get(WorldTweaks.class);
         if (wt != null) {
            cachedInstance = wt;
         }
      }

      return wt;
   }

   public boolean isSeasonFeature(int index) {
      if (index >= 0 && index < this.seasonFeatureCache.length) {
         BooleanSetting opt = this.seasonFeatureCache[index];
         return opt != null && opt.getValue();
      } else {
         return false;
      }
   }

   public int getSeasonWeatherIndex(Season season) {
      return switch (season) {
         case WINTER -> this.winterWeather.getIndex();
         case SPRING -> this.springWeather.getIndex();
         case SUMMER -> this.summerWeather.getIndex();
         case AUTUMN -> this.autumnWeather.getIndex();
      };
   }

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   public WorldSeasons getSeasons() {
      return WorldSeasons.INSTANCE;
   }

   public WorldWeather getWeather() {
      return WorldWeather.INSTANCE;
   }

   public WorldSky getSky() {
      return WorldSky.INSTANCE;
   }

   public WorldVisuals getVisuals() {
      return WorldVisuals.INSTANCE;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      WorldSeasons.INSTANCE.tick();
      WorldWeather.INSTANCE.tick();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      WorldSeasons.INSTANCE.tick();
      WorldWeather.INSTANCE.tick();
   }

   @EventHandler
   public void onFog(FogEvent e) {
      WorldVisuals.INSTANCE.onFog(e);
      if (!e.isCancelled()) {
         WorldWeather.INSTANCE.onFog(e);
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class PersistentTicker {
      @EventHandler
      public void onTick(EventTick event) {
         WorldWeather.INSTANCE.tick();
         WorldSeasons.INSTANCE.tick();
      }
   }
}
