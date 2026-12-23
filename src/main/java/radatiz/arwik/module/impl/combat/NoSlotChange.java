package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;

@ModuleInfo(
   name = "No Slot Change",
   desc = "Запрещает серверу свапать предметы",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class NoSlotChange extends Module {
   @EventHandler
   public void onEvent(EventPacket e) {
      if (e.getPacket() instanceof UpdateSelectedSlotS2CPacket) {
         e.setCancelled(true);
      }
   }
}
