package radatiz.arwik.screen.editor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.math.MathUtil;

@Environment(EnvType.CLIENT)
public final class EditorButton {
   public final String label;
   public final boolean accent;
   public final Animation hover = new Animation();
   public final Animation press = new Animation();
   public float x;
   public float y;
   public float width;
   public float height;

   public EditorButton(String label, boolean accent) {
      this.label = label;
      this.accent = accent;
   }

   public String label() {
      return this.label;
   }

   public boolean accent() {
      return this.accent;
   }

   public float x() {
      return this.x;
   }

   public float y() {
      return this.y;
   }

   public float width() {
      return this.width;
   }

   public float height() {
      return this.height;
   }

   public float hoverValue() {
      return this.hover.get();
   }

   public float pressValue() {
      return this.press.get();
   }

   public void set(float x, float y, float width, float height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public void update(float mouseX, float mouseY) {
      this.hover.update();
      this.hover.run(this.contains(mouseX, mouseY) ? 1.0 : 0.0, 0.18F, Easings.QUAD_OUT, true);
      this.press.update();
   }

   public boolean contains(float mouseX, float mouseY) {
      return MathUtil.isHovered(mouseX, mouseY, this.x, this.y, this.width, this.height);
   }

   public void press() {
      this.press.set(1.0);
      this.press.run(0.0, 0.35F, Easings.QUAD_OUT);
   }
}
