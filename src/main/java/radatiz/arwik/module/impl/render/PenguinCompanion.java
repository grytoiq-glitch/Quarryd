package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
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
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.utils.math.ChatUtils;

@ModuleInfo(
   name = "Penguin Companion",
   desc = "Renders the gugu gaga penguin model near the player",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class PenguinCompanion extends Module {
   public static final Logger LOGGER = LoggerFactory.getLogger("client/PenguinCompanion");
   public static final Identifier MODEL_ID = Identifier.of("client", "model_new/companion_mesh.bin");
   public static final String TEXTURE_PREFIX = "model_new/textures/";
   public SliderSetting scale = new SliderSetting(this, "Scale", 2.45F, 0.35F, 4.0F, 0.05F);
   public final BufferAllocator allocator = new BufferAllocator(1048576);
   public PenguinCompanion.NanalyMesh mesh;
   public boolean loadAttempted;
   public Vec3d companionPos;
   public float companionYaw;
   public float walkCycle;
   public float walkAmount;
   public long lastFrameNanos;
   public static final Map<Identifier, RenderLayer> LAYERS = new HashMap<>();
   public static final RenderPipeline MODEL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_TEX_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "nanaly_model"))
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.TRIANGLES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(true)
         .withBlend(BlendFunction.TRANSLUCENT)
         .build()
   );

   @Override
   public void onEnable() {
      this.companionPos = null;
      this.walkCycle = 0.0F;
      this.walkAmount = 0.0F;
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         PenguinCompanion.NanalyMesh model = this.hQHIqzbLy();
         if (model != null) {
            MatrixStack matrices = e.getMatrixStack();
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            LivingEntity followTarget = this.eSkzmR();
            Vec3d desiredPos = this.EqpQn0Po(followTarget, e.getTickDelta());
            this.OUjvM4Jt(desiredPos, followTarget);
            Vec3d worldPos = this.companionPos;
            Vec3d pos = worldPos.subtract(cam);
            matrices.push();
            matrices.translate(pos.x, pos.y, pos.z);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - this.companionYaw));
            matrices.scale(this.scale.getValue(), this.scale.getValue(), this.scale.getValue());
            Matrix4f matrix = matrices.peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);

            for (PenguinCompanion.MeshGroup group : model.groups) {
               VertexConsumer buffer = immediate.getBuffer(y1gQjRKOybP(group.texture));

               for (int i = 0; i < group.vertices.length; i += 8) {
                  float sourceX = group.vertices[i];
                  float sourceDepth = group.vertices[i + 1];
                  float sourceY = group.vertices[i + 2];
                  float u = group.vertices[i + 3];
                  float v = group.vertices[i + 4];
                  float y = sourceY - model.minY;
                  float z = -(sourceDepth - model.centerDepth);
                  float[] folded = cAvupnvJUdr(model, group.texture, sourceX, sourceY, sourceX, y, z);
                  float[] animated = wp7DFRe(model, group.texture, sourceX, sourceY, folded[0], folded[1], folded[2], this.walkCycle, this.walkAmount);
                  buffer.vertex(matrix, animated[0], animated[1], animated[2]).color(255, 255, 255, 255).texture(u, v);
               }
            }

            immediate.draw();
            matrices.pop();
         }
      }
   }

   public LivingEntity eSkzmR() {
      AttackAura aura = AttackAura.get();
      return (LivingEntity)(aura != null && aura.isEnabled() && AttackAura.target != null && AttackAura.target.isAlive() ? AttackAura.target : mc.player);
   }

   public Vec3d EqpQn0Po(LivingEntity followTarget, float tickDelta) {
      Vec3d targetPos = followTarget.getLerpedPos(tickDelta);
      if (followTarget == mc.player) {
         float yaw = mc.player.getYaw();
         double radians = Math.toRadians(yaw);
         Vec3d look = new Vec3d(-Math.sin(radians), 0.0, Math.cos(radians));
         return targetPos.add(look.multiply(1.15));
      } else {
         Vec3d awayFromPlayer = targetPos.subtract(mc.player.getLerpedPos(tickDelta));
         if (awayFromPlayer.horizontalLengthSquared() < 1.0E-4) {
            awayFromPlayer = new Vec3d(0.0, 0.0, 1.0);
         } else {
            awayFromPlayer = awayFromPlayer.normalize();
         }

         return targetPos.add(awayFromPlayer.multiply(0.95));
      }
   }

   public void OUjvM4Jt(Vec3d desiredPos, LivingEntity lookTarget) {
      long now = System.nanoTime();
      float delta = this.lastFrameNanos == 0L ? 0.05F : MathHelper.clamp((float)(now - this.lastFrameNanos) / 1.0E9F, 0.0F, 0.08F);
      this.lastFrameNanos = now;
      Vec3d previousPos = this.companionPos;
      if (this.companionPos != null && !(this.companionPos.squaredDistanceTo(desiredPos) > 256.0)) {
         Vec3d toDesired = desiredPos.subtract(this.companionPos);
         double horizontalDistance = Math.sqrt(toDesired.x * toDesired.x + toDesired.z * toDesired.z);
         if (horizontalDistance > 0.24) {
            double speed = lookTarget == mc.player ? 4.6 : 6.2;
            double step = Math.min(horizontalDistance, speed * delta);
            this.companionPos = this.companionPos.add(new Vec3d(toDesired.x / horizontalDistance * step, 0.0, toDesired.z / horizontalDistance * step));
         }

         this.companionPos = new Vec3d(this.companionPos.x, desiredPos.y, this.companionPos.z);
      } else {
         this.companionPos = desiredPos;
      }

      double moved = 0.0;
      if (previousPos != null) {
         double dx = this.companionPos.x - previousPos.x;
         double dz = this.companionPos.z - previousPos.z;
         moved = Math.sqrt(dx * dx + dz * dz);
      }

      float targetWalk = delta <= 0.0F ? 0.0F : MathHelper.clamp((float)(moved / delta) * 0.22F, 0.0F, 1.0F);
      this.walkAmount = MathHelper.lerp(0.2F, this.walkAmount, targetWalk);
      if (this.walkAmount < 0.03F) {
         this.walkAmount = 0.0F;
      }

      this.walkCycle += (float)moved * 9.0F;
      Vec3d lookPos = lookTarget.getEntityPos().add(0.0, lookTarget.getHeight() * 0.45, 0.0);
      Vec3d lookVector = lookPos.subtract(this.companionPos);
      float targetYaw = (float)Math.toDegrees(Math.atan2(lookVector.x, lookVector.z));
      this.companionYaw = vqBUux5(this.companionYaw, targetYaw, 0.2F);
   }

   public static float[] cAvupnvJUdr(PenguinCompanion.NanalyMesh model, Identifier texture, float sourceX, float sourceY, float x, float y, float z) {
      float height = (sourceY - model.minY) / Math.max(model.maxY - model.minY, 1.0E-4F);
      float absX = Math.abs(sourceX);
      String path = texture.getPath();
      boolean cloth = path.contains("cloth");
      if (cloth && !(absX < 0.16F) && !(height < 0.22F) && !(height > 0.72F)) {
         float side = Math.signum(sourceX);
         float outer = tbzpaXdDlIy(0.16F, 0.42F, absX);
         float vertical = OKfKlr4B(height, 0.22F, 0.34F, 0.58F, 0.72F);
         float influence = outer * vertical * 0.72F;
         float targetX = side * 0.15F;
         float targetZ = z + 0.08F;
         return new float[]{MathHelper.lerp(influence, x, targetX), y - 0.015F * influence, MathHelper.lerp(influence, z, targetZ)};
      } else {
         return new float[]{x, y, z};
      }
   }

   public static float[] wp7DFRe(
      PenguinCompanion.NanalyMesh model, Identifier texture, float sourceX, float sourceY, float x, float y, float z, float cycle, float amount
   ) {
      if (amount <= 0.0F) {
         return new float[]{x, y, z};
      } else {
         float height = (sourceY - model.minY) / Math.max(model.maxY - model.minY, 1.0E-4F);
         float absX = Math.abs(sourceX);
         float side = sourceX >= 0.0F ? 1.0F : -1.0F;
         float phase = MathHelper.sin(cycle + (side > 0.0F ? 0.0F : (float) Math.PI));
         float lift = Math.max(phase, 0.0F);
         String path = texture.getPath();
         if (path.contains("cloth") && height < 0.2F && absX > 0.025F && absX < 0.22F) {
            float foot = OKfKlr4B(height, 0.0F, 0.03F, 0.16F, 0.22F);
            return new float[]{x + side * 0.01F * lift * foot * amount, y + 0.045F * lift * foot * amount, z + phase * 0.07F * foot * amount};
         } else if (path.contains("cloth") && height >= 0.22F && height <= 0.62F && absX > 0.16F) {
            float paw = OKfKlr4B(height, 0.22F, 0.34F, 0.54F, 0.66F) * tbzpaXdDlIy(0.16F, 0.38F, absX);
            return new float[]{x + side * 0.012F * phase * paw * amount, y + 0.01F * lift * paw * amount, z - phase * 0.035F * paw * amount};
         } else if (height > 0.18F && height < 0.78F && absX < 0.34F) {
            float body = OKfKlr4B(height, 0.18F, 0.36F, 0.62F, 0.78F);
            return new float[]{x + side * 0.002F * phase * body * amount, y, z - Math.abs(phase) * 0.01F * body * amount};
         } else {
            return new float[]{x, y, z};
         }
      }
   }

   public static float vqBUux5(float from, float to, float delta) {
      float diff = MathHelper.wrapDegrees(to - from);
      return from + diff * delta;
   }

   public static float tbzpaXdDlIy(float edge0, float edge1, float value) {
      float t = MathHelper.clamp((value - edge0) / Math.max(edge1 - edge0, 1.0E-4F), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   public static float OKfKlr4B(float value, float fadeInStart, float fadeInEnd, float fadeOutStart, float fadeOutEnd) {
      return tbzpaXdDlIy(fadeInStart, fadeInEnd, value) * (1.0F - tbzpaXdDlIy(fadeOutStart, fadeOutEnd, value));
   }

   public PenguinCompanion.NanalyMesh hQHIqzbLy() {
      if (this.mesh == null && !this.loadAttempted) {
         this.loadAttempted = true;

         try {
            Optional<Resource> resource = MinecraftClient.getInstance().getResourceManager().getResource(MODEL_ID);
            if (resource.isEmpty()) {
               LOGGER.warn("Nanaly mesh not found: {}", MODEL_ID);
               if (mc.player != null) {
                  ChatUtils.addChatMessage("§cPenguin Companion: mesh не найден §7" + MODEL_ID);
               }

               return null;
            }

            try (InputStream in = resource.get().getInputStream()) {
               this.mesh = PenguinCompanion.NanalyMesh.read(in.readAllBytes());
               LOGGER.info("Loaded Nanaly mesh with {} groups", this.mesh.groups.length);
               if (mc.player != null) {
                  ChatUtils.addChatMessage("§aPenguin Companion: mesh загружен §7(" + this.mesh.groups.length + " groups)");
               }
            }
         } catch (RuntimeException | IOException var7) {
            LOGGER.error("Failed to load Nanaly mesh", var7);
            if (mc.player != null) {
               ChatUtils.addChatMessage("§cPenguin Companion: ошибка загрузки mesh, смотри latest.log");
            }
         }

         return this.mesh;
      } else {
         return this.mesh;
      }
   }

   public static RenderLayer y1gQjRKOybP(Identifier texture) {
      return LAYERS.computeIfAbsent(
         texture,
         id -> RenderLayer.of(
            "nanaly_model_" + id.getPath().replace('/', '_').replace('.', '_'),
            RenderSetup.builder(MODEL_PIPELINE).texture("Sampler0", id).translucent().expectedBufferSize(1048576).build()
         )
      );
   }

   @Environment(EnvType.CLIENT)
   public record MeshGroup(Identifier texture, float[] vertices) {
   }

   @Environment(EnvType.CLIENT)
   public static class NanalyMesh {
      public final PenguinCompanion.MeshGroup[] groups;
      public final float minY;
      public final float maxY;
      public final float centerDepth;

      public NanalyMesh(PenguinCompanion.MeshGroup[] groups, float minY, float maxY, float centerDepth) {
         this.groups = groups;
         this.minY = minY;
         this.maxY = maxY;
         this.centerDepth = centerDepth;
      }

      public static PenguinCompanion.NanalyMesh read(byte[] bytes) {
         ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
         byte[] magic = new byte[5];
         buf.get(magic);
         if (!"NMSH1".equals(new String(magic, StandardCharsets.US_ASCII))) {
            throw new IllegalArgumentException("Bad Nanaly mesh magic");
         } else {
            int groupCount = buf.getInt();
            PenguinCompanion.MeshGroup[] groups = new PenguinCompanion.MeshGroup[groupCount];
            float minY = Float.POSITIVE_INFINITY;
            float maxY = Float.NEGATIVE_INFINITY;
            float minDepth = Float.POSITIVE_INFINITY;
            float maxDepth = Float.NEGATIVE_INFINITY;

            for (int groupIndex = 0; groupIndex < groupCount; groupIndex++) {
               int textureNameLength = Short.toUnsignedInt(buf.getShort());
               byte[] textureNameBytes = new byte[textureNameLength];
               buf.get(textureNameBytes);
               String textureName = new String(textureNameBytes, StandardCharsets.UTF_8);
               int vertexCount = buf.getInt();
               float[] vertices = new float[vertexCount * 8];

               for (int i = 0; i < vertices.length; i++) {
                  vertices[i] = buf.getFloat();
               }

               for (int i = 0; i < vertices.length; i += 8) {
                  minDepth = Math.min(minDepth, vertices[i + 1]);
                  maxDepth = Math.max(maxDepth, vertices[i + 1]);
                  minY = Math.min(minY, vertices[i + 2]);
                  maxY = Math.max(maxY, vertices[i + 2]);
               }

               Identifier texture = Identifier.of("client", "model_new/textures/" + textureName);
               groups[groupIndex] = new PenguinCompanion.MeshGroup(texture, vertices);
            }

            return new PenguinCompanion.NanalyMesh(groups, minY, maxY, (minDepth + maxDepth) * 0.5F);
         }
      }
   }
}
