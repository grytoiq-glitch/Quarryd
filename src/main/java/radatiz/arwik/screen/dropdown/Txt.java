package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2f;
import radatiz.arwik.utils.render.Draw;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class Txt {
   public static float bold(Matrix3x2f m, String s, float x, float y, float size, int argb) {
      if (s != null && !s.isEmpty() && (argb >>> 24 & 0xFF) > 0) {
         float px = Gfx.tx(m, x, y);
         float py = Gfx.ty(m, x, y);
         float sy = Gfx.sy(m);
         Fonts.sf_bold.draw(s, px, py, size * sy, argb);
         return wBold(s, size);
      } else {
         return 0.0F;
      }
   }

   public static float reg(Matrix3x2f m, String s, float x, float y, float size, int argb) {
      if (s != null && !s.isEmpty() && (argb >>> 24 & 0xFF) > 0) {
         float px = Gfx.tx(m, x, y);
         float py = Gfx.ty(m, x, y);
         float sy = Gfx.sy(m);
         Fonts.sf_regular.draw(s, px, py, size * sy, argb);
         return wReg(s, size);
      } else {
         return 0.0F;
      }
   }

   public static float wBold(String s, float size) {
      return s != null && !s.isEmpty() ? Fonts.sf_bold.getWidth(s, size) : 0.0F;
   }

   public static float wReg(String s, float size) {
      return s != null && !s.isEmpty() ? Fonts.sf_regular.getWidth(s, size) : 0.0F;
   }

   public static void icon(Matrix3x2f m, int cp, float x, float y, float size, int argb) {
      if ((argb >>> 24 & 0xFF) > 0) {
         if (cp == 9) {
            float sc = Gfx.avgScale(m);
            float ox = x + size * 0.5F;
            float oy = y + size * 0.5F;
            float span = size * 0.34F;
            float apexY = oy - span * 0.42F;
            float legY = oy + span * 0.42F;
            float dotR = Math.max(0.75F, size * 0.13F * sc);
            cb2Ehm(m, ox, apexY, ox - span, legY, dotR, argb);
            cb2Ehm(m, ox, apexY, ox + span, legY, dotR, argb);
         } else {
            String ch = switch (cp) {
               case 5 -> "C";
               case 8 -> "S";
               default -> "*";
            };
            bold(m, ch, x, y, size, argb);
         }
      }
   }

   public static void cb2Ehm(Matrix3x2f m, float x0, float y0, float x1, float y1, float dotR, int argb) {
      int steps = 5;

      for (int i = 0; i <= steps; i++) {
         float t = (float)i / steps;
         float lx = x0 + (x1 - x0) * t;
         float ly = y0 + (y1 - y0) * t;
         float px = Gfx.tx(m, lx, ly);
         float py = Gfx.ty(m, lx, ly);
         Draw.rect(px - dotR, py - dotR, dotR * 2.0F, dotR * 2.0F, argb, dotR);
      }
   }
}
