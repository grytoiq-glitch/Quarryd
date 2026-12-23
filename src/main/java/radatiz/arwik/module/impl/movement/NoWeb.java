package radatiz.arwik.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.aura.AuraUtil;

@ModuleInfo(
   name = "No Web",
   desc = "Быстрое передвижение в паутине",
   category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class NoWeb extends Module {
   @EventHandler
   public void onEvent(EventUpdate e) {
      if (!AuraUtil.nullCheck() && AuraUtil.isPlayerInWeb()) {
         double[] speed = AuraUtil.calculateDirection(0.5);
         mc.player.setVelocity(speed[0], mc.options.jumpKey.isPressed() ? 1.2 : (mc.options.sneakKey.isPressed() ? -2.0 : 0.0), speed[1]);
      }
   }
}
