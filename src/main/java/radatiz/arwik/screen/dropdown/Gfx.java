package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import radatiz.arwik.utils.render.Scissor;

@Environment(EnvType.CLIENT)
public final class Gfx {
   public static DrawContext ctx;
   public static ScreenRect scissor;

   public static float fixedScale() {
      MinecraftClient mc = MinecraftClient.getInstance();
      return mc != null && mc.getWindow() != null ? mc.getWindow().getScaleFactor() / 2.0F : 1.0F;
   }

   public static void setScissor(ScreenRect rect) {
      scissor = rect;
      Scissor.reset();
      if (rect != null && rect.width() > 0 && rect.height() > 0) {
         float f = fixedScale();
         Scissor.enable(rect.getLeft() * f, rect.getTop() * f, rect.width() * f, rect.height() * f, 2.0F);
      }
   }

   public static float tx(Matrix3x2f m, float x, float y) {
      return (m.m00() * x + m.m10() * y + m.m20()) * fixedScale();
   }

   public static float ty(Matrix3x2f m, float x, float y) {
      return (m.m01() * x + m.m11() * y + m.m21()) * fixedScale();
   }

   public static float sx(Matrix3x2f m) {
      return (float)Math.hypot(m.m00(), m.m01()) * fixedScale();
   }

   public static float sy(Matrix3x2f m) {
      return (float)Math.hypot(m.m10(), m.m11()) * fixedScale();
   }

   public static float avgScale(Matrix3x2f m) {
      return 0.5F * (sx(m) + sy(m));
   }

   public static float rotRad(Matrix3x2f m) {
      return (float)Math.atan2(m.m01(), m.m00());
   }
}
