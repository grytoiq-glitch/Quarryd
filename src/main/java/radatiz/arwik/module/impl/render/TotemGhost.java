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
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRender3D;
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
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Totem Ghost",
   desc = "Призрак модельки при лопании тотема",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class TotemGhost extends Module implements ModulePreview {
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -16711681).setVisible(() -> this.typeColor.is("Свой"));
   public SliderSetting rise = new SliderSetting(this, "Высота подъёма", 2.0F, 0.5F, 4.0F, 0.1F);
   public SliderSetting duration = new SliderSetting(this, "Длительность", 2.0F, 1.0F, 4.0F, 0.1F);
   public final PreviewSettings previewSettings = PreviewSettings.of(this, 4.0F, 0.0F, 3.0F);
   public static final float[][] PARTS = new float[][]{
      {-0.25F, 1.5F, -0.25F, 0.25F, 2.0F, 0.25F},
      {-0.25F, 0.75F, -0.125F, 0.25F, 1.5F, 0.125F},
      {0.25F, 0.75F, -0.125F, 0.5F, 1.5F, 0.125F},
      {-0.5F, 0.75F, -0.125F, -0.25F, 1.5F, 0.125F},
      {0.0F, 0.0F, -0.125F, 0.25F, 0.75F, 0.125F},
      {-0.25F, 0.0F, -0.125F, 0.0F, 0.75F, 0.125F}
   };
   public static final float[][] PIVOTS = new float[][]{
      {0.0F, 1.5F, 0.0F}, {0.0F, 0.75F, 0.0F}, {0.375F, 1.4F, 0.0F}, {-0.375F, 1.4F, 0.0F}, {0.125F, 0.75F, 0.0F}, {-0.125F, 0.75F, 0.0F}
   };
   public static final int PART_COUNT = PARTS.length;
   public static final int[][] FACES = new int[][]{{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
   public static final int[][] EDGES = new int[][]{{0, 1}, {1, 3}, {3, 2}, {2, 0}, {4, 5}, {5, 7}, {7, 6}, {6, 4}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   public final List<TotemGhost.Ghost> ghosts = new ArrayList<>();
   public final BufferAllocator allocator = new BufferAllocator(16384);
   public static final Identifier GLOW_TEXTURE_BIG = Identifier.of("client", "textures/visuals/particles_1.png");
   public static final Identifier GLOW_TEXTURE_SMALL = Identifier.of("client", "textures/visuals/particles_2.png");
   public static final RenderPipeline FILL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "totem_ghost_fill"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer FILL_LAYER = RenderLayer.of(
      "totem_ghost_fill", RenderSetup.builder(FILL_PIPELINE).translucent().expectedBufferSize(4096).build()
   );
   public static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "totem_ghost_lines"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer LINE_LAYER = RenderLayer.of("totem_ghost_lines", RenderSetup.builder(LINE_PIPELINE).expectedBufferSize(4096).build());
   public static final RenderPipeline GLOW_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "totem_ghost_glow"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer GLOW_LAYER_BIG = RenderLayer.of(
      "totem_ghost_glow_big", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEXTURE_BIG).translucent().expectedBufferSize(1024).build()
   );
   public static final RenderLayer GLOW_LAYER_SMALL = RenderLayer.of(
      "totem_ghost_glow_small", RenderSetup.builder(GLOW_PIPELINE).texture("Sampler0", GLOW_TEXTURE_SMALL).translucent().expectedBufferSize(1024).build()
   );

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void toggle() {
      super.toggle();
      this.ghosts.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.ghosts.clear();
   }

   @Override
   public PreviewSettings previewSettings() {
      return this.previewSettings;
   }

   @Override
   public boolean previewNeedsDummy() {
      return true;
   }

   @Override
   public void previewSpawn(PreviewContext ctx) {
      this.spawnGhost(ctx.dummy());
   }

   @Override
   public void previewStop() {
      this.ghosts.clear();
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (e.getPacket() instanceof EntityStatusS2CPacket packet) {
         if (packet.getStatus() == 35) {
            if (mc.world != null) {
               Entity entity = packet.getEntity(mc.world);
               if (entity != null) {
                  this.spawnGhost(entity);
               }
            }
         }
      }
   }

   public void spawnGhost(Entity entity) {
      if (this.isEnabled() && entity != null) {
         TotemGhost.Ghost g = new TotemGhost.Ghost(entity.getEntityPos(), entity.getYaw());
         if (entity instanceof LivingEntity le) {
            g.bodyYaw = le.getBodyYaw();
            g.headYawDeg = MathHelper.clamp(MathHelper.wrapDegrees(le.getHeadYaw() - le.getBodyYaw()), -75.0F, 75.0F);
            float limbAngle = le.limbAnimator.getAnimationProgress();
            float limbDist = Math.min(le.limbAnimator.getSpeed(), 1.0F);
            g.partPitchDeg[0] = le.getPitch();
            g.partPitchDeg[2] = (float)Math.toDegrees(MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 2.0F * limbDist * 0.5F);
            g.partPitchDeg[3] = (float)Math.toDegrees(MathHelper.cos(limbAngle * 0.6662F) * 2.0F * limbDist * 0.5F);
            g.partPitchDeg[4] = (float)Math.toDegrees(MathHelper.cos(limbAngle * 0.6662F) * 1.4F * limbDist);
            g.partPitchDeg[5] = (float)Math.toDegrees(MathHelper.cos(limbAngle * 0.6662F + (float) Math.PI) * 1.4F * limbDist);
         } else {
            g.bodyYaw = entity.getYaw();
         }

         this.ghosts.add(g);
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (!this.ghosts.isEmpty() && mc.player != null && mc.world != null) {
         long now = System.currentTimeMillis();
         long durMs = (long)(this.duration.getValue() * 1000.0F);
         float riseH = this.rise.getValue();
         int baseColor = this.getColor();
         int cr = baseColor >> 16 & 0xFF;
         int cg = baseColor >> 8 & 0xFF;
         int cb = baseColor & 0xFF;
         MatrixStack matrices = e.getMatrixStack();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         Iterator<TotemGhost.Ghost> it = this.ghosts.iterator();

         while (it.hasNext()) {
            TotemGhost.Ghost g = it.next();
            float t = (float)(now - g.start) / (float)durMs;
            if (t >= 1.0F) {
               it.remove();
            } else {
               float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
               float fadeIn = Math.min(t * 8.0F, 1.0F);
               float fadeOut = t > 0.55F ? 1.0F - (t - 0.55F) / 0.45F : 1.0F;
               g.alphaValue = fadeIn * fadeOut;
               double gx = g.x - cam.x;
               double gy = g.y - cam.y + ease * riseH;
               double gz = g.z - cam.z;
               matrices.push();
               matrices.translate(gx, gy, gz);
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-g.bodyYaw + t * 40.0F));

               for (int i = 0; i < PART_COUNT; i++) {
                  float pitch = g.partPitchDeg[i];
                  float yawOff = i == 0 ? g.headYawDeg : 0.0F;
                  if (pitch == 0.0F && yawOff == 0.0F) {
                     g.partMatrices[i].set(matrices.peek().getPositionMatrix());
                  } else {
                     float[] pv = PIVOTS[i];
                     matrices.push();
                     matrices.translate(pv[0], pv[1], pv[2]);
                     if (yawOff != 0.0F) {
                        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yawOff));
                     }

                     if (pitch != 0.0F) {
                        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
                     }

                     matrices.translate(-pv[0], -pv[1], -pv[2]);
                     g.partMatrices[i].set(matrices.peek().getPositionMatrix());
                     matrices.pop();
                  }
               }

               matrices.pop();
               matrices.push();
               matrices.translate(gx, gy + 1.1, gz);
               matrices.multiply(mc.gameRenderer.getCamera().getRotation());
               g.glowMatrix.set(matrices.peek().getPositionMatrix());
               matrices.pop();
            }
         }

         if (!this.ghosts.isEmpty()) {
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            VertexConsumer buf = immediate.getBuffer(FILL_LAYER);

            for (TotemGhost.Ghost g : this.ghosts) {
               int alpha = (int)(g.alphaValue * 0.25F * 255.0F);
               if (alpha > 0) {
                  for (int ix = 0; ix < PART_COUNT; ix++) {
                     zOwtJCqgPrOJ(buf, g.partMatrices[ix], PARTS[ix], cr, cg, cb, alpha);
                  }
               }
            }

            buf = immediate.getBuffer(LINE_LAYER);

            for (TotemGhost.Ghost gx : this.ghosts) {
               int alpha = (int)(gx.alphaValue * 0.45F * 255.0F);
               if (alpha > 0) {
                  for (int ix = 0; ix < PART_COUNT; ix++) {
                     Jp3Eaf(buf, gx.partMatrices[ix], PARTS[ix], cr, cg, cb, alpha);
                  }
               }
            }

            buf = immediate.getBuffer(GLOW_LAYER_BIG);

            for (TotemGhost.Ghost gxx : this.ghosts) {
               zUKiFIoH(buf, gxx.glowMatrix, cr, cg, cb, (int)(110.0F * gxx.alphaValue), 1.5F);
            }

            buf = immediate.getBuffer(GLOW_LAYER_SMALL);

            for (TotemGhost.Ghost gxx : this.ghosts) {
               zUKiFIoH(buf, gxx.glowMatrix, cr, cg, cb, (int)(160.0F * gxx.alphaValue), 0.7F);
            }

            immediate.draw();
         }
      }
   }

   public static float EzORL9qaWEr(float[] p, int bit, int axis) {
      return (bit >> axis & 1) == 0 ? p[axis] : p[axis + 3];
   }

   public static void zOwtJCqgPrOJ(VertexConsumer buf, Matrix4f m, float[] p, int r, int g, int b, int alpha) {
      for (int[] face : FACES) {
         for (int idx : face) {
            buf.vertex(m, EzORL9qaWEr(p, idx, 0), EzORL9qaWEr(p, idx, 1), EzORL9qaWEr(p, idx, 2)).color(r, g, b, alpha);
         }
      }
   }

   public static void Jp3Eaf(VertexConsumer buf, Matrix4f m, float[] p, int r, int g, int b, int alpha) {
      for (int[] edge : EDGES) {
         buf.vertex(m, EzORL9qaWEr(p, edge[0], 0), EzORL9qaWEr(p, edge[0], 1), EzORL9qaWEr(p, edge[0], 2)).color(r, g, b, alpha);
         buf.vertex(m, EzORL9qaWEr(p, edge[1], 0), EzORL9qaWEr(p, edge[1], 1), EzORL9qaWEr(p, edge[1], 2)).color(r, g, b, alpha);
      }
   }

   public static void zUKiFIoH(VertexConsumer buf, Matrix4f m, int r, int g, int b, int alpha, float s) {
      if (alpha > 0) {
         buf.vertex(m, -s, -s, 0.0F).color(r, g, b, alpha).texture(0.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, -s, 0.0F).color(r, g, b, alpha).texture(1.0F, 1.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, s, s, 0.0F).color(r, g, b, alpha).texture(1.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
         buf.vertex(m, -s, s, 0.0F).color(r, g, b, alpha).texture(0.0F, 0.0F).overlay(OverlayTexture.DEFAULT_UV).light(15728880).normal(0.0F, 0.0F, 1.0F);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Ghost {
      public final double x;
      public final double y;
      public final double z;
      public final long start;
      public float bodyYaw;
      public float headYawDeg;
      public final float[] partPitchDeg = new float[TotemGhost.PART_COUNT];
      public float alphaValue;
      public final Matrix4f[] partMatrices = new Matrix4f[TotemGhost.PART_COUNT];
      public final Matrix4f glowMatrix = new Matrix4f();

      public Ghost(Vec3d pos, float yaw) {
         this.x = pos.x;
         this.y = pos.y;
         this.z = pos.z;
         this.bodyYaw = yaw;
         this.start = System.currentTimeMillis();

         for (int i = 0; i < TotemGhost.PART_COUNT; i++) {
            this.partMatrices[i] = new Matrix4f();
         }
      }
   }
}
