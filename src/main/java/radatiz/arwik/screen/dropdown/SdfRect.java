package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix3x2f;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.Draw;

@Environment(EnvType.CLIENT)
public final class SdfRect {
   public static void fill(Matrix3x2f m, float x, float y, float w, float h, float r, int argb) {
      if ((argb >>> 24 & 0xFF) > 0 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float sc = Gfx.avgScale(m);
         float px = Gfx.tx(m, x, y);
         float py = Gfx.ty(m, x, y);
         float pw = w * Gfx.sx(m);
         float ph = h * Gfx.sy(m);
         Draw.rect(px, py, pw, ph, argb, Math.min(r * sc, Math.min(pw, ph) * 0.5F));
      }
   }

   public static void border(Matrix3x2f m, float x, float y, float w, float h, float r, float thickness, int argb) {
      if ((argb >>> 24 & 0xFF) > 0 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float sc = Gfx.avgScale(m);
         float px = Gfx.tx(m, x, y);
         float py = Gfx.ty(m, x, y);
         float pw = w * Gfx.sx(m);
         float ph = h * Gfx.sy(m);
         Draw.outline(px, py, pw, ph, Math.max(0.5F, thickness * sc), argb, Math.min(r * sc, Math.min(pw, ph) * 0.5F));
      }
   }

   public static void gradient(Matrix3x2f m, float x, float y, float w, float h, float r, int tl, int tr, int br, int bl) {
      if (!(w <= 0.0F) && !(h <= 0.0F)) {
         if ((tl >>> 24 & 0xFF) != 0 || (tr >>> 24 & 0xFF) != 0 || (br >>> 24 & 0xFF) != 0 || (bl >>> 24 & 0xFF) != 0) {
            float sc = Gfx.avgScale(m);
            float px = Gfx.tx(m, x, y);
            float py = Gfx.ty(m, x, y);
            float pw = w * Gfx.sx(m);
            float ph = h * Gfx.sy(m);
            Draw.gradientRect(px, py, pw, ph, new int[]{tl, tr, br, bl}, Math.min(r * sc, Math.min(pw, ph) * 0.5F));
         }
      }
   }

   public static void flow(Matrix3x2f m, float x, float y, float w, float h, float r) {
      flow(m, x, y, w, h, r, 1.0F);
   }

   public static void flow(Matrix3x2f m, float x, float y, float w, float h, float r, float alpha) {
      if (!(alpha <= 0.003F) && !(w <= 0.0F) && !(h <= 0.0F)) {
         int c1 = ColorUtil.multAlpha(Theme.accent1(), alpha);
         int c2 = ColorUtil.multAlpha(Theme.accent2(), alpha);
         float t = 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() % 6000L / 6000.0 * Math.PI * 2.0);
         int left = ColorUtil.interpolateColor2(c1, c2, t * 0.6F);
         int right = ColorUtil.interpolateColor2(c2, c1, t * 0.6F);
         gradient(m, x, y, w, h, r, left, right, right, left);
      }
   }

   public static void flowGlow(Matrix3x2f m, float x, float y, float w, float h, float r, float spread, int alpha255) {
      if (alpha255 > 1 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float sc = Gfx.avgScale(m);
         float px = Gfx.tx(m, x, y);
         float py = Gfx.ty(m, x, y);
         float pw = w * Gfx.sx(m);
         float ph = h * Gfx.sy(m);
         int col = ColorUtil.replAlpha(Theme.accent1(), Math.min(1.0F, alpha255 / 255.0F));
         Draw.glow(px, py, pw, ph, col, Math.min(r * sc, Math.min(pw, ph) * 0.5F), Math.max(1.0F, spread * sc), 0.52F, 1.35F);
      }
   }
}
