package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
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
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Trails",
   desc = "Красивый эффект заде игрока при движении",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Trails extends Module implements ModulePreview {
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public final ModeSetting colorMode = new ModeSetting(this, "Цвет", "Клиент", "Случайный");
   public final ModeSetting rotateMode = new ModeSetting(this, "Вращение", "Движение", "Камера");
   public final SliderSetting dashLength = new SliderSetting(this, "Длина шлейфа", 0.75F, 0.5F, 1.5F, 0.01F);
   public final SliderSetting moveLerp = new SliderSetting(this, "Move Lerp", 0.2F, 0.1F, 0.5F, 0.01F);
   public final BooleanSetting motionSmooth = new BooleanSetting(this, "Сглаживание", false);
   public final BooleanSetting dashSegs = new BooleanSetting(this, "Сегменты", false);
   public final BooleanSetting dashDots = new BooleanSetting(this, "Точки", true);
   public final BooleanSetting lighting = new BooleanSetting(this, "Свечение", true);
   public final PreviewSettings previewSettings = PreviewSettings.withoutInterval(this, 4.0F, 0.0F);
   public static final double PREVIEW_ORBIT_MS = 4000.0;
   public static final int DASH_TEX_COUNT = 21;
   public static final long DASH_FRAME_TIME_MS = 80L;
   public static final int[] GROUP_SIZES = new int[]{11, 23, 32, 16, 32};
   public static final List<Identifier> DASH_TEXTURES = new ArrayList<>();
   public static final List<List<Identifier>> DASH_ANIM_GROUPS = new ArrayList<>();
   public static final Identifier BLOOM_TEX = Identifier.of("client", "textures/particles/glow.png");
   public static final RenderPipeline SPARK_PIPELINE;
   public static final RenderLayer SPARK_LAYER;
   public static final RenderPipeline CUBIC_PIPELINE;
   public static final Function<Identifier, RenderLayer> CUBIC_LAYER;
   public final List<Trails.DashCubic> cubics = new ArrayList<>();
   public final List<Trails.DashCubic> filteredCache = new ArrayList<>();
   public final Random rng = new Random(1234567891L);
   public final BufferAllocator allocator = new BufferAllocator(262144);
   public final Vector3f renderRight = new Vector3f();
   public final Vector3f renderUp = new Vector3f();
   public final Quaternionf bloomRotCache = new Quaternionf();
   public float stateAnim = 0.0F;
   public float lightAnim = 0.0F;
   public double prevX;
   public double prevY;
   public double prevZ;
   public boolean prevInit = false;
   public LivingEntity previewEntity;
   public double previewPrevX;
   public double previewPrevY;
   public double previewPrevZ;
   public boolean previewPrevInit = false;

   @Override
   public void onEnable() {
      this.cubics.clear();
      this.filteredCache.clear();
      this.stateAnim = 0.0F;
      this.prevInit = false;
   }

   @Override
   public void onDisable() {
      this.cubics.clear();
      this.filteredCache.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.cubics.clear();
      this.filteredCache.clear();
      this.prevInit = false;
      this.previewPrevInit = false;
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
   public boolean previewControlsDummy() {
      return true;
   }

   @Override
   public void previewStart(PreviewContext ctx) {
      this.previewEntity = ctx.dummy();
      this.previewPrevInit = false;
   }

   @Override
   public void previewTick(PreviewContext ctx) {
      this.previewEntity = ctx.dummy();
      if (this.previewEntity != null) {
         double angle = ctx.elapsedMs() / 4000.0 * Math.PI * 2.0;
         double radius = 1.6;
         Vec3d anchor = ctx.anchor();
         this.previewEntity.setPosition(anchor.x + Math.cos(angle) * radius, anchor.y, anchor.z + Math.sin(angle) * radius);
         float yaw = (float)Math.toDegrees(angle);
         this.previewEntity.setYaw(yaw);
         this.previewEntity.setBodyYaw(yaw);
         this.previewEntity.setHeadYaw(yaw);
      }
   }

   @Override
   public void previewSpawn(PreviewContext ctx) {
   }

   @Override
   public void previewStop() {
      this.previewEntity = null;
      this.previewPrevInit = false;
      this.cubics.clear();
      this.filteredCache.clear();
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null) {
         this.stateAnim = this.stateAnim + (1.0F - this.stateAnim) * 0.08F;
         this.lightAnim = this.lightAnim + ((this.lighting.getValue() ? 1.0F : 0.0F) - this.lightAnim) * 0.08F;
         if (!this.prevInit) {
            this.prevX = mc.player.getX();
            this.prevY = mc.player.getY();
            this.prevZ = mc.player.getZ();
            this.prevInit = true;
         } else {
            long nowMs = System.currentTimeMillis();
            int size = this.cubics.size();

            for (int i = 0; i < size; i++) {
               Trails.DashCubic c = this.cubics.get(i);
               c.cachedTimePC = Math.min(1.0F, (float)(nowMs - c.startTime) / c.base.rMTime);
               if (c.cachedTimePC >= 1.0F && c.alphaTarget != 0.0F) {
                  c.alphaTarget = 0.0F;
               }

               c.alphaAnim = c.alphaAnim + (c.alphaTarget - c.alphaAnim) * 0.08F;
            }

            for (int i = this.cubics.size() - 1; i >= 0; i--) {
               Trails.DashCubic c = this.cubics.get(i);
               if (c.cachedTimePC >= 1.0F && c.alphaTarget == 0.0F && c.alphaAnim < 0.02F) {
                  this.cubics.remove(i);
               }
            }

            this.filteredCache.clear();
            int ix = 0;

            for (int n = this.cubics.size(); ix < n; ix++) {
               Trails.DashCubic c = this.cubics.get(ix);
               if (c.alphaAnim > 0.05F) {
                  this.filteredCache.add(c);
               }
            }

            float cameraPitch = mc.gameRenderer.getCamera().getPitch();
            boolean smooth = this.motionSmooth.getValue();
            int fsz = this.filteredCache.size();

            for (int ixx = 0; ixx < fsz; ixx++) {
               Trails.DashCubic cur = this.filteredCache.get(ixx);
               Trails.DashCubic next = smooth && ixx + 1 < fsz ? this.filteredCache.get(ixx + 1) : null;
               if (next != null && next.base.entityId != cur.base.entityId) {
                  next = null;
               }

               cur.motionProcess(next, nowMs, cameraPitch);
            }

            double lx = this.prevX;
            double ly = this.prevY;
            double lz = this.prevZ;
            double lr = this.moveLerp.getValue().doubleValue();
            this.prevX = MathHelper.lerp(lr, this.prevX, mc.player.getX());
            this.prevY = MathHelper.lerp(lr, this.prevY, mc.player.getY());
            this.prevZ = MathHelper.lerp(lr, this.prevZ, mc.player.getZ());
            this.FY5paa4gVa(mc.player, lx, ly, lz);
            this.yerrS6XrZ(lr);
         }
      }
   }

   public void yerrS6XrZ(double lr) {
      if (this.previewEntity == null || this.previewEntity.isRemoved()) {
         this.previewPrevInit = false;
      } else if (!this.previewPrevInit) {
         this.previewPrevX = this.previewEntity.getX();
         this.previewPrevY = this.previewEntity.getY();
         this.previewPrevZ = this.previewEntity.getZ();
         this.previewPrevInit = true;
      } else {
         double lx = this.previewPrevX;
         double ly = this.previewPrevY;
         double lz = this.previewPrevZ;
         this.previewPrevX = MathHelper.lerp(lr, this.previewPrevX, this.previewEntity.getX());
         this.previewPrevY = MathHelper.lerp(lr, this.previewPrevY, this.previewEntity.getY());
         this.previewPrevZ = MathHelper.lerp(lr, this.previewPrevZ, this.previewEntity.getZ());
         this.FY5paa4gVa(this.previewEntity, lx, ly, lz);
      }
   }

   public void FY5paa4gVa(LivingEntity entity, double lx, double ly, double lz) {
      if (entity != null) {
         double dx = entity.getX() - lx;
         double dy = entity.getY() - ly;
         double dz = entity.getZ() - lz;
         if (!(dx * dx + dz * dz < 0.0064)) {
            double speed = Math.sqrt(dx * dx + dy * dy + dz * dz);
            int count = (int)MathHelper.clamp((float)(speed / 0.4F), 1.0F, 16.0F);

            for (int i = 0; i < count; i++) {
               int rMTime = (int)((550 + this.rng.nextInt(300)) * this.dashLength.getValue());
               this.cubics.add(new Trails.DashCubic(new Trails.DashBase(entity, 0.04F, (float)i / count, rMTime)));
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && !(this.stateAnim < 0.05F) && !this.filteredCache.isEmpty()) {
         float ticks = e.getTickDelta();
         float alphaPC = this.stateAnim;
         float lightPC = this.lightAnim;
         int fsz = this.filteredCache.size();
         long nowMs = System.currentTimeMillis();
         MatrixStack matrix = e.getMatrixStack();
         Vec3d cam = mc.getEntityRenderDispatcher().camera.getCameraPos();
         double camX = cam.x;
         double camY = cam.y;
         double camZ = cam.z;
         Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
         float fCamYaw = mc.gameRenderer.getCamera().getYaw();
         float fCamPitch = mc.gameRenderer.getCamera().getPitch();
         Quaternionf camRot = mc.gameRenderer.getCamera().getRotation();
         camRot.transform(this.renderRight.set(1.0F, 0.0F, 0.0F));
         camRot.transform(this.renderUp.set(0.0F, 1.0F, 0.0F));
         this.bloomRotCache.identity().rotateY((float)Math.toRadians(-fCamYaw)).rotateX((float)Math.toRadians(fCamPitch));

         for (int i = 0; i < fsz; i++) {
            Trails.DashCubic cubic = this.filteredCache.get(i);
            Identifier tex = cubic.dashTexture.getCurrent(nowMs);
            if (tex != null) {
               float aPC = cubic.alphaAnim * alphaPC;
               float ext = 4.224F * aPC * 0.3F;
               int col = cubic.color;
               matrix.push();
               matrix.translate(cubic.getRenderX(ticks) - camX, cubic.getRenderY(ticks) - camY, cubic.getRenderZ(ticks) - camZ);
               this.g0AojJqJ(matrix, cubic.rotate, fCamYaw, fCamPitch);
               matrix.scale(-0.1F, -0.1F, 0.1F);
               PCwi9Oppn(
                  immediate.getBuffer(CUBIC_LAYER.apply(tex)),
                  matrix.peek().getPositionMatrix(),
                  -ext,
                  -ext,
                  ext,
                  ext,
                  ColorUtil.multDark(ColorUtil.overCol(col, -1, 0.4F), aPC)
               );
               matrix.pop();
            }
         }

         VertexConsumer bloomBuf = immediate.getBuffer(CUBIC_LAYER.apply(BLOOM_TEX));

         for (int ix = 0; ix < fsz; ix++) {
            Trails.DashCubic cubic = this.filteredCache.get(ix);
            float aPC = cubic.alphaAnim * alphaPC;
            float base = 4.224F * aPC * 0.3F;
            float timePcOf = 1.0F - cubic.cachedTimePC;
            int col = cubic.color;
            int baseCol = ColorUtil.overCol(col, -1, 0.18F);
            matrix.push();
            matrix.translate(cubic.getRenderX(ticks) - camX, cubic.getRenderY(ticks) - camY, cubic.getRenderZ(ticks) - camZ);
            matrix.multiply(this.bloomRotCache);
            matrix.scale(-0.1F, -0.1F, 0.1F);
            Matrix4f mat = matrix.peek().getPositionMatrix();
            PCwi9Oppn(bloomBuf, mat, -base * 6.0F, -base * 6.0F, base * 6.0F, base * 6.0F, ColorUtil.swapAlpha(baseCol, 15.0F * aPC));
            PCwi9Oppn(bloomBuf, mat, -base * 2.2F, -base * 2.2F, base * 2.2F, base * 2.2F, ColorUtil.swapAlpha(baseCol, 70.0F * aPC));
            PCwi9Oppn(bloomBuf, mat, -base * 1.1F, -base * 1.1F, base * 1.1F, base * 1.1F, ColorUtil.swapAlpha(baseCol, 140.0F * aPC));
            if (lightPC > 0.0F) {
               float aMul = aPC * lightPC;
               float bigExt = base * (1.0F + 8.0F * timePcOf * aMul);
               PCwi9Oppn(bloomBuf, mat, -bigExt, -bigExt, bigExt, bigExt, ColorUtil.swapAlpha(ColorUtil.multDark(baseCol, aMul / 4.0F), 95.0F * aMul));
            }

            matrix.pop();
         }

         immediate.draw();
      }
   }

   public void g0AojJqJ(MatrixStack m, float[] rotate, float camYaw, float camPitch) {
      if (this.rotateMode.is("Движение")) {
         m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-rotate[0]));
         m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rotate[1]));
      } else {
         m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-camYaw));
         m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
      }
   }

   public static void ueUNzQE(VertexConsumer buf, Matrix4f mat, Vector3f right, Vector3f up, float s, float cx, float cy, float cz, int color) {
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      int a = color >> 24 & 0xFF;
      float rx = right.x * s;
      float ry = right.y * s;
      float rz = right.z * s;
      float ux = up.x * s;
      float uy = up.y * s;
      float uz = up.z * s;
      buf.vertex(mat, cx - rx + ux, cy - ry + uy, cz - rz + uz).color(r, g, b, a);
      buf.vertex(mat, cx + rx + ux, cy + ry + uy, cz + rz + uz).color(r, g, b, a);
      buf.vertex(mat, cx + rx - ux, cy + ry - uy, cz + rz - uz).color(r, g, b, a);
      buf.vertex(mat, cx - rx - ux, cy - ry - uy, cz - rz - uz).color(r, g, b, a);
   }

   public static void PCwi9Oppn(VertexConsumer buf, Matrix4f mat, float x1, float y1, float x2, float y2, int color) {
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      int a = color >> 24 & 0xFF;
      buf.vertex(mat, x1, y1, 0.0F).color(r, g, b, a).texture(0.0F, 1.0F);
      buf.vertex(mat, x2, y1, 0.0F).color(r, g, b, a).texture(1.0F, 1.0F);
      buf.vertex(mat, x2, y2, 0.0F).color(r, g, b, a).texture(1.0F, 0.0F);
      buf.vertex(mat, x1, y2, 0.0F).color(r, g, b, a).texture(0.0F, 0.0F);
   }

   public int iXiylF() {
      return this.colorMode.is("Случайный") ? Color.getHSBColor(this.rng.nextInt(255) / 255.0F, 1.0F, 1.0F).getRGB() | 0xFF000000 : ColorUtil.fade(0);
   }

   public static float ZWC3J0IEI(double mx, double mz) {
      int y = (int)(Math.toDegrees(Math.atan2(mz, mx)) - 90.0);
      return y < 0 ? y + 360 : y;
   }

   static {
      for (int i = 1; i <= 21; i++) {
         DASH_TEXTURES.add(Identifier.of("client", "textures/dash_cubes/dashcubic" + i + ".png"));
      }

      for (int g = 1; g <= GROUP_SIZES.length; g++) {
         List<Identifier> grp = new ArrayList<>();

         for (int f = 1; f <= GROUP_SIZES[g - 1]; f++) {
            grp.add(Identifier.of("client", "textures/dash_cubes/group_dashs/group" + g + "/dashcubic" + f + ".png"));
         }

         DASH_ANIM_GROUPS.add(grp);
      }

      SPARK_PIPELINE = RenderPipelines.register(
         RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/trails/spark"))
            .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
      );
      SPARK_LAYER = RenderLayer.of("trails_spark", RenderSetup.builder(SPARK_PIPELINE).expectedBufferSize(16384).build());
      CUBIC_PIPELINE = RenderPipelines.register(
         RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
            .withLocation(Identifier.of("client", "pipeline/trails/cubic"))
            .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
            .withCull(false)
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(BlendFunction.LIGHTNING)
            .build()
      );
      CUBIC_LAYER = Util.memoize(
         tex -> RenderLayer.of("trails_cubic", RenderSetup.builder(CUBIC_PIPELINE).texture("Sampler0", tex).translucent().expectedBufferSize(1536).build())
      );
   }

   @Environment(EnvType.CLIENT)
   public static class DashBase {
      public final int entityId;
      public double motionX;
      public double motionY;
      public double motionZ;
      public double posX;
      public double posY;
      public double posZ;
      public double prevPosX;
      public double prevPosY;
      public double prevPosZ;
      public final int rMTime;
      public final float yaw;
      public final float prevYaw;

      public DashBase(LivingEntity entity, float speed, float offsetPC, int rmTime) {
         this.entityId = entity.getId();
         this.rMTime = rmTime;
         this.yaw = entity.getYaw();
         this.prevYaw = entity.lastYaw;
         double mx = -(entity.lastRenderX - entity.getX());
         double my = -(entity.lastRenderY - entity.getY());
         double mz = -(entity.lastRenderZ - entity.getZ());
         this.motionX = mx;
         this.motionY = my;
         this.motionZ = mz;
         float h = entity.getHeight();
         float swimDiv = entity.isSubmergedInWater() ? 2.4F : 1.0F;
         this.posX = entity.lastRenderX - mx * offsetPC + (-0.0875 + 0.175 * Math.random());
         this.posY = entity.lastRenderY - my * offsetPC + (h / swimDiv / 3.0 + h / swimDiv / 4.0 * Math.random() * 2.7);
         this.posZ = entity.lastRenderZ - mz * offsetPC + (-0.0875 + 0.175 * Math.random());
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.motionX *= speed;
         this.motionY *= speed;
         this.motionZ *= speed;
      }
   }

   @Environment(EnvType.CLIENT)
   public class DashCubic {
      public float alphaAnim = 0.0F;
      public float alphaTarget = 1.0F;
      public float cachedTimePC = 0.0F;
      public final long startTime = System.currentTimeMillis();
      public final Trails.DashBase base;
      public final int color;
      public final float[] rotate = new float[2];
      public final List<Trails.DashSpark> sparks = new ArrayList<>(4);
      public final Trails.DashTexture dashTexture;

      public DashCubic(Trails.DashBase base) {
         this.base = base;
         this.color = Trails.this.iXiylF();
         this.dashTexture = Trails.this.new DashTexture();
         this.recomputeRotate(IMinecraft.mc.gameRenderer.getCamera().getPitch());
      }

      public void recomputeRotate(float cameraPitch) {
         double spd = Math.sqrt(this.base.motionX * this.base.motionX + this.base.motionZ * this.base.motionZ);
         if (spd < 5.0E-4) {
            this.rotate[0] = (float)(360.0 * Math.random());
            this.rotate[1] = cameraPitch;
         } else {
            float motYaw = Trails.ZWC3J0IEI(this.base.motionX, this.base.motionZ);
            this.rotate[0] = motYaw - 60.0F - (this.base.prevYaw - this.base.yaw) * 3.0F;
            float diff = Math.abs(motYaw + 26.3F - this.base.yaw) % 360.0F;
            if (diff > 180.0F) {
               diff = 360.0F - diff;
            }

            this.rotate[1] = !(diff < 10.0F) && !(diff > 160.0F) ? cameraPitch : -90.0F;
         }
      }

      public double getRenderX(float pt) {
         return this.base.prevPosX + (this.base.posX - this.base.prevPosX) * pt;
      }

      public double getRenderY(float pt) {
         return this.base.prevPosY + (this.base.posY - this.base.prevPosY) * pt;
      }

      public double getRenderZ(float pt) {
         return this.base.prevPosZ + (this.base.posZ - this.base.prevPosZ) * pt;
      }

      public void motionProcess(Trails.DashCubic next, long nowMs, float cameraPitch) {
         this.base.prevPosX = this.base.posX;
         this.base.prevPosY = this.base.posY;
         this.base.prevPosZ = this.base.posZ;
         this.base.motionX = (next != null ? next.base.motionX : this.base.motionX) / 1.05;
         this.base.posX = this.base.posX + 5.0 * this.base.motionX;
         this.base.motionY = (next != null ? next.base.motionY : this.base.motionY) / 1.05;
         this.base.posY = this.base.posY + 5.0 * this.base.motionY / (this.base.motionY < 0.0 ? 1.0 : 3.5);
         this.base.motionZ = (next != null ? next.base.motionZ : this.base.motionZ) / 1.05;
         this.base.posZ = this.base.posZ + 5.0 * this.base.motionZ;
         this.recomputeRotate(cameraPitch);
         int n = this.sparks.size();

         for (int j = 0; j < n; j++) {
            this.sparks.get(j).update(nowMs);
         }

         for (int j = this.sparks.size() - 1; j >= 0; j--) {
            if (this.sparks.get(j).dead) {
               this.sparks.remove(j);
            }
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static class DashSpark {
      public double posX;
      public double posY;
      public double posZ;
      public double prevX;
      public double prevY;
      public double prevZ;
      public boolean dead = false;
      public float cachedAlphaPC = 1.0F;
      public final double sinYaw;
      public final double cosYaw;
      public final double cosPitchOffset;
      public final double speed = Math.random() / 50.0;
      public final long startTime = System.currentTimeMillis();

      public DashSpark() {
         double yaw = Math.random() * Math.PI * 2.0;
         double pitch = Math.toRadians(-90.0 + Math.random() * 180.0 - 90.0);
         this.sinYaw = Math.sin(yaw);
         this.cosYaw = Math.cos(yaw);
         this.cosPitchOffset = Math.cos(pitch);
      }

      public void update(long nowMs) {
         float timePC = MathHelper.clamp((float)(nowMs - this.startTime) / 1000.0F, 0.0F, 1.0F);
         this.dead = timePC >= 1.0F;
         this.cachedAlphaPC = 1.0F - timePC;
         this.prevX = this.posX;
         this.prevY = this.posY;
         this.prevZ = this.posZ;
         this.posX = this.posX + this.sinYaw * this.speed;
         this.posY = this.posY + this.cosPitchOffset * this.speed;
         this.posZ = this.posZ + this.cosYaw * this.speed;
      }

      public double getRenderX(float pt) {
         return this.prevX + (this.posX - this.prevX) * pt;
      }

      public double getRenderY(float pt) {
         return this.prevY + (this.posY - this.prevY) * pt;
      }

      public double getRenderZ(float pt) {
         return this.prevZ + (this.posZ - this.prevZ) * pt;
      }
   }

   @Environment(EnvType.CLIENT)
   public class DashTexture {
      public final List<Identifier> textures;
      public final boolean animated;
      public final long spawnTime = System.currentTimeMillis();
      public final long animDur;

      public DashTexture() {
         boolean doAnim = Trails.this.rng.nextInt(100) > 40 && !Trails.DASH_ANIM_GROUPS.isEmpty();
         this.animated = doAnim;
         if (doAnim) {
            this.textures = Trails.DASH_ANIM_GROUPS.get(Trails.this.rng.nextInt(Trails.DASH_ANIM_GROUPS.size()));
            this.animDur = (long)((550 + Trails.this.rng.nextInt(300)) * Trails.this.dashLength.getValue());
         } else {
            this.textures = Trails.DASH_TEXTURES.isEmpty()
               ? List.of()
               : List.of(Trails.DASH_TEXTURES.get(Trails.this.rng.nextInt(Trails.DASH_TEXTURES.size())));
            this.animDur = 0L;
         }
      }

      public Identifier getCurrent(long nowMs) {
         if (this.textures.isEmpty()) {
            return null;
         } else if (this.animated && this.textures.size() > 1 && this.animDur > 0L) {
            int idx = (int)((nowMs - this.spawnTime) / 80L % this.textures.size());
            return this.textures.get(idx);
         } else {
            return this.textures.get(0);
         }
      }
   }
}
