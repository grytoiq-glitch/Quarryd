package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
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
import net.minecraft.util.Util;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;

@ModuleInfo(
   name = "World Cubes",
   desc = "Сетка по миру со свечением",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class WorldCubes extends Module {
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -16711681).setVisible(() -> this.typeColor.is("Свой"));
   public SliderSetting range = new SliderSetting(this, "Радиус (ячейки)", 4.0F, 1.0F, 30.0F, 1.0F);
   public SliderSetting vRange = new SliderSetting(this, "Высота (ячейки)", 2.0F, 1.0F, 20.0F, 1.0F);
   public SliderSetting lineAlphaS = new SliderSetting(this, "Прозрачность линий", 0.22F, 0.04F, 1.0F, 0.02F);
   public BooleanSetting showGlow = new BooleanSetting(this, "Свечение в углах", true);
   public SliderSetting glowSize = new SliderSetting(this, "Размер свечения", 0.08F, 0.02F, 1.0F, 0.02F).setVisible(() -> this.showGlow.getValue());
   public SliderSetting glowBright = new SliderSetting(this, "Яркость свечения", 1.8F, 0.5F, 4.0F, 0.1F).setVisible(() -> this.showGlow.getValue());
   public final Animation shiftAnim = new Animation();
   public int currOx;
   public int currOy;
   public int currOz;
   public int prevOx;
   public int prevOy;
   public int prevOz;
   public boolean firstFrame = true;
   public static final int CELL = 12;
   public final BufferAllocator allocator = new BufferAllocator(262144);
   public static final RenderPipeline ROMB_ESP_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET})
         .withLocation("pipeline/wtex")
         .withVertexShader("core/position_tex_color")
         .withFragmentShader("core/position_tex_color")
         .withSampler("Sampler0")
         .withBlend(BlendFunction.LIGHTNING)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withCull(false)
         .withVertexFormat(VertexFormats.POSITION_TEXTURE_COLOR, DrawMode.QUADS)
         .build()
   );
   public static final Function<Identifier, RenderLayer> ROMB_ESP = Util.memoize(texture -> {
      RenderSetup setup = RenderSetup.builder(ROMB_ESP_PIPELINE).texture("Sampler0", texture).translucent().expectedBufferSize(1536).build();
      return RenderLayer.of("wtex", setup);
   });
   public static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "world_cubes_grid"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer LINE_LAYER = RenderLayer.of("world_cubes_lines", RenderSetup.builder(LINE_PIPELINE).expectedBufferSize(16384).build());

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void onEnable() {
      this.firstFrame = true;
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         int ox = oYsuJfl(mc.player.getX());
         int oy = oYsuJfl(mc.player.getY());
         int oz = oYsuJfl(mc.player.getZ());
         if (this.firstFrame) {
            this.currOx = ox;
            this.currOy = oy;
            this.currOz = oz;
            this.prevOx = ox;
            this.prevOy = oy;
            this.prevOz = oz;
            this.shiftAnim.set(1.0);
            this.firstFrame = false;
         } else if (ox != this.currOx || oy != this.currOy || oz != this.currOz) {
            this.prevOx = this.currOx;
            this.prevOy = this.currOy;
            this.prevOz = this.currOz;
            this.currOx = ox;
            this.currOy = oy;
            this.currOz = oz;
            this.shiftAnim.set(0.0);
            this.shiftAnim.run(1.0, 0.25, Easings.QUAD_OUT);
         }

         this.shiftAnim.update();
         float t = this.shiftAnim.get();
         int col = this.getColor();
         int cr = col >> 16 & 0xFF;
         int cg = col >> 8 & 0xFF;
         int cb = col & 0xFF;
         float baseAlpha = this.lineAlphaS.getValue() * 255.0F;
         int rI = this.range.getValue().intValue();
         int vI = this.vRange.getValue().intValue();
         Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
         MatrixStack stack = e.getMatrixStack();
         Matrix4f mat = stack.peek().getPositionMatrix();
         Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
         VertexConsumer lb = immediate.getBuffer(LINE_LAYER);
         if (t < 0.999F) {
            int oldA = (int)(baseAlpha * (1.0F - t));
            this.boDDoeZ(lb, mat, cam, this.prevOx, this.prevOy, this.prevOz, cr, cg, cb, oldA, rI, vI);
         }

         int newA = (int)(baseAlpha * t);
         this.boDDoeZ(lb, mat, cam, this.currOx, this.currOy, this.currOz, cr, cg, cb, newA, rI, vI);
         if (this.showGlow.getValue()) {
            float gs = this.glowSize.getValue();
            float brite = this.glowBright.getValue();
            int newGlowA = Math.min(255, (int)(15.0F * t * brite));
            this.jiOIcF3R(
               immediate,
               ROMB_ESP.apply(Particles.ParticleType.BLOOM.texture()),
               mat,
               cam,
               this.currOx,
               this.currOy,
               this.currOz,
               cr,
               cg,
               cb,
               newGlowA,
               gs * 2.0F,
               rI,
               vI
            );
            newGlowA = Math.min(255, (int)(255.0F * t * brite));
            this.jiOIcF3R(
               immediate,
               ROMB_ESP.apply(Particles.ParticleType.CIRCLE.texture()),
               mat,
               cam,
               this.currOx,
               this.currOy,
               this.currOz,
               cr,
               cg,
               cb,
               newGlowA,
               gs,
               rI,
               vI
            );
         }

         immediate.draw();
      }
   }

   public void boDDoeZ(VertexConsumer lb, Matrix4f mat, Vec3d cam, int ox, int oy, int oz, int cr, int cg, int cb, int alpha, int rI, int vI) {
      if (alpha > 0) {
         int xMin = ox - rI * 12;
         int xMax = ox + rI * 12;
         int zMin = oz - rI * 12;
         int zMax = oz + rI * 12;
         int yMin = oy - (vI - 1) * 12;
         int yMax = oy + vI * 12;

         for (int x = xMin; x <= xMax; x += 12) {
            for (int z = zMin; z <= zMax; z += 12) {
               float rx = (float)(x - cam.x);
               float rz = (float)(z - cam.z);
               lb.vertex(mat, rx, (float)(yMin - cam.y), rz).color(cr, cg, cb, alpha);
               lb.vertex(mat, rx, (float)(yMax - cam.y), rz).color(cr, cg, cb, alpha);
            }
         }

         for (int y = yMin; y <= yMax; y += 12) {
            float ry = (float)(y - cam.y);

            for (int z = zMin; z <= zMax; z += 12) {
               float rz = (float)(z - cam.z);
               lb.vertex(mat, (float)(xMin - cam.x), ry, rz).color(cr, cg, cb, alpha);
               lb.vertex(mat, (float)(xMax - cam.x), ry, rz).color(cr, cg, cb, alpha);
            }
         }

         for (int y = yMin; y <= yMax; y += 12) {
            float ry = (float)(y - cam.y);

            for (int x = xMin; x <= xMax; x += 12) {
               float rx = (float)(x - cam.x);
               lb.vertex(mat, rx, ry, (float)(zMin - cam.z)).color(cr, cg, cb, alpha);
               lb.vertex(mat, rx, ry, (float)(zMax - cam.z)).color(cr, cg, cb, alpha);
            }
         }
      }
   }

   public void jiOIcF3R(
      Immediate immediate, RenderLayer glowLayer, Matrix4f mat, Vec3d cam, int ox, int oy, int oz, int cr, int cg, int cb, int alpha, float gs, int rI, int vI
   ) {
      if (alpha > 0) {
         int xMin = ox - rI * 12;
         int xMax = ox + rI * 12;
         int zMin = oz - rI * 12;
         int zMax = oz + rI * 12;
         int yMin = oy - (vI - 1) * 12;
         int yMax = oy + vI * 12;
         Camera camera = mc.gameRenderer.getCamera();
         Quaternionf q = camera.getRotation();
         Vector3f c0 = new Vector3f(-gs, -gs, 0.0F).rotate(q);
         Vector3f c1 = new Vector3f(gs, -gs, 0.0F).rotate(q);
         Vector3f c2 = new Vector3f(gs, gs, 0.0F).rotate(q);
         Vector3f c3 = new Vector3f(-gs, gs, 0.0F).rotate(q);
         float yawRad = (float)Math.toRadians(camera.getYaw());
         float pitchRad = (float)Math.toRadians(camera.getPitch());
         float cosPitch = (float)Math.cos(pitchRad);
         float lx = (float)(-Math.sin(yawRad) * cosPitch);
         float ly = (float)(-Math.sin(pitchRad));
         float lz = (float)(Math.cos(yawRad) * cosPitch);
         VertexConsumer gb = immediate.getBuffer(glowLayer);

         for (int x = xMin; x <= xMax; x += 12) {
            for (int y = yMin; y <= yMax; y += 12) {
               for (int z = zMin; z <= zMax; z += 12) {
                  float rx = (float)(x - cam.x);
                  float ry = (float)(y - cam.y);
                  float rz = (float)(z - cam.z);
                  if (!(rx * lx + ry * ly + rz * lz < -gs * 2.0F)) {
                     gb.vertex(mat, rx + c0.x, ry + c0.y, rz + c0.z)
                        .color(cr, cg, cb, alpha)
                        .texture(0.0F, 1.0F)
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(15728880)
                        .normal(0.0F, 0.0F, 1.0F);
                     gb.vertex(mat, rx + c1.x, ry + c1.y, rz + c1.z)
                        .color(cr, cg, cb, alpha)
                        .texture(1.0F, 1.0F)
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(15728880)
                        .normal(0.0F, 0.0F, 1.0F);
                     gb.vertex(mat, rx + c2.x, ry + c2.y, rz + c2.z)
                        .color(cr, cg, cb, alpha)
                        .texture(1.0F, 0.0F)
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(15728880)
                        .normal(0.0F, 0.0F, 1.0F);
                     gb.vertex(mat, rx + c3.x, ry + c3.y, rz + c3.z)
                        .color(cr, cg, cb, alpha)
                        .texture(0.0F, 0.0F)
                        .overlay(OverlayTexture.DEFAULT_UV)
                        .light(15728880)
                        .normal(0.0F, 0.0F, 1.0F);
                  }
               }
            }
         }
      }
   }

   public static int oYsuJfl(double v) {
      return (int)Math.floor(v / 12.0) * 12;
   }
}
