package radatiz.arwik.module.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;

@ModuleInfo(
   name = "Gamma",
   desc = "Полная яркость (фуллбрайт)",
   category = Category.RENDER
)
@Environment(EnvType.CLIENT)
public class Gamma extends Module {
   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.worldRenderer != null) {
         mc.worldRenderer.reload();
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (mc.worldRenderer != null) {
         mc.worldRenderer.reload();
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null) {
         mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
      }
   }
}
