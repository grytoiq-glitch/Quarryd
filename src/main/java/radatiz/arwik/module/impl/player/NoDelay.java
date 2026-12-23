package radatiz.arwik.module.impl.player;

import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "No Delay",
   category = Category.PLAYER,
   desc = "Убирает задержки"
)
@Environment(EnvType.CLIENT)
public class NoDelay extends Module {
   public BooleanSetting jump = new BooleanSetting(this, "Прыжок", true);
   public BooleanSetting expBottle = new BooleanSetting(this, "Пузырёк опыта", true);

   public static NoDelay get() {
      return Instance.get(NoDelay.class);
   }

   @EventHandler
   public void MeQaSIF(EventUpdate event) {
      if (mc.player != null) {
         if (this.expBottle.getValue() && mc.player.getMainHandStack().getItem() == Items.EXPERIENCE_BOTTLE) {
            mc.player.getItemCooldownManager().remove(Registries.ITEM.getId(Items.EXPERIENCE_BOTTLE));
            this.zD57FCsqkO();
         }
      }
   }

   public void zD57FCsqkO() {
      try {
         Field f = MinecraftClient.class.getDeclaredField("itemUseCooldown");
         f.setAccessible(true);
         f.setInt(mc, 0);
      } catch (Exception var4) {
         try {
            Field fx = MinecraftClient.class.getDeclaredField("field_1752");
            fx.setAccessible(true);
            fx.setInt(mc, 0);
         } catch (Exception var3) {
         }
      }
   }
}
