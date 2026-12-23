package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.network.ClientPlayerEntity;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap.Type;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.MotionEvent;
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
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.taskript.StopWatch;

@ModuleInfo(
   name = "Particles",
   desc = "Кастомные частицы вокруг игрока",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Particles extends Module implements ModulePreview {
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public BooleanSetting onAttack = new BooleanSetting(this, "При атаке", true);
   public SliderSetting onAtSizs = new SliderSetting(this, "Кол в атаке", 20.0F, 5.0F, 50.0F, 1.0F).setVisible(() -> this.onAttack.getValue());
   public BooleanSetting totem = new BooleanSetting(this, "При тотеме", true);
   public SliderSetting onTtSizs = new SliderSetting(this, "Кол при тотеме", 75.0F, 20.0F, 150.0F, 1.0F).setVisible(() -> this.totem.getValue());
   public BooleanSetting perka = new BooleanSetting(this, "При кидании", true);
   public SliderSetting onPerkSizs = new SliderSetting(this, "Кол при кидании", 3.0F, 1.0F, 8.0F, 1.0F).setVisible(() -> this.perka.getValue());
   public BooleanSetting worlds = new BooleanSetting(this, "В мире", true);
   public SliderSetting onworldsSizs = new SliderSetting(this, "Кол в мире", 10.0F, 2.0F, 60.0F, 1.0F).setVisible(() -> this.worlds.getValue());
   public BooleanSetting move = new BooleanSetting(this, "При движении", true);
   public final ModeSetting particleMode = new ModeSetting(this, "Тип частиц", "Client", "Circle", "Bloom", "Star", "Heart", "Snow", "Dollar", "Pumpkin");
   public final SliderSetting size = new SliderSetting(this, "Размер", 0.5F, 0.0F, 1.0F, 0.1F);
   public BooleanSetting glows = new BooleanSetting(this, "Свечения", true);
   public final SliderSetting glowsiz = new SliderSetting(this, "Сила свечения", 0.5F, 0.0F, 1.0F, 0.1F).setVisible(() -> this.glows.getValue());
   public BooleanSetting rotations = new BooleanSetting(this, "Ротация", true);
   public final PreviewSettings previewSettings = PreviewSettings.of(this, 4.0F, 0.0F, 2.0F);
   public final List<Particles.Particle> targetParticles = new ArrayList<>();
   public final List<Particles.Particle> totemParticles = new ArrayList<>();
   public final List<Particles.Particle> frameParticles = new ArrayList<>();
   public final List<Particles.Particle> worldParticles = new ArrayList<>();
   public long totemSpawnStartTime = 0L;
   public Entity totemTargetEntity = null;
   public int totemParticlesLeftToSpawn = 0;
   public int totalTotemParticlesToSpawn = 0;
   public long lastUpdateTime = System.nanoTime();
   public final BufferAllocator boxAllocator = new BufferAllocator(4096);
   public static final Map<Particles.ParticleType, RenderLayer> RENDER_LAYER_CACHE = new ConcurrentHashMap<>();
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
   public static final Vector3f REUSABLE_NORMAL = new Vector3f(0.0F, 0.0F, 1.0F);

   @Override
   public void toggle() {
      super.toggle();
      this.RXfnJcRBbeC();
   }

   @EventHandler
   public void onEvent(WorldLoadEvent event) {
      this.RXfnJcRBbeC();
   }

   public void Oc7aKYb8EBfa(List<Particles.Particle> particles, Vec3d position, Vec3d velocity, boolean isWorld) {
      float particleSize = 0.05F + this.size.getValue() * 0.2F;
      int color = ColorUtil.fade(particles.size() * 100);
      String var8 = this.particleMode.getValue();

      Particles.ParticleType type = switch (var8) {
         case "Heart" -> Particles.ParticleType.HEART;
         case "Star" -> Particles.ParticleType.STAR;
         case "Snow" -> Particles.ParticleType.SNOOW;
         case "Bloom" -> Particles.ParticleType.BLOOM;
         case "Circle" -> Particles.ParticleType.CIRCLE;
         case "Client" -> Particles.ParticleType.STAR_NEW;
         case "Dollar" -> Particles.ParticleType.DOLLAR;
         case "Pumpkin" -> Particles.ParticleType.PUMPKIN;
         default -> Particles.ParticleType.BLOOM;
      };
      particles.add(
         new Particles.Particle(
            type,
            position.add(0.0, particleSize, 0.0),
            velocity,
            particles.size(),
            (int)MathUtil.step(MathUtil.randomValue(0.0F, 360.0F), 15.0F),
            color,
            particleSize,
            1.1F,
            isWorld,
            false
         )
      );
   }

   public void spawnParticleTotem(List<Particles.Particle> particles, Vec3d position, Vec3d velocity) {
      float particleSize = 0.05F + this.size.getValue() * 0.2F;
      String colors = this.particleMode.getValue();

      Particles.ParticleType type = switch (colors) {
         case "Heart" -> Particles.ParticleType.HEART;
         case "Star" -> Particles.ParticleType.STAR;
         case "Snow" -> Particles.ParticleType.SNOOW;
         case "Circle" -> Particles.ParticleType.CIRCLE;
         case "Bloom" -> Particles.ParticleType.BLOOM;
         case "Client" -> Particles.ParticleType.STAR_NEW;
         case "Dollar" -> Particles.ParticleType.DOLLAR;
         case "Pumpkin" -> Particles.ParticleType.PUMPKIN;
         default -> Particles.ParticleType.BLOOM;
      };
      int[] colorsArr = new int[]{
         ColorUtil.getColor(221, 218, 127), ColorUtil.getColor(127, 221, 144), ColorUtil.getColor(255, 215, 0), ColorUtil.getColor(50, 205, 50)
      };
      int col = colorsArr[MathUtil.randomInt(0, colorsArr.length - 1)];
      particles.add(
         new Particles.Particle(
            type,
            position.add(0.0, particleSize, 0.0),
            velocity,
            particles.size(),
            (int)MathUtil.step(MathUtil.randomValue(0.0F, 360.0F), 15.0F),
            col,
            particleSize,
            1.1F,
            false,
            true
         )
      );
   }

   @EventHandler
   public void onEvent(AttackEvent event) {
      if (this.onAttack.getValue()) {
         this.spawnAttackBurst(event.getTarget());
      }
   }

   public void spawnAttackBurst(Entity target) {
      if (target != null) {
         float motion = 1.1F;

         for (int i = 0; i < this.onAtSizs.getValue(); i++) {
            this.Oc7aKYb8EBfa(
               this.targetParticles,
               new Vec3d(
                  target.getX() + MathUtil.randomValue(-0.035F, 0.035F),
                  target.getY() + MathUtil.randomValue(0.1F, target.getHeight()),
                  target.getZ() + MathUtil.randomValue(-0.035F, 0.035F)
               ),
               new Vec3d(
                  MathUtil.randomValue(-motion + 0.2F, motion - 0.2F),
                  MathUtil.randomValue(-motion, motion / 2.0F),
                  MathUtil.randomValue(-motion + 0.2F, motion - 0.2F)
               ),
               false
            );
         }
      }
   }

   public void spawnTotemBurst(Entity target, int count) {
      if (target != null) {
         for (int i = 0; i < count; i++) {
            double angle = MathUtil.randomValue(0.0, Math.PI * 2);
            double speedXZ = MathUtil.randomValue(2.5, 4.0) * 0.1F;
            this.spawnParticleTotem(
               this.totemParticles,
               new Vec3d(
                  target.getX() + MathUtil.randomValue(-0.2, 0.2),
                  target.getY() + MathUtil.randomValue(0.1F, target.getHeight()),
                  target.getZ() + MathUtil.randomValue(-0.2, 0.2)
               ),
               new Vec3d(Math.cos(angle) * speedXZ, MathUtil.randomValue(0.0, (double)(target.getHeight() / 4.0F)), Math.sin(angle) * speedXZ)
            );
         }
      }
   }

   public void spawnThrowBurst(Entity target) {
      if (target != null) {
         Vec3d pos = target.getEntityPos().add(0.0, target.getHeight() * 0.6F, 0.0);

         for (int i = 0; i < this.onPerkSizs.getValue() * 8.0F; i++) {
            this.Oc7aKYb8EBfa(
               this.frameParticles,
               pos.add(MathUtil.randomValue(-0.1, 0.1), MathUtil.randomValue(-0.1, 0.1), MathUtil.randomValue(-0.1, 0.1)),
               new Vec3d(MathUtil.randomValue(-0.15, 0.15), MathUtil.randomValue(-0.15, 0.15), MathUtil.randomValue(-0.15, 0.15)),
               true
            );
         }
      }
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
      Entity target = ctx.dummy();
      if (target != null) {
         List<Runnable> demos = new ArrayList<>(3);
         if (this.onAttack.getValue()) {
            demos.add(() -> this.spawnAttackBurst(target));
         }

         if (this.totem.getValue()) {
            demos.add(() -> this.spawnTotemBurst(target, this.onTtSizs.getValue().intValue()));
         }

         if (this.perka.getValue()) {
            demos.add(() -> this.spawnThrowBurst(target));
         }

         if (demos.isEmpty()) {
            demos.add(() -> this.spawnAttackBurst(target));
         }

         demos.get(Math.floorMod(ctx.phase(), demos.size())).run();
      }
   }

   @Override
   public void previewStop() {
      this.RXfnJcRBbeC();
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (e.getPacket() instanceof EntityStatusS2CPacket packet) {
         if (packet.getStatus() == 35) {
            Entity entity = packet.getEntity(mc.world);
            if (entity == null) {
               return;
            }

            if (this.totem.getValue()) {
               this.totemTargetEntity = entity;
               this.totalTotemParticlesToSpawn = this.onTtSizs.getValue().intValue();
               this.totemParticlesLeftToSpawn = this.totalTotemParticlesToSpawn;
               this.totemSpawnStartTime = System.currentTimeMillis();
            }
         }
      }
   }

   @EventHandler
   public void onEvent(EventTick e) {
      ClientPlayerEntity player = mc.player;
      if (player != null && mc.world != null) {
         if (this.perka.getValue()) {
            for (Entity entity : mc.world.getEntities()) {
               if ((entity instanceof EnderPearlEntity || entity instanceof ArrowEntity || entity instanceof TridentEntity)
                  && (!(entity instanceof TridentEntity trident) || !trident.isOnGround())) {
                  boolean isMoving = entity.lastRenderX != entity.getX() || entity.lastRenderY != entity.getY() || entity.lastRenderZ != entity.getZ();
                  if (isMoving) {
                     Vec3d pos = entity.getEntityPos();

                     for (int i = 0; i < this.onPerkSizs.getValue(); i++) {
                        this.Oc7aKYb8EBfa(
                           this.frameParticles,
                           new Vec3d(
                              pos.x + MathHelper.nextDouble(Random.create(), -0.1, 0.1),
                              pos.y + MathHelper.nextDouble(Random.create(), -0.1, 0.1),
                              pos.z + MathHelper.nextDouble(Random.create(), -0.1, 0.1)
                           ),
                           new Vec3d(
                              MathHelper.nextDouble(Random.create(), -0.15, 0.15),
                              MathHelper.nextDouble(Random.create(), -0.15, 0.15),
                              MathHelper.nextDouble(Random.create(), -0.15, 0.15)
                           ),
                           true
                        );
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onEvent(MotionEvent e) {
      if (this.move.getValue() && this.oOQuo8v()) {
         this.Oc7aKYb8EBfa(
            this.frameParticles,
            new Vec3d(
               mc.player.getX() + MathUtil.randomValue(-0.1, 0.1),
               mc.player.getY() + MathUtil.randomValue(0.0F, mc.player.getHeight()),
               mc.player.getZ() + MathUtil.randomValue(-0.1, 0.1)
            ),
            new Vec3d(MathUtil.randomValue(-0.3, 0.3), MathUtil.randomValue(-0.03, 0.3), MathUtil.randomValue(-0.3, 0.3)),
            true
         );
      }

      if (this.worlds.getValue()) {
         if (mc.world == null || mc.player == null) {
            return;
         }

         int r = 24;

         for (int i = 0; i < this.onworldsSizs.getValue(); i++) {
            Vec3d additional = mc.player.getEntityPos().add(MathUtil.randomValue((float)(-r), (float)r), 0.0, MathUtil.randomValue((float)(-r), (float)r));
            BlockPos topPos = mc.world.getTopPosition(Type.MOTION_BLOCKING, BlockPos.ofFloored(additional));
            double x = topPos.getX() + MathUtil.randomValue(-3.0F, 3.0F);
            double z = topPos.getZ() + MathUtil.randomValue(-3.0F, 3.0F);
            double y = mc.player.getY() + MathUtil.randomValue(mc.player.getHeight(), (float)r);
            Vec3d spawnPos = new Vec3d(x, y, z);

            while (!mc.world.isAir(BlockPos.ofFloored(spawnPos)) && spawnPos.y < mc.world.getTopYInclusive()) {
               spawnPos = spawnPos.add(0.0, 1.0, 0.0);
            }

            this.Oc7aKYb8EBfa(
               this.worldParticles,
               spawnPos,
               new Vec3d(
                  mc.player.getVelocity().x + MathUtil.randomValue(-0.6F, 0.6F),
                  MathUtil.randomValue(-0.01, 0.44),
                  mc.player.getVelocity().z + MathUtil.randomValue(-0.6F, 0.6F)
               ),
               true
            );
         }
      }

      if (this.totemParticlesLeftToSpawn > 0 && this.totemTargetEntity != null) {
         if (!this.totemTargetEntity.isAlive() && mc.world.getEntityById(this.totemTargetEntity.getId()) == null) {
            this.totemParticlesLeftToSpawn = 0;
            this.totemTargetEntity = null;
         } else {
            long elapsed = System.currentTimeMillis() - this.totemSpawnStartTime;
            long totalDuration = 1500L;
            if (elapsed < totalDuration) {
               int expectedSpawnedSoFar = (int)((double)elapsed / totalDuration * this.totalTotemParticlesToSpawn);
               int currentSpawned = this.totalTotemParticlesToSpawn - this.totemParticlesLeftToSpawn;
               int toSpawnThisTick = expectedSpawnedSoFar - currentSpawned;
               if (toSpawnThisTick > this.totemParticlesLeftToSpawn) {
                  toSpawnThisTick = this.totemParticlesLeftToSpawn;
               }

               for (int i = 0; i < toSpawnThisTick; i++) {
                  double angle = MathUtil.randomValue(0.0, Math.PI * 2);
                  double speedXZ = MathUtil.randomValue(2.5, 4.0) * 0.1F;
                  double motionX = Math.cos(angle) * speedXZ;
                  double motionZ = Math.sin(angle) * speedXZ;
                  double motionY = MathUtil.randomValue(0.0, (double)(this.totemTargetEntity.getHeight() / 4.0F));
                  this.spawnParticleTotem(
                     this.totemParticles,
                     new Vec3d(
                        this.totemTargetEntity.getX() + MathUtil.randomValue(-0.2, 0.2),
                        this.totemTargetEntity.getY() + MathUtil.randomValue(0.1F, this.totemTargetEntity.getHeight()),
                        this.totemTargetEntity.getZ() + MathUtil.randomValue(-0.2, 0.2)
                     ),
                     new Vec3d(motionX, motionY, motionZ)
                  );
                  this.totemParticlesLeftToSpawn--;
               }
            } else {
               for (int i = 0; i < this.totemParticlesLeftToSpawn; i++) {
                  double angle = MathUtil.randomValue(0.0, Math.PI * 2);
                  double speedXZ = MathUtil.randomValue(2.5, 4.0) * 0.1F;
                  double motionX = Math.cos(angle) * speedXZ;
                  double motionZ = Math.sin(angle) * speedXZ;
                  double motionY = MathUtil.randomValue(0.0, (double)(this.totemTargetEntity.getHeight() / 4.0F));
                  this.spawnParticleTotem(
                     this.totemParticles,
                     new Vec3d(
                        this.totemTargetEntity.getX() + MathUtil.randomValue(-0.2, 0.2),
                        this.totemTargetEntity.getY() + MathUtil.randomValue(0.1F, this.totemTargetEntity.getHeight()),
                        this.totemTargetEntity.getZ() + MathUtil.randomValue(-0.2, 0.2)
                     ),
                     new Vec3d(motionX, motionY, motionZ)
                  );
               }

               this.totemParticlesLeftToSpawn = 0;
               this.totemTargetEntity = null;
            }
         }
      }

      this.xuEgJdg4ooPp(this.frameParticles, 3000L);
      this.xuEgJdg4ooPp(this.totemParticles, 3500L);
      this.xuEgJdg4ooPp(this.worldParticles, 3500L);
      this.xuEgJdg4ooPp(this.targetParticles, 6000L);
   }

   public boolean oOQuo8v() {
      return mc.player.lastRenderX != mc.player.getX() || mc.player.lastRenderY != mc.player.getY() || mc.player.lastRenderZ != mc.player.getZ();
   }

   public void xuEgJdg4ooPp(List<Particles.Particle> particles, long lifespan) {
      particles.removeIf(particle -> particle.time().finished(lifespan));
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.boxAllocator.clear();
   }

   @EventHandler
   public void onEvent(EventRender3D event) {
      MatrixStack matrix = event.getMatrixStack();
      long now = System.nanoTime();
      double deltaTime = (now - this.lastUpdateTime) / 1.0E9;
      this.lastUpdateTime = now;
      matrix.push();
      Immediate immediate = VertexConsumerProvider.immediate(this.boxAllocator);
      if (this.glows.getValue()) {
         this.jwd0gaHu(matrix, immediate, this.targetParticles, 2000L, 2500L, deltaTime);
         this.jwd0gaHu(matrix, immediate, this.totemParticles, 1000L, 1500L, deltaTime);
         this.jwd0gaHu(matrix, immediate, this.worldParticles, 1000L, 1500L, deltaTime);
         this.jwd0gaHu(matrix, immediate, this.frameParticles, 750L, 1000L, deltaTime);
      }

      this.vMHxDa0RH3(matrix, immediate, this.targetParticles, 2000L, 2500L, deltaTime);
      this.vMHxDa0RH3(matrix, immediate, this.totemParticles, 1000L, 1500L, deltaTime);
      this.vMHxDa0RH3(matrix, immediate, this.worldParticles, 1000L, 1500L, deltaTime);
      this.vMHxDa0RH3(matrix, immediate, this.frameParticles, 750L, 1000L, deltaTime);
      immediate.draw();
      matrix.pop();
   }

   public void vMHxDa0RH3(MatrixStack matrix, Immediate immediate, List<Particles.Particle> particles, long fadeInTime, long fadeOutTime, double deltaTime) {
      if (!particles.isEmpty()) {
         matrix.push();

         for (Particles.Particle particle : particles) {
            particle.update(deltaTime);
            boolean notFinishedFadeIn = !particle.time().finished(fadeInTime);
            boolean finishedFadeOut = particle.time().finished(fadeOutTime);
            if (notFinishedFadeIn) {
               particle.animation().run(1.0, 0.5, Easings.LINEAR, true);
            } else if (finishedFadeOut) {
               particle.animation().run(0.0, 2.0, Easings.LINEAR, true);
            }

            if (particle.animation.isAlive()) {
               particle.animation.update();
            }

            float animValue = particle.animation.get();
            int alpha = (int)(animValue * 255.0F);
            if (alpha > 0) {
               int color = ColorUtil.replAlpha(particle.color(), alpha);
               Vec3d v = particle.position();
               this.fHLx4A(matrix, immediate, particle, (float)v.x, (float)v.y, (float)v.z, particle.size * animValue, color, alpha);
            }
         }

         matrix.pop();
      }
   }

   public void fHLx4A(MatrixStack matrix, Immediate immediate, Particles.Particle particle, float x, float y, float z, float pos, int color, int alpha) {
      matrix.push();
      setupOrientationMatrix(matrix, x, y, z);
      matrix.multiply(mc.gameRenderer.getCamera().getRotation());
      if (this.rotations.getValue()) {
         matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(particle.rotate()));
      }

      Entry entry = matrix.peek();
      Matrix4f matrix4f = entry.getPositionMatrix();
      Matrix3f normalMatrix = entry.getNormalMatrix();
      VertexConsumer buffer = immediate.getBuffer(ROMB_ESP.apply(particle.type().texture()));
      this.ZfmfUWpoDtq(buffer, matrix4f, normalMatrix, -pos, -pos, pos * 2.0F, pos * 2.0F, color, alpha);
      if (particle.type == Particles.ParticleType.BLOOM && this.glows.getValue()) {
         this.ZfmfUWpoDtq(buffer, matrix4f, normalMatrix, -pos / 2.0F, -pos / 2.0F, pos, pos, color, alpha);
      }

      matrix.pop();
   }

   public void jwd0gaHu(MatrixStack matrix, Immediate immediate, List<Particles.Particle> particles, long fadeInTime, long fadeOutTime, double deltaTime) {
      if (!particles.isEmpty()) {
         matrix.push();

         for (Particles.Particle particle : particles) {
            float animValue = particle.animation.get();
            int alpha = (int)(animValue * 255.0F * this.glowsiz.getValue());
            if (alpha > 0) {
               int color = ColorUtil.replAlpha(particle.color(), alpha);
               Vec3d v = particle.position();
               this.xtWDXZud(matrix, immediate, particle, (float)v.x, (float)v.y, (float)v.z, particle.size * animValue, color, alpha);
            }
         }

         matrix.pop();
      }
   }

   public void xtWDXZud(MatrixStack matrix, Immediate immediate, Particles.Particle particle, float x, float y, float z, float pos, int color, int alpha) {
      matrix.push();
      setupOrientationMatrix(matrix, x, y, z);
      matrix.multiply(mc.gameRenderer.getCamera().getRotation());
      if (this.rotations.getValue()) {
         matrix.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(particle.rotate()));
      }

      Entry entry = matrix.peek();
      Matrix4f matrix4f = entry.getPositionMatrix();
      Matrix3f normalMatrix = entry.getNormalMatrix();
      VertexConsumer buffer = immediate.getBuffer(ROMB_ESP.apply(Particles.ParticleType.BLOOM.texture));
      this.ZfmfUWpoDtq(buffer, matrix4f, normalMatrix, -pos * 3.0F, -pos * 3.0F, pos * 6.0F, pos * 6.0F, color, alpha);
      matrix.pop();
   }

   public void ZfmfUWpoDtq(VertexConsumer buffer, Matrix4f matrix, Matrix3f normalMatrix, float x, float y, float width, float height, int color, int alpha) {
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      REUSABLE_NORMAL.set(0.0F, 0.0F, 1.0F);
      normalMatrix.transform(REUSABLE_NORMAL);
      REUSABLE_NORMAL.normalize();
      float x2 = x + width;
      float y2 = y + height;
      buffer.vertex(matrix, x, y, 0.0F)
         .color(r, g, b, alpha)
         .texture(0.0F, 1.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(REUSABLE_NORMAL.x, REUSABLE_NORMAL.y, REUSABLE_NORMAL.z);
      buffer.vertex(matrix, x2, y, 0.0F)
         .color(r, g, b, alpha)
         .texture(1.0F, 1.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(REUSABLE_NORMAL.x, REUSABLE_NORMAL.y, REUSABLE_NORMAL.z);
      buffer.vertex(matrix, x2, y2, 0.0F)
         .color(r, g, b, alpha)
         .texture(1.0F, 0.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(REUSABLE_NORMAL.x, REUSABLE_NORMAL.y, REUSABLE_NORMAL.z);
      buffer.vertex(matrix, x, y2, 0.0F)
         .color(r, g, b, alpha)
         .texture(0.0F, 0.0F)
         .overlay(OverlayTexture.DEFAULT_UV)
         .light(15728880)
         .normal(REUSABLE_NORMAL.x, REUSABLE_NORMAL.y, REUSABLE_NORMAL.z);
   }

   public static void setupOrientationMatrix(MatrixStack matrix, float x, float y, float z) {
      setupOrientationMatrix(matrix, (double)x, (double)y, (double)z);
   }

   public static void setupOrientationMatrix(MatrixStack matrix, double x, double y, double z) {
      Vec3d renderPos = mc.getEntityRenderDispatcher().camera.getCameraPos();
      matrix.translate(x - renderPos.x, y - renderPos.y, z - renderPos.z);
   }

   public void RXfnJcRBbeC() {
      this.targetParticles.clear();
      this.frameParticles.clear();
      this.totemParticles.clear();
      this.worldParticles.clear();
      this.totemParticlesLeftToSpawn = 0;
      this.totalTotemParticlesToSpawn = 0;
      this.totemTargetEntity = null;
      this.totemSpawnStartTime = 0L;
   }

   public static boolean isBlockSolid(double x, double y, double z) {
      if (mc.world == null) {
         return false;
      } else {
         BlockPos pos = BlockPos.ofFloored(x, y, z);
         return mc.world.getBlockState(pos).isFullCube(mc.world, pos);
      }
   }

   @Environment(EnvType.CLIENT)
   public static class Particle {
      public final Particles.ParticleType type;
      public Vec3d position;
      public Vec3d velocity;
      public final int index;
      public final int color;
      public final float size;
      public static final double BASE_VELOCITY = 0.05;
      public final double speedMultiplier;
      public final boolean isWorldParticle;
      public final boolean isTotem;
      public final StopWatch time = new StopWatch();
      public final Animation animation = new Animation();
      public float rotate = 0.0F;

      public Particle(
         Particles.ParticleType type,
         Vec3d position,
         Vec3d velocity,
         int index,
         int rotate,
         int color,
         float size,
         double speedMultiplier,
         boolean isWorldParticle,
         boolean isTotem
      ) {
         this.type = type;
         this.position = position;
         this.velocity = isTotem ? velocity.multiply(0.08) : velocity.multiply(0.05);
         this.index = index;
         this.color = color;
         this.rotate = rotate;
         this.size = size;
         this.speedMultiplier = speedMultiplier;
         this.isWorldParticle = isWorldParticle;
         this.isTotem = isTotem;
         this.time.reset();
      }

      public void update(double deltaTime) {
         double ticks = deltaTime * 120.0;
         if (!(ticks <= 0.0)) {
            double bounciness = 0.85;
            double gravity = this.isWorldParticle ? 1.0E-4 : 5.0E-4;
            double nextX = this.position.x + this.velocity.x * ticks;
            double nextY = this.position.y + this.velocity.y * ticks;
            double nextZ = this.position.z + this.velocity.z * ticks;
            if (Particles.isBlockSolid(nextX, this.position.y, this.position.z)) {
               this.velocity = new Vec3d(-this.velocity.x * bounciness, this.velocity.y, this.velocity.z);
            } else {
               this.position = new Vec3d(nextX, this.position.y, this.position.z);
            }

            if (Particles.isBlockSolid(this.position.x, nextY, this.position.z)) {
               this.velocity = new Vec3d(this.velocity.x, -this.velocity.y * bounciness, this.velocity.z);
            } else {
               this.position = new Vec3d(this.position.x, nextY, this.position.z);
            }

            if (Particles.isBlockSolid(this.position.x, this.position.y, nextZ)) {
               this.velocity = new Vec3d(this.velocity.x, this.velocity.y, -this.velocity.z * bounciness);
            } else {
               this.position = new Vec3d(this.position.x, this.position.y, nextZ);
            }

            this.velocity = this.velocity.subtract(0.0, gravity * ticks, 0.0);
            this.rotate = (float)(this.rotate + 2.0 * ticks);
         }
      }

      @Generated
      public Particles.ParticleType type() {
         return this.type;
      }

      @Generated
      public Vec3d position() {
         return this.position;
      }

      @Generated
      public Vec3d velocity() {
         return this.velocity;
      }

      @Generated
      public int index() {
         return this.index;
      }

      @Generated
      public int color() {
         return this.color;
      }

      @Generated
      public float size() {
         return this.size;
      }

      @Generated
      public double speedMultiplier() {
         return this.speedMultiplier;
      }

      @Generated
      public boolean isWorldParticle() {
         return this.isWorldParticle;
      }

      @Generated
      public boolean isTotem() {
         return this.isTotem;
      }

      @Generated
      public StopWatch time() {
         return this.time;
      }

      @Generated
      public Animation animation() {
         return this.animation;
      }

      @Generated
      public float rotate() {
         return this.rotate;
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum ParticleType {
      HEART("heart", true),
      STAR("star", true),
      BLOOM("glow", true),
      CIRCLE("circle", true),
      STAR_NEW("client", true),
      SNOOW("snowflake", true),
      DOLLAR("dollar", true),
      PUMPKIN("pumpkin", true);

      public final Identifier texture;
      public final boolean rotatable;

      ParticleType(String name, boolean rotatable) {
         this.texture = Identifier.of("client", "textures/particles/" + name + ".png");
         this.rotatable = rotatable;
      }

      @Generated
      public Identifier texture() {
         return this.texture;
      }

      @Generated
      public boolean rotatable() {
         return this.rotatable;
      }
   }
}
