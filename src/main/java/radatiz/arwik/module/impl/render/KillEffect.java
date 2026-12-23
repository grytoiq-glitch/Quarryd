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
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventPacket;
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
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Kill Effect",
   desc = "Soft beam on killed target",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class KillEffect extends Module implements ModulePreview {
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public ModeSetting typeColor = new ModeSetting(this, "Color mode", "Theme", "Custom");
   public ColorSetting tintColor = new ColorSetting(this, "Color", -16711681).setVisible(() -> this.typeColor.is("Custom"));
   public SliderSetting duration = new SliderSetting(this, "Duration", 2.2F, 1.0F, 5.0F, 0.1F);
   public SliderSetting beamHeight = new SliderSetting(this, "Beam height", 5.2F, 1.5F, 12.0F, 0.5F);
   public SliderSetting beamWidth = new SliderSetting(this, "Beam width", 0.42F, 0.08F, 1.2F, 0.02F);
   public final PreviewSettings previewSettings = PreviewSettings.of(this, 4.0F, 0.0F, 2.5F);
   public static final byte DEATH_STATUS = 3;
   public static final long KILL_WINDOW_MS = 6500L;
   public static final long DUPLICATE_WINDOW_MS = 750L;
   public final List<KillEffect.KillBeam> beams = new ArrayList<>();
   public final BufferAllocator allocator = new BufferAllocator(32768);
   public LivingEntity lastTarget;
   public KillEffect.KillPoint lastPoint;
   public int lastTargetId = -1;
   public long lastAttackTime;
   public int lastSpawnedId = -1;
   public long lastSpawnTime;
   public static final RenderPipeline BEAM_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "kill_effect_beam"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer BEAM_LAYER = RenderLayer.of("kill_effect_beam", RenderSetup.builder(BEAM_PIPELINE).expectedBufferSize(32768).build());

   public int getColor() {
      return this.typeColor.is("Theme") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void onDisable() {
      this.jLL7ijf8u4o();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.jLL7ijf8u4o();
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
      LivingEntity target = ctx.dummy();
      KillEffect.KillPoint point = target != null ? this.STftKqtBs(target) : new KillEffect.KillPoint(ctx.anchor(), 0.65F);
      this.beams.add(new KillEffect.KillBeam(point));
   }

   @Override
   public void previewStop() {
      this.jLL7ijf8u4o();
   }

   @EventHandler
   public void onAttack(AttackEvent e) {
      if (e.getTarget() instanceof LivingEntity living && living != mc.player) {
         this.lastTarget = living;
         this.lastTargetId = living.getId();
         this.lastAttackTime = System.currentTimeMillis();
         this.lastPoint = this.STftKqtBs(living);
      }
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (e.getPacket() instanceof EntityStatusS2CPacket packet) {
         if (packet.getStatus() == 3 && mc.world != null) {
            if (packet.getEntity(mc.world) instanceof LivingEntity living) {
               this.pBexZwA(living, false);
            }
         }
      }
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (this.lastTarget != null) {
         if (System.currentTimeMillis() - this.lastAttackTime > 6500L) {
            this.lastTarget = null;
            this.lastPoint = null;
         } else {
            if (!this.lastTarget.isAlive() || this.lastTarget.isRemoved() || this.lastTarget.getHealth() <= 0.0F) {
               this.pBexZwA(this.lastTarget, true);
            }
         }
      }
   }

   public void pBexZwA(LivingEntity entity, boolean allowCachedPoint) {
      long now = System.currentTimeMillis();
      if (entity.getId() == this.lastTargetId && now - this.lastAttackTime <= 6500L) {
         if (this.lastSpawnedId != entity.getId() || now - this.lastSpawnTime >= 750L) {
            KillEffect.KillPoint p = allowCachedPoint && this.lastPoint != null ? this.lastPoint : this.STftKqtBs(entity);
            this.beams.add(new KillEffect.KillBeam(p));
            this.lastSpawnedId = entity.getId();
            this.lastSpawnTime = now;
            this.lastTarget = null;
            this.lastPoint = null;
         }
      }
   }

   public KillEffect.KillPoint STftKqtBs(LivingEntity entity) {
      return new KillEffect.KillPoint(entity.getEntityPos(), Math.max(0.65F, entity.getWidth()));
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (!this.beams.isEmpty() && mc.player != null && mc.world != null) {
         long now = System.currentTimeMillis();
         long durMs = (long)(this.duration.getValue() * 1000.0F);
         int color = this.getColor();
         int cr = color >> 16 & 0xFF;
         int cg = color >> 8 & 0xFF;
         int cb = color & 0xFF;
         MatrixStack matrices = e.getMatrixStack();
         Matrix4f mat = matrices.peek().getPositionMatrix();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         Iterator<KillEffect.KillBeam> it = this.beams.iterator();

         while (it.hasNext()) {
            KillEffect.KillBeam beam = it.next();
            float progress = (float)(now - beam.start) / (float)durMs;
            if (progress >= 1.0F) {
               it.remove();
            } else {
               float fadeIn = MathHelper.clamp(progress * 5.5F, 0.0F, 1.0F);
               float fadeOut = progress > 0.5F ? 1.0F - (progress - 0.5F) / 0.5F : 1.0F;
               beam.alpha = xUtPYkn8(fadeIn) * xUtPYkn8(fadeOut);
               beam.progress = progress;
            }
         }

         if (!this.beams.isEmpty()) {
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            VertexConsumer buf = immediate.getBuffer(BEAM_LAYER);
            float pulse = 0.9F + 0.1F * MathHelper.sin((float)(now % 1600L) / 1600.0F * (float) (Math.PI * 2));

            for (KillEffect.KillBeam beam : this.beams) {
               this.DEPwNCiQ9z(buf, mat, cam, beam, cr, cg, cb, pulse);
            }

            immediate.draw();
         }
      }
   }

   public void DEPwNCiQ9z(VertexConsumer buf, Matrix4f mat, Vec3d cam, KillEffect.KillBeam beam, int r, int g, int b, float pulse) {
      if (!(beam.alpha <= 0.01F)) {
         float grow = xUtPYkn8(Math.min(beam.progress * 3.5F, 1.0F));
         float h = this.beamHeight.getValue() * grow;
         float base = this.beamWidth.getValue() * beam.radius;
         float x = (float)(beam.x - cam.x);
         float y = (float)(beam.y - cam.y + 0.035F);
         float z = (float)(beam.z - cam.z);
         float spin = (float)(System.currentTimeMillis() - beam.start) / 1000.0F * 0.85F;
         float coreAlpha = 150.0F * beam.alpha * pulse;
         float softAlpha = 54.0F * beam.alpha;
         QyvUaf2pF(buf, mat, x, y, z, h, base * 0.72F, spin, r, g, b, (int)coreAlpha, 6);
         QyvUaf2pF(buf, mat, x, y, z, h * 0.82F, base * 1.28F, -spin * 0.55F, r, g, b, (int)softAlpha, 8);
         float bloom = 0.55F + 0.45F * grow;
         NfgSCK(buf, mat, x, y + 0.01F, z, base * 2.25F * bloom, r, g, b, (int)(42.0F * beam.alpha));
         NfgSCK(buf, mat, x, y + h * 0.98F, z, base * 0.92F * beam.alpha, r, g, b, (int)(28.0F * beam.alpha));

         for (int i = 0; i < 3; i++) {
            float wave = (beam.progress + i * 0.22F) % 1.0F;
            float radius = base * (1.05F + wave * 2.25F);
            int alpha = (int)(52.0F * beam.alpha * (1.0F - wave));
            vSazBCMa(buf, mat, x, y + i * 0.025F, z, radius, 0.035F + wave * 0.045F, r, g, b, alpha);
         }
      }
   }

   public static void QyvUaf2pF(
      VertexConsumer buf, Matrix4f mat, float x, float y, float z, float h, float halfWidth, float spin, int r, int g, int b, int alpha, int petals
   ) {
      if (alpha > 0 && !(h <= 0.01F)) {
         for (int i = 0; i < petals; i++) {
            float ang = spin + (float)i / petals * (float) (Math.PI * 2);
            float dx = MathHelper.cos(ang) * halfWidth;
            float dz = MathHelper.sin(ang) * halfWidth;
            int edgeAlpha = Math.max(0, alpha / 3);
            buf.vertex(mat, x - dx, y, z - dz).color(r, g, b, edgeAlpha);
            buf.vertex(mat, x, y + h * 0.08F, z).color(r, g, b, alpha);
            buf.vertex(mat, x, y + h, z).color(r, g, b, 0);
            buf.vertex(mat, x + dx, y, z + dz).color(r, g, b, edgeAlpha);
         }
      }
   }

   public static void NfgSCK(VertexConsumer buf, Matrix4f mat, float x, float y, float z, float radius, int r, int g, int b, int alpha) {
      if (alpha > 0 && !(radius <= 0.01F)) {
         int segments = 56;

         for (int i = 0; i < segments; i++) {
            float a0 = (float)i / segments * (float) (Math.PI * 2);
            float a1 = (float)(i + 1) / segments * (float) (Math.PI * 2);
            buf.vertex(mat, x, y, z).color(r, g, b, alpha);
            buf.vertex(mat, x + MathHelper.cos(a0) * radius, y, z + MathHelper.sin(a0) * radius).color(r, g, b, 0);
            buf.vertex(mat, x + MathHelper.cos(a1) * radius, y, z + MathHelper.sin(a1) * radius).color(r, g, b, 0);
            buf.vertex(mat, x, y, z).color(r, g, b, alpha);
         }
      }
   }

   public static void vSazBCMa(VertexConsumer buf, Matrix4f mat, float x, float y, float z, float radius, float width, int r, int g, int b, int alpha) {
      if (alpha > 0 && !(radius <= width)) {
         int segments = 64;

         for (int i = 0; i < segments; i++) {
            float a0 = (float)i / segments * (float) (Math.PI * 2);
            float a1 = (float)(i + 1) / segments * (float) (Math.PI * 2);
            float x0 = MathHelper.cos(a0);
            float z0 = MathHelper.sin(a0);
            float x1 = MathHelper.cos(a1);
            float z1 = MathHelper.sin(a1);
            buf.vertex(mat, x + x0 * (radius - width), y, z + z0 * (radius - width)).color(r, g, b, 0);
            buf.vertex(mat, x + x0 * radius, y, z + z0 * radius).color(r, g, b, alpha);
            buf.vertex(mat, x + x1 * radius, y, z + z1 * radius).color(r, g, b, alpha);
            buf.vertex(mat, x + x1 * (radius - width), y, z + z1 * (radius - width)).color(r, g, b, 0);
         }
      }
   }

   public static float xUtPYkn8(float t) {
      t = MathHelper.clamp(t, 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   public void jLL7ijf8u4o() {
      this.beams.clear();
      this.lastTarget = null;
      this.lastPoint = null;
      this.lastTargetId = -1;
      this.lastSpawnedId = -1;
   }

   @Environment(EnvType.CLIENT)
   public static class KillBeam {
      public final double x;
      public final double y;
      public final double z;
      public final float radius;
      public final long start;
      public float alpha;
      public float progress;

      public KillBeam(KillEffect.KillPoint point) {
         this.x = point.pos.x;
         this.y = point.pos.y;
         this.z = point.pos.z;
         this.radius = point.radius;
         this.start = System.currentTimeMillis();
      }
   }

   @Environment(EnvType.CLIENT)
   public record KillPoint(Vec3d pos, float radius) {
   }
}
