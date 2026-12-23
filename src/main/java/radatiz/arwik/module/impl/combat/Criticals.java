package radatiz.arwik.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Criticals",
   desc = "Всегда бьет критами",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class Criticals extends Module {
   public static Criticals getInstance() {
      return Instance.get(Criticals.class);
   }

   @EventHandler
   public void onEvent(EventUpdate e) {
      if (mc.player != null && mc.player.getAttackCooldownProgress(2.0F) >= 1.0F && mc.player.isOnGround() && AttackAura.target != null) {
         mc.player.setVelocity(mc.player.getVelocity().x, 0.04, mc.player.getVelocity().z);
         mc.player.velocityDirty = true;
      }
   }

   public boolean canCritical() {
      return this.isEnabled() && mc.player.fallDistance <= 0.0 && !mc.player.isOnGround();
   }
}
