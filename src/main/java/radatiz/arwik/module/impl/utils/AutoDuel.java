package radatiz.arwik.module.impl.utils;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.utils.other.TimerUtil;

@ModuleInfo(
   name = "Auto Duel",
   desc = "Автоматически отправляет вызовы на дуэли (ReallyWorld)",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoDuel extends Module {
   public static final Pattern pattern = Pattern.compile("^\\w{3,16}$");
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Шары", "Щит", "Шипы 3", "Незеритка", "Читерский рай", "Лук", "Классик", "Тотемы", "Нодебафф");
   public double lastPosX;
   public double lastPosY;
   public double lastPosZ;
   public final List<String> sent = new ArrayList<>();
   public int currentPlayerIndex = 0;
   public final TimerUtil counter = new TimerUtil();
   public final TimerUtil counter2 = new TimerUtil();
   public final TimerUtil counterChoice = new TimerUtil();
   public final TimerUtil counterTo = new TimerUtil();
   public static final String MENU_KIT = "kit";
   public static final String MENU_SETUP = "setup";
   public final Map<Integer, String> pendingMenus = new HashMap<>();

   @Override
   public void onDisable() {
      this.pendingMenus.clear();
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null && mc.world != null && mc.interactionManager != null) {
         List<String> players = this.biENjP1U();
         double distance = Math.sqrt(
            Math.pow(this.lastPosX - mc.player.getX(), 2.0) + Math.pow(this.lastPosY - mc.player.getY(), 2.0) + Math.pow(this.lastPosZ - mc.player.getZ(), 2.0)
         );
         if (distance > 500.0) {
            this.toggle();
         }

         this.lastPosX = mc.player.getX();
         this.lastPosY = mc.player.getY();
         this.lastPosZ = mc.player.getZ();
         if (this.counter2.isReached(800L * players.size())) {
            this.sent.clear();
            this.currentPlayerIndex = 0;
            this.counter2.reset();
         }

         this.Eoe4vc();
         if (!players.isEmpty() && this.counter.isReached(1000L)) {
            if (this.currentPlayerIndex >= players.size()) {
               this.currentPlayerIndex = 0;
            }

            String player = players.get(this.currentPlayerIndex);
            if (!this.sent.contains(player) && !player.equals(this.WqIHQW1())) {
               this.JLxG7xHq8W("duel " + player);
               this.sent.add(player);
            }

            this.currentPlayerIndex++;
            this.counter.reset();
         }
      }
   }

   public void Eoe4vc() {
      if (mc.player.currentScreenHandler instanceof GenericContainerScreenHandler handler) {
         String menu = this.pendingMenus.get(handler.syncId);
         if (menu != null) {
            if (mc.currentScreen != null) {
               mc.setScreen(null);
            }

            if ("kit".equals(menu)) {
               if (this.counterChoice.isReached(150L)) {
                  int slot = this.yLIMzyZ6();
                  if (slot >= 0) {
                     mc.interactionManager.clickSlot(handler.syncId, slot, 0, SlotActionType.QUICK_MOVE, mc.player);
                  }

                  this.counterChoice.reset();
               }
            } else if ("setup".equals(menu) && this.counterTo.isReached(150L)) {
               mc.interactionManager.clickSlot(handler.syncId, 0, 0, SlotActionType.QUICK_MOVE, mc.player);
               this.counterTo.reset();
            }
         }
      } else {
         this.pendingMenus.clear();
      }
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (!event.isSend()) {
         Packet<?> packet = event.getPacket();
         if (packet instanceof OpenScreenS2CPacket open) {
            String title = open.getName().getString();
            if (title.contains("Выбор набора (1/1)")) {
               this.pendingMenus.put(open.getSyncId(), "kit");
            } else if (title.contains("Настройка поединка")) {
               this.pendingMenus.put(open.getSyncId(), "setup");
            }
         }

         if (packet instanceof GameMessageS2CPacket chat) {
            String text = chat.content().getString().toLowerCase();
            if (text.contains("начало") && text.contains("через") && text.contains("секунд!") || text.isEmpty()) {
               this.toggle();
            }
         }
      }
   }

   public int yLIMzyZ6() {
      if (this.mode.is("Щит")) {
         return 0;
      } else if (this.mode.is("Шипы 3")) {
         return 1;
      } else if (this.mode.is("Лук")) {
         return 2;
      } else if (this.mode.is("Тотемы")) {
         return 3;
      } else if (this.mode.is("Нодебафф")) {
         return 4;
      } else if (this.mode.is("Шары")) {
         return 5;
      } else if (this.mode.is("Классик")) {
         return 6;
      } else if (this.mode.is("Читерский рай")) {
         return 7;
      } else {
         return this.mode.is("Незеритка") ? 8 : -1;
      }
   }

   public String WqIHQW1() {
      return mc.getSession().getUsername();
   }

   public void JLxG7xHq8W(String command) {
      if (mc.player != null && mc.player.networkHandler != null) {
         mc.player.networkHandler.sendChatCommand(command.startsWith("/") ? command.substring(1) : command);
      }
   }

   public List<String> biENjP1U() {
      List<String> names = new ArrayList<>();
      if (mc.player != null && mc.player.networkHandler != null) {
         for (PlayerListEntry entry : mc.player.networkHandler.getPlayerList()) {
            GameProfile profile = entry.getProfile();
            if (profile != null) {
               String name = profile.name();
               if (name != null && pattern.matcher(name).matches()) {
                  names.add(name);
               }
            }
         }

         return names;
      } else {
         return names;
      }
   }
}
