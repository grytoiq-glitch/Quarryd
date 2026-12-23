package radatiz.arwik.module.impl.movement;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.UsingItemEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;

@ModuleInfo(
   name = "No Slow",
   category = Category.MOVEMENT,
   desc = "Позволяет использовать предметы без замедления"
)
@Environment(EnvType.CLIENT)
public class NoSlow extends Module {
   public static final int[] RW_SEQUENCE = new int[]{2, 3, 3};
   public static final long SPOOKY_DELAY_MAX_MS = 2400L;
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Grim Old", "Grim New", "ReallyWorld", "FunTime New", "SpookyTime");
   public final BooleanSetting sprint = new BooleanSetting(this, "Спринт", true).setVisible(() -> this.mode.is("Grim Old"));
   public int tickCounter;
   public int rwPhase;
   public final Queue<CommonPongC2SPacket> pongQueue = new ConcurrentLinkedQueue<>();
   public final Queue<Packet<?>> knockbackQueue = new ConcurrentLinkedQueue<>();
   public long spookyStartMs;
   public boolean spookyHolding;
   public boolean replaying;
   public int spookySlot = -1;

   @Override
   public void onEnable() {
      this.NuBYst();
      this.QODq1pwsQ();
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.NuBYst();
      this.QODq1pwsQ();
      super.onDisable();
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (this.mode.is("SpookyTime") && mc.player != null && !this.replaying) {
         Packet<?> packet = event.getPacket();
         if (event.isSend()) {
            if (packet instanceof PlayerInteractItemC2SPacket) {
               if (mc.player.isAlive() && !mc.player.isGliding()) {
                  this.ccy6w7();
               }

               return;
            }

            if (packet instanceof CommonPongC2SPacket pong) {
               if (this.spookyHolding && uMMe9xKcfAy(pong.getParameter())) {
                  if (System.currentTimeMillis() - this.spookyStartMs >= 2400L) {
                     this.QODq1pwsQ();
                     return;
                  }

                  event.cancel();
                  this.pongQueue.add(pong);
               }

               return;
            }

            if (packet instanceof PlayerActionC2SPacket actionPacket) {
               Action action = actionPacket.getAction();
               if ((action == Action.RELEASE_USE_ITEM || action == Action.SWAP_ITEM_WITH_OFFHAND) && this.spookyHolding) {
                  this.QODq1pwsQ();
               }

               return;
            }

            if (packet instanceof UpdateSelectedSlotC2SPacket slotPacket && this.spookyHolding && slotPacket.getSelectedSlot() != this.spookySlot) {
               this.QODq1pwsQ();
            }
         } else {
            if (packet instanceof PlayerPositionLookS2CPacket) {
               if (this.spookyHolding) {
                  this.QODq1pwsQ();
               }

               return;
            }

            if (packet instanceof EntityVelocityUpdateS2CPacket velocity) {
               if (this.spookyHolding && velocity.getEntityId() == mc.player.getId()) {
                  event.cancel();
                  this.knockbackQueue.add(velocity);
               }

               return;
            }

            if (packet instanceof ExplosionS2CPacket explosion && this.spookyHolding && explosion.playerKnockback().isPresent()) {
               event.cancel();
               this.knockbackQueue.add(explosion);
            }
         }
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (this.mode.is("ReallyWorld")) {
         if (mc.player != null && mc.world != null && !mc.player.isGliding() && mc.player.isUsingItem()) {
            this.tickCounter++;
         } else {
            this.NuBYst();
         }
      }

      if (this.mode.is("SpookyTime")) {
         if (this.spookyHolding) {
            if (mc.player == null
               || !mc.player.isAlive()
               || !mc.player.isUsingItem()
               || mc.player.getInventory().getSelectedSlot() != this.spookySlot
               || System.currentTimeMillis() - this.spookyStartMs >= 2400L) {
               this.QODq1pwsQ();
            }
         } else if (mc.player != null && mc.player.isAlive() && mc.player.isUsingItem() && !mc.player.isGliding()) {
            this.ccy6w7();
         }
      }
   }

   @EventHandler
   public void onUsingItem(UsingItemEvent event) {
      if (event.getType() == 1 && mc.player != null) {
         if (this.mode.is("Grim New") && mc.player.getItemUseTime() % 2 == 0) {
            event.cancel();
         }

         if (this.mode.is("ReallyWorld") && !mc.player.isGliding()) {
            int required = RW_SEQUENCE[this.rwPhase % RW_SEQUENCE.length];
            if (this.tickCounter >= required) {
               event.cancel();
               this.tickCounter = 0;
               this.rwPhase++;
            }
         }

         if (this.mode.is("FunTime New")) {
            ItemStack active = mc.player.getActiveItem();
            boolean hasCrossbow = active != null && active.isOf(Items.CROSSBOW)
               || mc.player.getMainHandStack().isOf(Items.CROSSBOW)
               || mc.player.getOffHandStack().isOf(Items.CROSSBOW);
            if (!hasCrossbow) {
               return;
            }

            this.CaPFlqudK();
            event.cancel();
         }

         if (this.mode.is("SpookyTime") && mc.player.isUsingItem() && !mc.player.isGliding()) {
            if (!this.spookyHolding) {
               this.ccy6w7();
            }

            this.CaPFlqudK();
            event.cancel();
         }

         if (this.mode.is("Grim Old")) {
            Hand hand = mc.player.getActiveHand();
            if (this.sprint.getValue()) {
               mc.player
                  .setSprinting(
                     mc.player.canSprint(true)
                        && (mc.player.isSubmergedInWater() ? mc.player.input.hasForwardMovement() : mc.player.input.getMovementInput().y >= 0.8F)
                        && !mc.player.isGliding()
                        && (!mc.player.shouldSlowDown() || mc.player.isSubmergedInWater())
                  );
            }

            this.utVPlUT(hand.equals(Hand.MAIN_HAND) ? Hand.OFF_HAND : Hand.MAIN_HAND);
            event.cancel();
         }
      }
   }

   public void utVPlUT(Hand hand) {
      if (mc.interactionManager != null
         && mc.player != null
         && mc.interactionManager.interactItem(mc.player, hand) instanceof Success success
         && success.swingSource() == SwingSource.CLIENT) {
         mc.player.swingHand(hand);
      }
   }

   public void ccy6w7() {
      if (!this.spookyHolding && mc.player != null) {
         this.spookyHolding = true;
         this.spookyStartMs = System.currentTimeMillis();
         this.spookySlot = mc.player.getInventory().getSelectedSlot();
      }
   }

   public void QODq1pwsQ() {
      if (this.spookyHolding || !this.pongQueue.isEmpty() || !this.knockbackQueue.isEmpty()) {
         this.spookyHolding = false;
         this.spookyStartMs = 0L;
         this.spookySlot = -1;
         if (!mc.isOnThread()) {
            mc.execute(this::QODq1pwsQ);
         } else if (!this.replaying) {
            this.replaying = true;

            try {
               if (mc.getNetworkHandler() == null) {
                  this.knockbackQueue.clear();
                  this.pongQueue.clear();
               } else {
                  while (!this.knockbackQueue.isEmpty()) {
                     Packet<?> pkt = this.knockbackQueue.poll();

                     try {
                        ((Packet)pkt).apply(mc.getNetworkHandler());
                     } catch (Throwable var6) {
                     }
                  }

                  while (!this.pongQueue.isEmpty()) {
                     CommonPongC2SPacket pong = this.pongQueue.poll();
                     mc.getNetworkHandler().sendPacket(pong);
                  }
               }
            } finally {
               this.replaying = false;
            }
         }
      }
   }

   public static boolean uMMe9xKcfAy(int param) {
      return param <= 0 && param >= -32767;
   }

   public void CaPFlqudK() {
      if (mc.player != null) {
         boolean blocked = mc.player.hasStatusEffect(StatusEffects.BLINDNESS)
            || mc.player.getHungerManager() != null && !mc.player.getHungerManager().canSprint()
            || mc.player.isGliding();
         boolean forward = mc.player.input != null && mc.player.input.hasForwardMovement();
         if (mc.player.isSprinting() != forward) {
            mc.player.setSprinting(forward && !blocked);
         }
      }
   }

   public void NuBYst() {
      this.tickCounter = 0;
      this.rwPhase = 0;
   }
}
