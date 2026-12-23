package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Pvp Safe",
   category = Category.PLAYER,
   desc = "Во время ПВП блокирует выход с сервера и команды выхода (/hub /limbo /an /anarchy)"
)
@Environment(EnvType.CLIENT)
public class PvpSafe extends Module {
   public static PvpSafe get() {
      return Instance.get(PvpSafe.class);
   }

   public static boolean isActive() {
      PvpSafe module = get();
      return module != null && module.isEnabled() && ServerUtil.isPvp();
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (this.isEnabled() && event.isSend() && ServerUtil.isPvp()) {
         String text = null;
         if (event.getPacket() instanceof ChatMessageC2SPacket packet) {
            text = packet.chatMessage();
         } else if (event.getPacket() instanceof ChatCommandSignedC2SPacket packet) {
            text = packet.command();
         } else if (event.getPacket() instanceof CommandExecutionC2SPacket packet) {
            text = packet.command();
         }

         if (text != null && isBlocked(text)) {
            event.cancel();
         }
      }
   }

   public static boolean isBlocked(String raw) {
      if (raw != null && !raw.isEmpty()) {
         String s = raw.toLowerCase().trim();
         if (s.startsWith("/")) {
            s = s.substring(1).trim();
         }

         String cmd = s.split("\\s+", 2)[0];
         return !cmd.equals("hub") && !cmd.equals("limbo") && !cmd.equals("anarchy") && !cmd.startsWith("an")
            ? s.matches(".*\\b(hub|limbo|anarchy)\\b.*")
            : true;
      } else {
         return false;
      }
   }
}
