package quarry.client;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.DrawContext;

@Environment(EnvType.CLIENT)
public class Ui {
   public static final int PANEL = -266726896;
   public static final int PANEL_BORDER = -12899549;
   public static final int SIDE = -15594486;
   public static final int CARD = -14411500;
   public static final int CARD_HOV = -13754342;
   public static final int CARD_BORDER = -13162207;
   public static final int TEXT = -594716;
   public static final int DIM = -5202544;
   public static final int OFF = -7505040;
   public static final int TRACK = -12965085;
   public static final int PILL = -14937071;
   public static final int HUD_BG = -1071967728;
   public static float GA = 1.0F;
   private static final Identifier FONT = Identifier.of("quarry_client", "ui");
   private static final Identifier FONT_BOLD = Identifier.of("quarry_client", "ui_bold");
   public static final Map<String, String[]> ICONS = Map.of(
      "layers",
      new String[]{"...##...", "..####..", ".######.", "........", ".######.", "........", ".######.", "........"},
      "spark",
      new String[]{"...#....", "...#....", "..###...", "#######.", "..###...", "...#....", "...#....", "........"},
      "search",
      new String[]{"..###...", ".#...#..", ".#...#..", ".#...#..", "..###...", "....##..", ".....##.", "......#."},
      "gear",
      new String[]{"..#..#..", ".######.", ".##..##.", "##....##", "##....##", ".##..##.", ".######.", "..#..#.."},
      "drop",
      new String[]{"...#....", "..###...", ".#####..", ".#####..", "#######.", "#######.", ".#####..", "..###..."},
      "flake",
      new String[]{"#..#..#.", ".#.#.#..", "..###...", "#######.", "..###...", ".#.#.#..", "#..#..#.", "........"}
   );

   public static int fade(int col) {
      if (GA >= 0.999F) {
         return col;
      } else {
         int a = (int)((float)(col >>> 24 & 0xFF) * Math.max(0.0F, GA));
         return a << 24 | col & 16777215;
      }
   }

   public static void fill(DrawContext c, int x1, int y1, int x2, int y2, int col) {
      col = fade(col);
      if (col >>> 24 != 0) {
         c.fill(x1, y1, x2, y2, col);
      }
   }

   public static Text comp(String s, boolean bold) {
      return Text.literal(s).fillStyle(Style.EMPTY.withFont(bold ? FONT_BOLD : FONT));
   }

   public static void draw(DrawContext c, TextRenderer f, String s, int x, int y, int col, boolean shadow) {
      col = fade(col);
      if (col >>> 24 >= 5) {
         c.drawText(f, comp(s, false), x, y, col, shadow);
      }
   }

   public static int w(TextRenderer f, String s) {
      return f.getWidth(comp(s, false));
   }

   public static int width(TextRenderer f, String s, boolean bold) {
      return f.getWidth(comp(s, bold));
   }

   public static String trim(TextRenderer f, String s, int maxW) {
      if (w(f, s) <= maxW) {
         return s;
      } else {
         int n = s.length();

         while (n > 0 && w(f, s.substring(0, n) + "\u2026") > maxW) {
            n--;
         }

         return s.substring(0, n) + "\u2026";
      }
   }

   public static void text(DrawContext c, TextRenderer f, String s, int x, int y, int col, float scale, boolean bold, boolean shadow) {
      col = fade(col);
      if (col >>> 24 >= 5) {
         c.getMatrices().push();
         c.getMatrices().translate((float)x, (float)y, 0.0F);
         c.getMatrices().scale(scale, scale, 1.0F);
         c.drawText(f, comp(s, bold), 0, 0, col, shadow);
         c.getMatrices().pop();
      }
   }

   public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int col) {
      col = fade(col);
      if (col >>> 24 != 0 && w > 0 && h > 0) {
         int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
         if (k > 1) {
            c.getMatrices().push();
            c.getMatrices().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F);
            rr(c, x * k, y * k, w * k, h * k, r * k, col);
            c.getMatrices().pop();
         } else {
            rr(c, x, y, w, h, r, col);
         }
      }
   }

   public static void rrectLow(DrawContext c, int x, int y, int w, int h, int r, int col) {
      col = fade(col);
      if (col >>> 24 != 0 && w > 0 && h > 0) {
         rr(c, x, y, w, h, r, col);
      }
   }

   private static void rr(DrawContext c, int x, int y, int w, int h, int r, int col) {
      r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
      c.fill(x, y + r, x + w, y + h - r, col);
      int a0 = col >>> 24 & 0xFF;

      for (int i = 0; i < r; i++) {
         double dy = (double)r - ((double)i + 0.5);
         double inset = (double)r - Math.sqrt(Math.max(0.0, (double)(r * r) - dy * dy));
         int whole = (int)Math.ceil(inset);
         c.fill(x + whole, y + i, x + w - whole, y + i + 1, col);
         c.fill(x + whole, y + h - 1 - i, x + w - whole, y + h - i, col);
         if (whole > 0) {
            int ac = col & 16777215 | (int)((double)a0 * ((double)whole - inset)) << 24;
            c.fill(x + whole - 1, y + i, x + whole, y + i + 1, ac);
            c.fill(x + w - whole, y + i, x + w - whole + 1, y + i + 1, ac);
            c.fill(x + whole - 1, y + h - 1 - i, x + whole, y + h - i, ac);
            c.fill(x + w - whole, y + h - 1 - i, x + w - whole + 1, y + h - i, ac);
         }
      }
   }

   public static void panel(DrawContext c, int x, int y, int w, int h, int r, int fill, int border) {
      rrect(c, x, y, w, h, r, border);
      rrect(c, x + 1, y + 1, w - 2, h - 2, r - 1, fill);
   }

   /** Вертикальный градиент с учётом общей прозрачности (GA). */
   public static void gradV(DrawContext c, int x1, int y1, int x2, int y2, int top, int bottom) {
      top = fade(top);
      bottom = fade(bottom);
      if ((top >>> 24 != 0 || bottom >>> 24 != 0) && x2 > x1 && y2 > y1) {
         c.fillGradient(x1, y1, x2, y2, top, bottom);
      }
   }

   /** Тонкая скруглённая рамка (только контур), рисуется в физических пикселях. */
   public static void ring(DrawContext c, int x, int y, int w, int h, int r, int col) {
      col = fade(col);
      if (col >>> 24 != 0 && w > 2 && h > 2) {
         int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
         int t = Math.max(1, k / 2);
         int X = x * k;
         int Y = y * k;
         int W = w * k;
         int H = h * k;
         int R = Math.max(0, Math.min(r * k, Math.min(W, H) / 2));
         c.getMatrices().push();
         c.getMatrices().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F);
         c.fill(X + R, Y, X + W - R, Y + t, col);
         c.fill(X + R, Y + H - t, X + W - R, Y + H, col);
         c.fill(X, Y + R, X + t, Y + H - R, col);
         c.fill(X + W - t, Y + R, X + W, Y + H - R, col);
         double innerR = (double)(R - t);

         for (int i = 0; i < R; i++) {
            double dy = (double)R - ((double)i + 0.5);
            int outer = (int)Math.ceil((double)R - Math.sqrt(Math.max(0.0, (double)(R * R) - dy * dy)));
            int inner;
            if (dy > innerR) {
               inner = R;
            } else {
               inner = (int)Math.ceil((double)t + (innerR - Math.sqrt(Math.max(0.0, innerR * innerR - dy * dy))));
               inner = Math.min(R, Math.max(outer + 1, inner));
            }

            if (inner > outer) {
               c.fill(X + outer, Y + i, X + inner, Y + i + 1, col);
               c.fill(X + W - inner, Y + i, X + W - outer, Y + i + 1, col);
               c.fill(X + outer, Y + H - 1 - i, X + inner, Y + H - i, col);
               c.fill(X + W - inner, Y + H - 1 - i, X + W - outer, Y + H - i, col);
            }
         }

         c.getMatrices().pop();
      }
   }

   public static void glass(DrawContext c, int x, int y, int w, int h, int r) {
      glass(c, x, y, w, h, r, 0);
   }

   private static final Identifier GLASS = Identifier.of("quarry_client", "textures/gui/glass.png");
   private static final int GW = 1024;
   private static final int GH = 620;
   public static final int GLASS_FILL = 0x966A7C9E;

   /**
    * Трещины стекла внутри скруглённой плашки. Кусок картинки зависит от места на экране:
    * плашка в левом верхнем углу берёт угол картинки, остальные другие участки.
    */
   public static void shards(DrawContext c, int x, int y, int w, int h, int r, int alpha) {
      int col = fade(alpha << 24 | 0xFFFFFF);
      if (col >>> 24 < 5 || w <= 2 || h <= 2) {
         return;
      }

      r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
      int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
      // пикселей картинки на один пиксель интерфейса
      float zoom = Math.min(3.0F, Math.min((float)GW / w, (float)GH / h));
      int u = Math.floorMod((x - 6) * 5, Math.max(1, GW - (int)(w * zoom)));
      int v = Math.floorMod((y - 6) * 7, Math.max(1, GH - (int)(h * zoom)));
      int pw = w * k;
      int ph = h * k;
      int pr = r * k;
      float unit = k / zoom;
      int tw = Math.round(GW * unit);
      int th = Math.round(GH * unit);
      float pu = u * unit;
      float pv = v * unit;
      c.getMatrices().push();
      c.getMatrices().translate((float)x, (float)y, 0.0F);
      c.getMatrices().scale(1.0F / k, 1.0F / k, 1.0F);
      if (ph > 2 * pr) {
         c.drawTexture(RenderLayer::getGuiTextured, GLASS, 0, pr, pu, pv + pr, pw, ph - 2 * pr, tw, th, col);
      }

      for (int i = 0; i < pr; i++) {
         double dy = pr - (i + 0.5);
         int inset = (int)Math.ceil(pr - Math.sqrt(Math.max(0.0, (double)pr * pr - dy * dy)));
         int lw = pw - 2 * inset;
         if (lw > 0) {
            c.drawTexture(RenderLayer::getGuiTextured, GLASS, inset, i, pu + inset, pv + i, lw, 1, tw, th, col);
            c.drawTexture(RenderLayer::getGuiTextured, GLASS, inset, ph - 1 - i, pu + inset, pv + ph - 1 - i, lw, 1, tw, th, col);
         }
      }

      c.getMatrices().pop();
   }

   /** Капли дождя на стекле: неподвижные и по одной медленно стекающей. */
   public static void rain(DrawContext c, int x, int y, int w, int h) {
      if (w < 40 || h < 16) {
         return;
      }

      int n = Math.min(9, 2 + w * h / 1400);
      int seed = x * 31 + y * 17;

      for (int i = 0; i < n; i++) {
         int dx = x + 6 + Math.floorMod(seed + i * 7919, Math.max(1, w - 12));
         int dy = y + 3 + Math.floorMod(seed * 3 + i * 4241, Math.max(1, h - 8));
         int size = 1 + Math.floorMod(seed + i * 13, 2);
         rrect(c, dx, dy, size + 1, size + 2, size, 0x38E8F4FF);
         fill(c, dx, dy + size, dx + 1, dy + size + 1, 0x60FFFFFF);
      }

      long period = 3200L + Math.floorMod(seed, 2600);
      long now = System.currentTimeMillis() + Math.floorMod(seed * 11, 5000);
      float t = (float)(now % period) / period;
      int lane = x + 6 + Math.floorMod(seed + (int)(now / period) * 977, Math.max(1, w - 12));
      int top = y + 2;
      int fall = (int)((h - 8) * t * t);
      int alpha = (int)(90.0F * (1.0F - t));
      gradV(c, lane, top, lane + 1, top + fall, 0x00FFFFFF, alpha << 24 | 0xDDEEFF);
      rrect(c, lane - 1, top + fall, 3, 4, 1, (alpha + 30) << 24 | 0xDDEEFF);
   }

   public static void glass(DrawContext c, int x, int y, int w, int h, int r) {
      glass(c, x, y, w, h, r, 0);
   }

   /** Матовое стекло с трещинами и каплями, без бликов. tint = 0 или ARGB-подсветка (alpha = сила). */
   public static void glass(DrawContext c, int x, int y, int w, int h, int r, int tint) {
      if (w > 2 && h > 2) {
         r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
         rrectLow(c, x - 1, y + 2, w + 2, h + 1, r + 1, 0x26000000);
         rrect(c, x, y, w, h, r, GLASS_FILL);
         if (tint >>> 24 != 0) {
            rrect(c, x, y, w, h, r, tint);
         }

         shards(c, x, y, w, h, r, 0x70);
         rain(c, x, y, w, h);
         ring(c, x, y, w, h, r, 0x2CFFFFFF);
      }
   }

   public static void shadow(DrawContext c, int x, int y, int w, int h, int r) {
      for (int k = 9; k >= 1; k--) {
         int a = (int)(26.0 * (1.0 - (double)k / 10.0));
         rrectLow(c, x - k, y - k + 3, w + 2 * k, h + 2 * k, r + k, a << 24);
      }
   }

   public static void icon(DrawContext c, String name, int x, int y, int s, int col) {
      String[] m = ICONS.get(name);
      if (m != null) {
         for (int r = 0; r < m.length; r++) {
            for (int k = 0; k < m[r].length(); k++) {
               if (m[r].charAt(k) == '#') {
                  fill(c, x + k * s, y + r * s, x + k * s + s, y + r * s + s, col);
               }
            }
         }
      }
   }

   public static void glyph(DrawContext c, String name, int x, int y, int size, int col) {
      int k = (int)Math.max(1L, Math.round(MinecraftClient.getInstance().getWindow().getScaleFactor()));
      int p = size * k;
      int[] a = Glyphs.sample(name, p);
      if (a != null) {
         int ca = col >>> 24 & 0xFF;
         c.getMatrices().push();
         c.getMatrices().scale(1.0F / (float)k, 1.0F / (float)k, 1.0F);

         for (int py = 0; py < p; py++) {
            int px = 0;

            while (px < p) {
               int v = a[py * p + px];
               if (v == 0) {
                  px++;
               } else {
                  int e = px;

                  while (e < p && a[py * p + e] == v) {
                     e++;
                  }

                  int al = Math.round((float)(ca * v) / 15.0F);
                  fill(c, x * k + px, y * k + py, x * k + e, y * k + py + 1, al << 24 | col & 16777215);
                  px = e;
               }
            }
         }

         c.getMatrices().pop();
      }
   }

   public static int lerp(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int out = 0;

      for (int s = 24; s >= 0; s -= 8) {
         int ca = a >> s & 0xFF;
         int cb = b >> s & 0xFF;
         out |= ((int)((float)ca + (float)(cb - ca) * t) & 0xFF) << s;
      }

      return out;
   }
}
