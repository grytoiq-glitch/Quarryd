package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;

@ModuleInfo(
   name = "No Friend Damage",
   desc = "Убирает удары по друзьям",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class NoFriendDamage extends Module {
   @EventHandler
   public void onEvent(AttackEvent event) {
      if (Client.get().friendManager().isFriend(event.getTarget().getName().getString())) {
         event.cancel();
      }
   }
}
