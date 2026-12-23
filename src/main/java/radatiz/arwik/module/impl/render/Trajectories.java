package radatiz.arwik.module.impl.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ChargedProjectilesComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.joml.Matrix4f;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.other.Projection;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Trajectories",
   desc = "Показывает траекторию, иконку и точку падения жемчуга, стрелы и трезубца",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Trajectories extends Module {
   public static final int MAX_STEPS = 200;
   public final MultiBooleanSetting items = new MultiBooleanSetting(
      this, "Предметы", BooleanSetting.of("Жемчуг эндера", true), BooleanSetting.of("Стрелы", true), BooleanSetting.of("Трезубец", true)
   );
   public final BooleanSetting fromHand = new BooleanSetting(this, "Из рук", true);
   public final BooleanSetting flying = new BooleanSetting(this, "Летящие снаряды", true);
   public final BooleanSetting showLine = new BooleanSetting(this, "Линия траектории", true);
   public final BooleanSetting glow = new BooleanSetting(this, "Свечение линии", false).setVisible(() -> this.showLine.getValue());
   public final BooleanSetting showIcon = new BooleanSetting(this, "Иконка предмета", true);
   public final BooleanSetting showTime = new BooleanSetting(this, "Время до падения", true);
   public final SliderSetting lineWidth = new SliderSetting(this, "Толщина линии", 2.0F, 1.0F, 5.0F, 0.5F).setVisible(() -> this.showLine.getValue());
   public final SliderSetting indicatorSize = new SliderSetting(this, "Размер метки", 0.5F, 0.1F, 2.0F, 0.1F);
   public static final int HELD_KEY = 0;
   public final BufferAllocator allocator = new BufferAllocator(131072);
   public final Map<Integer, Trajectories.SmoothedState> smoothed = new LinkedHashMap<>();
   public final List<Trajectories.SmoothedState> renderStates = new ArrayList<>();
   public long lastFrameNs = 0L;
   public static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "trajectories_line"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.DEBUG_LINES)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderPipeline FILL_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "trajectories_fill"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer LINE_LAYER = RenderLayer.of("trajectories_line", RenderSetup.builder(LINE_PIPELINE).expectedBufferSize(16384).build());
   public static final RenderLayer FILL_LAYER = RenderLayer.of("trajectories_fill", RenderSetup.builder(FILL_PIPELINE).expectedBufferSize(4096).build());
   public static final RenderPipeline RIBBON_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "trajectories_ribbon"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.TRANSLUCENT)
         .build()
   );
   public static final RenderLayer RIBBON_LAYER = RenderLayer.of("trajectories_ribbon", RenderSetup.builder(RIBBON_PIPELINE).expectedBufferSize(32768).build());
   public static final RenderPipeline GLOW_RIBBON_PIPELINE = RenderPipelines.register(
      RenderPipeline.builder(new Snippet[]{RenderPipelines.POSITION_COLOR_SNIPPET})
         .withLocation(Identifier.of("client", "trajectories_glow_ribbon"))
         .withVertexFormat(VertexFormats.POSITION_COLOR, DrawMode.QUADS)
         .withCull(false)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .build()
   );
   public static final RenderLayer GLOW_RIBBON_LAYER = RenderLayer.of(
      "trajectories_glow_ribbon", RenderSetup.builder(GLOW_RIBBON_PIPELINE).expectedBufferSize(32768).build()
   );

   @Override
   public void onDisable() {
      this.smoothed.clear();
      this.renderStates.clear();
      this.lastFrameNs = 0L;
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         float partial = e.getTickDelta();
         long now = System.nanoTime();
         float dt = this.lastFrameNs == 0L ? 0.05F : Math.min(0.1F, (float)(now - this.lastFrameNs) / 1.0E9F);
         this.lastFrameNs = now;
         this.Gn8VP8brqB(partial, dt);
         if (!this.renderStates.isEmpty()) {
            MatrixStack stack = e.getMatrixStack();
            Vec3d cam = mc.gameRenderer.getCamera().getCameraPos();
            Matrix4f matrix = stack.peek().getPositionMatrix();
            Immediate immediate = VertexConsumerProvider.immediate(this.allocator);
            if (this.showLine.getValue()) {
               List<Trajectories.RibbonData> ribbons = new ArrayList<>(this.renderStates.size());

               for (Trajectories.SmoothedState state : this.renderStates) {
                  Trajectories.RibbonData data = this.jxeWuqkV(state, cam);
                  if (data != null) {
                     ribbons.add(data);
                  }
               }

               if (this.glow.getValue()) {
                  VertexConsumer glowBuf = immediate.getBuffer(GLOW_RIBBON_LAYER);

                  for (Trajectories.RibbonData data : ribbons) {
                     K2KDbUCpAl(glowBuf, matrix, data);
                  }
               }

               VertexConsumer ribbonBuf = immediate.getBuffer(RIBBON_LAYER);

               for (Trajectories.RibbonData data : ribbons) {
                  KhA7Fne6(ribbonBuf, matrix, data);
               }
            }

            VertexConsumer fill = immediate.getBuffer(FILL_LAYER);

            for (Trajectories.SmoothedState statex : this.renderStates) {
               this.SX08Jk1Aa(fill, matrix, cam, statex);
            }

            VertexConsumer lines = immediate.getBuffer(LINE_LAYER);

            for (Trajectories.SmoothedState statex : this.renderStates) {
               this.pqyzzDeFZ(lines, matrix, cam, statex);
            }

            immediate.draw();
         }
      }
   }

   @EventHandler
   public void onDisplay(EventDisplay e) {
      if (mc.player != null && !this.renderStates.isEmpty()) {
         if (this.showIcon.getValue() || this.showTime.getValue()) {
            for (Trajectories.SmoothedState state : this.renderStates) {
               Vec3d screen = Projection.worldSpaceToScreenSpace(state.impact.add(0.0, 0.25, 0.0));
               if (!(screen.z <= 0.0) && !(screen.z >= 1.0)) {
                  float centerX = (float)screen.x;
                  float centerY = (float)screen.y;
                  float iconSize = 10.0F;
                  float boxSize = iconSize + 4.0F;
                  if (this.showIcon.getValue() && !state.icon.isEmpty()) {
                     RenderUtil.Render2D.rect(centerX - boxSize / 2.0F, centerY - boxSize / 2.0F, boxSize, boxSize, ColorUtil.getColor(11, 11, 11, 140), 4.0F);
                     ItemRender.drawItemWithContext(
                        e.getDrawContext(), state.icon, centerX - iconSize / 2.0F, centerY - iconSize / 2.0F, iconSize / 16.0F, 1.0F
                     );
                  }

                  if (this.showTime.getValue()) {
                     String text = String.format(Locale.ROOT, "%.1fs", state.ticks / 20.0F);
                     float fontSize = 6.0F;
                     float textWidth = Fonts.sf_regular.getWidth(text, fontSize) + 6.0F;
                     float textX = centerX - textWidth / 2.0F;
                     float textY = centerY + boxSize / 2.0F + 2.0F;
                     RenderUtil.Render2D.rect(textX, textY, textWidth, fontSize + 3.0F, ColorUtil.getColor(0, 0, 0, 128), 3.0F);
                     Fonts.sf_regular.draw(text, textX + 3.0F, textY + 1.5F, fontSize, ColorUtil.getColor(255));
                  }
               }
            }
         }
      }
   }

   public void Gn8VP8brqB(float partial, float dt) {
      for (Trajectories.SmoothedState state : this.smoothed.values()) {
         state.active = false;
      }

      if (this.fromHand.getValue()) {
         this.tctsgQNtZox(partial, dt);
      }

      if (this.flying.getValue()) {
         this.cQe6Spvg(partial, dt);
      }

      this.smoothed.entrySet().removeIf(entry -> !entry.getValue().active);
      this.renderStates.clear();
      this.renderStates.addAll(this.smoothed.values());
   }

   public void tbz8gBbw5Mb(int key, Trajectories.Prediction raw, float dt) {
      if (raw != null) {
         Trajectories.SmoothedState state = this.smoothed.get(key);
         if (state == null) {
            state = Trajectories.SmoothedState.from(raw);
            this.smoothed.put(key, state);
         } else {
            state.blendToward(raw, dt, 100.0F);
         }

         state.active = true;
      }
   }

   public void tctsgQNtZox(float partial, float dt) {
      ItemStack main = mc.player.getMainHandStack();
      ItemStack off = mc.player.getOffHandStack();
      if (this.items.getValue("Жемчуг эндера")) {
         if (main.isOf(Items.ENDER_PEARL)) {
            this.tbz8gBbw5Mb(0, this.at3BfgddyG(main, partial, 1.5, 0.03, false), dt);
         } else if (off.isOf(Items.ENDER_PEARL)) {
            this.tbz8gBbw5Mb(0, this.at3BfgddyG(off, partial, 1.5, 0.03, true), dt);
         }
      }

      if (this.items.getValue("Стрелы")) {
         if (mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.BOW) {
            float pull = BowItem.getPullProgress(mc.player.getItemUseTime());
            if (pull >= 0.1F) {
               boolean offHand = mc.player.getActiveHand() == Hand.OFF_HAND;
               this.tbz8gBbw5Mb(0, this.at3BfgddyG(new ItemStack(Items.ARROW), partial, pull * 3.0, 0.05, offHand), dt);
            }
         } else {
            ItemStack crossbow = null;
            boolean crossbowOffHand = false;
            if (main.isOf(Items.CROSSBOW)) {
               crossbow = main;
            } else if (off.isOf(Items.CROSSBOW)) {
               crossbow = off;
               crossbowOffHand = true;
            }

            if (crossbow != null && Wy4lGfYEMD6(crossbow)) {
               this.tbz8gBbw5Mb(0, this.at3BfgddyG(this.QmmRvm0(crossbow), partial, 3.15, 0.05, crossbowOffHand), dt);
            }
         }
      }

      if (this.items.getValue("Трезубец") && mc.player.isUsingItem() && mc.player.getActiveItem().getItem() == Items.TRIDENT) {
         int useTime = mc.player.getItemUseTime();
         if (useTime > 0) {
            float force = Math.min(useTime / 10.0F, 1.0F);
            if (force < 0.1F) {
               force = 0.1F;
            }

            boolean offHand = mc.player.getActiveHand() == Hand.OFF_HAND;
            this.tbz8gBbw5Mb(0, this.at3BfgddyG(new ItemStack(Items.TRIDENT), partial, 2.5 * force, 0.05, offHand), dt);
         }
      }
   }

   public ItemStack QmmRvm0(ItemStack crossbow) {
      ChargedProjectilesComponent charged = (ChargedProjectilesComponent)crossbow.get(DataComponentTypes.CHARGED_PROJECTILES);
      return charged != null && !charged.getProjectiles().isEmpty() ? (ItemStack)charged.getProjectiles().getFirst() : new ItemStack(Items.ARROW);
   }

   public void cQe6Spvg(float partial, float dt) {
      for (Entity entity : mc.world.getEntities()) {
         if (!(entity.getVelocity().lengthSquared() < 4.0E-4)) {
            double gravity;
            ItemStack icon;
            if (entity instanceof EnderPearlEntity) {
               if (!this.items.getValue("Жемчуг эндера")) {
                  continue;
               }

               gravity = 0.03;
               icon = new ItemStack(Items.ENDER_PEARL);
            } else if (entity instanceof TridentEntity trident) {
               if (!this.items.getValue("Трезубец") || trident.isOnGround() || trident.isNoClip()) {
                  continue;
               }

               gravity = 0.05;
               icon = new ItemStack(Items.TRIDENT);
            } else {
               if (!(entity instanceof ArrowEntity) && !(entity instanceof PersistentProjectileEntity)
                  || !this.items.getValue("Стрелы")
                  || entity instanceof ArrowEntity arrow && arrow.isOnGround()) {
                  continue;
               }

               gravity = 0.05;
               icon = new ItemStack(Items.ARROW);
            }

            Vec3d pos = entity.getLerpedPos(partial);
            Vec3d vel = entity.getVelocity();
            Entity owner = entity instanceof ProjectileEntity projectile ? projectile.getOwner() : null;
            this.tbz8gBbw5Mb(entity.getId(), this.LPmQo9(pos, vel, gravity, entity, owner, icon), dt);
         }
      }
   }

   public Trajectories.Prediction at3BfgddyG(ItemStack icon, float partial, double speed, double gravity, boolean offHand) {
      float yaw = mc.player.getYaw(partial);
      float pitch = mc.player.getPitch(partial);
      double dx = -MathHelper.sin(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
      double dy = -MathHelper.sin(pitch * (float) (Math.PI / 180.0));
      double dz = MathHelper.cos(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
      Vec3d velocity = new Vec3d(dx, dy, dz).normalize().multiply(speed);
      Vec3d playerVel = mc.player.getVelocity();
      velocity = velocity.add(playerVel.x, mc.player.isOnGround() ? 0.0 : playerVel.y, playerVel.z);
      Vec3d lerped = mc.player.getLerpedPos(partial);
      double eyeY = lerped.y + mc.player.getStandingEyeHeight();
      Vec3d start = new Vec3d(lerped.x, eyeY, lerped.z).add(new Vec3d(dx, dy, dz).normalize().multiply(0.2));
      Trajectories.Prediction prediction = this.LPmQo9(start, velocity, gravity, mc.player, mc.player, icon);
      if (prediction == null) {
         return null;
      } else {
         Vec3d forward = new Vec3d(dx, dy, dz).normalize();
         Vec3d right = Vec3d.fromPolar(0.0F, yaw + 90.0F);
         if (offHand) {
            right = right.multiply(-1.0);
         }

         Vec3d handOffset = right.multiply(0.32).add(0.0, -0.18, 0.0).add(forward.multiply(0.25));
         List<Vec3d> points = prediction.points;
         int blend = Math.min(10, points.size());

         for (int i = 0; i < blend; i++) {
            float w = 1.0F - (float)i / blend;
            w *= w;
            points.set(i, points.get(i).add(handOffset.multiply(w)));
         }

         return prediction;
      }
   }

   public Trajectories.Prediction LPmQo9(Vec3d pos, Vec3d vel, double gravity, Entity ignore, Entity owner, ItemStack icon) {
      List<Vec3d> points = new ArrayList<>(128);
      points.add(pos);
      double step = 0.25;
      double drag = Math.pow(0.99, step);
      double stepGravity = gravity * step;

      for (int tick = 0; tick < 200; tick++) {
         for (int sub = 0; sub < 4; sub++) {
            Vec3d next = pos.add(vel.multiply(step));
            HitResult blockHit = mc.world.raycast(new RaycastContext(pos, next, ShapeType.COLLIDER, FluidHandling.NONE, ignore));
            Vec3d segmentEnd = blockHit.getType() == Type.BLOCK ? ((BlockHitResult)blockHit).getPos() : next;
            Entity hitEntity = null;
            Vec3d entityImpact = null;
            double closest = Double.MAX_VALUE;
            Box sweep = new Box(pos, segmentEnd).expand(0.25);

            for (Entity ent : mc.world
               .getOtherEntities(ignore, sweep, other -> other instanceof LivingEntity && other.isAlive() && other != owner && !other.isSpectator())) {
               Vec3d clip = (Vec3d)ent.getBoundingBox().expand(0.25).raycast(pos, segmentEnd).orElse(null);
               if (clip != null) {
                  double dist = clip.squaredDistanceTo(pos);
                  if (dist < closest) {
                     closest = dist;
                     hitEntity = ent;
                     entityImpact = clip;
                  }
               }
            }

            if (hitEntity != null) {
               points.add(entityImpact);
               return new Trajectories.Prediction(PtxNraCNr8(points), entityImpact, tick + 1, hitEntity, icon);
            }

            if (blockHit.getType() == Type.BLOCK) {
               points.add(segmentEnd);
               return new Trajectories.Prediction(PtxNraCNr8(points), segmentEnd, tick + 1, null, icon);
            }

            points.add(next);
            pos = next;
            vel = vel.multiply(drag).subtract(0.0, stepGravity, 0.0);
            if (next.y < mc.world.getBottomY() - 16) {
               return null;
            }
         }
      }

      return null;
   }

   public static List<Vec3d> PtxNraCNr8(List<Vec3d> points) {
      if (points.size() < 2) {
         return points;
      } else {
         List<Vec3d> out = new ArrayList<>(points.size() * 2);
         out.add(points.getFirst());

         for (int i = 0; i + 1 < points.size(); i++) {
            Vec3d a = points.get(i);
            Vec3d b = points.get(i + 1);
            out.add(a.lerp(b, 0.33));
            out.add(a.lerp(b, 0.66));
            out.add(b);
         }

         return out;
      }
   }

   public Trajectories.RibbonData jxeWuqkV(Trajectories.SmoothedState state, Vec3d cam) {
      List<Vec3d> points = state.points;
      int start = 0;

      while (points.size() - start > 2 && points.get(start).squaredDistanceTo(cam) < 0.16) {
         start++;
      }

      int n = points.size() - start;
      if (n < 2) {
         return null;
      } else {
         boolean livingHit = state.hitEntity instanceof LivingEntity;
         int baseColor = livingHit ? ColorUtil.getColor(64, 255, 64, 255) : ColorUtil.fade(1);
         Trajectories.RibbonData data = new Trajectories.RibbonData();
         data.cr = l2ZyBsJVj(baseColor, 16);
         data.cg = l2ZyBsJVj(baseColor, 8);
         data.cb = l2ZyBsJVj(baseColor, 0);
         data.rel = new Vec3d[n];
         data.side = new Vec3d[n];
         data.alpha = new float[n];
         data.halfW = new float[n];
         double tanHalfFov = Math.tan(Math.toRadians(((Integer)mc.options.getFov().getValue()).floatValue()) / 2.0);
         double pxToWorld = 2.0 * tanHalfFov / Math.max(1, mc.getWindow().getFramebufferHeight());
         float widthPx = this.lineWidth.getValue();

         for (int i = 0; i < n; i++) {
            data.rel[i] = points.get(start + i).subtract(cam);
         }

         double dist = 0.0;
         Vec3d prevSide = new Vec3d(0.0, 1.0, 0.0);

         for (int i = 0; i < n; i++) {
            Vec3d tangent = data.rel[Math.min(i + 1, n - 1)].subtract(data.rel[Math.max(i - 1, 0)]);
            Vec3d s = tangent.crossProduct(data.rel[i]);
            if (s.lengthSquared() < 1.0E-8) {
               s = prevSide;
            } else {
               s = s.normalize();
            }

            prevSide = s;
            data.side[i] = s;
            data.halfW[i] = (float)(0.5 * widthPx * data.rel[i].length() * pxToWorld);
            if (i > 0) {
               dist += points.get(start + i).distanceTo(points.get(start + i - 1));
            }

            data.alpha[i] = (float)MathHelper.clamp((dist - 0.1) / 0.55, 0.0, 1.0);
         }

         return data;
      }
   }

   public static void KhA7Fne6(VertexConsumer buf, Matrix4f m, Trajectories.RibbonData d) {
      int n = d.rel.length;

      for (int i = 0; i < n - 1; i++) {
         int a1 = (int)(d.alpha[i] * 255.0F);
         int a2 = (int)(d.alpha[i + 1] * 255.0F);
         if (a1 > 0 || a2 > 0) {
            float t1 = (float)i / (n - 1);
            float t2 = (float)(i + 1) / (n - 1);
            int r1 = voCmIDtiJ43(d.cr, t1);
            int g1 = voCmIDtiJ43(d.cg, t1);
            int b1 = voCmIDtiJ43(d.cb, t1);
            int r2 = voCmIDtiJ43(d.cr, t2);
            int g2 = voCmIDtiJ43(d.cg, t2);
            int b2 = voCmIDtiJ43(d.cb, t2);
            Vec3d c1 = d.rel[i];
            Vec3d c2 = d.rel[i + 1];
            Vec3d o1 = d.side[i].multiply(d.halfW[i]);
            Vec3d o2 = d.side[i + 1].multiply(d.halfW[i + 1]);
            Vec3d i1 = o1.multiply(0.7);
            Vec3d i2 = o2.multiply(0.7);
            VhtMZjVFypQS(buf, m, c1.subtract(i1), r1, g1, b1, a1);
            VhtMZjVFypQS(buf, m, c2.subtract(i2), r2, g2, b2, a2);
            VhtMZjVFypQS(buf, m, c2.add(i2), r2, g2, b2, a2);
            VhtMZjVFypQS(buf, m, c1.add(i1), r1, g1, b1, a1);
            VhtMZjVFypQS(buf, m, c1.add(i1), r1, g1, b1, a1);
            VhtMZjVFypQS(buf, m, c2.add(i2), r2, g2, b2, a2);
            VhtMZjVFypQS(buf, m, c2.add(o2), r2, g2, b2, 0);
            VhtMZjVFypQS(buf, m, c1.add(o1), r1, g1, b1, 0);
            VhtMZjVFypQS(buf, m, c1.subtract(i1), r1, g1, b1, a1);
            VhtMZjVFypQS(buf, m, c2.subtract(i2), r2, g2, b2, a2);
            VhtMZjVFypQS(buf, m, c2.subtract(o2), r2, g2, b2, 0);
            VhtMZjVFypQS(buf, m, c1.subtract(o1), r1, g1, b1, 0);
         }
      }
   }

   public static void K2KDbUCpAl(VertexConsumer buf, Matrix4f m, Trajectories.RibbonData d) {
      int n = d.rel.length;

      for (int i = 0; i < n - 1; i++) {
         int a1 = (int)(d.alpha[i] * 0.3F * 255.0F);
         int a2 = (int)(d.alpha[i + 1] * 0.3F * 255.0F);
         if (a1 > 0 || a2 > 0) {
            Vec3d c1 = d.rel[i];
            Vec3d c2 = d.rel[i + 1];
            Vec3d o1 = d.side[i].multiply(d.halfW[i] * 3.0F);
            Vec3d o2 = d.side[i + 1].multiply(d.halfW[i + 1] * 3.0F);
            VhtMZjVFypQS(buf, m, c1, d.cr, d.cg, d.cb, a1);
            VhtMZjVFypQS(buf, m, c2, d.cr, d.cg, d.cb, a2);
            VhtMZjVFypQS(buf, m, c2.add(o2), d.cr, d.cg, d.cb, 0);
            VhtMZjVFypQS(buf, m, c1.add(o1), d.cr, d.cg, d.cb, 0);
            VhtMZjVFypQS(buf, m, c1, d.cr, d.cg, d.cb, a1);
            VhtMZjVFypQS(buf, m, c2, d.cr, d.cg, d.cb, a2);
            VhtMZjVFypQS(buf, m, c2.subtract(o2), d.cr, d.cg, d.cb, 0);
            VhtMZjVFypQS(buf, m, c1.subtract(o1), d.cr, d.cg, d.cb, 0);
         }
      }
   }

   public static int voCmIDtiJ43(int c, float t) {
      return c + (int)((255 - c) * 0.45F * t);
   }

   public static void VhtMZjVFypQS(VertexConsumer buf, Matrix4f m, Vec3d v, int r, int g, int b, int a) {
      buf.vertex(m, (float)v.x, (float)v.y, (float)v.z).color(r, g, b, a);
   }

   public void SX08Jk1Aa(VertexConsumer fill, Matrix4f matrix, Vec3d cam, Trajectories.SmoothedState state) {
      float radius = this.indicatorSize.getValue();
      if (!(radius <= 0.01F)) {
         Vec3d impact = state.impact;
         boolean livingHit = state.hitEntity instanceof LivingEntity;
         int baseColor = livingHit ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(ColorUtil.fade(1), 0.6F);
         int edgeColor = livingHit ? ColorUtil.getColor(64, 255, 64, 40) : ColorUtil.multAlpha(ColorUtil.fade(1), 0.15F);
         float cx = (float)(impact.x - cam.x);
         float cy = (float)(impact.y - cam.y) + 0.02F;
         float cz = (float)(impact.z - cam.z);
         int cr = l2ZyBsJVj(baseColor, 16);
         int cg = l2ZyBsJVj(baseColor, 8);
         int cb = l2ZyBsJVj(baseColor, 0);
         int ca = Ft22TjQd(baseColor);
         int er = l2ZyBsJVj(edgeColor, 16);
         int eg = l2ZyBsJVj(edgeColor, 8);
         int eb = l2ZyBsJVj(edgeColor, 0);
         int ea = Ft22TjQd(edgeColor);

         for (int i = 0; i < 24; i++) {
            double a0 = (Math.PI * 2) * i / 24.0;
            double a1 = (Math.PI * 2) * (i + 1) / 24.0;
            float x0 = cx + (float)(Math.cos(a0) * radius);
            float z0 = cz + (float)(Math.sin(a0) * radius);
            float x1 = cx + (float)(Math.cos(a1) * radius);
            float z1 = cz + (float)(Math.sin(a1) * radius);
            fill.vertex(matrix, cx, cy, cz).color(cr, cg, cb, ca);
            fill.vertex(matrix, x0, cy, z0).color(er, eg, eb, ea);
            fill.vertex(matrix, x1, cy, z1).color(er, eg, eb, ea);
            fill.vertex(matrix, cx, cy, cz).color(cr, cg, cb, ca);
         }
      }
   }

   public void pqyzzDeFZ(VertexConsumer lines, Matrix4f matrix, Vec3d cam, Trajectories.SmoothedState state) {
      float radius = this.indicatorSize.getValue();
      if (!(radius <= 0.01F)) {
         Vec3d impact = state.impact;
         boolean livingHit = state.hitEntity instanceof LivingEntity;
         int baseColor = livingHit ? ColorUtil.getColor(64, 255, 64, 160) : ColorUtil.multAlpha(ColorUtil.fade(1), 0.6F);
         int crossColor = livingHit ? ColorUtil.getColor(64, 255, 64, 200) : ColorUtil.multAlpha(baseColor, 1.0F);
         float cx = (float)(impact.x - cam.x);
         float cy = (float)(impact.y - cam.y) + 0.02F;
         float cz = (float)(impact.z - cam.z);
         int xcr = l2ZyBsJVj(crossColor, 16);
         int xcg = l2ZyBsJVj(crossColor, 8);
         int xcb = l2ZyBsJVj(crossColor, 0);
         int xca = Ft22TjQd(crossColor);
         float cross = Math.max(0.15F, radius * 0.35F);
         pkVocRH(lines, matrix, cx - cross, cy, cz, cx + cross, cy, cz, xcr, xcg, xcb, xca);
         pkVocRH(lines, matrix, cx, cy, cz - cross, cx, cy, cz + cross, xcr, xcg, xcb, xca);
      }
   }

   public static void pkVocRH(VertexConsumer buffer, Matrix4f matrix, float x0, float y0, float z0, float x1, float y1, float z1, int r, int g, int b, int a) {
      buffer.vertex(matrix, x0, y0, z0).color(r, g, b, a);
      buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
   }

   public static int l2ZyBsJVj(int color, int shift) {
      return color >> shift & 0xFF;
   }

   public static int Ft22TjQd(int color) {
      int a = color >> 24 & 0xFF;
      return a == 0 ? 255 : a;
   }

   public static boolean Wy4lGfYEMD6(ItemStack stack) {
      ChargedProjectilesComponent charged = (ChargedProjectilesComponent)stack.get(DataComponentTypes.CHARGED_PROJECTILES);
      return charged != null && !charged.isEmpty();
   }

   @Environment(EnvType.CLIENT)
   public record Prediction(List<Vec3d> points, Vec3d impact, int ticks, Entity hitEntity, ItemStack icon) {
   }

   @Environment(EnvType.CLIENT)
   public static final class RibbonData {
      public Vec3d[] rel;
      public Vec3d[] side;
      public float[] alpha;
      public float[] halfW;
      public int cr;
      public int cg;
      public int cb;
   }

   @Environment(EnvType.CLIENT)
   public static final class SmoothedState {
      public List<Vec3d> points = new ArrayList<>();
      public Vec3d impact = Vec3d.ZERO;
      public int ticks;
      public Entity hitEntity;
      public ItemStack icon = ItemStack.EMPTY;
      public boolean active;

      public static Trajectories.SmoothedState from(Trajectories.Prediction raw) {
         Trajectories.SmoothedState state = new Trajectories.SmoothedState();
         state.points = new ArrayList<>(raw.points());
         state.impact = raw.impact();
         state.ticks = raw.ticks();
         state.hitEntity = raw.hitEntity();
         state.icon = raw.icon().copy();
         return state;
      }

      public void blendToward(Trajectories.Prediction raw, float dt, float speed) {
         float k = 1.0F - (float)Math.exp(-dt * speed);
         if (this.impact.squaredDistanceTo(raw.impact()) > 4096.0) {
            this.points = new ArrayList<>(raw.points());
            this.impact = raw.impact();
         } else {
            this.impact = this.impact.lerp(raw.impact(), k);
            this.qFKofr(raw.points(), k);
         }

         this.ticks = raw.ticks();
         this.hitEntity = raw.hitEntity();
         this.icon = raw.icon().copy();
      }

      public void qFKofr(List<Vec3d> target, float k) {
         if (target.isEmpty()) {
            this.points.clear();
         } else {
            int count = Math.max(this.points.size(), target.size());
            if (count <= 1) {
               this.points = new ArrayList<>(target);
            } else {
               List<Vec3d> from = t7EzRzdU(this.points, count);
               List<Vec3d> to = t7EzRzdU(target, count);
               this.points = new ArrayList<>(count);

               for (int i = 0; i < count; i++) {
                  float weight = k * (0.15F + 0.85F * i / (count - 1));
                  this.points.add(from.get(i).lerp(to.get(i), weight));
               }
            }
         }
      }

      public static List<Vec3d> t7EzRzdU(List<Vec3d> src, int count) {
         if (src.isEmpty()) {
            return new ArrayList<>();
         } else if (src.size() != 1 && count > 1) {
            double total = 0.0;

            for (int i = 0; i + 1 < src.size(); i++) {
               total += src.get(i).distanceTo(src.get(i + 1));
            }

            List<Vec3d> out = new ArrayList<>(count);
            out.add(src.getFirst());

            for (int i = 1; i < count - 1; i++) {
               out.add(oNoZFhJBlrea(src, total * i / (count - 1)));
            }

            out.add(src.getLast());
            return out;
         } else {
            List<Vec3d> out = new ArrayList<>(count);
            Vec3d only = src.getFirst();

            for (int i = 0; i < count; i++) {
               out.add(only);
            }

            return out;
         }
      }

      public static Vec3d oNoZFhJBlrea(List<Vec3d> src, double dist) {
         double walked = 0.0;

         for (int i = 0; i + 1 < src.size(); i++) {
            Vec3d a = src.get(i);
            Vec3d b = src.get(i + 1);
            double seg = a.distanceTo(b);
            if (walked + seg >= dist) {
               double t = seg <= 1.0E-8 ? 0.0 : (dist - walked) / seg;
               return a.lerp(b, t);
            }

            walked += seg;
         }

         return src.getLast();
      }
   }
}
