package radatiz.arwik.module.api.preview;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.DelimiterSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.screen.PreviewEditor;
import radatiz.arwik.screen.dropdown.DropDownClickGui;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
public final class PreviewSettings {
   public final DelimiterSetting title;
   public final SliderSetting distance;
   public final SliderSetting height;
   public final SliderSetting interval;

   public PreviewSettings(Module parent, Float defaultDistance, Float defaultHeight, Float defaultInterval) {
      boolean anySlider = defaultDistance != null || defaultHeight != null || defaultInterval != null;
      this.title = !anySlider ? null : new DelimiterSetting(parent, "Настройки предпоказа").setVisible(() -> AaZFphBDOFnM(parent));
      this.distance = defaultDistance == null
         ? null
         : new SliderSetting(parent, "Дистанция спавна", defaultDistance, 1.5F, 14.0F, 0.5F).setVisible(() -> AaZFphBDOFnM(parent));
      this.height = defaultHeight == null
         ? null
         : new SliderSetting(parent, "Высота спавна", defaultHeight, -2.0F, 4.0F, 0.1F).setVisible(() -> AaZFphBDOFnM(parent));
      this.interval = defaultInterval == null
         ? null
         : new SliderSetting(parent, "Интервал показа", defaultInterval, 0.5F, 10.0F, 0.5F).setVisible(() -> AaZFphBDOFnM(parent));
   }

   public static PreviewSettings of(Module parent, float distance, float height, float interval) {
      return new PreviewSettings(parent, distance, height, interval);
   }

   public static PreviewSettings withoutInterval(Module parent, float distance, float height) {
      return new PreviewSettings(parent, distance, height, null);
   }

   public static PreviewSettings intervalOnly(Module parent, float interval) {
      return new PreviewSettings(parent, null, null, interval);
   }

   public static PreviewSettings none(Module parent) {
      return new PreviewSettings(parent, null, null, null);
   }

   public boolean repeats() {
      return this.interval != null;
   }

   public long intervalMs() {
      return this.interval == null ? 0L : (long)(this.interval.getValue() * 1000.0F);
   }

   public float distance(float fallback) {
      return this.distance == null ? fallback : this.distance.getValue();
   }

   public float height(float fallback) {
      return this.height == null ? fallback : this.height.getValue();
   }

   public static boolean AaZFphBDOFnM(Module parent) {
      return PreviewEditor.getInstance().isEditing(parent);
   }

   public static ButtonSetting button(Module parent) {
      return new ButtonSetting(parent, "Предпоказ", () -> {
         if (IMinecraft.mc.currentScreen instanceof DropDownClickGui gui) {
            gui.openPreviewEditor(parent);
         }
      }).setVisible(() -> !AaZFphBDOFnM(parent));
   }
}
