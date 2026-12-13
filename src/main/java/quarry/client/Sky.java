package quarry.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

/** Небесные эффекты: галактика, закатный градиент, падающие звёзды, метеоры. Вызывается из Extras. */
@Environment(EnvType.CLIENT)
final class Sky {
   static void render(MinecraftClient mc, float pt, double t) {
      boolean sky = Config.get("skyfx");
      boolean meteors = Config.get("meteors");
      if (!sky && !meteors || !mc.world.getDimension().hasSkyLight()) {
         return;
      }

      double night = Math.max(0.0, Math.min(1.0, (-Math.cos(mc.world.getSkyAngle(pt) * Math.PI * 2.0) - 0.02) * 3.5));
      double clear = 1.0 - mc.world.getRainGradient(pt) * 0.85;
      double view = mc.options.getClampedViewDistance() * 16;
      double r = Math.max(40.0, Math.min(110.0, view * 0.55));

      if (sky) {
         double base = Config.setting("skyfx", "night") == 1 ? night : Math.max(night, 0.45);
         float k = (float)(base * clear * Config.setting("skyfx", "intensity") / 100.0);
         if (k > 0.01F) {
            int style = Config.setting("skyfx", "style");
            if (style == 0) {
               galaxy(r, t, k);
            } else if (style == 1) {
               gradient(r, t, k);
            } else {
               stars(r, t, k, 220);
               streaks(r, t, k, 5, 0.22, 0xFFFFFFFF, 0xFF9FD0FF, 0.35);
            }
         }
      }

      if (meteors) {
         float k = (float)(Math.max(night, 0.5) * clear);
         if (k > 0.01F) {
            streaks(r, t, k, Config.setting("meteors", "count"), 0.38, Gfx.color("meteors", 0.0), Gfx.color("meteors", 1.0), 1.0);
         }
      }
   }

   private static double[] dir(double az, double el, double r) {
      return new double[]{Math.cos(az) * Math.cos(el) * r, Math.sin(el) * r, Math.sin(az) * Math.cos(el) * r};
   }

   private static void stars(double r, double t, float k, int n) {
      for (int i = 0; i < n; i++) {
         double[] p = dir(Gfx.rnd(i, 11) * 6.283 + t * 0.004, Math.asin(0.12 + 0.88 * Gfx.rnd(i, 12)), r);
         float tw = (float)(0.55 + 0.45 * Math.sin(t * (1.0 + 3.0 * Gfx.rnd(i, 13)) + i));
         double size = r * (0.0022 + 0.0045 * Math.pow(Gfx.rnd(i, 14), 3.0));
         Gfx.glow(p[0], p[1], p[2], size, 0xFFFFFFFF, k * tw);
      }
   }

   private static void galaxy(double r, double t, float k) {
      stars(r, t, k, 320);

      // млечный путь: наклонённый большой круг из мягких облаков
      for (int i = 0; i < 150; i++) {
         double a = i / 150.0 * 6.283 + t * 0.006;
         double spread = (Gfx.rnd(i, 21) - 0.5) * 0.34;
         double el = Math.asin(Math.max(-1.0, Math.min(1.0, Math.sin(a) * 0.82 + spread)));
         if (el < 0.12) {
            continue;
         }

         double[] p = dir(a * 0.9 + Gfx.rnd(i, 22) * 0.2 + Math.cos(a) * 0.5, el, r);
         double u = Gfx.rnd(i, 23);
         int col = u < 0.4 ? 0xFF7B3CFF : u < 0.75 ? 0xFF2D7BFF : 0xFFFF4FB0;
         float breathe = (float)(0.8 + 0.2 * Math.sin(t * 0.5 + i));
         Gfx.glow(p[0], p[1], p[2], r * (0.07 + 0.1 * Gfx.rnd(i, 24)), col, 0.13F * k * breathe);
         Gfx.glow(p[0], p[1], p[2], r * 0.004, 0xFFEAF2FF, 0.8F * k);
      }
   }

   private static void gradient(double r, double t, float k) {
      int cols = 48;
      double[] els = new double[]{0.04, 0.16, 0.32, 0.55, 0.85, 1.2};
      float[] alpha = new float[]{0.0F, 0.42F, 0.26F, 0.15F, 0.07F, 0.0F};

      for (int i = 0; i < cols; i++) {
         double a0 = i * 6.283185307 / cols;
         double a1 = (i + 1) * 6.283185307 / cols;
         float m0 = (float)(0.5 + 0.5 * Math.sin(a0 * 2.0 + t * 0.15));
         float m1 = (float)(0.5 + 0.5 * Math.sin(a1 * 2.0 + t * 0.15));

         for (int j = 0; j < els.length - 1; j++) {
            double[] p0 = dir(a0, els[j], r);
            double[] p1 = dir(a1, els[j], r);
            double[] p2 = dir(a1, els[j + 1], r);
            double[] p3 = dir(a0, els[j + 1], r);
            float v0 = j / 5.0F;
            float v1 = (j + 1) / 5.0F;
            int c00 = Ui.lerp(Ui.lerp(0xFFFF7A2F, 0xFFFF3D7F, m0), 0xFF5B2BFF, v0);
            int c10 = Ui.lerp(Ui.lerp(0xFFFF7A2F, 0xFFFF3D7F, m1), 0xFF5B2BFF, v0);
            int c11 = Ui.lerp(Ui.lerp(0xFFFF7A2F, 0xFFFF3D7F, m1), 0xFF5B2BFF, v1);
            int c01 = Ui.lerp(Ui.lerp(0xFFFF7A2F, 0xFFFF3D7F, m0), 0xFF5B2BFF, v1);
            Gfx.quad(p0[0], p0[1], p0[2], c00, alpha[j] * k, p1[0], p1[1], p1[2], c10, alpha[j] * k,
                  p2[0], p2[1], p2[2], c11, alpha[j + 1] * k, p3[0], p3[1], p3[2], c01, alpha[j + 1] * k);
         }
      }
   }

   /** Падающие звёзды и метеоры: каждый слот времени даёт новую траекторию. */
   private static void streaks(double r, double t, float k, int count, double len, int head, int tail, double fat) {
      for (int i = 0; i < count; i++) {
         double period = 1.8 + Gfx.rnd(i, 31) * 2.4;
         double shifted = t + Gfx.rnd(i, 32) * period;
         int slot = (int)(shifted / period) * 31 + i;
         double life = shifted % period / period;
         double az = Gfx.rnd(slot, 33) * 6.283;
         double el = 0.45 + Gfx.rnd(slot, 34) * 0.8;
         double daz = (Gfx.rnd(slot, 35) - 0.5) * 1.4;
         double del = -0.35 - Gfx.rnd(slot, 36) * 0.3;
         float a = (float)Math.sin(Math.PI * life) * k;
         double[] prev = dir(az + daz * life, el + del * life, r);
         Gfx.glow(prev[0], prev[1], prev[2], r * 0.018 * fat, head, a);
         Gfx.glow(prev[0], prev[1], prev[2], r * 0.005 * fat, 0xFFFFFFFF, a);

         for (int s = 1; s <= 10; s++) {
            double back = life - len * s / 10.0;
            double[] p = dir(az + daz * back, el + del * back, r);
            float f0 = 1.0F - (s - 1) / 10.0F;
            float f1 = 1.0F - s / 10.0F;
            Gfx.line(prev[0], prev[1], prev[2], p[0], p[1], p[2], r * 0.007 * fat * f0, r * 0.007 * fat * f1,
                  Ui.lerp(head, tail, s / 10.0F), a * f0, a * f1);
            prev = p;
         }
      }
   }
}
