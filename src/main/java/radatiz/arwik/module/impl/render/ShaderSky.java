package radatiz.arwik.module.impl.render;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.ShaderSkyRenderer;

@ModuleInfo(
   name = "Shader Sky",
   category = Category.RENDER,
   desc = "Shader sky with blur or procedural shader"
)
@Environment(EnvType.CLIENT)
public class ShaderSky extends Module {
   public static ShaderSky instance;
   public ModeSetting mode = new ModeSetting(this, "Режим", "Aurora", "Night", "Snow", "Sky", "Star", "Glow");
   public SliderSetting intensity = new SliderSetting(this, "Сила", 1.0F, 0.1F, 1.0F, 0.05F);
   public SliderSetting speed = new SliderSetting(this, "Скорость", 1.0F, 0.1F, 3.0F, 0.1F);
   public SliderSetting scale = new SliderSetting(this, "Масштаб", 1.1F, 0.45F, 3.0F, 0.05F);
   public SliderSetting stars = new SliderSetting(this, "Звёзды", 0.75F, 0.0F, 1.0F, 0.05F);
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting color1 = new ColorSetting(this, "Цвет 1", -8788225).setVisible(() -> this.typeColor.is("Свой"));
   public ColorSetting color2 = new ColorSetting(this, "Цвет 2", -34074).setVisible(() -> this.typeColor.is("Свой"));
   public BooleanSetting vanillaSky = new BooleanSetting(this, "Ванильное небо", false);

   public ShaderSky() {
      instance = this;
   }

   public static ShaderSky getInstance() {
      return instance;
   }

   public static int geteColor2() {
      return getInstance().typeColor.is("Тема") ? ColorUtil.multDark(ColorUtil.getClientColor1(1), 0.25F) : getInstance().color2.getValue();
   }

   public static int geteColor1() {
      return getInstance().typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : getInstance().color1.getValue();
   }

   @Override
   public void onEnable() {
      ShaderSkyRenderer renderer = ShaderSkyRenderer.getInstance();
      renderer.invalidate();
      renderer.setEnabled(true);
   }

   @Override
   public void onDisable() {
      ShaderSkyRenderer.getInstance().setEnabled(false);
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      if (this.isEnabled()) {
         ShaderSkyRenderer renderer = ShaderSkyRenderer.getInstance();
         renderer.invalidate();
         renderer.setEnabled(true);
      }
   }

   @Generated
   public ModeSetting getMode() {
      return this.mode;
   }

   @Generated
   public SliderSetting getIntensity() {
      return this.intensity;
   }

   @Generated
   public SliderSetting getSpeed() {
      return this.speed;
   }

   @Generated
   public SliderSetting getScale() {
      return this.scale;
   }

   @Generated
   public SliderSetting getStars() {
      return this.stars;
   }

   @Generated
   public ModeSetting getTypeColor() {
      return this.typeColor;
   }

   @Generated
   public ColorSetting getColor1() {
      return this.color1;
   }

   @Generated
   public ColorSetting getColor2() {
      return this.color2;
   }

   @Generated
   public BooleanSetting getVanillaSky() {
      return this.vanillaSky;
   }
}
