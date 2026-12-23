package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventJump;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.preview.ModulePreview;
import radatiz.arwik.module.api.preview.PreviewContext;
import radatiz.arwik.module.api.preview.PreviewSettings;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Jump Cube",
   desc = "Кубики вокруг игрока - прыгают и крутятся",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class JumpCube extends Module implements ModulePreview {
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -16711681).setVisible(() -> this.typeColor.is("Свой"));
   public SliderSetting count = new SliderSetting(this, "Кубиков", 3.0F, 1.0F, 10.0F, 1.0F);
   public SliderSetting size = new SliderSetting(this, "Размер", 0.18F, 0.05F, 0.4F, 0.01F);
   public final PreviewSettings previewSettings = PreviewSettings.none(this);
   public static final int RES_PX = 16;
   public static final long LIFETIME_MS = 2000L;
   public static final double SPAWN_MIN_DST = 0.6;
   public static final double SPAWN_MAX_DST = 2.6;
   public static final double MAX_OWNER_DIST = 6.0;
   public static final long RANGE_FADE_MS = 400L;
   public static final int[] JUMP_YAWS = new int[]{0, 90, 180, 270};
   public final Random random = new Random();
   public final List<JumpCube.Cube> cubes = new ArrayList<>();
   public final List<JumpCube.Cube> visible = new ArrayList<>();
   public final BufferAllocator allocator = new BufferAllocator(65536);
   public static final Identifier GLOW_TEX_BIG = Identifier.of("client", "textures/visuals/particles_1.png");
   public static final Identifier GLOW_TEX_SMALL = Identifier.of("client", "textures/visuals/particles_2.png");
   public static final RenderPipeline FILL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "jump_cube_fill"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer FILL_LAYER = RenderLayer.of("jump_cube_fill", RenderSetup.builder(FILL_PIPELINE).expectedBufferSize(8192).build());
   public static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "jump_cube_lines"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer LINE_LAYER = RenderLayer.of("jump_cube_lines", RenderSetup.builder(LINE_PIPELINE).expectedBufferSize(4096).build());
   public static final RenderPipeline GLOW_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "jump_cube_glow"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer GLOW_LAYER_BIG = RenderLayer.of(
      "jump_cube_glow_big", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEX_BIG).translucent().expectedBufferSize(4096).build()
   );
   public static final RenderLayer GLOW_LAYER_SMALL = RenderLayer.of(
      "jump_cube_glow_small", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEX_SMALL).translucent().expectedBufferSize(4096).build()
   );

   @Override
   public void onDisable() {
      this.cubes.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.cubes.clear();
   }

   @EventHandler
   public void onJump(EventJump e) {
      for (JumpCube.Cube c : this.cubes) {
         c.tryStartJump();
      }
   }

   @Override
   public PreviewSettings previewSettings() {
      return this.previewSettings;
   }

   @Override
   public void previewSpawn(PreviewContext ctx) {
   }

   @Override
   public void previewTick(PreviewContext ctx) {
      for (JumpCube.Cube c : this.cubes) {
         c.tryStartJump();
      }
   }

   @Override
   public void previewStop() {
      this.cubes.clear();
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         Vec3d playerPos = mc.player.getEntityPos();
         List<BlockPos> candidates = this.nWjrsImPAGZN(playerPos, 0.6, 2.6, 3);
         int toSpawn = this.count.getValue().intValue();

         for (int i = 0; i < toSpawn && !candidates.isEmpty(); i++) {
            int idx = this.random.nextInt(candidates.size());
            Vec3d sp = this.tZQzFz(candidates.get(idx), playerPos);
            if (sp != null) {
               this.cubes.add(new JumpCube.Cube(sp));
            }
         }

         this.cubes.forEach(JumpCube.Cube::updateLogic);
         this.cubes.removeIf(JumpCube.Cube::isDead);
      }
   }

   @EventHandler
   public void onRender(EventRender3D e) {
      if (mc.player != null && mc.world != null && !this.cubes.isEmpty()) {
         float pt = e.getTickDelta();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         MatrixStack pose = e.getMatrixStack();
         float s = this.size.getValue();
         int base = this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
         int cr = base >> 16 & 0xFF;
         int cg = base >> 8 & 0xFF;
         int cb = base & 0xFF;
         this.visible.clear();

         for (JumpCube.Cube c : this.cubes) {
            if (!c.isDead()) {
               float alpha = c.getAlpha();
               if (!(alpha < 0.01F)) {
                  double wx = c.spawnPos.x - cam.x;
                  double wy = c.spawnPos.y + c.getJumpYOffset(pt) - cam.y;
                  double wz = c.spawnPos.z - cam.z;
                  pose.push();
                  pose.translate(wx, wy, wz);
                  if (c.jumpTicksMax > 0) {
                     float tLerped = MathHelper.lerp(pt, c.prevJumpTicks, c.jumpTicks);
                     float phase = 1.0F - tLerped / c.jumpTicksMax;
                     pose.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(c.jumpYaw));
                     pose.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F * phase));
                  }

                  pose.scale(alpha, alpha, alpha);
                  c.cubeMatrix.set(pose.peek().getPositionMatrix());
                  pose.pop();
                  pose.push();
                  pose.translate(wx, wy, wz);
                  pose.multiply(mc.gameRenderer.getCamera().getRotation());
                  pose.scale(alpha, alpha, alpha);
                  c.glowMatrix.set(pose.peek().getPositionMatrix());
                  pose.pop();
                  c.cachedAlpha = alpha;
                  this.visible.add(c);
               }
            }
         }

         if (!this.visible.isEmpty()) {
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            VertexConsumer buf = immediate.getBuffer(FILL_LAYER);

            for (JumpCube.Cube cx : this.visible) {
               int fa = (int)(cx.cachedAlpha * 0.2F * 255.0F);
               if (fa > 0) {
                  w82jBHLMXcr1(buf, cx.cubeMatrix, s, cr, cg, cb, fa);
               }
            }

            buf = immediate.getBuffer(LINE_LAYER);

            for (JumpCube.Cube cxx : this.visible) {
               int ea = (int)(cxx.cachedAlpha * 255.0F);
               if (ea > 0) {
                  YCQR6M3zivpl(buf, cxx.cubeMatrix, s, cr, cg, cb, ea);
               }
            }

            buf = immediate.getBuffer(GLOW_LAYER_BIG);

            for (JumpCube.Cube cxxx : this.visible) {
               lStI2jwvZ(buf, cxxx.glowMatrix, cr, cg, cb, (int)(35.0F * cxxx.cachedAlpha), s * 5.5F);
            }

            buf = immediate.getBuffer(GLOW_LAYER_SMALL);

            for (JumpCube.Cube cxxx : this.visible) {
               lStI2jwvZ(buf, cxxx.glowMatrix, cr, cg, cb, (int)(40.0F * cxxx.cachedAlpha), s * 1.8F);
            }

            immediate.draw();
         }
      }
   }

   public List<BlockPos> nWjrsImPAGZN(Vec3d center, double minDst, double maxDst, int offsetDown) {
      List<BlockPos> result = new ArrayList<>();
      if (mc.world == null) {
         return result;
      } else {
         double xE = center.x;
         double yE = center.y + 1.0;
         double zE = center.z;

         for (double x = xE - maxDst; x < xE + maxDst; x++) {
            for (double z = zE - maxDst; z < zE + maxDst; z++) {
               for (double y = yE - offsetDown; y < yE; y++) {
                  BlockPos pos = BlockPos.ofFloored(x, y, z);
                  if (this.zBwt5EYNOv(pos) && !result.contains(pos)) {
                     result.add(pos);
                  }
               }
            }
         }

         return result;
      }
   }

   public boolean zBwt5EYNOv(BlockPos pos) {
      if (mc.world == null) {
         return false;
      } else if (!mc.world.isAir(pos)) {
         return false;
      } else {
         return mc.world.isAir(pos.down()) ? false : mc.world.getOtherEntities(null, new Box(pos)).isEmpty();
      }
   }

   public Vec3d tZQzFz(BlockPos pos, Vec3d playerPos) {
      double resOff = 0.0625;
      double half = resOff / 2.0;

      for (int att = 64; att > 0; att--) {
         Vec3d v = new Vec3d(pos.getX() + this.random.nextDouble(), pos.getY() + this.random.nextDouble(), pos.getZ() + this.random.nextDouble());
         double dst = v.distanceTo(playerPos);
         if (dst >= 0.6 && dst <= 2.6) {
            double sx = Math.floor(v.x * 16.0) / 16.0 + half;
            double sy = Math.floor(v.y) + half - resOff;
            double sz = Math.floor(v.z * 16.0) / 16.0 + half;
            return new Vec3d(sx, sy, sz);
         }
      }

      return null;
   }

   public static void w82jBHLMXcr1(VertexConsumer b, Matrix4f m, float s, int r, int g, int bl, int a) {
      float h = s / 2.0F;
      b.vertex(m, -h, -h, -h).color(r, g, bl, a);
      b.vertex(m, h, -h, -h).color(r, g, bl, a);
      b.vertex(m, h, -h, h).color(r, g, bl, a);
      b.vertex(m, -h, -h, h).color(r, g, bl, a);
      b.vertex(m, -h, h, -h).color(r, g, bl, a);
      b.vertex(m, h, h, -h).color(r, g, bl, a);
      b.vertex(m, h, h, h).color(r, g, bl, a);
      b.vertex(m, -h, h, h).color(r, g, bl, a);
      b.vertex(m, -h, -h, -h).color(r, g, bl, a);
      b.vertex(m, h, -h, -h).color(r, g, bl, a);
      b.vertex(m, h, h, -h).color(r, g, bl, a);
      b.vertex(m, -h, h, -h).color(r, g, bl, a);
      b.vertex(m, -h, -h, h).color(r, g, bl, a);
      b.vertex(m, h, -h, h).color(r, g, bl, a);
      b.vertex(m, h, h, h).color(r, g, bl, a);
      b.vertex(m, -h, h, h).color(r, g, bl, a);
      b.vertex(m, -h, -h, -h).color(r, g, bl, a);
      b.vertex(m, -h, -h, h).color(r, g, bl, a);
      b.vertex(m, -h, h, h).color(r, g, bl, a);
      b.vertex(m, -h, h, -h).color(r, g, bl, a);
      b.vertex(m, h, -h, -h).color(r, g, bl, a);
      b.vertex(m, h, -h, h).color(r, g, bl, a);
      b.vertex(m, h, h, h).color(r, g, bl, a);
      b.vertex(m, h, h, -h).color(r, g, bl, a);
   }

   public static void YCQR6M3zivpl(VertexConsumer b, Matrix4f m, float s, int r, int g, int bl, int a) {
      float h = s / 2.0F;
      Wm8YUDEKIl(b, m, -h, -h, -h, h, -h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, -h, -h, h, -h, h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, -h, h, -h, -h, h, r, g, bl, a);
      Wm8YUDEKIl(b, m, -h, -h, h, -h, -h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, -h, h, -h, h, h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, h, -h, h, h, h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, h, h, -h, h, h, r, g, bl, a);
      Wm8YUDEKIl(b, m, -h, h, h, -h, h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, -h, -h, -h, -h, h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, -h, -h, h, h, -h, r, g, bl, a);
      Wm8YUDEKIl(b, m, h, -h, h, h, h, h, r, g, bl, a);
      Wm8YUDEKIl(b, m, -h, -h, h, -h, h, h, r, g, bl, a);
   }

   public static void Wm8YUDEKIl(VertexConsumer b, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, int r, int g, int bl, int a) {
      b.vertex(m, x1, y1, z1).color(r, g, bl, a);
      b.vertex(m, x2, y2, z2).color(r, g, bl, a);
   }

   public static void lStI2jwvZ(VertexConsumer buf, Matrix4f m, int r, int g, int b, int alpha, float s) {
      if (alpha > 0) {
         buf.vertex(m, -s, -s, 0.0F).color(r, g, b, alpha).texture(0.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, -s, 0.0F).color(r, g, b, alpha).texture(1.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, s, 0.0F).color(r, g, b, alpha).texture(1.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, -s, s, 0.0F).color(r, g, b, alpha).texture(0.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
      }
   }

   @Environment(EnvType.CLIENT)
   public class Cube {
      public final Vec3d spawnPos;
      public final long spawnTime = System.currentTimeMillis();
      public float cachedAlpha;
      public int jumpTicks = 0;
      public int prevJumpTicks = 0;
      public int jumpTicksMax = 0;
      public int jumpYaw = 0;
      public double jumpHeight = 0.0;
      public boolean outOfRange = false;
      public long outOfRangeStart = 0L;
      public final Matrix4f cubeMatrix = new Matrix4f();
      public final Matrix4f glowMatrix = new Matrix4f();

      public Cube(Vec3d spawnPos) {
         this.spawnPos = spawnPos;
      }

      public void updateLogic() {
         this.prevJumpTicks = this.jumpTicks;
         if (this.jumpTicks > 0) {
            this.jumpTicks--;
         }

         if (IMinecraft.mc.player != null && IMinecraft.mc.player.getEntityPos().distanceTo(this.spawnPos) > 6.0 && !this.outOfRange) {
            this.outOfRange = true;
            this.outOfRangeStart = System.currentTimeMillis();
         }
      }

      public void tryStartJump() {
         if (this.jumpTicks <= 0) {
            this.jumpTicksMax = this.jumpTicks = (int)(14.0F * (0.5F + 0.5F * JumpCube.this.random.nextFloat()));
            this.jumpHeight = (2 + JumpCube.this.random.nextInt(11)) / 16.0;
            this.jumpYaw = JumpCube.JUMP_YAWS[JumpCube.this.random.nextInt(JumpCube.JUMP_YAWS.length)];
         }
      }

      public float getTimePc() {
         return MathHelper.clamp((float)(System.currentTimeMillis() - this.spawnTime) / 2000.0F, 0.0F, 1.0F);
      }

      public float getRangeFade() {
         return !this.outOfRange ? 1.0F : MathHelper.clamp(1.0F - (float)(System.currentTimeMillis() - this.outOfRangeStart) / 400.0F, 0.0F, 1.0F);
      }

      public float getAlpha() {
         float t = this.getTimePc();
         float a = t < 0.1F ? t / 0.1F : (t > 0.8F ? 1.0F - (t - 0.8F) / 0.2F : 1.0F);
         return MathHelper.clamp(a, 0.0F, 1.0F) * this.getRangeFade();
      }

      public double getJumpYOffset(float pt) {
         if (this.jumpTicksMax <= 0) {
            return 0.0;
         } else {
            float t = MathHelper.lerp(pt, this.prevJumpTicks, this.jumpTicks) / this.jumpTicksMax;
            if (t > 0.5F) {
               t = 1.0F - t;
            }

            return t * 2.0 * this.jumpHeight;
         }
      }

      public boolean isDead() {
         return this.getTimePc() >= 1.0F || this.outOfRange && this.getRangeFade() <= 0.01F;
      }
   }
}
