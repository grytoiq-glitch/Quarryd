package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.DelimiterSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.screen.dropdown.DropDownClickGui;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Hands",
   desc = "Положение и размер рук от первого лица",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Hands extends Module {
   public boolean editorActive;
   public ButtonSetting openEditor = new ButtonSetting(this, "Редактор рук", () -> {
      if (mc.currentScreen instanceof DropDownClickGui gui) {
         gui.openHandsEditor();
      }
   });
   public DelimiterSetting rightTitle = new DelimiterSetting(this, "Правая рука");
   public SliderSetting rx = new SliderSetting(this, "Правая X", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting ry = new SliderSetting(this, "Правая Y", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting rz = new SliderSetting(this, "Правая Z", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting rScale = new SliderSetting(this, "Правая размер", 1.0F, 0.1F, 3.0F, 0.05F);
   public ButtonSetting resetRightButton = new ButtonSetting(this, "Сбросить правую", this::resetRight);
   public DelimiterSetting leftTitle = new DelimiterSetting(this, "Левая рука");
   public SliderSetting lx = new SliderSetting(this, "Левая X", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting ly = new SliderSetting(this, "Левая Y", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting lz = new SliderSetting(this, "Левая Z", 0.0F, -2.0F, 2.0F, 0.05F);
   public SliderSetting lScale = new SliderSetting(this, "Левая размер", 1.0F, 0.1F, 3.0F, 0.05F);
   public ButtonSetting resetLeftButton = new ButtonSetting(this, "Сбросить левую", this::resetLeft);
   public ButtonSetting resetAllButton = new ButtonSetting(this, "Сбросить всё", this::resetAll);

   public static Hands get() {
      return Instance.get(Hands.class);
   }

   public void applyHandTranslation(MatrixStack matrices, Arm arm) {
      if (this.shouldApplyTransforms()) {
         float x = arm == Arm.RIGHT ? this.rx.getValue() : this.lx.getValue();
         float y = arm == Arm.RIGHT ? this.ry.getValue() : this.ly.getValue();
         float z = arm == Arm.RIGHT ? this.rz.getValue() : this.lz.getValue();
         matrices.translate(x, y, z);
      }
   }

   public void applyHandScale(MatrixStack matrices, Arm arm) {
      if (this.shouldApplyTransforms()) {
         float s = arm == Arm.RIGHT ? this.rScale.getValue() : this.lScale.getValue();
         matrices.scale(s, s, s);
      }
   }

   public void applyEmptyHandAlignment(MatrixStack matrices, Arm arm) {
      if (this.shouldApplyTransforms()) {
         matrices.translate(arm == Arm.RIGHT ? -0.08F : 0.08F, 0.08F, 0.0F);
      }
   }

   public boolean shouldApplyTransforms() {
      return this.isEnabled() || this.editorActive;
   }

   public boolean isEditorActive() {
      return this.editorActive;
   }

   public void setEditorActive(boolean editorActive) {
      this.editorActive = editorActive;
   }

   public void resetRight() {
      this.rx.set(0.0F);
      this.ry.set(0.0F);
      this.rz.set(0.0F);
      this.rScale.set(1.0F);
   }

   public void resetLeft() {
      this.lx.set(0.0F);
      this.ly.set(0.0F);
      this.lz.set(0.0F);
      this.lScale.set(1.0F);
   }

   public void resetAll() {
      this.resetRight();
      this.resetLeft();
   }
}
