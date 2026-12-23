package radatiz.arwik.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.MotionEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Air Stuck",
   category = Category.MOVEMENT,
   desc = "Заморозка персонажа в воздухе"
)
@Environment(EnvType.CLIENT)
public class AirStuck extends Module {
   public static AirStuck getInstance() {
      return Instance.get(AirStuck.class);
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (!mc.player.isOnGround()) {
         mc.player.setVelocity(0.0, 0.0, 0.0);
      }
   }

   @EventHandler
   public void onMotion(MotionEvent eventMotion) {
      if (!mc.player.isOnGround()) {
         eventMotion.ground(false);
      }
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (!mc.player.isOnGround() && e.getPacket() instanceof PlayerMoveC2SPacket) {
         e.cancel();
      }
   }
}
