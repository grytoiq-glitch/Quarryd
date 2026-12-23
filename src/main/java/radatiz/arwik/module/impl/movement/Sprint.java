package radatiz.arwik.module.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.TriggerBot;
import radatiz.arwik.utils.aura.TriggerUAttack;
import radatiz.arwik.utils.aura.UAttack;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Sprint",
   desc = "Автоматический спринт",
   category = Category.MOVEMENT
)
@Environment(EnvType.CLIENT)
public class Sprint extends Module {
   public int tick;

   public static Sprint get() {
      return Instance.get(Sprint.class);
   }

   @EventHandler
   public void onEvent(WorldLoadEvent e) {
      this.tick += 4;
   }

   @EventHandler
   public void onEvent(EventUpdate eventUpdate) {
      if (mc.player != null && mc.world != null) {
         if (!mc.player.isAlive()) {
            this.tick += 2;
         }

         if (this.tick != 0) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
            this.tick--;
         } else if (UAttack.resetSprintTick(AttackAura.target, AttackAura.get().getRanges())
            && AttackAura.get().isEnabled()
            && AttackAura.get().typeSprint.is("Silent")) {
            mc.options.sprintKey.setPressed(false);
         } else if (UAttack.resetSprintTick(AttackAura.target, AttackAura.get().getRanges())
            && AttackAura.get().isEnabled()
            && AttackAura.get().typeSprint.is("Packet")) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
         } else if (TriggerUAttack.resetSprintTick(TriggerBot.targets, Client.get.moduleManager().get(TriggerBot.class).getRanges())
            && Client.get.moduleManager().get(TriggerBot.class).isEnabled()
            && Client.get.moduleManager().get(TriggerBot.class).typeSprint.is("Silent")) {
            mc.options.sprintKey.setPressed(false);
         } else if (TriggerUAttack.resetSprintTick(TriggerBot.targets, Client.get.moduleManager().get(TriggerBot.class).getRanges())
            && Client.get.moduleManager().get(TriggerBot.class).isEnabled()
            && Client.get.moduleManager().get(TriggerBot.class).typeSprint.is("Packet")) {
            mc.player.setSprinting(false);
            mc.options.sprintKey.setPressed(false);
         } else {
            boolean horizontal = mc.player.horizontalCollision && !mc.player.collidedSoftly;
            boolean sneaking = mc.player.isSneaking() && !mc.player.isSwimming();
            if (!horizontal && mc.player.forwardSpeed > 0.0F) {
               boolean var5 = true;
            } else {
               boolean var10000 = false;
            }

            if (!sneaking) {
               mc.options.sprintKey.setPressed(true);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (mc.player != null) {
         mc.player.setSprinting(false);
      }
   }
}
