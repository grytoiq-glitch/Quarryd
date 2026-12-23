package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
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
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Fire Flies",
   desc = "Светлячки вокруг игрока",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class FireFlies extends Module {
   public static final long MAX_PART_ALIVE_TIME = 5500L;
   public static final RenderPipeline FLY_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("mytheria", "pipeline/fireflies"))
         .withVertexShader("core/position_tex_color")
         .withFragmentShader("core/position_tex_color")
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .build()
   );
   public static final RenderPipeline TRAIL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("mytheria", "pipeline/fireflies_trail"))
         .withVertexShader("core/position_color")
         .withFragmentShader("core/position_color")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .build()
   );
   public static final RenderPipeline SPARK_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation(Identifier.of("mytheria", "pipeline/fireflies_spark"))
         .withVertexShader("core/position_color")
         .withFragmentShader("core/position_color")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .build()
   );
   public static final Identifier FIRE_PART_TEX = Identifier.of("client", "textures/particles/circle.png");
   public static final Identifier BLOOM_TEX = Identifier.of("client", "textures/particles/glow.png");
   public static final RenderLayer FLY_LAYER = RenderLayer.of(
      "mytheria_fireflies", RenderSetup.builder(FLY_PIPELINE).texture("Sampler0", FIRE_PART_TEX).translucent().expectedBufferSize(8192).build()
   );
   public static final RenderLayer BLOOM_LAYER = RenderLayer.of(
      "mytheria_fireflies_bloom", RenderSetup.builder(FLY_PIPELINE).texture("Sampler0", BLOOM_TEX).translucent().expectedBufferSize(8192).build()
   );
   public static final RenderLayer TRAIL_LAYER = RenderLayer.of(
      "mytheria_fireflies_trail", RenderSetup.builder(TRAIL_PIPELINE).translucent().expectedBufferSize(16384).build()
   );
   public static final RenderLayer SPARK_LAYER = RenderLayer.of(
      "mytheria_fireflies_spark", RenderSetup.builder(SPARK_PIPELINE).translucent().expectedBufferSize(16384).build()
   );
   public ModeSetting colorMode = new ModeSetting(this, "Цвет", "Европа", "Свой", "Тема");
   public ColorSetting pickColor = new ColorSetting(this, "Свой цвет", ColorUtil.getColor(255, 70, 0, 255)).setVisible(() -> this.colorMode.is("Свой"));
   public BooleanSetting darkImprint = new BooleanSetting(this, "Тёмный след", false);
   public BooleanSetting lighting = new BooleanSetting(this, "Свечение", false);
   public SliderSetting spawnDelay = new SliderSetting(this, "Задержка спавна", 3.0F, 1.0F, 10.0F, 1.0F);
   public final List<FireFlies.FirePart> fireParts = new ArrayList<>();
   public static final Identifier SPARK_GLOW_TEX = Identifier.of("client", "textures/particles/glow.png");
   public static final RenderLayer SPARK_GLOW_LAYER = RenderLayer.of(
      "mytheria_fireflies_spark_glow", RenderSetup.builder(FLY_PIPELINE).texture("Sampler0", SPARK_GLOW_TEX).translucent().expectedBufferSize(8192).build()
   );

   @Override
   public void onDisable() {
      super.onDisable();
      this.fireParts.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.fireParts.clear();
   }

   public int LvMSDhY() {
      if (this.colorMode.is("Европа")) {
         return Color.getHSBColor((float)Math.random(), 1.0F, 1.0F).getRGB();
      } else {
         return this.colorMode.is("Тема") ? ColorUtil.client() : this.pickColor.getValue();
      }
   }

   public static float DXQvjCVdJqRW(double min, double max) {
      return (float)ThreadLocalRandom.current().nextDouble(min, Math.max(max, min + 1.0E-6));
   }

   public Vec3d EuSRMHseB(double rangeXZ, double rangeY) {
      Vec3d pos = this.WJMIs1vIMCnS(rangeXZ, rangeY);

      for (int i = 0; i < 30; i++) {
         double dx = pos.x - mc.player.getX();
         double dz = pos.z - mc.player.getZ();
         if (this.YhjoYLKVx(pos.x, pos.y, pos.z) || Math.sqrt(dx * dx + dz * dz) < rangeXZ / 3.0) {
            pos = this.WJMIs1vIMCnS(rangeXZ, rangeY);
         }
      }

      return pos;
   }

   public Vec3d WJMIs1vIMCnS(double rangeXZ, double rangeY) {
      return mc.player.getEntityPos().add(DXQvjCVdJqRW(-rangeXZ, rangeXZ), DXQvjCVdJqRW(-rangeY / 3.0, rangeY), DXQvjCVdJqRW(-rangeXZ, rangeXZ));
   }

   public boolean YhjoYLKVx(double x, double y, double z) {
      BlockState state = mc.world.getBlockState(BlockPos.ofFloored(x, y, z));
      return !state.isAir() && state.getFluidState().isEmpty() && !state.isReplaceable();
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         if (mc.player.age == 1) {
            this.fireParts.forEach(FireFlies.FirePart::setToRemove);
         }

         this.fireParts.forEach(FireFlies.FirePart::updatePart);
         this.fireParts.removeIf(FireFlies.FirePart::isToRemove);
         if (mc.player.age % (this.spawnDelay.getValue().intValue() + 1) == 0) {
            int color = this.LvMSDhY();
            this.fireParts.add(new FireFlies.FirePart(this.EuSRMHseB(10.0, 4.0), 5500.0F, color));
            this.fireParts.add(new FireFlies.FirePart(this.EuSRMHseB(6.0, 5.0), 5500.0F, color));
         }
      }
   }

   @EventHandler
   public void onRender(EventRender3D e) {
      if (mc.player != null && mc.world != null && !this.fireParts.isEmpty()) {
         float pTicks = e.getTickDelta();
         Vec3d cameraPos = mc.gameRenderer.getCamera().getCameraPos();
         Quaternionf cameraRotation = mc.gameRenderer.getCamera().getRotation();
         Vector3f right = cameraRotation.transform(new Vector3f(1.0F, 0.0F, 0.0F));
         Vector3f up = cameraRotation.transform(new Vector3f(0.0F, 1.0F, 0.0F));
         Vector3f forward = cameraRotation.transform(new Vector3f(0.0F, 0.0F, -1.0F));
         MatrixStack matrices = e.getMatrixStack();
         Matrix4f matrix = matrices.peek().getPositionMatrix();
         Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
         VertexConsumer trailConsumer = consumers.getBuffer(TRAIL_LAYER);

         for (FireFlies.FirePart part : this.fireParts) {
            if (!this.Ig2HCarGuRAA(part, cameraPos, forward)) {
               this.oThhMHcJSIu(trailConsumer, matrix, part, cameraPos);
            }
         }

         consumers.draw(TRAIL_LAYER);
         if (this.lighting.getValue()) {
            VertexConsumer glowConsumer = consumers.getBuffer(SPARK_GLOW_LAYER);

            for (FireFlies.FirePart partx : this.fireParts) {
               if (!this.Ig2HCarGuRAA(partx, cameraPos, forward)) {
                  this.ZS4NUpkth(glowConsumer, matrix, partx, cameraPos, right, up, pTicks);
               }
            }

            consumers.draw(SPARK_GLOW_LAYER);
         }

         VertexConsumer sparkConsumer = consumers.getBuffer(SPARK_LAYER);

         for (FireFlies.FirePart partxx : this.fireParts) {
            if (!this.Ig2HCarGuRAA(partxx, cameraPos, forward)) {
               this.skVmqkXMS5RB(sparkConsumer, matrix, partxx, cameraPos, right, up, pTicks);
            }
         }

         consumers.draw(SPARK_LAYER);
         VertexConsumer flyConsumer = consumers.getBuffer(FLY_LAYER);

         for (FireFlies.FirePart partxxx : this.fireParts) {
            if (!this.Ig2HCarGuRAA(partxxx, cameraPos, forward)) {
               this.dEyvBQmVNY(flyConsumer, matrix, partxxx, cameraPos, right, up, pTicks, false);
            }
         }

         consumers.draw(FLY_LAYER);
         if (this.lighting.getValue()) {
            VertexConsumer bloomConsumer = consumers.getBuffer(BLOOM_LAYER);

            for (FireFlies.FirePart partxxxx : this.fireParts) {
               if (!this.Ig2HCarGuRAA(partxxxx, cameraPos, forward)) {
                  this.dEyvBQmVNY(bloomConsumer, matrix, partxxxx, cameraPos, right, up, pTicks, true);
               }
            }

            consumers.draw(BLOOM_LAYER);
         }
      }
   }

   public boolean Ig2HCarGuRAA(FireFlies.FirePart part, Vec3d cameraPos, Vector3f forward) {
      float px = (float)(part.pos.x - cameraPos.x);
      float py = (float)(part.pos.y - cameraPos.y);
      float pz = (float)(part.pos.z - cameraPos.z);
      return px * forward.x + py * forward.y + pz * forward.z < -2.0F;
   }

   public void ZS4NUpkth(VertexConsumer consumer, Matrix4f matrix, FireFlies.FirePart part, Vec3d cameraPos, Vector3f right, Vector3f up, float pTicks) {
      if (!part.sparkParts.isEmpty()) {
         double dist = mc.player.squaredDistanceTo(part.pos.x, part.pos.y + 1.6, part.pos.z);
         float size = 0.035F + 0.02F * MathHelper.clamp(1.0F - ((float)Math.sqrt(dist) - 3.0F) / 10.0F, 0.0F, 1.0F);

         for (FireFlies.SparkPart spark : part.sparkParts) {
            float life = (float)spark.timePC();
            int color = HnjkFxZn(part.color, azjppmOEUZ3p(part.color) * (1.0F - life) * 0.3F);
            Vec3d pos = new Vec3d(spark.getRenderPosX(pTicks), spark.getRenderPosY(pTicks), spark.getRenderPosZ(pTicks));
            this.Ycpimf(consumer, matrix, pos, cameraPos, right, up, size * (1.4F - life), color);
         }
      }
   }

   public void dEyvBQmVNY(
      VertexConsumer consumer, Matrix4f matrix, FireFlies.FirePart part, Vec3d cameraPos, Vector3f right, Vector3f up, float pTicks, boolean bloomPass
   ) {
      float alphaPC = part.getAlphaPC();
      if (!(alphaPC <= 0.004F)) {
         int color = HnjkFxZn(part.color, azjppmOEUZ3p(part.color) * alphaPC);
         float brightness = SoZiCZKwkctX(color);
         int bodyColor = EZupYEI(color, azjppmOEUZ3p(color) / 255.0F * brightness * 0.3F);
         Vec3d pos = part.getRenderPosVec(pTicks);
         float half = 0.04F * alphaPC;
         if (bloomPass) {
            bodyColor = HnjkFxZn(bodyColor, azjppmOEUZ3p(bodyColor) * 0.3F);
            half *= 5.0F;
         }

         this.Ycpimf(consumer, matrix, pos, cameraPos, right, up, half, bodyColor);
      }
   }

   public void oThhMHcJSIu(VertexConsumer consumer, Matrix4f matrix, FireFlies.FirePart part, Vec3d cameraPos) {
      if (part.trailParts.size() >= 2) {
         int baseColor = HnjkFxZn(part.color, azjppmOEUZ3p(part.color) * part.getAlphaPC());
         if (this.darkImprint.getValue()) {
            baseColor = fQvYDFDch(baseColor, 0.3F);
         }

         double distToPart = mc.player.squaredDistanceTo(part.pos.x, part.pos.y + 1.6, part.pos.z);
         float widthFactor = MathHelper.clamp(1.0F - ((float)Math.sqrt(distToPart) - 3.0F) / 20.0F, 0.0F, 1.0F);
         float halfWidth = 0.012F * widthFactor + 1.0E-4F;
         int pointsCount = part.trailParts.size();

         for (int i = 0; i < pointsCount - 1; i++) {
            FireFlies.TrailPart a = part.trailParts.get(i);
            FireFlies.TrailPart b = part.trailParts.get(i + 1);
            float sizePC = (float)i / pointsCount;
            float sizePC2 = (float)(i + 1) / pointsCount;
            int c1 = this.GmCb0awt2a(baseColor, part.getAlphaPC(), sizePC);
            int c2 = this.GmCb0awt2a(baseColor, part.getAlphaPC(), sizePC2);
            this.YUlrWJ(consumer, matrix, a, b, cameraPos, halfWidth, c1, c2);
         }
      }
   }

   public int GmCb0awt2a(int baseColor, float alphaPC, float sizePC) {
      float wave = PqtPWbnr(sizePC);
      int c = HnjkFxZn(baseColor, azjppmOEUZ3p(baseColor) * alphaPC * wave);
      return EZupYEI(c, azjppmOEUZ3p(c) / 255.0F * SoZiCZKwkctX(c) * 0.25F * sizePC);
   }

   public void YUlrWJ(VertexConsumer consumer, Matrix4f matrix, FireFlies.TrailPart a, FireFlies.TrailPart b, Vec3d cameraPos, float halfWidth, int c1, int c2) {
      float ax = (float)(a.x - cameraPos.x);
      float ay = (float)(a.y - cameraPos.y);
      float az = (float)(a.z - cameraPos.z);
      float bx = (float)(b.x - cameraPos.x);
      float by = (float)(b.y - cameraPos.y);
      float bz = (float)(b.z - cameraPos.z);
      float dx = bx - ax;
      float dy = by - ay;
      float dz = bz - az;
      float cx = ay * dz - az * dy;
      float cy = az * dx - ax * dz;
      float cz = ax * dy - ay * dx;
      float len = (float)Math.sqrt(cx * cx + cy * cy + cz * cz);
      if (!(len < 1.0E-6F)) {
         cx = cx / len * halfWidth;
         cy = cy / len * halfWidth;
         cz = cz / len * halfWidth;
         this.FaOQbvCih(consumer, matrix, ax - cx, ay - cy, az - cz, c1);
         this.FaOQbvCih(consumer, matrix, ax + cx, ay + cy, az + cz, c1);
         this.FaOQbvCih(consumer, matrix, bx + cx, by + cy, bz + cz, c2);
         this.FaOQbvCih(consumer, matrix, bx - cx, by - cy, bz - cz, c2);
      }
   }

   public void skVmqkXMS5RB(VertexConsumer consumer, Matrix4f matrix, FireFlies.FirePart part, Vec3d cameraPos, Vector3f right, Vector3f up, float pTicks) {
      if (part.sparkParts.size() >= 2) {
         double distToPart = mc.player.squaredDistanceTo(part.pos.x, part.pos.y + 1.6, part.pos.z);
         float pointsScale = 0.25F + 5.0F * MathHelper.clamp(1.0F - ((float)Math.sqrt(distToPart) - 3.0F) / 10.0F, 0.0F, 1.0F);
         float half = pointsScale * 0.0012F;
         float alphaPC = part.getAlphaPC();

         for (FireFlies.SparkPart spark : part.sparkParts) {
            float timePC = (float)spark.timePC();
            int c = w2n6CtwIQnf(-1, part.color, timePC);
            c = HnjkFxZn(c, azjppmOEUZ3p(part.color) * alphaPC * (1.0F - timePC * timePC * timePC));
            Vec3d pos = new Vec3d(spark.getRenderPosX(pTicks), spark.getRenderPosY(pTicks), spark.getRenderPosZ(pTicks));
            this.h3kxGQct(consumer, matrix, pos, cameraPos, right, up, half, c);
         }
      }
   }

   public void h3kxGQct(VertexConsumer consumer, Matrix4f matrix, Vec3d pos, Vec3d cameraPos, Vector3f right, Vector3f up, float half, int color) {
      float px = (float)(pos.x - cameraPos.x);
      float py = (float)(pos.y - cameraPos.y);
      float pz = (float)(pos.z - cameraPos.z);
      float rx = right.x * half;
      float ry = right.y * half;
      float rz = right.z * half;
      float ux = up.x * half;
      float uy = up.y * half;
      float uz = up.z * half;
      this.FaOQbvCih(consumer, matrix, px - rx - ux, py - ry - uy, pz - rz - uz, color);
      this.FaOQbvCih(consumer, matrix, px - rx + ux, py - ry + uy, pz - rz + uz, color);
      this.FaOQbvCih(consumer, matrix, px + rx + ux, py + ry + uy, pz + rz + uz, color);
      this.FaOQbvCih(consumer, matrix, px + rx - ux, py + ry - uy, pz + rz - uz, color);
   }

   public void Ycpimf(VertexConsumer consumer, Matrix4f matrix, Vec3d pos, Vec3d cameraPos, Vector3f right, Vector3f up, float half, int color) {
      float px = (float)(pos.x - cameraPos.x);
      float py = (float)(pos.y - cameraPos.y);
      float pz = (float)(pos.z - cameraPos.z);
      float rx = right.x * half;
      float ry = right.y * half;
      float rz = right.z * half;
      float ux = up.x * half;
      float uy = up.y * half;
      float uz = up.z * half;
      float r = (color >> 16 & 0xFF) / 255.0F;
      float g = (color >> 8 & 0xFF) / 255.0F;
      float b = (color & 0xFF) / 255.0F;
      float a = (color >>> 24 & 0xFF) / 255.0F;
      consumer.vertex(matrix, px - rx - ux, py - ry - uy, pz - rz - uz).texture(0.0F, 0.0F).color(r, g, b, a);
      consumer.vertex(matrix, px - rx + ux, py - ry + uy, pz - rz + uz).texture(0.0F, 1.0F).color(r, g, b, a);
      consumer.vertex(matrix, px + rx + ux, py + ry + uy, pz + rz + uz).texture(1.0F, 1.0F).color(r, g, b, a);
      consumer.vertex(matrix, px + rx - ux, py + ry - uy, pz + rz - uz).texture(1.0F, 0.0F).color(r, g, b, a);
   }

   public void FaOQbvCih(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, int color) {
      consumer.vertex(matrix, x, y, z)
         .color((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24 & 0xFF) / 255.0F);
   }

   public static float azjppmOEUZ3p(int color) {
      return color >>> 24 & 0xFF;
   }

   public static int HnjkFxZn(int color, float alpha) {
      int a = MathHelper.clamp(Math.round(alpha), 0, 255);
      return color & 16777215 | a << 24;
   }

   public static float SoZiCZKwkctX(int color) {
      float[] hsb = Color.RGBtoHSB(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, null);
      return hsb[2];
   }

   public static int fQvYDFDch(int color, float factor) {
      int r = (int)((color >> 16 & 0xFF) * factor);
      int g = (int)((color >> 8 & 0xFF) * factor);
      int b = (int)((color & 0xFF) * factor);
      return color & 0xFF000000 | r << 16 | g << 8 | b;
   }

   public static int w2n6CtwIQnf(int from, int to, float t) {
      t = MathHelper.clamp(t, 0.0F, 1.0F);
      int r = MathHelper.lerp(t, from >> 16 & 0xFF, to >> 16 & 0xFF);
      int g = MathHelper.lerp(t, from >> 8 & 0xFF, to >> 8 & 0xFF);
      int b = MathHelper.lerp(t, from & 0xFF, to & 0xFF);
      int a = MathHelper.lerp(t, from >>> 24 & 0xFF, to >>> 24 & 0xFF);
      return a << 24 | r << 16 | g << 8 | b;
   }

   public static int EZupYEI(int color, float t) {
      int a = color >>> 24 & 0xFF;
      int mixed = w2n6CtwIQnf(color, -1, MathHelper.clamp(t, 0.0F, 1.0F));
      return mixed & 16777215 | a << 24;
   }

   public static float PqtPWbnr(float t) {
      float v = 2.0F * t - 1.0F;
      return 1.0F - v * v;
   }

   @Environment(EnvType.CLIENT)
   public class FirePart {
      public final List<FireFlies.TrailPart> trailParts = new ArrayList<>();
      public final List<FireFlies.SparkPart> sparkParts = new ArrayList<>();
      public Vec3d prevPos;
      public Vec3d pos;
      public float alphaAnim = 0.0F;
      public float alphaTarget = 1.0F;
      public int msChangeSideRate = this.getMsChangeSideRate();
      public final int color;
      public float moveYawSet = FireFlies.DXQvjCVdJqRW(0.0, 360.0);
      public float speed = FireFlies.DXQvjCVdJqRW(0.08, 0.175);
      public float yMotion = FireFlies.DXQvjCVdJqRW(-0.075, 0.1);
      public float moveYaw = this.moveYawSet;
      public final float maxAlive;
      public final long startTime = System.currentTimeMillis();
      public long rateTimer = this.startTime;
      public boolean toRemove;

      public FirePart(Vec3d pos, float maxAlive, int color) {
         this.color = color;
         this.pos = pos;
         this.prevPos = pos;
         this.maxAlive = maxAlive;
      }

      public float getTimePC() {
         return MathHelper.clamp((float)(System.currentTimeMillis() - this.startTime) / this.maxAlive, 0.0F, 1.0F);
      }

      public float getAlphaPC() {
         return this.alphaAnim;
      }

      public Vec3d getRenderPosVec(float pTicks) {
         return this.pos.add(-(this.prevPos.x - this.pos.x) * pTicks, -(this.prevPos.y - this.pos.y) * pTicks, -(this.prevPos.z - this.pos.z) * pTicks);
      }

      public void updatePart() {
         this.alphaAnim = this.alphaAnim + MathHelper.clamp(this.alphaTarget - this.alphaAnim, -0.02F, 0.02F) * 2.0F;
         this.alphaAnim = MathHelper.clamp(this.alphaAnim, 0.0F, 1.0F);
         if (System.currentTimeMillis() - this.rateTimer >= this.msChangeSideRate) {
            this.msChangeSideRate = this.getMsChangeSideRate();
            this.rateTimer = System.currentTimeMillis();
            this.moveYawSet = FireFlies.DXQvjCVdJqRW(0.0, 360.0);
         }

         this.moveYaw = MathHelper.lerp(0.065F, this.moveYaw, this.moveYawSet);
         this.speed /= 1.005F;
         float motionX = -MathHelper.sin((float)Math.toRadians(this.moveYaw)) * this.speed;
         float motionZ = MathHelper.cos((float)Math.toRadians(this.moveYaw)) * this.speed;
         this.prevPos = this.pos;
         float scaleBox = 0.1F;
         boolean colliding = !IMinecraft.mc
            .world
            .isSpaceEmpty(
               new Box(
                  this.pos.x - scaleBox / 2.0F,
                  this.pos.y,
                  this.pos.z - scaleBox / 2.0F,
                  this.pos.x + scaleBox / 2.0F,
                  this.pos.y + scaleBox,
                  this.pos.z + scaleBox / 2.0F
               )
            );
         float delente = colliding ? 0.3F : 1.0F;
         this.yMotion /= 1.02F;
         this.pos = this.pos.add(motionX / delente, this.yMotion / delente, motionZ / delente);
         if (this.getTimePC() >= 1.0F) {
            this.alphaTarget = 0.0F;
            if (this.getAlphaPC() < 0.004F) {
               this.setToRemove();
            }
         }

         this.trailParts.add(new FireFlies.TrailPart(this, 500));
         this.trailParts.removeIf(FireFlies.TrailPart::toRemove);

         for (int i = 0; i < 2; i++) {
            this.sparkParts.add(new FireFlies.SparkPart(this, 600));
         }

         this.sparkParts.forEach(FireFlies.SparkPart::motionSparkProcess);
         this.sparkParts.removeIf(FireFlies.SparkPart::toRemove);
      }

      public void setToRemove() {
         this.toRemove = true;
      }

      public boolean isToRemove() {
         return this.toRemove;
      }

      public int getMsChangeSideRate() {
         return (int)FireFlies.DXQvjCVdJqRW(300.5, 900.5);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class SparkPart {
      public double posX;
      public double posY;
      public double posZ;
      public double prevPosX;
      public double prevPosY;
      public double prevPosZ;
      public double speed = Math.random() / 50.0;
      public final float radianYaw = (float)Math.random() * 360.0F;
      public final float radianPitch = -45.0F + (float)Math.random() * 90.0F;
      public final long startTime = System.currentTimeMillis();
      public final int maxTime;

      public SparkPart(FireFlies.FirePart part, int maxTime) {
         this.maxTime = maxTime;
         this.posX = part.pos.x;
         this.posY = part.pos.y;
         this.posZ = part.pos.z;
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
      }

      public double timePC() {
         return MathHelper.clamp((float)(System.currentTimeMillis() - this.startTime) / this.maxTime, 0.0F, 1.0F);
      }

      public boolean toRemove() {
         return this.timePC() >= 1.0;
      }

      public void motionSparkProcess() {
         float radYaw = (float)Math.toRadians(this.radianYaw);
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.posX = this.posX + MathHelper.sin(radYaw) * this.speed;
         this.posY = this.posY + MathHelper.cos((float)Math.toRadians(this.radianPitch - 90.0F)) * this.speed;
         this.posZ = this.posZ + MathHelper.cos(radYaw) * this.speed;
         this.speed /= 1.2;
      }

      public double getRenderPosX(float pTicks) {
         return this.prevPosX + (this.posX - this.prevPosX) * pTicks;
      }

      public double getRenderPosY(float pTicks) {
         return this.prevPosY + (this.posY - this.prevPosY) * pTicks;
      }

      public double getRenderPosZ(float pTicks) {
         return this.prevPosZ + (this.posZ - this.prevPosZ) * pTicks;
      }
   }

   @Environment(EnvType.CLIENT)
   public static class TrailPart {
      public final double x;
      public final double y;
      public final double z;
      public final long startTime = System.currentTimeMillis();
      public final int maxTime;

      public TrailPart(FireFlies.FirePart part, int maxTime) {
         this.maxTime = maxTime;
         this.x = part.pos.x;
         this.y = part.pos.y;
         this.z = part.pos.z;
      }

      public boolean toRemove() {
         return System.currentTimeMillis() - this.startTime >= this.maxTime;
      }
   }
}
