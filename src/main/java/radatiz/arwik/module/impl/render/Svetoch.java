package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap.Type;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.MotionEvent;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;

@ModuleInfo(
   name = "Svetoch",
   desc = "Летающие светящиеся кубы с физикой",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Svetoch extends Module {
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -16711681).setVisible(() -> this.typeColor.is("Свой"));
   public SliderSetting count = new SliderSetting(this, "Кол кубиков", 100.0F, 50.0F, 300.0F, 1.0F);
   public SliderSetting cubeSize = new SliderSetting(this, "Размер куба", 0.26F, 0.1F, 0.6F, 0.02F);
   public static final long LIFETIME = 1500L;
   public static final double CULL_DIST_SQ = 9216.0;
   public static final float[][] CORNERS = new float[][]{
      {-1.0F, -1.0F, -1.0F},
      {1.0F, -1.0F, -1.0F},
      {1.0F, -1.0F, 1.0F},
      {-1.0F, -1.0F, 1.0F},
      {-1.0F, 1.0F, -1.0F},
      {1.0F, 1.0F, -1.0F},
      {1.0F, 1.0F, 1.0F},
      {-1.0F, 1.0F, 1.0F}
   };
   public static final int[][] FACES = new int[][]{{0, 1, 2, 3}, {4, 5, 6, 7}, {0, 1, 5, 4}, {2, 3, 7, 6}, {1, 2, 6, 5}, {3, 0, 4, 7}};
   public static final int[][] EDGES = new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 5}, {5, 6}, {6, 7}, {7, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   public final List<Svetoch.Particle> particles = new ArrayList<>();
   public final List<Svetoch.Particle> visible = new ArrayList<>();
   public final BufferAllocator allocator = new BufferAllocator(65536);
   public long lastFrameTime = System.nanoTime();
   public static final Identifier GLOW_TEXTURE_BIG = Identifier.of("client", "textures/particles/glow.png");
   public static final Identifier GLOW_TEXTURE_SMALL = Identifier.of("client", "textures/visuals/particles_2.png");
   public static final RenderPipeline FILL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "svetoch_fill"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer FILL_LAYER = RenderLayer.of("svetoch_fill", RenderSetup.builder(FILL_PIPELINE).expectedBufferSize(8192).build());
   public static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "svetoch_lines"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer LINE_LAYER = RenderLayer.of("svetoch_lines", RenderSetup.builder(LINE_PIPELINE).expectedBufferSize(8192).build());
   public static final RenderPipeline GLOW_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "svetoch_glow"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer GLOW_LAYER_BIG = RenderLayer.of(
      "svetoch_glow_big", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEXTURE_BIG).translucent().expectedBufferSize(4096).build()
   );
   public static final RenderLayer GLOW_LAYER_SMALL = RenderLayer.of(
      "svetoch_glow_small", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEXTURE_SMALL).translucent().expectedBufferSize(4096).build()
   );

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void toggle() {
      super.toggle();
      this.particles.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.particles.clear();
   }

   @EventHandler
   public void onUpdate(MotionEvent e) {
      if (mc.player != null && mc.world != null) {
         int max = this.count.getValue().intValue();
         int r = 24;

         for (int i = 0; i < 3 && this.particles.size() < max; i++) {
            Vec3d additional = mc.player.getEntityPos().add(MathUtil.randomValue((float)(-r), (float)r), 0.0, MathUtil.randomValue((float)(-r), (float)r));
            BlockPos topPos = mc.world.getTopPosition(Type.MOTION_BLOCKING, BlockPos.ofFloored(additional));
            double x = topPos.getX() + MathUtil.randomValue(-3.0F, 3.0F);
            double z = topPos.getZ() + MathUtil.randomValue(-3.0F, 3.0F);
            double y = mc.player.getY() + MathUtil.randomValue(mc.player.getHeight(), (float)r);
            Vec3d spawnPos = new Vec3d(x, y, z);

            while (!mc.world.isAir(BlockPos.ofFloored(spawnPos)) && spawnPos.y < mc.world.getTopYInclusive()) {
               spawnPos = spawnPos.add(0.0, 1.0, 0.0);
            }

            Vec3d velocity = new Vec3d(
               mc.player.getVelocity().x + MathUtil.randomValue(-0.6F, 0.6F),
               MathUtil.randomValue(-0.01, 0.44),
               mc.player.getVelocity().z + MathUtil.randomValue(-0.6F, 0.6F)
            );
            this.particles.add(new Svetoch.Particle(spawnPos, velocity));
         }
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (!this.particles.isEmpty() && mc.player != null && mc.world != null) {
         long now = System.currentTimeMillis();
         long nanoNow = System.nanoTime();
         float ticks = (float)Math.min((nanoNow - this.lastFrameTime) / 1.0E9, 0.1) * 60.0F;
         this.lastFrameTime = nanoNow;
         MatrixStack matrices = e.getMatrixStack();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         Matrix4f base = matrices.peek().getPositionMatrix();
         Quaternionf camRotation = mc.gameRenderer.getCamera().getRotation();
         float rotation = (float)(now % 9000L) / 9000.0F * 360.0F;
         float rotXRad = (float)Math.toRadians(rotation * 0.5F);
         int baseColor = this.getColor();
         int cr = baseColor >> 16 & 0xFF;
         int cg = baseColor >> 8 & 0xFF;
         int cb = baseColor & 0xFF;
         float size = this.cubeSize.getValue();
         Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
         this.visible.clear();
         Iterator<Svetoch.Particle> it = this.particles.iterator();

         while (it.hasNext()) {
            Svetoch.Particle p = it.next();
            p.update(now, ticks);
            if (p.shouldRemove()) {
               it.remove();
            } else if (!(p.alphaValue <= 0.01F)) {
               double dx = p.x - cam.x;
               double dy = p.y - cam.y;
               double dz = p.z - cam.z;
               if (!(dx * dx + dy * dy + dz * dz > 9216.0)) {
                  p.cubeMatrix.set(base).translate((float)dx, (float)dy, (float)dz).rotateY((float)Math.toRadians(rotation + p.phase)).rotateX(rotXRad);
                  p.glowMatrix.set(base).translate((float)dx, (float)dy, (float)dz).rotate(camRotation);
                  this.visible.add(p);
               }
            }
         }

         if (!this.visible.isEmpty()) {
            VertexConsumer buf = immediate.getBuffer(FILL_LAYER);

            for (Svetoch.Particle p : this.visible) {
               int faceAlpha = (int)(p.alphaValue * 0.2F * 255.0F);
               if (faceAlpha > 0) {
                  for (int[] face : FACES) {
                     for (int idx : face) {
                        float[] c = CORNERS[idx];
                        buf.vertex(p.cubeMatrix, c[0] * size, c[1] * size, c[2] * size).color(cr, cg, cb, faceAlpha);
                     }
                  }
               }
            }

            buf = immediate.getBuffer(LINE_LAYER);

            for (Svetoch.Particle px : this.visible) {
               int edgeAlpha = (int)(px.alphaValue * 255.0F);
               if (edgeAlpha > 0) {
                  for (int[] edge : EDGES) {
                     float[] a = CORNERS[edge[0]];
                     float[] b = CORNERS[edge[1]];
                     buf.vertex(px.cubeMatrix, a[0] * size, a[1] * size, a[2] * size).color(cr, cg, cb, edgeAlpha);
                     buf.vertex(px.cubeMatrix, b[0] * size, b[1] * size, b[2] * size).color(cr, cg, cb, edgeAlpha);
                  }
               }
            }

            buf = immediate.getBuffer(GLOW_LAYER_BIG);

            for (Svetoch.Particle pxx : this.visible) {
               LcyBv1mC(buf, pxx.glowMatrix, cr, cg, cb, (int)(80.0F * pxx.alphaValue), size * 6.0F);
            }

            immediate.draw();
         }
      }
   }

   public static void LcyBv1mC(VertexConsumer buf, Matrix4f m, int r, int g, int b, int alpha, float s) {
      if (alpha > 0) {
         buf.vertex(m, -s, -s, 0.0F).color(r, g, b, alpha).texture(0.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, -s, 0.0F).color(r, g, b, alpha).texture(1.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, s, 0.0F).color(r, g, b, alpha).texture(1.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, -s, s, 0.0F).color(r, g, b, alpha).texture(0.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Particle {
      public static final double BASE_VELOCITY = 0.05;
      public static final double BOUNCINESS = 0.85;
      public static final double GRAVITY = 1.0E-4;
      public double x;
      public double y;
      public double z;
      public double mX;
      public double mY;
      public double mZ;
      public final long start;
      public final float phase;
      public boolean fadingOut;
      public float alphaValue;
      public final Animation alpha = new Animation();
      public final Matrix4f cubeMatrix = new Matrix4f();
      public final Matrix4f glowMatrix = new Matrix4f();

      public Particle(Vec3d pos, Vec3d velocity) {
         this.start = System.currentTimeMillis();
         this.phase = (float)(Math.random() * 100.0);
         this.x = pos.x;
         this.y = pos.y;
         this.z = pos.z;
         this.mX = velocity.x * 0.05;
         this.mY = velocity.y * 0.05;
         this.mZ = velocity.z * 0.05;
         this.alpha.set(0.0);
         this.alpha.run(1.0, 0.5, Easings.LINEAR, true);
      }

      public void update(long now, float ticks) {
         double nextX = this.x + this.mX * ticks;
         double nextY = this.y + this.mY * ticks;
         double nextZ = this.z + this.mZ * ticks;
         if (Math.floor(nextX) == Math.floor(this.x) && Math.floor(nextY) == Math.floor(this.y) && Math.floor(nextZ) == Math.floor(this.z)) {
            if (QypS3ReTZko(nextX, nextY, nextZ)) {
               this.mX = -this.mX * 0.85;
               this.mY = -this.mY * 0.85;
               this.mZ = -this.mZ * 0.85;
            } else {
               this.x = nextX;
               this.y = nextY;
               this.z = nextZ;
            }
         } else {
            if (QypS3ReTZko(nextX, this.y, this.z)) {
               this.mX = -this.mX * 0.85;
            } else {
               this.x = nextX;
            }

            if (QypS3ReTZko(this.x, nextY, this.z)) {
               this.mY = -this.mY * 0.85;
            } else {
               this.y = nextY;
            }

            if (QypS3ReTZko(this.x, this.y, nextZ)) {
               this.mZ = -this.mZ * 0.85;
            } else {
               this.z = nextZ;
            }
         }

         this.mY -= 1.0E-4 * ticks;
         if (!this.fadingOut && now - this.start > 1500L) {
            this.fadingOut = true;
            this.alpha.run(0.0, 2.0, Easings.LINEAR, true);
         }

         this.alpha.update();
         this.alphaValue = this.alpha.get();
      }

      public boolean shouldRemove() {
         return this.fadingOut && this.alphaValue <= 0.01F;
      }

      public static boolean QypS3ReTZko(double px, double py, double pz) {
         BlockPos pos = BlockPos.ofFloored(px, py, pz);
         return IMinecraft.mc.world.getBlockState(pos).isFullCube(IMinecraft.mc.world, pos);
      }
   }
}
