package radatiz.arwik.module.impl.player;

import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.text.ClickEvent.RunCommand;
import net.minecraft.text.ClickEvent.SuggestCommand;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;

@ModuleInfo(
   name = "Auto Accept",
   category = Category.PLAYER,
   desc = "Автоматически принимает запросы на телепортацию и в клан"
)
@Environment(EnvType.CLIENT)
public class AutoAccept extends Module {
   public final MultiBooleanSetting type = new MultiBooleanSetting(
      this, "Принимать", new BooleanSetting("Запрос на ТП", true), new BooleanSetting("Запрос в клан", true)
   );
   public final ModeSetting mode = new ModeSetting(this, "Принимать ТП от", "Друзей", "Всех").setVisible(() -> this.type.get("Запрос на ТП").getValue());
   public final BooleanSetting onlyFriends = new BooleanSetting("Принимать запрос в клан только от друзей", true)
      .setVisible(() -> this.type.get("Запрос в клан").getValue());
   public boolean canAccept;
   public boolean waitingForClan = false;
   public long clanInviteTime = 0L;
   public final String[] teleportMessages = new String[]{
      "has requested teleport", "просит телепортироваться", "хочет телепортироваться к вам", "просит к вам телепортироваться"
   };
   public final String[] clanMessage = new String[]{"приглашает вас в клан", "приглашает Вас в клан", "invited you to clan"};

   @EventHandler
   public void onPacket(EventPacket packetEvent) {
      if (mc.player != null && mc.world != null && packetEvent.getPacket() instanceof GameMessageS2CPacket m) {
         Text content = m.content();
         String message = content.getString();
         if (this.waitingForClan) {
            if (System.currentTimeMillis() - this.clanInviteTime > 5000L) {
               this.waitingForClan = false;
            } else {
               String cmd = this.LTCUzutr(content, "Вступить");
               if (cmd != null) {
                  this.LgQoq8bumwvd(cmd);
                  this.waitingForClan = false;
                  return;
               }
            }
         }

         if (this.type.getValue("Запрос на ТП") && this.gYpaBcRiHZ(message)) {
            if (this.mode.is("Всех")) {
               this.canAccept = true;
            } else {
               String lowerMessage = message.toLowerCase();

               for (String friendName : Client.get().friendManager().getFriends()) {
                  if (lowerMessage.contains(friendName.toLowerCase())) {
                     this.canAccept = true;
                     break;
                  }
               }
            }
         }

         if (this.type.getValue("Запрос в клан") && this.CtOpjpohdam(message)) {
            String playerName = this.IVs3vca(message, "приглашает");
            if (playerName != null && !this.GYolVAqxRlP(playerName)) {
               return;
            }

            String cmd = this.LTCUzutr(content, "Вступить");
            if (cmd != null) {
               this.LgQoq8bumwvd(cmd);
            } else {
               this.waitingForClan = true;
               this.clanInviteTime = System.currentTimeMillis();
            }
         }
      }
   }

   @EventHandler
   public void onTick(EventUpdate e) {
      if (this.canAccept && mc.player != null) {
         mc.player.networkHandler.sendChatCommand("tpaccept");
         this.canAccept = false;
      }
   }

   public String LTCUzutr(Text text, String buttonText) {
      if (text == null) {
         return null;
      } else {
         if (text.getStyle() != null && text.getStyle().getClickEvent() != null) {
            ClickEvent ce = text.getStyle().getClickEvent();
            if (text.getString().contains(buttonText)) {
               if (ce instanceof RunCommand runCommand) {
                  return runCommand.command();
               }

               if (ce instanceof SuggestCommand suggestCommand) {
                  return suggestCommand.command();
               }
            }
         }

         List<Text> siblings = text.getSiblings();
         if (siblings != null) {
            for (Text sibling : siblings) {
               String cmd = this.LTCUzutr(sibling, buttonText);
               if (cmd != null) {
                  return cmd;
               }
            }
         }

         return null;
      }
   }

   public void LgQoq8bumwvd(String cmd) {
      if (mc.player != null && mc.player.networkHandler != null) {
         if (cmd.startsWith("/")) {
            mc.player.networkHandler.sendChatCommand(cmd.substring(1));
         } else {
            mc.player.networkHandler.sendChatCommand(cmd);
         }
      }
   }

   public boolean GYolVAqxRlP(String playerName) {
      return !this.onlyFriends.getValue() ? true : Client.get().friendManager().isFriend(playerName);
   }

   public String IVs3vca(String message, String keyword) {
      String clean = message.replaceAll("§.", "");
      int index = clean.indexOf(keyword);
      if (index <= 0) {
         return null;
      } else {
         String before = clean.substring(0, index).trim();
         int lastSpace = before.lastIndexOf(32);
         return lastSpace >= 0 ? before.substring(lastSpace + 1).trim() : before.trim();
      }
   }

   public boolean gYpaBcRiHZ(String message) {
      String lowerCaseMessage = message.toLowerCase();
      return Arrays.stream(this.teleportMessages).anyMatch(trigger -> lowerCaseMessage.contains(trigger.toLowerCase()));
   }

   public boolean CtOpjpohdam(String message) {
      String lowerCaseMessage = message.toLowerCase();
      return Arrays.stream(this.clanMessage).anyMatch(trigger -> lowerCaseMessage.contains(trigger.toLowerCase()));
   }
}
