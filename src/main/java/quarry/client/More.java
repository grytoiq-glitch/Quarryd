package quarry.client;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Ещё 15 визуальных эффектов: аура, погода, эффекты удара и экранные. */
@Environment(EnvType.CLIENT)
public final class More {
   /** {x, y, z, время, seed} */
   private static final List<double[]> SLASHES = new ArrayList<>();
   private static final List<double[]> WAVES = new ArrayList<>();
   private static int lastHits = 0;
   private static boolean wasAir = false;
   private static double fall = 0.0;
   private static long hitAt = 0L;
   private static float speedFade = 0.0F;
   private static float barsFade = 0.0F;

   static void tick(MinecraftClient mc) {
      ClientPlayerEntity p = mc.player;
      if (p == null || mc.world == null) {
         SLASHES.clear();
         WAVES.clear();
         lastHits = Combat.hits;
         return;
      }

      long now = System.currentTimeMillis();
      if (Combat.hits > lastHits) {
         hitAt = now;
         LivingEntity t = Combat.target;
         if (t != null && Config.get("hitslash")) {
            SLASHES.add(new double[]{t.getX(), t.getY() + t.getHeight() * 0.6, t.getZ(), now, Combat.hits});
         }
      }

      lastHits = Combat.hits;
      if (!p.isOnGround()) {
         wasAir = true;
         fall = Math.max(fall, -p.getVelocity().y);
      } else {
         if (wasAir && fall > 0.25 && Config.get("shockwave")) {
            WAVES.add(new double[]{p.getX(), p.getY() + 0.05, p.getZ(), now, Math.min(2.0, fall * 2.2)});
         }

         wasAir = false;
         fall = 0.0;
      }

      SLASHES.removeIf(s -> now - s[3] > 450.0);
      WAVES.removeIf(s -> now - s[3] > 700.0);
   }

   /** Вызывается из Extras, когда буфер свечения уже открыт. */
   static void world(Vec3d cam, float pt, double t, double px, double py, double pz, double h, boolean third) {
      long now = System.currentTimeMillis();
      if (Config.get("halo") && third) {
         double y = py + h + 0.28 + Math.sin(t * 2.0) * 0.03;
         Gfx.ring(px, y, pz, 0.32, 0.07, Gfx.color("halo", 0.0), 0.9F);
         Gfx.ring(px, y, pz, 0.32, 0.02, 0xFFFFFFFF, 0.9F);
      }

      if (Config.get("orbs")) {
         int n = Config.setting("orbs", "count");

         for (int i = 0; i < n; i++) {
            double a = t * 1.8 + i * Math.PI * 2.0 / n;

            for (int k = 0; k < 9; k++) {
               double b = a - k * 0.09;
               Gfx.glow(px + Math.cos(b) * 1.05, py + h * 0.55 + Math.sin(t * 2.3 + i - k * 0.1) * 0.3, pz + Math.sin(b) * 1.05,
                     0.16 * (1.0 - k / 11.0), Gfx.color("orbs", (double)i / n), 0.75F * (1.0F - k / 9.0F));
            }
         }
      }

      if (Config.get("saturn")) {
         for (int r = 0; r < 3; r++) {
            double rad = 0.75 + r * 0.2;
            double[] prev = null;

            for (int k = 0; k <= 48; k++) {
               double a = k * Math.PI / 24.0;
               double[] cur = new double[]{px + Math.cos(a) * rad, py + h * 0.5 + Math.sin(a + t * 0.8) * rad * 0.3, pz + Math.sin(a) * rad};
               if (prev != null) {
                  Gfx.line(prev[0], prev[1], prev[2], cur[0], cur[1], cur[2], 0.045, 0.045, Gfx.color("saturn", r / 2.0), 0.6F, 0.6F);
               }

               prev = cur;
            }
         }
      }

      if (Config.get("tornado")) {
         for (int s = 0; s < 3; s++) {
            double[] prev = null;

            for (int k = 0; k <= 36; k++) {
               double f = k / 36.0;
               double a = t * 5.0 + s * 2.0944 + f * 8.0;
               double rad = 0.35 + f * 0.75;
               double[] cur = new double[]{px + Math.cos(a) * rad, py + f * (h + 0.3), pz + Math.sin(a) * rad};
               if (prev != null) {
                  float al = (float)Math.sin(Math.PI * f) * 0.75F;
                  Gfx.line(prev[0], prev[1], prev[2], cur[0], cur[1], cur[2], 0.06, 0.06, Gfx.color("tornado", f), al, al);
               }

               prev = cur;
            }
         }
      }

      if (Config.get("sakura")) {
         falling(px, py, pz, t, Config.setting("sakura", "count"));
      }

      if (Config.get("bubbles")) {
         for (int i = 0; i < 40; i++) {
            double life = (t * (0.12 + Gfx.rnd(i, 41) * 0.1) + Gfx.rnd(i, 42)) % 1.0;
            double a = Gfx.rnd(i, 43) * 6.283;
            double r = 1.2 + Gfx.rnd(i, 44) * 6.0;
            double x = px + Math.cos(a) * r + Math.sin(t + i) * 0.2;
            double y = py + life * 4.0;
            double z = pz + Math.sin(a) * r + Math.cos(t + i) * 0.2;
            double size = 0.05 + Gfx.rnd(i, 45) * 0.09;
            float al = (float)Math.sin(Math.PI * life);
            int col = Gfx.color("bubbles", Gfx.rnd(i, 46));

            for (int k = 0; k < 12; k++) {
               double b0 = k * Math.PI / 6.0;
               double b1 = (k + 1) * Math.PI / 6.0;
               Gfx.line(x + (Gfx.rx * Math.cos(b0) + Gfx.ux * Math.sin(b0)) * size, y + Gfx.uy * Math.sin(b0) * size,
                     z + (Gfx.rz * Math.cos(b0) + Gfx.uz * Math.sin(b0)) * size,
                     x + (Gfx.rx * Math.cos(b1) + Gfx.ux * Math.sin(b1)) * size, y + Gfx.uy * Math.sin(b1) * size,
                     z + (Gfx.rz * Math.cos(b1) + Gfx.uz * Math.sin(b1)) * size, 0.012, 0.012, col, al * 0.8F, al * 0.8F);
            }

            Gfx.glow(x, y + size * 0.4, z, size * 0.35, 0xFFFFFFFF, al * 0.6F);
         }
      }

      if (Config.get("constellation")) {
         double[][] pts = new double[22][];

         for (int i = 0; i < pts.length; i++) {
            double a = Gfx.rnd(i, 51) * 6.283 + t * 0.12;
            double r = 2.0 + Gfx.rnd(i, 52) * 3.0;
            pts[i] = new double[]{px + Math.cos(a) * r, py + 0.6 + Gfx.rnd(i, 53) * 2.6 + Math.sin(t * 0.7 + i) * 0.2, pz + Math.sin(a) * r};
         }

         int col = Gfx.color("constellation", 0.5);

         for (int i = 0; i < pts.length; i++) {
            Gfx.glow(pts[i][0], pts[i][1], pts[i][2], 0.09, col, 0.9F);

            for (int j = i + 1; j < pts.length; j++) {
               double dx = pts[i][0] - pts[j][0];
               double dy = pts[i][1] - pts[j][1];
               double dz = pts[i][2] - pts[j][2];
               double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
               if (d < 2.4) {
                  float al = (float)(1.0 - d / 2.4) * 0.8F;
                  Gfx.line(pts[i][0], pts[i][1], pts[i][2], pts[j][0], pts[j][1], pts[j][2], 0.014, 0.014, col, al, al);
               }
            }
         }
      }

      if (Config.get("lanterns")) {
         for (int i = 0; i < 24; i++) {
            double life = (t * 0.018 + Gfx.rnd(i, 61)) % 1.0;
            double a = Gfx.rnd(i, 62) * 6.283;
            double r = 8.0 + Gfx.rnd(i, 63) * 18.0;
            double x = px + Math.cos(a) * r + Math.sin(t * 0.2 + i) * 0.8;
            double y = py + 1.0 + life * 18.0;
            double z = pz + Math.sin(a) * r;
            float al = (float)Math.min(1.0, Math.sin(Math.PI * life) * 2.0);
            Gfx.line(x, y - 0.22, z, x, y + 0.22, z, 0.2, 0.2, 0xFFFF9A3C, al * 0.85F, al * 0.85F);
            Gfx.glow(x, y, z, 0.8, 0xFFFF7A1F, al * 0.3F);
            Gfx.glow(x, y - 0.14, z, 0.1, 0xFFFFF0B0, al);
         }
      }

      LivingEntity target = Combat.target;
      if (Config.get("targetbeam") && target != null && target.isAlive()) {
         double x = MathHelper.lerp((double)pt, target.prevX, target.getX()) - cam.x;
         double y = MathHelper.lerp((double)pt, target.prevY, target.getY()) - cam.y;
         double z = MathHelper.lerp((double)pt, target.prevZ, target.getZ()) - cam.z;
         int col = Gfx.color("targetbeam", 0.0);
         float al = 0.6F + 0.2F * (float)Math.sin(t * 6.0);
         Gfx.line(x, y + target.getHeight() + 0.3, z, x, y + 14.0, z, 0.3, 0.05, col, al, 0.0F);
         Gfx.line(x, y + target.getHeight() + 0.3, z, x, y + 9.0, z, 0.06, 0.01, 0xFFFFFFFF, al, 0.0F);
         Gfx.ring(x, y + 0.05, z, target.getWidth() * 0.9 + 0.2, 0.1, col, al);
      }

      for (double[] s : SLASHES) {
         double age = Math.min(1.0, (now - s[3]) / 450.0);
         float al = (float)(1.0 - age);
         double x = s[0] - cam.x;
         double y = s[1] - cam.y;
         double z = s[2] - cam.z;
         double ang = Gfx.rnd((int)s[4], 71) * Math.PI;
         double len = 0.4 + Math.min(1.0, age * 3.0) * 0.9;
         double dx = (Gfx.rx * Math.cos(ang) + Gfx.ux * Math.sin(ang)) * len;
         double dy = Gfx.uy * Math.sin(ang) * len;
         double dz = (Gfx.rz * Math.cos(ang) + Gfx.uz * Math.sin(ang)) * len;
         int col = Gfx.color("hitslash", 0.3);
         Gfx.line(x, y, z, x + dx, y + dy, z + dz, 0.13 * al, 0.0, col, al, al);
         Gfx.line(x, y, z, x - dx, y - dy, z - dz, 0.13 * al, 0.0, col, al, al);
         Gfx.line(x, y, z, x + dx * 0.8, y + dy * 0.8, z + dz * 0.8, 0.035 * al, 0.0, 0xFFFFFFFF, al, al);
         Gfx.line(x, y, z, x - dx * 0.8, y - dy * 0.8, z - dz * 0.8, 0.035 * al, 0.0, 0xFFFFFFFF, al, al);
      }

      for (double[] s : WAVES) {
         double age = Math.min(1.0, (now - s[3]) / 700.0);
         float al = (float)(1.0 - age);
         double e = 1.0 - (1.0 - age) * (1.0 - age);
         int col = Gfx.color("shockwave", age);
         Gfx.ring(s[0] - cam.x, s[1] - cam.y, s[2] - cam.z, 0.3 + e * 2.4 * s[4], 0.3 * al + 0.05, col, al);
         Gfx.ring(s[0] - cam.x, s[1] - cam.y, s[2] - cam.z, 0.2 + e * 1.5 * s[4], 0.06, 0xFFFFFFFF, al * 0.8F);
      }
   }

   private static void falling(double px, double py, double pz, double t, int n) {
      for (int i = 0; i < n; i++) {
         double life = (t * (0.08 + Gfx.rnd(i, 31) * 0.07) + Gfx.rnd(i, 32)) % 1.0;
         double a = Gfx.rnd(i, 33) * 6.283;
         double r = 1.0 + Gfx.rnd(i, 34) * 11.0;
         double x = px + Math.cos(a) * r + Math.sin(t * 1.1 + i) * 0.5 + life * 1.5;
         double y = py + 6.0 - life * 6.5;
         double z = pz + Math.sin(a) * r + Math.cos(t * 0.9 + i) * 0.5;
         double spin = t * 2.0 + i;
         double sx = Math.cos(spin) * 0.09;
         double sz = Math.sin(spin) * 0.09;
         double sy = Math.sin(spin * 1.3) * 0.05;
         float al = (float)Math.min(1.0, Math.sin(Math.PI * life) * 3.0) * 0.85F;
         int col = Config.setting("sakura", "color") == 0 ? 0xFFFF9CC8 : Gfx.color("sakura", Gfx.rnd(i, 35));
         Gfx.quad(x - sx, y, z - sz, col, al, x + sz * 0.6, y + sy, z - sx * 0.6, col, al * 0.7F,
               x + sx, y, z + sz, col, al, x - sz * 0.6, y - sy, z + sx * 0.6, col, al * 0.7F);
      }
   }

   /** Экранные эффекты, рисуются под HUD. */
   static void hud(DrawContext ctx, MinecraftClient mc, int sw, int sh) {
      long now = System.currentTimeMillis();
      ClientPlayerEntity p = mc.player;
      if (Config.get("vignette")) {
         int max = Config.setting("vignette", "power");
         float pulse = 0.85F + 0.15F * (float)Math.sin(now / 900.0);
         int rgb = Config.accent() & 0xFFFFFF;
         int bands = 14;

         for (int i = 0; i < bands; i++) {
            float f = 1.0F - (float)i / bands;
            int col = (int)(max * 1.6F * f * f * pulse) << 24 | rgb;
            int in = i * 3;
            ctx.fill(in, in, sw - in, in + 3, col);
            ctx.fill(in, sh - in - 3, sw - in, sh - in, col);
            ctx.fill(in, in + 3, in + 3, sh - in - 3, col);
            ctx.fill(sw - in - 3, in + 3, sw - in, sh - in - 3, col);
         }
      }

      speedFade += ((Config.get("speedlines") && p.isSprinting() ? 1.0F : 0.0F) - speedFade) * 0.08F;
      if (speedFade > 0.02F) {
         double cx = sw / 2.0;
         double cy = sh / 2.0;
         double edge = Math.sqrt(cx * cx + cy * cy);

         for (int i = 0; i < 46; i++) {
            double life = (now / 420.0 + Gfx.rnd(i, 81)) % 1.0;
            double a = Gfx.rnd(i + (int)(now / 420.0 + Gfx.rnd(i, 81)) * 46, 82) * 6.283;
            double start = edge * (0.55 + 0.35 * life);
            int len = (int)(edge * 0.16);
            ctx.getMatrices().push();
            ctx.getMatrices().translate((float)cx, (float)cy, 0.0F);
            ctx.getMatrices().multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotation((float)a));
            int al = (int)(110.0 * speedFade * Math.sin(Math.PI * life));
            ctx.fill((int)start, 0, (int)start + len, 1, al << 24 | 0xFFFFFF);
            ctx.getMatrices().pop();
         }
      }

      barsFade += ((Config.get("cinebars") ? 1.0F : 0.0F) - barsFade) * 0.1F;
      if (barsFade > 0.01F) {
         int h = Math.round(sh * Config.setting("cinebars", "size") / 100.0F * barsFade);
         ctx.fill(0, 0, sw, h, 0xFF000000);
         ctx.fill(0, sh - h, sw, sh, 0xFF000000);
      }

      long age = now - hitAt;
      if (Config.get("hitmarker") && age < 260L) {
         float al = 1.0F - age / 260.0F;
         int col = (int)(255.0F * al) << 24 | Gfx.color("hitmarker", 0.0) & 0xFFFFFF;
         int off = 4 + (int)(age / 60L);

         for (int k = 0; k < 4; k++) {
            int x = sw / 2 + off + k;
            int y = sh / 2 + off + k;
            int mx = sw / 2 - off - k;
            int my = sh / 2 - off - k;
            ctx.fill(x, y, x + 1, y + 1, col);
            ctx.fill(mx, y, mx + 1, y + 1, col);
            ctx.fill(x, my, x + 1, my + 1, col);
            ctx.fill(mx, my, mx + 1, my + 1, col);
         }
      }
   }
}
