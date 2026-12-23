package radatiz.arwik.utils.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import radatiz.arwik.Client;
import radatiz.arwik.module.impl.render.ChinaHat;
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
public class ChinaHatFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
   public static final float PI2 = (float) (Math.PI * 2);
   public static final int CIRCLE_SEGMENTS = 128;
   public static final int OUTLINE_SEGMENTS = 64;
   public static final RenderPipeline CHINA_HAT_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation("pipeline/china_hat")
         .withVertexShader("core/position_color")
         .withFragmentShader("core/position_color")
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.TRIANGLE_FAN)
         .build()
   );
   public static final RenderLayer CHINA_HAT = RenderLayer.of(
      "china_hat", RenderSetup.builder(CHINA_HAT_PIPELINE).translucent().expectedBufferSize(8192).build()
   );
   public static final RenderPipeline CHINA_HAT_OUTLINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation("pipeline/china_hat_outline")
         .withVertexShader("core/position_color")
         .withFragmentShader("core/position_color")
         .withBlend(BlendFunction.TRANSLUCENT)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINE_STRIP)
         .build()
   );
   public static final RenderLayer CHINA_HAT_OUTLINE = RenderLayer.of(
      "china_hat_outline", RenderSetup.builder(CHINA_HAT_OUTLINE_PIPELINE).translucent().expectedBufferSize(4096).build()
   );

   public ChinaHatFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
      super(context);
   }

   public void render(MatrixStack matrixStack, OrderedRenderCommandQueue queue, int light, PlayerEntityRenderState state, float limbAngle, float limbDistance) {
      MinecraftClient mc = MinecraftClient.getInstance();
      ChinaHat chinaHat = ChinaHat.getInstance();
      if (chinaHat != null && chinaHat.isEnabled()) {
         if (mc.player != null) {
            boolean local = this.xmGhqKdG(state, mc);
            boolean friend = this.gk91JtEL47(state);
            if (local || friend) {
               if (!local || !mc.options.getPerspective().isFirstPerson()) {
                  matrixStack.push();
                  ((PlayerEntityModel)this.getContextModel()).head.applyTransform(matrixStack);
                  matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F));
                  matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
                  matrixStack.translate(0.0F, 0.5F, 0.0F);
                  Immediate immediate = mc.getBufferBuilders().getEntityVertexConsumers();
                  this.BTcxeEAXU(matrixStack, immediate, chinaHat);
                  this.iJCLuNCfz(matrixStack, immediate, chinaHat);
                  immediate.draw();
                  matrixStack.pop();
               }
            }
         }
      }
   }

   public boolean gk91JtEL47(PlayerEntityRenderState state) {
      try {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc.world == null) {
            return false;
         }

         if (mc.world.getEntityById(state.id) instanceof PlayerEntity p) {
            return Client.get().friendManager().isFriend(p.getName().getString());
         }
      } catch (Exception var5) {
      }

      return false;
   }

   public boolean xmGhqKdG(PlayerEntityRenderState state, MinecraftClient mc) {
      try {
         if (state.id == mc.player.getId()) {
            return true;
         }
      } catch (Exception var5) {
      }

      try {
         if (state.playerName != null && mc.player.getName() != null) {
            return state.playerName.getString().equals(mc.player.getName().getString());
         }
      } catch (Exception var4) {
      }

      return false;
   }

   public void BTcxeEAXU(MatrixStack stack, VertexConsumerProvider provider, ChinaHat chinaHat) {
      VertexConsumer consumer = provider.getBuffer(CHINA_HAT);
      Matrix4f matrix = stack.peek().getPositionMatrix();
      float width = 0.55F;
      float coneHeight = 0.31F;
      int alpha = 200;
      float animSpeed = 5.0F;
      int centerColor = this.DhQYdPk7K3(0, 128, chinaHat, animSpeed);
      centerColor = ColorUtil.replAlpha(centerColor, alpha);
      consumer.vertex(matrix, 0.0F, coneHeight, 0.0F).color(centerColor);

      for (int i = 0; i <= 128; i++) {
         int color = this.DhQYdPk7K3(i, 128, chinaHat, animSpeed);
         color = ColorUtil.replAlpha(color, alpha);
         float angle = i * (float) (Math.PI * 2) / 128.0F;
         float x = -MathHelper.sin(angle) * width;
         float z = MathHelper.cos(angle) * width;
         consumer.vertex(matrix, x, 0.0F, z).color(color);
      }

      for (int i = 128; i >= 0; i--) {
         int color = this.DhQYdPk7K3(i, 128, chinaHat, animSpeed);
         color = ColorUtil.replAlpha(color, alpha);
         float angle = i * (float) (Math.PI * 2) / 128.0F;
         float x = -MathHelper.sin(angle) * width;
         float z = MathHelper.cos(angle) * width;
         consumer.vertex(matrix, x, 0.0F, z).color(color);
      }

      consumer.vertex(matrix, 0.0F, coneHeight, 0.0F).color(centerColor);
   }

   public void iJCLuNCfz(MatrixStack stack, VertexConsumerProvider provider, ChinaHat chinaHat) {
      VertexConsumer consumer = provider.getBuffer(CHINA_HAT_OUTLINE);
      Matrix4f matrix = stack.peek().getPositionMatrix();
      float width = 0.55F;
      float animSpeed = 5.0F;
      int outlineAlpha = 255;

      for (int i = 0; i <= 64; i++) {
         int color = this.DhQYdPk7K3(i * 2, 128, chinaHat, animSpeed);
         color = ColorUtil.replAlpha(color, outlineAlpha);
         float angle = i * (float) (Math.PI * 2) / 64.0F;
         float x = -MathHelper.sin(angle) * width;
         float z = MathHelper.cos(angle) * width;
         consumer.vertex(matrix, x, 0.0F, z).color(color);
      }
   }

   public int DhQYdPk7K3(int index, int size, ChinaHat chinaHat, float animSpeed) {
      long time = System.currentTimeMillis();
      float timeOffset = (float)time / (1000.0F / animSpeed) % size;
      return ColorUtil.fade((int)(index * (360.0F / size) + timeOffset * (360.0F / size)));
   }
}
