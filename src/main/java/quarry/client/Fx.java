package quarry.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.util.hit.HitResult.Type;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class Fx {
   private static final List<Fx.Flash> FLASHES = new ArrayList<>();
   private static final List<double[]> KILLS = new ArrayList<>();
   private static final List<double[]> SPARKS = new ArrayList<>();
   private static final List<double[]> HITS = new ArrayList<>();
   public static int streak = 0;
   private static LivingEntity tracked;
   private static double kx;
   private static double ky;
   private static double kz;
   private static double kh = 1.8;
   public static int kills = 0;
   private static final List<Fx.Item> ITEMS = new ArrayList<>();
   private static final ArrayDeque<double[]> TRAIL = new ArrayDeque<>();
   private static final List<double[]> CIRCLES = new ArrayList<>();
   private static double RX;
   private static double RZ;
   private static double UX;
   private static double UY;
   private static double UZ;
   private static boolean wasGround = true;

   public static void init() {
      // TODO 1.21.11: вернуть рендер в мире
   }

   private static int trailType() {
      return Config.setting("trail", "type") % 3;
   }

   public static int tintFor(double x, double y, double z) {
      if (FLASHES.isEmpty()) {
         return 0;
      } else {
         long now = System.currentTimeMillis();
         int dur = Config.setting("hitcolor", "duration");

         for (Fx.Flash f : FLASHES) {
            LivingEntity e = f.e();
            double dx = e.getX() - x;
            double dy = e.getY() - y;
            double dz = e.getZ() - z;
            if (!(dx * dx + dz * dz > 1.0) && !(Math.abs(dy) > 1.5)) {
               float age = (float)(now - f.at()) / (float)dur;
               if (!(age >= 1.0F)) {
                  float s = (float)Math.pow((double)(1.0F - age), 1.2) * (float)Config.setting("hitcolor", "strength") / 100.0F;
                  int cm = Config.setting("hitcolor", "color");
                  int c = cm == 0 ? -53200 : (cm == 1 ? Config.accent() : (cm == 2 ? -1 : hsv((float)((double)(now % 2000L) / 2000.0), 0.7F, 1.0F)));
                  return Ui.lerp(-1, 0xFF000000 | c & 16777215, Math.min(1.0F, s * 1.4F));
               }
            }
         }

         return 0;
      }
   }

   public static int hsv(float h, float s, float v) {
      float hh = (h - (float)Math.floor((double)h)) * 6.0F;
      int i = (int)Math.floor((double)hh);
      float f = hh - (float)i;
      float p = v * (1.0F - s);
      float q = v * (1.0F - f * s);
      float t = v * (1.0F - (1.0F - f) * s);
      float r;
      float g;
      float b;
      switch (i % 6) {
         case 0:
            r = v;
            g = t;
            b = p;
            break;
         case 1:
            r = q;
            g = v;
            b = p;
            break;
         case 2:
            r = p;
            g = v;
            b = t;
            break;
         case 3:
            r = p;
            g = q;
            b = v;
            break;
         case 4:
            r = t;
            g = p;
            b = v;
            break;
         default:
            r = v;
            g = p;
            b = q;
      }

      return 0xFF000000 | (int)(r * 255.0F) << 16 | (int)(g * 255.0F) << 8 | (int)(b * 255.0F);
   }

   public static void killTick(MinecraftClient mc) {
      if (mc.world != null && mc.player != null) {
         if (tracked != null) {
            if (!tracked.isAlive()) {
               if (System.currentTimeMillis() - Combat.hitMs() < 3500L) {
                  kill(mc);
               }

               tracked = null;
            } else {
               kx = tracked.getX();
               ky = tracked.getY();
               kz = tracked.getZ();
               kh = (double)tracked.getHeight();
            }
         }

         LivingEntity t = Combat.target;
         if (t != null && t.isAlive()) {
            tracked = t;
         }

         long nowT = System.currentTimeMillis();
         int durT = Config.setting("hitcolor", "duration") + 100;
         FLASHES.removeIf(fl -> nowT - fl.at() > (long)durT || !fl.e().isAlive());
      } else {
         tracked = null;
      }
   }

   private static void kill(MinecraftClient mc) {
      kills++;
      streak++;
      Extras.onKill(kx, ky + kh * 0.5, kz);
      if (Config.get("killfx")) {
         if (Config.setting("killfx", "style") < 3) {
            KILLS.add(new double[]{kx, ky + kh * 0.5, kz, (double)System.currentTimeMillis(), (double)Config.setting("killfx", "style")});
         }

         if (KILLS.size() > 4) {
            KILLS.remove(0);
         }

         if (Config.setting("killfx", "sound") == 1) {
            mc.getSoundManager().play(PositionedSoundInstance.master(net.minecraft.sound.SoundEvent.of(net.minecraft.util.Identifier.of("minecraft", "entity.player.attack.crit")), 1.7F, 0.5F));
         }
      }
   }

   public static void hitBurst(LivingEntity e) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (Config.get("hit_fx") && mc.world != null) {
         double r1 = mc.world.getRandom().nextDouble() - 0.5;
         double r2 = mc.world.getRandom().nextDouble();
         double r3 = mc.world.getRandom().nextDouble() - 0.5;
         HITS.add(
            new double[]{
               e.getX() + r1 * (double)e.getWidth() * 0.6,
               e.getY() + (double)e.getHeight() * (0.45 + 0.25 * r2),
               e.getZ() + r3 * (double)e.getWidth() * 0.6,
               (double)System.currentTimeMillis(),
               (double)(Config.setting("hit_fx", "type") % 3),
               (double)Config.setting("hit_fx", "count"),
               r2
            }
         );
         if (HITS.size() > 10) {
            HITS.remove(0);
         }
      }
   }

   private static int hitCol(int mode, double u, double time) {
      if (mode == 1) {
         return hsv((float)(u + time * 0.2), 0.6F, 1.0F);
      } else if (mode == 2) {
         return -1;
      } else {
         return mode == 3 ? -46261 : Ui.lerp(Config.accent(), Config.accent2(), (float)u);
      }
   }

   public static void hitFlash(LivingEntity e) {
      if (Config.get("hitcolor")) {
         FLASHES.add(new Fx.Flash(e, System.currentTimeMillis()));
         if (FLASHES.size() > 6) {
            FLASHES.remove(0);
         }
      }
   }

   private static int forced = -1;

   private static int mix(int mode, double u, double time) {
      if (forced >= 0) {
         return forced;
      }

      return mode == 1
         ? hsv((float)(u + time * 0.15), 0.6F, 1.0F)
         : Ui.lerp(Config.accent(), Config.accent2(), (float)(0.5 + 0.5 * Math.sin(u * 12.566 + time * 2.0)));
   }

   public static void tick(MinecraftClient mc) {
      ClientPlayerEntity p = mc.player;
      if (p != null && mc.world != null) {
         boolean ground = p.isOnGround();
         if (Config.get("jumpcircles") && wasGround && !ground && p.getVelocity().y > 0.2 && !p.isTouchingWater()) {
            CIRCLES.add(new double[]{p.getX(), p.getY() + 0.03, p.getZ(), (double)System.currentTimeMillis()});
            if (CIRCLES.size() > 8) {
               CIRCLES.remove(0);
            }
         }

         wasGround = ground;
         if (Config.get("trail") && trailType() < 2) {
            double[] last = TRAIL.peekLast();
            boolean moved = last == null
               || (p.getX() - last[0]) * (p.getX() - last[0])
                     + (p.getY() - last[1]) * (p.getY() - last[1])
                     + (p.getZ() - last[2]) * (p.getZ() - last[2])
                  > 4.0E-4;
            if (moved) {
               TRAIL.addLast(new double[]{p.getX(), p.getY(), p.getZ()});
            } else if (!TRAIL.isEmpty()) {
               TRAIL.pollFirst();
            }

            int max = Config.setting("trail", "length");

            while (TRAIL.size() > max) {
               TRAIL.pollFirst();
            }
         } else {
            TRAIL.clear();
         }

         if (Config.get("trail") && trailType() == 2 && !mc.options.getPerspective().isFirstPerson() && p.getVelocity().horizontalLengthSquared() > 4.0E-4) {
            int n = Config.setting("trail", "density");
            long now = System.currentTimeMillis();

            for (int i = 0; i < n; i++) {
               double r1 = mc.world.getRandom().nextDouble();
               double r2 = mc.world.getRandom().nextDouble();
               double r3 = mc.world.getRandom().nextDouble();
               double r4 = mc.world.getRandom().nextDouble();
               double r5 = mc.world.getRandom().nextDouble();
               SPARKS.add(
                  new double[]{
                     p.getX() + (r1 - 0.5) * 0.7,
                     p.getY() + 0.05 + r2 * 1.7,
                     p.getZ() + (r3 - 0.5) * 0.7,
                     (r4 - 0.5) * 0.4,
                     0.25 + r5 * 0.5,
                     (r1 - 0.5) * 0.4,
                     (double)now,
                     r3
                  }
               );
            }

            while (SPARKS.size() > 220) {
               SPARKS.remove(0);
            }
         } else if (!SPARKS.isEmpty() && !Config.get("trail")) {
            SPARKS.clear();
         }
      } else {
         TRAIL.clear();
         CIRCLES.clear();
      }
   }


   private static void ribbon(MinecraftClient mc, Vec3d cam, float pt, double time) {
      int mode = trailType() == 1 ? 1 : 0;
      List<double[]> pts = new ArrayList<>(TRAIL);
      pts.add(
         new double[]{
            MathHelper.lerp((double)pt, mc.player.prevX, mc.player.getX()),
            MathHelper.lerp((double)pt, mc.player.prevY, mc.player.getY()),
            MathHelper.lerp((double)pt, mc.player.prevZ, mc.player.getZ())
         }
      );
      int n = pts.size() - 1;
      if (n >= 1) {
         int steps = 3;

         for (int i = 0; i < n; i++) {
            double[] a = pts.get(i);
            double[] b = pts.get(i + 1);

            for (int s = 0; s < steps; s++) {
               double u = (double)s / (double)steps;
               double f = 1.0 - ((double)i + u + 1.0) / (double)n;
               f = Math.max(0.0, Math.min(1.0, f));
               double x = a[0] + (b[0] - a[0]) * u - cam.x;
               double y = a[1] + (b[1] - a[1]) * u + 0.12 - cam.y;
               double z = a[2] + (b[2] - a[2]) * u - cam.z;
               int col = mode == 1 ? hsv((float)(f * 0.8 + time * 0.12), 0.62F, 1.0F) : Ui.lerp(Config.accent(), Config.accent2(), (float)f);
               disc(x, y, z, 0.17 - 0.14 * f, col, (float)(Math.pow(1.0 - f, 1.1) * 0.8));
            }
         }
      }
   }

   private static void v(VertexConsumer vc, Matrix4f m, double x, double y, double z, int rgb, int a) {
      vc.vertex(m, (float)x, (float)y, (float)z).color(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, a);
   }

   private static void quad(
      VertexConsumer vc,
      Matrix4f m,
      double x0,
      double y0,
      double z0,
      double x1,
      double y1,
      double z1,
      double x2,
      double y2,
      double z2,
      double x3,
      double y3,
      double z3,
      int c0,
      int c1,
      int c2,
      int c3,
      int a0,
      int a1,
      int a2,
      int a3
   ) {
      v(vc, m, x0, y0, z0, c0, a0);
      v(vc, m, x1, y1, z1, c1, a1);
      v(vc, m, x2, y2, z2, c2, a2);
      v(vc, m, x3, y3, z3, c3, a3);
      v(vc, m, x3, y3, z3, c3, a3);
      v(vc, m, x2, y2, z2, c2, a2);
      v(vc, m, x1, y1, z1, c1, a1);
      v(vc, m, x0, y0, z0, c0, a0);
   }

   private static void disc(double x, double y, double z, double rad, int rgb, float alpha) {
      if (!(alpha < 0.004F) && !(rad <= 0.0)) {
         int a = Math.round(Math.min(1.0F, alpha) * 255.0F);
         ITEMS.add(new Fx.Item(x * x + y * y + z * z, (vc, m) -> {
            double[] px = new double[8];
            double[] py = new double[8];
            double[] pz = new double[8];

            for (int k = 0; k < 8; k++) {
               double ang = (double)k * Math.PI / 4.0;
               double cs = Math.cos(ang) * rad;
               double sn = Math.sin(ang) * rad;
               px[k] = x + RX * cs + UX * sn;
               py[k] = y + UY * sn;
               pz[k] = z + RZ * cs + UZ * sn;
            }

            for (int i = 0; i < 4; i++) {
               int i0 = 2 * i;
               int i1 = 2 * i + 1;
               int i2 = (2 * i + 2) % 8;
               quad(vc, m, x, y, z, px[i0], py[i0], pz[i0], px[i1], py[i1], pz[i1], px[i2], py[i2], pz[i2], rgb, rgb, rgb, rgb, a, 0, 0, 0);
            }
         }));
      }
   }

   private static void circle(double x, double y, double z, double rad, double half, float alpha, int mode, double time) {
      if (!(alpha < 0.004F)) {
         int a = Math.round(Math.min(1.0F, alpha) * 255.0F);
         ITEMS.add(
            new Fx.Item(
               x * x + y * y + z * z,
               (vc, m) -> {
                  int n = 56;

                  for (int k = 0; k < n; k++) {
                     double u0 = (double)k / (double)n;
                     double u1 = (double)(k + 1) / (double)n;
                     double a0 = u0 * 2.0 * Math.PI;
                     double a1 = u1 * 2.0 * Math.PI;
                     double c0 = Math.cos(a0);
                     double s0 = Math.sin(a0);
                     double c1 = Math.cos(a1);
                     double s1 = Math.sin(a1);
                     int k0 = mix(mode, u0, time);
                     int k1 = mix(mode, u1, time);
                     double ri = rad - half;
                     double ro = rad + half;
                     quad(
                        vc,
                        m,
                        x + c0 * ri,
                        y,
                        z + s0 * ri,
                        x + c0 * rad,
                        y,
                        z + s0 * rad,
                        x + c1 * rad,
                        y,
                        z + s1 * rad,
                        x + c1 * ri,
                        y,
                        z + s1 * ri,
                        k0,
                        k0,
                        k1,
                        k1,
                        0,
                        a,
                        a,
                        0
                     );
                     quad(
                        vc,
                        m,
                        x + c0 * rad,
                        y,
                        z + s0 * rad,
                        x + c0 * ro,
                        y,
                        z + s0 * ro,
                        x + c1 * ro,
                        y,
                        z + s1 * ro,
                        x + c1 * rad,
                        y,
                        z + s1 * rad,
                        k0,
                        k0,
                        k1,
                        k1,
                        a,
                        0,
                        0,
                        a
                     );
                     double vh = half * 1.4;
                     quad(
                        vc,
                        m,
                        x + c0 * rad,
                        y,
                        z + s0 * rad,
                        x + c0 * rad,
                        y + vh,
                        z + s0 * rad,
                        x + c1 * rad,
                        y + vh,
                        z + s1 * rad,
                        x + c1 * rad,
                        y,
                        z + s1 * rad,
                        k0,
                        k0,
                        k1,
                        k1,
                        a,
                        0,
                        0,
                        a
                     );
                  }
               }
            )
         );
      }
   }

   private static void fillBox(Box b, int rgb, int a) {
      double cx = (b.minX + b.maxX) / 2.0;
      double cy = (b.minY + b.maxY) / 2.0;
      double cz = (b.minZ + b.maxZ) / 2.0;
      ITEMS.add(new Fx.Item(cx * cx + cy * cy + cz * cz, (vc, m) -> {
         double x0 = b.minX;
         double y0 = b.minY;
         double z0 = b.minZ;
         double x1 = b.maxX;
         double y1 = b.maxY;
         double z1 = b.maxZ;
         quad(vc, m, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, rgb, rgb, rgb, rgb, a, a, a, a);
         quad(vc, m, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, rgb, rgb, rgb, rgb, a, a, a, a);
         quad(vc, m, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, rgb, rgb, rgb, rgb, a, a, a, a);
         quad(vc, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, rgb, rgb, rgb, rgb, a, a, a, a);
         quad(vc, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, rgb, rgb, rgb, rgb, a, a, a, a);
         quad(vc, m, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, rgb, rgb, rgb, rgb, a, a, a, a);
      }));
   }

   @Environment(EnvType.CLIENT)
   private interface Emit {
      void run(VertexConsumer var1, Matrix4f var2);
   }

   @Environment(EnvType.CLIENT)
   private static record Flash(LivingEntity e, long at) {
   }

   @Environment(EnvType.CLIENT)
   private static record Item(double dist, Fx.Emit e) {
   }
}
