package quarry.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/**
 * Aurora Sky: анимированные занавесы северного сияния над горизонтом.
 * Рисуется в мире кольцом вокруг камеры (двигается вместе с игроком, как небо),
 * аддитивным слоем без записи глубины, поэтому горы и деревья корректно закрывают сияние.
 */
@Environment(EnvType.CLIENT)
public class Aurora {
   private static final int COLUMNS = 96;
   private static final int SLICES = 10;
   // палитры: низ -> середина -> верх (RGB)
   private static final int[][] PALETTES = new int[][]{
      {0x39FF8A, 0x20D9C0, 0x9B5CFF},
      {0xC04CFF, 0x6A5CFF, 0x35B8FF},
      {0x7FE8FF, 0xBDF3FF, 0xFFFFFF}
   };

   public static void init() {
      // TODO 1.21.11: вернуть рендер в мире
   }

   private static double clamp01(double v) {
      return Math.max(0.0, Math.min(1.0, v));
   }

   private static int mix(int a, int b, double t) {
      int ar = a >> 16 & 0xFF;
      int ag = a >> 8 & 0xFF;
      int ab = a & 0xFF;
      int br = b >> 16 & 0xFF;
      int bg = b >> 8 & 0xFF;
      int bb = b & 0xFF;
      int r = (int)Math.round(ar + (br - ar) * t);
      int g = (int)Math.round(ag + (bg - ag) * t);
      int bl = (int)Math.round(ab + (bb - ab) * t);
      return r << 16 | g << 8 | bl;
   }

   /** Цвет на высоте v (0 = низ занавеса, 1 = верх). */
   private static int colorAt(int[] pal, double v) {
      return v < 0.5 ? mix(pal[0], pal[1], v * 2.0) : mix(pal[1], pal[2], (v - 0.5) * 2.0);
   }

   private static void vtx(VertexConsumer vc, Matrix4f m, double x, double y, double z, int rgb, int a) {
      vc.vertex(m, (float)x, (float)y, (float)z).color(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, a);
   }

   /** Квад в обе стороны (у слоя включено отсечение граней). */
   private static void quad(VertexConsumer vc, Matrix4f m,
         double x0, double y0, double z0, int c0, int a0,
         double x1, double y1, double z1, int c1, int a1,
         double x2, double y2, double z2, int c2, int a2,
         double x3, double y3, double z3, int c3, int a3) {
      vtx(vc, m, x0, y0, z0, c0, a0);
      vtx(vc, m, x1, y1, z1, c1, a1);
      vtx(vc, m, x2, y2, z2, c2, a2);
      vtx(vc, m, x3, y3, z3, c3, a3);
      vtx(vc, m, x3, y3, z3, c3, a3);
      vtx(vc, m, x2, y2, z2, c2, a2);
      vtx(vc, m, x1, y1, z1, c1, a1);
      vtx(vc, m, x0, y0, z0, c0, a0);
   }

}
