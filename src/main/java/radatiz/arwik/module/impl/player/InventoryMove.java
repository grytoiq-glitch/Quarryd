package radatiz.arwik.module.impl.player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.CraftRequestC2SPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.screen.slot.SlotActionType;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.ScreenCloseEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.impl.combat.TriplePickerScreen;
import radatiz.arwik.module.impl.combat.TripleWheelScreen;
import radatiz.arwik.module.impl.utils.ReportHelper;
import radatiz.arwik.screen.dropdown.DropDownClickGui;
import radatiz.arwik.utils.other.TimerUtil;

@ModuleInfo(
   name = "Inventory Move",
   desc = "Позволяет двигаться с открытым инвентарём",
   category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class InventoryMove extends Module {
   public final ModeSetting mode = new ModeSetting(this, "Тип", "FunTime", "Vanilla");
   public final List<Packet<?>> packetQueue = new ArrayList<>();
   public final Set<Packet<?>> sendingPackets = new HashSet<>();
   public final Queue<ClickSlotC2SPacket> windowClickPacketQueue = new LinkedList<>();
   public final TimerUtil timer = new TimerUtil();
   public boolean stop = false;
   public boolean pendingClose = false;
   public long closeTime = 0L;
   public int stopTicksOut;
   public boolean stoppedStatus;
   public boolean previousStoppedStatus;
   public int ticksPostOnStop = 1;

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null) {
         if (this.mode.is("Vanilla") && !ReportHelper.isAutoListActive()) {
            KeyBinding[] movementKeys = new KeyBinding[]{
               mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey
            };
            if (!(mc.currentScreen instanceof ChatScreen)
               && (
                  mc.currentScreen instanceof InventoryScreen
                     || mc.currentScreen instanceof TripleWheelScreen
                     || mc.currentScreen instanceof DropDownClickGui && !DropDownClickGui.isTyping()
                     || mc.currentScreen instanceof TriplePickerScreen
                     || mc.currentScreen instanceof GenericContainerScreen
               )) {
               this.JBBtEeW(movementKeys);
            }
         }

         if (this.mode.is("FunTime_2")) {
            if (this.previousStoppedStatus && this.stoppedStatus && this.stopTicksOut > 0) {
               this.OZQDhXd5();
            }

            this.previousStoppedStatus = this.stoppedStatus;
            if (this.stopTicksOut > 0) {
               this.stopTicksOut--;
            }

            this.stoppedStatus = this.stopTicksOut > 0;
            this.ticksPostOnStop++;
            if (this.stoppedStatus) {
               this.ticksPostOnStop = 0;
            }
         }

         if (this.pendingClose && System.currentTimeMillis() >= this.closeTime) {
            this.pendingClose = false;

            for (Packet<?> p : this.packetQueue) {
               this.sendingPackets.add(p);
               mc.getNetworkHandler().getConnection().send(p, null);
            }

            this.packetQueue.clear();
            if (mc.player != null) {
               mc.execute(() -> {
                  if (mc.player != null) {
                     this.HUfwygalDAg(true);
                     mc.player.closeHandledScreen();
                  }
               });
            }
         }

         this.rGrGMY8e8();
      }
   }

   public boolean isMoving() {
      return mc.player == null ? false : mc.player.input.getMovementInput().y != 0.0F || mc.player.input.getMovementInput().x != 0.0F;
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (!(e.getPacket() instanceof CraftRequestC2SPacket)) {
         if (!ReportHelper.isAutoListActive()) {
            if (e.getPacket() instanceof CloseScreenS2CPacket) {
               if (this.mode.is("FunTime_2")) {
                  e.cancel();
               }
            } else if (e.getPacket() instanceof ClickSlotC2SPacket packet) {
               if (this.sendingPackets.contains(packet)) {
                  this.sendingPackets.remove(packet);
               } else {
                  boolean isTargetScreen = mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen;
                  if (e.isSend() && isTargetScreen) {
                     if (this.mode.is("FunTime_2") && this.LettfVk() && packet.slot() != -1) {
                        this.aS9zlPq(packet.actionType());
                        if (!this.stoppedStatus) {
                           if (!this.windowClickPacketQueue.contains(packet)) {
                              this.windowClickPacketQueue.add(packet);
                           }

                           this.ticksPostOnStop = 0;
                           e.cancel();
                        }
                     }

                     if (this.mode.is("FunTime") && (this.isMoving() || mc.options.jumpKey.isPressed())) {
                        this.packetQueue.add(packet);
                        e.cancel();
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onClose(ScreenCloseEvent e) {
      if (!ReportHelper.isAutoListActive()) {
         if (mc.currentScreen instanceof InventoryScreen || mc.currentScreen instanceof GenericContainerScreen) {
            if (this.mode.is("FunTime")) {
               e.cancel();
               this.timer.reset();
               this.closeTime = System.currentTimeMillis() + 60L;
               this.pendingClose = true;
            }

            if (this.mode.is("FunTime_2")) {
               e.cancel();
               this.timer.reset();
               this.closeTime = System.currentTimeMillis() + 50L;
               this.pendingClose = true;
            }
         }
      }
   }

   public void rGrGMY8e8() {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};
      if (ReportHelper.isAutoListActive()) {
         this.HUfwygalDAg(false);
      } else if (!this.timer.isReached(60L)) {
         this.HUfwygalDAg(false);
      } else if (this.mode.is("FunTime_2") && this.stoppedStatus) {
         this.HUfwygalDAg(false);
      } else {
         if (!(mc.currentScreen instanceof ChatScreen)
            && (
               mc.currentScreen instanceof InventoryScreen
                  || mc.currentScreen instanceof TripleWheelScreen
                  || mc.currentScreen instanceof DropDownClickGui && !DropDownClickGui.isTyping()
                  || mc.currentScreen instanceof TriplePickerScreen
                  || mc.currentScreen instanceof GenericContainerScreen
            )) {
            this.JBBtEeW(movementKeys);
         }
      }
   }

   public void JBBtEeW(KeyBinding[] keyBindings) {
      for (KeyBinding keyBinding : keyBindings) {
         int keyCode = keyBinding.getDefaultKey().getCode();
         boolean isKeyPressed = InputUtil.isKeyPressed(mc.getWindow(), keyCode);
         keyBinding.setPressed(isKeyPressed);
      }
   }

   public void HUfwygalDAg(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }

   public boolean LettfVk() {
      return this.isMoving() || mc.options.jumpKey.isPressed() || this.stoppedStatus;
   }

   public void aS9zlPq(SlotActionType actionType) {
      this.stopTicksOut = this.WlyBDpjrGFDt(actionType == null ? SlotActionType.PICKUP : actionType) + 1;
   }

   public int WlyBDpjrGFDt(SlotActionType actionType) {
      return 1;
   }

   public void OZQDhXd5() {
      if (!this.windowClickPacketQueue.isEmpty()) {
         while (!this.windowClickPacketQueue.isEmpty()) {
            ClickSlotC2SPacket packet = this.windowClickPacketQueue.poll();
            if (packet != null) {
               this.sendingPackets.add(packet);
               mc.getNetworkHandler().getConnection().send(packet, null);
            }
         }

         this.ticksPostOnStop = 0;
      }
   }

   @Override
   public void onDisable() {
      this.stop = false;
      this.pendingClose = false;
      this.OZQDhXd5();
      this.ticksPostOnStop = 1;
      this.packetQueue.clear();
      this.windowClickPacketQueue.clear();
      this.sendingPackets.clear();
      super.onDisable();
   }

   @Override
   public void onEnable() {
      this.OZQDhXd5();
      this.windowClickPacketQueue.clear();
      this.ticksPostOnStop = 1;
   }
}
