package radatiz.arwik.module.impl.movement;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.ActionEvent;
import radatiz.arwik.manager.event_impl.CanSprintEvent;
import radatiz.arwik.manager.event_impl.EventMoveInput;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.PostMotionEvent;
import radatiz.arwik.manager.event_impl.TravelPostEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.utils.player.ITimerSpeed;
import radatiz.arwik.utils.player.MoveUtil;
import radatiz.arwik.utils.player.SimulatedPlayer;

@ModuleInfo(
   name = "Speed",
   desc = "Увеличивает скорость игрока",
   category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Speed extends Module {
   public static final int GRIM_ELYTRA_START_TICKS = 16;
   public static final int ARMOR_CHEST_SLOT = 6;
   public static final List<Item> CHESTPLATES = List.of(
      Items.NETHERITE_CHESTPLATE,
      Items.DIAMOND_CHESTPLATE,
      Items.CHAINMAIL_CHESTPLATE,
      Items.IRON_CHESTPLATE,
      Items.GOLDEN_CHESTPLATE,
      Items.LEATHER_CHESTPLATE
   );
   public final ModeSetting mode = new ModeSetting(this, "Режим", "HolyWorld", "GrimOld", "ReallyWorld", "GrimElytra", "Grim72");
   public final SliderSetting slowTimer = new SliderSetting(this, "Медленный таймер", 0.4F, 0.0F, 2.0F, 0.1F).setVisible(this::ELcJqPyy4tcm);
   public final SliderSetting fastTimer = new SliderSetting(this, "Быстрый таймер", 3.4F, 1.0F, 5.0F, 0.1F).setVisible(this::ELcJqPyy4tcm);
   public final SliderSetting speed = new SliderSetting(this, "Скорость", 0.1F, 0.0F, 0.5F, 0.01F).setVisible(this::ZyOEUXn);
   public final SliderSetting collisionRadius = new SliderSetting(this, "Радиус колизии", 0.3F, 0.0F, 1.0F, 0.01F).setVisible(this::ZyOEUXn);
   public final BooleanSetting onlyAura = new BooleanSetting(this, "Только с аурой", true).setVisible(this::ZyOEUXn);
   public int ticks = 0;
   public int verticalCollisions = 0;
   public double grimElytraStartY;
   public boolean stopSprint = false;
   public int boostCooldownTicks = 0;

   @Override
   public void onEnable() {
      this.boostCooldownTicks = 0;
      this.stopSprint = false;
      this.ticks = 0;
      this.verticalCollisions = 0;
      this.WFYsvb(1.0F);
      if (this.vZPFPMz() && mc.player != null && !mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         this.MzBzJUSQxh1R();
      }

      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.WFYsvb(1.0F);
      if (this.vZPFPMz() && mc.player != null && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         this.MzBzJUSQxh1R();
      }

      this.stopSprint = false;
      super.onDisable();
   }

   @EventHandler
   public void onCanSprint(CanSprintEvent event) {
      if (this.stopSprint) {
         event.setCanSprint(false);
         this.stopSprint = false;
      }
   }

   @EventHandler
   public void onAction(ActionEvent event) {
      if (this.stopSprint) {
         event.setSprintState(false);
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player != null && mc.world != null) {
         if (this.boostCooldownTicks > 0) {
            this.boostCooldownTicks--;
         }

         if (this.ZyOEUXn()) {
            AttackAura aura = Client.get().moduleManager().get(AttackAura.class);
            if (aura != null && aura.isEnabled() || !this.onlyAura.getValue()) {
               this.ss4ycw3q();
            }
         }

         if (this.vZPFPMz()) {
            this.mf9FtFq();
         }
      }
   }

   @EventHandler
   public void onTravelPost(TravelPostEvent event) {
      if (mc.player != null) {
         if (this.SXt0jAwYJrkf()) {
            this.WFYsvb(1.7F);
            if (this.ticks > 3) {
               double boost = 0.03;
               if (this.ticks % 2 == 0) {
                  mc.player.addVelocity(0.0, 0.03F, 0.0);
                  boost = mc.player.isOnGround() ? 0.085 : 0.03;
               }

               if (MoveUtil.isMoving()) {
                  double dir = MoveUtil.getDirection();
                  mc.player.addVelocity(-Math.sin(dir) * boost, 0.0, Math.cos(dir) * boost);
               }
            }

            this.ticks++;
         } else {
            if (this.ELcJqPyy4tcm()) {
               if (this.EefHYPRWufqk()) {
                  this.tDMV1broQq1g();
                  return;
               }

               this.WFYsvb(this.fastTimer.getValue());
               if (this.ticks > 3) {
                  double boostx = 0.03;
                  if (this.ticks % 2 == 0) {
                     mc.player.addVelocity(0.0, 0.03, 0.0);
                     boostx = mc.player.isOnGround() ? 0.085 : 0.03;
                  }

                  double dir = MoveUtil.getDirection();
                  mc.player.addVelocity(-Math.sin(dir) * boostx, 0.0, Math.cos(dir) * boostx);
               }

               this.ticks++;
            }
         }
      }
   }

   @EventHandler
   public void onMoveInput(EventMoveInput event) {
      if (this.SXt0jAwYJrkf() && mc.player != null) {
         if (mc.player.verticalCollision) {
            this.verticalCollisions++;
         } else {
            this.verticalCollisions = 0;
         }

         if (this.verticalCollisions >= 1) {
            mc.player.jump();
         }
      }
   }

   @EventHandler
   public void onPostMotion(PostMotionEvent event) {
      if (mc.player != null && mc.getNetworkHandler() != null) {
         if (this.SXt0jAwYJrkf()) {
            if (this.ticks % 2 == 0) {
               this.WFYsvb(0.3F);
               mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
            }
         } else {
            if (this.ELcJqPyy4tcm()) {
               if (this.EefHYPRWufqk()) {
                  this.tDMV1broQq1g();
               } else if (this.ticks % 2 == 0) {
                  this.WFYsvb(this.slowTimer.getValue());
                  mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
                  mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (event.getType() == EventPacket.Type.RECEIVE) {
         if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
            if (this.SXt0jAwYJrkf()) {
               mc.execute(() -> {
                  if (this.ticks % 2 == 1) {
                     this.ticks++;
                  }

                  this.WFYsvb(1.0F);
               });
            } else {
               if (this.ELcJqPyy4tcm()) {
                  mc.execute(() -> {
                     if (!this.EefHYPRWufqk()) {
                        if (this.ticks % 2 == 1) {
                           this.ticks++;
                        }

                        this.WFYsvb(1.0F);
                     }
                  });
               }
            }
         }
      }
   }

   public void ss4ycw3q() {
      boolean wasSprinting = mc.player.isSprinting();
      if (wasSprinting) {
         mc.player.setSprinting(false);
      }

      SimulatedPlayer sim = SimulatedPlayer.simulateLocalPlayer(1);
      if (wasSprinting) {
         mc.player.setSprinting(true);
      }

      double radius = this.collisionRadius.getValue().floatValue();
      Box expandedBox = sim.boundingBox.expand(radius, radius, radius);
      Entity target = this.AMkAanHqmNu(expandedBox);
      if (target instanceof PlayerEntity playerTarget) {
         Vec3d selfPos = sim.pos;
         Vec3d targetCenter = SimulatedPlayer.simulateOtherPlayer(playerTarget, 2).boundingBox.getCenter();
         double dx = targetCenter.x - selfPos.x;
         double dz = targetCenter.z - selfPos.z;
         double distance = Math.sqrt(dx * dx + dz * dz);
         double maxSpeed = this.speed.getValue().floatValue();
         double factor = Math.min(maxSpeed, Math.max(0.0, distance));
         double pushX = dx * factor;
         double pushZ = dz * factor;
         mc.player.addVelocity(pushX, 0.0, pushZ);
         if (this.mode.is("HolyWorld")) {
            if (mc.player.lastSprinting) {
               mc.player.addVelocity(-pushX, 0.0, -pushZ);
            }

            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
            this.stopSprint = true;
         }

         if (mc.player.getBoundingBox().intersects(target.getBoundingBox())) {
            this.boostCooldownTicks = 3;
         }
      } else {
         this.boostCooldownTicks = 0;
      }
   }

   public Entity AMkAanHqmNu(Box expandedBox) {
      LivingEntity auraTarget = AttackAura.target;
      if (this.onlyAura.getValue()) {
         if (auraTarget == null) {
            return null;
         } else {
            return expandedBox.intersects(auraTarget.getBoundingBox()) ? auraTarget : null;
         }
      } else {
         if (auraTarget == null) {
            for (Entity entity : mc.world.getEntities()) {
               if (entity != mc.player && (entity instanceof LivingEntity || entity instanceof BoatEntity) && expandedBox.intersects(entity.getBoundingBox())) {
                  return entity;
               }
            }
         }

         return null;
      }
   }

   public void mf9FtFq() {
      if (MoveUtil.isMoving()) {
         mc.player.setSprinting(true);
      }

      if (!mc.player.isOnGround() && !mc.player.isGliding() && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
         if (mc.getNetworkHandler() != null) {
            mc.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(mc.player, Mode.START_FALL_FLYING));
         }

         mc.player.startGliding();
      }

      if (mc.player.isOnGround()) {
         this.ticks = 16;
         this.grimElytraStartY = mc.player.getY();
      } else if (MoveUtil.isMoving() && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA) && this.ticks > 0) {
         float yaw = (float)Math.toDegrees(MoveUtil.getDirection());
         RotationProcess.update(new Rotation(yaw, 75.0F), 360.0F, 360.0F, 2, 10);
      }
   }

   public void MzBzJUSQxh1R() {
      if (mc.player != null && mc.interactionManager != null) {
         Slot found = null;
         if (mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            for (Item chestplate : CHESTPLATES) {
               found = this.MMeo0LfRW7mx(chestplate);
               if (found != null) {
                  break;
               }
            }
         } else {
            found = this.MMeo0LfRW7mx(Items.ELYTRA);
         }

         if (found != null) {
            ScreenHandler handler = mc.player.playerScreenHandler;
            int syncId = handler.syncId;
            int slotId = found.id;
            if (slotId >= 36 && slotId <= 44) {
               mc.interactionManager.clickSlot(syncId, 6, slotId - 36, SlotActionType.SWAP, mc.player);
            } else {
               int tempHotbarSlot = 0;
               mc.interactionManager.clickSlot(syncId, slotId, tempHotbarSlot, SlotActionType.SWAP, mc.player);
               mc.interactionManager.clickSlot(syncId, 6, tempHotbarSlot, SlotActionType.SWAP, mc.player);
               mc.interactionManager.clickSlot(syncId, slotId, tempHotbarSlot, SlotActionType.SWAP, mc.player);
            }

            if (mc.getNetworkHandler() != null) {
               mc.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(syncId));
            }
         }
      }
   }

   public Slot MMeo0LfRW7mx(Item item) {
      if (mc.player == null) {
         return null;
      } else {
         Slot best = null;

         for (Slot slot : mc.player.playerScreenHandler.slots) {
            if (slot.getStack().isOf(item) && (best == null || slot.id < best.id)) {
               best = slot;
            }
         }

         return best;
      }
   }

   public boolean EefHYPRWufqk() {
      return mc.player == null
         || mc.world == null
         || mc.getNetworkHandler() == null
         || !MoveUtil.isMoving()
         || mc.player.hasVehicle()
         || mc.player.getAbilities().flying;
   }

   public void tDMV1broQq1g() {
      this.ticks = 0;
      this.WFYsvb(1.0F);
   }

   public void WFYsvb(float speed) {
      if (mc.getRenderTickCounter() instanceof ITimerSpeed timer) {
         timer.setSpeed(speed);
      }
   }

   public boolean SXt0jAwYJrkf() {
      return this.mode.is("ReallyWorld");
   }

   public boolean vZPFPMz() {
      return this.mode.is("GrimElytra");
   }

   public boolean ELcJqPyy4tcm() {
      return this.mode.is("Grim72");
   }

   public boolean ZyOEUXn() {
      return this.mode.is("HolyWorld") || this.mode.is("GrimOld");
   }

   public int getBoostCooldownTicks() {
      return this.boostCooldownTicks;
   }
}
