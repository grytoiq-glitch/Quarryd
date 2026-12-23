package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.Collections;
import java.util.List;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.render.GlassBlockRenderer;

@ModuleInfo(
   name = "Glass Block",
   category = Category.RENDER,
   desc = "Делает наведенный блок стеклянным"
)
@Environment(EnvType.CLIENT)
public class GlassBlock extends Module {
   public static GlassBlock instance;
   public BooleanSetting enableBlur = new BooleanSetting(this, "Блюр", true);
   public SliderSetting blurRadius = new SliderSetting(this, "Сила размытия", 2.5F, 1.0F, 5.0F, 0.1F).setVisible(() -> this.enableBlur.getValue());
   public SliderSetting blurIterations = new SliderSetting(this, "Качество", 3.0F, 1.0F, 5.0F, 1.0F).setVisible(() -> this.enableBlur.getValue());
   public SliderSetting saturation = new SliderSetting(this, "Насыщенность", 0.0F, 0.0F, 2.0F, 0.1F).setVisible(() -> this.enableBlur.getValue());
   public BooleanSetting enableTint = new BooleanSetting(this, "Оттенок", false);
   public SliderSetting tintIntensity = new SliderSetting(this, "Сила оттенка", 0.2F, 0.0F, 0.5F, 0.01F)
      .setVisible(() -> this.enableBlur.getValue() && this.enableTint.getValue());
   public ColorSetting tintColor = new ColorSetting(this, "Цвет оттенка", -16711681).setVisible(() -> this.enableTint.getValue());
   public BooleanSetting enableEdgeGlow = new BooleanSetting(this, "Свечение краёв", true);
   public SliderSetting edgeGlowIntensity = new SliderSetting(this, "Сила свечения", 0.2F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.enableEdgeGlow.getValue());
   public BooleanSetting shimmer = new BooleanSetting(this, "Шиммер", true).setVisible(() -> this.enableEdgeGlow.getValue());
   public SliderSetting shimmerWidth = new SliderSetting(this, "Ширина шиммера", 0.04F, 0.01F, 0.15F, 0.01F)
      .setVisible(() -> this.enableEdgeGlow.getValue() && this.shimmer.getValue());
   public SliderSetting shimmerPeriod = new SliderSetting(this, "Период шиммера", 5.0F, 1.0F, 15.0F, 0.5F)
      .setVisible(() -> this.enableEdgeGlow.getValue() && this.shimmer.getValue());
   public SliderSetting moveSpeed = new SliderSetting(this, "Скорость перемещения", 0.18F, 0.05F, 0.6F, 0.01F);
   public final BufferAllocator allocator = new BufferAllocator(16384);
   public final Animation moveAnimation = new Animation();
   public final Animation alphaAnimation = new Animation();
   public BlockPos targetPos;
   public BlockPos lastTargetPos;
   public Vec3d fromOrigin = Vec3d.ZERO;
   public Vec3d toOrigin = Vec3d.ZERO;
   public List<Box> targetBoxes = Collections.emptyList();
   public static final RenderPipeline MASK_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "glass_block_mask"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.TRANSLUCENT)
         .build()
   );
   public static final RenderLayer MASK_LAYER = RenderLayer.of("glass_block_mask", RenderSetup.builder(MASK_PIPELINE).expectedBufferSize(4096).build());

   public GlassBlock() {
      instance = this;
   }

   public static GlassBlock getInstance() {
      return instance;
   }

   @Override
   public void onEnable() {
      this.targetPos = null;
      this.lastTargetPos = null;
      this.fromOrigin = Vec3d.ZERO;
      this.toOrigin = Vec3d.ZERO;
      this.moveAnimation.set(1.0);
      this.alphaAnimation.set(0.0);
      GlassBlockRenderer renderer = GlassBlockRenderer.getInstance();
      renderer.invalidate();
      renderer.setEnabled(true);
      this.ovMqaZjtn();
   }

   @Override
   public void onDisable() {
      GlassBlockRenderer.getInstance().setEnabled(false);
      this.targetPos = null;
      this.lastTargetPos = null;
      this.targetBoxes = Collections.emptyList();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      if (this.isEnabled()) {
         this.targetPos = null;
         this.lastTargetPos = null;
         this.targetBoxes = Collections.emptyList();
         GlassBlockRenderer renderer = GlassBlockRenderer.getInstance();
         renderer.invalidate();
         renderer.setEnabled(true);
         this.ovMqaZjtn();
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D event) {
      if (this.isEnabled() && mc.world != null && mc.player != null) {
         this.woaEndHc();
         this.moveAnimation.update();
         this.alphaAnimation.update();
         if (!(this.alphaAnimation.get() <= 0.01F) && !this.targetBoxes.isEmpty()) {
            GlassBlockRenderer renderer = GlassBlockRenderer.getInstance();
            this.ovMqaZjtn();
            if (renderer.captureSceneBeforeBlock()) {
               this.lI0TItk(event, this.T72GHt1y(), this.alphaAnimation.get());
               renderer.captureSceneAfterBlock();
               renderer.renderGlassEffect();
            }
         }
      }
   }

   public void woaEndHc() {
      BlockPos newTarget = this.lMZIZW();
      if (newTarget != null) {
         BlockState state = mc.world.getBlockState(newTarget);
         VoxelShape shape = state.getOutlineShape(mc.world, newTarget);
         if (shape.isEmpty()) {
            shape = state.getCollisionShape(mc.world, newTarget);
         }

         List<Box> boxes = shape.isEmpty() ? Collections.singletonList(new Box(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)) : shape.getBoundingBoxes();
         this.targetBoxes = boxes;
      }

      if (newTarget == null) {
         this.targetPos = null;
         this.alphaAnimation.run(0.0, this.moveSpeed.getValue().floatValue(), Easings.QUAD_OUT, true);
      } else {
         if (!newTarget.equals(this.targetPos)) {
            this.fromOrigin = this.lastTargetPos == null ? Vec3d.of(newTarget) : this.T72GHt1y();
            this.toOrigin = Vec3d.of(newTarget);
            this.targetPos = newTarget;
            this.lastTargetPos = newTarget;
            this.moveAnimation.set(0.0);
            this.moveAnimation.run(1.0, this.moveSpeed.getValue().floatValue(), Easings.QUAD_OUT);
         }

         this.alphaAnimation.run(1.0, this.moveSpeed.getValue() * 0.75F, Easings.QUAD_OUT, true);
      }
   }

   public BlockPos lMZIZW() {
      HitResult hitResult = mc.crosshairTarget;
      if (hitResult instanceof BlockHitResult blockHit && hitResult.getType() == Type.BLOCK) {
         BlockPos pos = blockHit.getBlockPos();
         return mc.world != null && !mc.world.getBlockState(pos).isAir() ? pos : null;
      } else {
         return null;
      }
   }

   public Vec3d T72GHt1y() {
      float t = this.moveAnimation.get();
      return new Vec3d(
         this.fromOrigin.x + (this.toOrigin.x - this.fromOrigin.x) * t,
         this.fromOrigin.y + (this.toOrigin.y - this.fromOrigin.y) * t,
         this.fromOrigin.z + (this.toOrigin.z - this.fromOrigin.z) * t
      );
   }

   public void lI0TItk(EventRender3D event, Vec3d origin, float alpha) {
      Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
      VertexConsumer buffer = immediate.getBuffer(MASK_LAYER);
      Matrix4f matrix = event.getMatrixStack().peek().getPositionMatrix();
      Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
      int color = (int)(255.0F * alpha) << 24 | 16777215;

      for (Box box : this.targetBoxes) {
         double x0 = origin.x + box.minX - cam.x;
         double y0 = origin.y + box.minY - cam.y;
         double z0 = origin.z + box.minZ - cam.z;
         double x1 = origin.x + box.maxX - cam.x;
         double y1 = origin.y + box.maxY - cam.y;
         double z1 = origin.z + box.maxZ - cam.z;
         NfNuefusL(buffer, matrix, x0, y0, z0, x1, y1, z1, color);
      }

      immediate.draw();
   }

   public void ovMqaZjtn() {
      GlassBlockRenderer renderer = GlassBlockRenderer.getInstance();
      renderer.setBlurEnabled(this.enableBlur.getValue());
      renderer.setBlurRadius(this.blurRadius.getValue());
      renderer.setBlurIterations(this.blurIterations.getValue().intValue());
      renderer.setSaturation(this.saturation.getValue());
      renderer.setReflect(true);
      if (this.enableBlur.getValue() && this.enableTint.getValue()) {
         renderer.setTintColor(this.tintColor.getValue());
         renderer.setTintIntensity(this.tintIntensity.getValue());
      } else {
         renderer.setTintColor(0);
         renderer.setTintIntensity(0.0F);
      }

      renderer.setOutlineEnabled(this.enableEdgeGlow.getValue());
      if (this.enableEdgeGlow.getValue()) {
         float strength = this.edgeGlowIntensity.getValue() * 20.0F;
         renderer.setOutlineGlowStrength(strength);
         int outlineRgb = this.enableTint.getValue() ? this.tintColor.getValue() : -1;
         renderer.setOutlineColor(outlineRgb);
         renderer.setShimmerEnabled(this.shimmer.getValue());
         renderer.setShimmerWidth(this.shimmerWidth.getValue());
         renderer.setShimmerPeriodSec(this.shimmerPeriod.getValue());
      }
   }

   public static void NfNuefusL(VertexConsumer buffer, Matrix4f matrix, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int color) {
      float x0 = (float)minX;
      float x1 = (float)maxX;
      float y0 = (float)minY;
      float y1 = (float)maxY;
      float z0 = (float)minZ;
      float z1 = (float)maxZ;
      buffer.vertex(matrix, x0, y0, z0).color(color);
      buffer.vertex(matrix, x1, y0, z0).color(color);
      buffer.vertex(matrix, x1, y0, z1).color(color);
      buffer.vertex(matrix, x0, y0, z1).color(color);
      buffer.vertex(matrix, x0, y1, z0).color(color);
      buffer.vertex(matrix, x0, y1, z1).color(color);
      buffer.vertex(matrix, x1, y1, z1).color(color);
      buffer.vertex(matrix, x1, y1, z0).color(color);
      buffer.vertex(matrix, x0, y0, z1).color(color);
      buffer.vertex(matrix, x1, y0, z1).color(color);
      buffer.vertex(matrix, x1, y1, z1).color(color);
      buffer.vertex(matrix, x0, y1, z1).color(color);
      buffer.vertex(matrix, x1, y0, z0).color(color);
      buffer.vertex(matrix, x0, y0, z0).color(color);
      buffer.vertex(matrix, x0, y1, z0).color(color);
      buffer.vertex(matrix, x1, y1, z0).color(color);
      buffer.vertex(matrix, x0, y0, z0).color(color);
      buffer.vertex(matrix, x0, y0, z1).color(color);
      buffer.vertex(matrix, x0, y1, z1).color(color);
      buffer.vertex(matrix, x0, y1, z0).color(color);
      buffer.vertex(matrix, x1, y0, z1).color(color);
      buffer.vertex(matrix, x1, y0, z0).color(color);
      buffer.vertex(matrix, x1, y1, z0).color(color);
      buffer.vertex(matrix, x1, y1, z1).color(color);
   }

   @Generated
   public BooleanSetting getEnableBlur() {
      return this.enableBlur;
   }

   @Generated
   public SliderSetting getBlurRadius() {
      return this.blurRadius;
   }

   @Generated
   public SliderSetting getBlurIterations() {
      return this.blurIterations;
   }

   @Generated
   public SliderSetting getSaturation() {
      return this.saturation;
   }

   @Generated
   public BooleanSetting getEnableTint() {
      return this.enableTint;
   }

   @Generated
   public SliderSetting getTintIntensity() {
      return this.tintIntensity;
   }

   @Generated
   public ColorSetting getTintColor() {
      return this.tintColor;
   }

   @Generated
   public BooleanSetting getEnableEdgeGlow() {
      return this.enableEdgeGlow;
   }

   @Generated
   public SliderSetting getEdgeGlowIntensity() {
      return this.edgeGlowIntensity;
   }

   @Generated
   public BooleanSetting getShimmer() {
      return this.shimmer;
   }

   @Generated
   public SliderSetting getShimmerWidth() {
      return this.shimmerWidth;
   }

   @Generated
   public SliderSetting getShimmerPeriod() {
      return this.shimmerPeriod;
   }

   @Generated
   public SliderSetting getMoveSpeed() {
      return this.moveSpeed;
   }

   @Generated
   public BufferAllocator getAllocator() {
      return this.allocator;
   }

   @Generated
   public Animation getMoveAnimation() {
      return this.moveAnimation;
   }

   @Generated
   public Animation getAlphaAnimation() {
      return this.alphaAnimation;
   }

   @Generated
   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   @Generated
   public BlockPos getLastTargetPos() {
      return this.lastTargetPos;
   }

   @Generated
   public Vec3d getFromOrigin() {
      return this.fromOrigin;
   }

   @Generated
   public Vec3d getToOrigin() {
      return this.toOrigin;
   }

   @Generated
   public List<Box> getTargetBoxes() {
      return this.targetBoxes;
   }
}
