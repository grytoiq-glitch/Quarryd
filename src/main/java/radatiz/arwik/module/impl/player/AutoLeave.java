package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.math.StopGPT;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Auto Leave",
   desc = "Автоматический ливает в хаб или еще куда то (работает хуево)",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class AutoLeave extends Module {
   public final ModeSetting leaveMode = new ModeSetting(this, "Команда", "/hub", "/spawn", "/darena");
   public final BooleanSetting onPlayerNearby = new BooleanSetting(this, "Игрок рядом", true);
   public final SliderSetting playerRange = new SliderSetting(this, "Дистанция игрока", 20.0F, 10.0F, 50.0F, 1.0F);
   public final BooleanSetting onPvpEnd = new BooleanSetting(this, "Конец PvP", false);
   public final StopGPT antiSpamTimer = new StopGPT();
   public final StopGPT darenaMenuTimer = new StopGPT();
   public boolean waitingForDarenaMenu = false;
   public boolean leaveTriggered = false;
   public boolean didLeave = false;
   public int darenaClickTicks = 0;
   public static final long ANTI_SPAM_DELAY = 5000L;
   public static final long POST_LEAVE_COOLDOWN = 10000L;
   public long lastLeaveTime = 0L;

   public static AutoLeave get() {
      return Instance.get(AutoLeave.class);
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         if (this.didLeave && !this.leaveMode.is("/darena")) {
            double x = Math.abs(mc.player.getX());
            double z = Math.abs(mc.player.getZ());
            if (x <= 5.0 && z <= 5.0) {
               ChatUtils.addChatMessage("§e[AutoLeave] §aТелепортация успешна, выключаюсь.");
               this.didLeave = false;
               this.setEnabled(false);
               return;
            }
         }

         if (this.waitingForDarenaMenu) {
            this.darenaClickTicks++;
            if (mc.currentScreen instanceof GenericContainerScreen screen) {
               GenericContainerScreenHandler handler = (GenericContainerScreenHandler)screen.getScreenHandler();
               int containerSlots = handler.getRows() * 9;

               for (int i = 0; i < containerSlots; i++) {
                  Slot slot = handler.getSlot(i);
                  if (slot.hasStack() && slot.getStack().getItem() == Items.PUFFERFISH) {
                     mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.PICKUP, mc.player);
                     this.waitingForDarenaMenu = false;
                     this.darenaClickTicks = 0;
                     return;
                  }
               }

               if (this.darenaClickTicks > 40) {
                  this.waitingForDarenaMenu = false;
                  this.darenaClickTicks = 0;
               }
            } else if (this.darenaClickTicks > 60) {
               this.waitingForDarenaMenu = false;
               this.darenaClickTicks = 0;
            }
         } else if (System.currentTimeMillis() - this.lastLeaveTime >= 10000L) {
            if (this.antiSpamTimer.hasTimePassed(5000L)) {
               boolean shouldLeave = false;
               String reason = "";
               if (this.onPlayerNearby.getValue()) {
                  float maxRange = this.playerRange.getValue();

                  for (PlayerEntity player : mc.world.getPlayers()) {
                     if (player != mc.player && player.isAlive()) {
                        double dist = mc.player.distanceTo(player);
                        if (dist <= maxRange) {
                           shouldLeave = true;
                           reason = "Игрок " + player.getName().getString() + " рядом (" + (int)dist + "м)";
                           break;
                        }
                     }
                  }
               }

               if (!shouldLeave && this.onPvpEnd.getValue()) {
                  try {
                     ElytraHelper elytraHelper = Instance.get(ElytraHelper.class);
                     if (elytraHelper != null && elytraHelper.isEnabled() && elytraHelper.isPvpJustEnded()) {
                        shouldLeave = true;
                        reason = "PvP закончился";
                        elytraHelper.clearPvpEnded();
                     }
                  } catch (Exception var9) {
                  }
               }

               if (shouldLeave) {
                  this.j2rg83(reason);
               }
            }
         }
      }
   }

   public void j2rg83(String reason) {
      this.antiSpamTimer.reset();
      this.lastLeaveTime = System.currentTimeMillis();
      String mode = this.leaveMode.getValue();
      ChatUtils.addChatMessage("§e[AutoLeave] §c" + reason + " §7→ §a" + mode);
      switch (mode) {
         case "/hub":
            mc.player.networkHandler.sendChatCommand("hub");
            this.didLeave = true;
            break;
         case "/spawn":
            mc.player.networkHandler.sendChatCommand("spawn");
            this.didLeave = true;
            break;
         case "/darena":
            mc.player.networkHandler.sendChatCommand("darena");
            this.waitingForDarenaMenu = true;
            this.darenaMenuTimer.reset();
            this.darenaClickTicks = 0;
      }
   }

   @Override
   public void onDisable() {
      this.waitingForDarenaMenu = false;
      this.darenaClickTicks = 0;
      this.leaveTriggered = false;
      this.didLeave = false;
      super.onDisable();
   }
}
