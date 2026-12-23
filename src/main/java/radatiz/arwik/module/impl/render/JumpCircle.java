package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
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
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import radatiz.arwik.manager.event_impl.EventJump;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.preview.ModulePreview;
import radatiz.arwik.module.api.preview.PreviewContext;
import radatiz.arwik.module.api.preview.PreviewSettings;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "Jump Circle",
   desc = "Кружочек под тобой при прижке",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class JumpCircle extends Module implements ModulePreview {
   public final List<JumpCircle.Circle> circles = new ArrayList<>();
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public SliderSetting size_c = new SliderSetting(this, "Размер", 1.0F, 0.2F, 3.0F, 0.1F);
   public BooleanSetting glow = new BooleanSetting(this, "Свечение", true);
   public final PreviewSettings previewSettings = PreviewSettings.of(this, 3.5F, 0.0F, 2.0F);
   public BufferAllocator allocator = new BufferAllocator(262144);
   public static final int QUAD_BUFFER_SIZE_BYTES = 1024;
   public static final RenderPipeline TEXTURED_QUADS_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "pipeline/world/textured_quads"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(texture -> {
      RenderSetup setup = RenderSetup.builder(TEXTURED_QUADS_PIPELINE).texture("Sampler0", texture).translucent().expectedBufferSize(1536).build();
      return RenderLayer.of("wtex", setup);
   });

   @EventHandler
   public void onJump(EventJump e) {
      this.circles.add(new JumpCircle.Circle(mc.player.getEntityPos().add(0.0, 0.05, 0.0)));
   }

   @Override
   public PreviewSettings previewSettings() {
      return this.previewSettings;
   }

   @Override
   public void previewSpawn(PreviewContext ctx) {
      this.circles.add(new JumpCircle.Circle(ctx.anchor().add(0.0, 0.05, 0.0)));
   }

   @Override
   public void previewStop() {
      this.circles.clear();
   }

   @EventHandler
   public void onRender(EventRender3D e) {
      if (!this.circles.isEmpty()) {
         this.circles.removeIf(cx -> System.currentTimeMillis() - cx.time > 2500L);
         if (!this.circles.isEmpty()) {
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            MatrixStack pose = e.getMatrixStack();
            int color = ColorUtil.fade(1);
            int alpha = 255;

            for (JumpCircle.Circle c : this.circles) {
               if (System.currentTimeMillis() - c.time > 800L && !c.isBack) {
                  c.animation.run(0.0, 0.5, Easings.SINE_OUT);
                  c.animation2.run(2.0, 0.5, Easings.SINE_OUT);
                  c.isBack = true;
               }

               c.animation.update();
               c.animation2.update();
               float rad = (float)c.animation2.getValue();
               double posX = c.vector3d.x - mc.gameRenderer.getCamera().getCameraPos().x;
               double posY = c.vector3d.y - mc.gameRenderer.getCamera().getCameraPos().y;
               double posZ = c.vector3d.z - mc.gameRenderer.getCamera().getCameraPos().z;
               float size = this.size_c.getValue() * rad;
               pose.push();
               pose.translate(posX, posY, posZ);
               pose.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
               Entry entry = pose.peek();
               Matrix4f matrix4f = entry.getPositionMatrix();
               Matrix3f normalMatrix = entry.getNormalMatrix();
               VertexConsumer buffer = immediate.getBuffer(ROMB_ESP.apply(Identifier.of("client", "textures/visuals/jump_new.png")));
               this.UJlmeaHtW0(
                  buffer,
                  matrix4f,
                  normalMatrix,
                  -size / 2.0F,
                  -size / 2.0F,
                  size,
                  size,
                  new int[]{ColorUtil.fade(0), ColorUtil.fade(90), ColorUtil.fade(180), ColorUtil.fade(360)},
                  (int)(alpha * c.animation.get())
               );
               pose.pop();
               if (this.glow.getValue()) {
                  pose.push();
                  pose.translate(posX, posY, posZ);
                  this.CbDjq0v(immediate, pose, size, c.animation.get());
                  pose.pop();
               }
            }

            immediate.draw();
         }
      }
   }

   public void CbDjq0v(Immediate immediate, MatrixStack pose, float radius, float alpha) {
      VertexConsumer buffer = immediate.getBuffer(ROMB_ESP.apply(Identifier.of("client", "textures/visuals/jump_new.png")));
      int layers = 20;
      float maxHeight = radius * 0.15F;
      float expand = radius * 0.25F;
      Vector3f normal = new Vector3f(0.0F, 1.0F, 0.0F);
      pose.peek().getNormalMatrix().transform(normal);
      normal.normalize();

      for (int i = 0; i < layers; i++) {
         float progress = (float)i / layers;
         float yOff = maxHeight * progress;
         float layerAlpha = alpha * (1.0F - progress) * 0.15F;
         if (!(layerAlpha <= 0.004F)) {
            float r = radius + expand * progress;
            float half = r / 2.0F;
            int a = (int)(layerAlpha * 255.0F);
            Matrix4f matrix = pose.peek().getPositionMatrix();
            int c0 = ColorUtil.fade(0);
            int c90 = ColorUtil.fade(90);
            int c180 = ColorUtil.fade(180);
            int c270 = ColorUtil.fade(270);
            buffer.vertex(matrix, -half, yOff, -half)
               .color(c0 >> 16 & 0xFF, c0 >> 8 & 0xFF, c0 & 0xFF, a)
               .texture(0.0F, 0.0F)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(15728880)
               .normal(normal.x, normal.y, normal.z);
            buffer.vertex(matrix, -half, yOff, half)
               .color(c90 >> 16 & 0xFF, c90 >> 8 & 0xFF, c90 & 0xFF, a)
               .texture(0.0F, 1.0F)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(15728880)
               .normal(normal.x, normal.y, normal.z);
            buffer.vertex(matrix, half, yOff, half)
               .color(c180 >> 16 & 0xFF, c180 >> 8 & 0xFF, c180 & 0xFF, a)
               .texture(1.0F, 1.0F)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(15728880)
               .normal(normal.x, normal.y, normal.z);
            buffer.vertex(matrix, half, yOff, -half)
               .color(c270 >> 16 & 0xFF, c270 >> 8 & 0xFF, c270 & 0xFF, a)
               .texture(1.0F, 0.0F)
               .overlay(OverlayTexture.DEFAULT_UV)
               .light(15728880)
               .normal(normal.x, normal.y, normal.z);
         }
      }
   }

   public void UJlmeaHtW0(VertexConsumer buffer, Matrix4f matrix, Matrix3f normalMatrix, float x, float y, float width, float height, int[] ints, int alpha) {
      Vector3f normal = new Vector3f(0.0F, 0.0F, 1.0F);
      normalMatrix.transform(normal);
      normal.normalize();
      float x2 = x + width;
      float y2 = y + height;
      buffer.vertex(matrix, x, y, 0.0F)
         .color(ColorUtil.replAlpha(ints[0], alpha))
         .texture(0.0F, 1.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(normal.x, normal.y, normal.z);
      buffer.vertex(matrix, x2, y, 0.0F)
         .color(ColorUtil.replAlpha(ints[1], alpha))
         .texture(1.0F, 1.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(normal.x, normal.y, normal.z);
      buffer.vertex(matrix, x2, y2, 0.0F)
         .color(ColorUtil.replAlpha(ints[2], alpha))
         .texture(1.0F, 0.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(normal.x, normal.y, normal.z);
      buffer.vertex(matrix, x, y2, 0.0F)
         .color(ColorUtil.replAlpha(ints[3], alpha))
         .texture(0.0F, 0.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(normal.x, normal.y, normal.z);
   }

   @Environment(EnvType.CLIENT)
   public class Circle {
      public final Vec3d vector3d;
      public final long time;
      public final Animation animation = new Animation();
      public final Animation animation2 = new Animation();
      public boolean isBack;

      public Circle(Vec3d vector3d) {
         this.vector3d = vector3d;
         this.time = System.currentTimeMillis();
         this.animation.run(1.0, 0.5, Easings.SINE_OUT);
         this.animation2.run(1.0, 0.5, Easings.SINE_OUT);
      }
   }
}
