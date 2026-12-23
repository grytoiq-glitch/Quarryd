package radatiz.arwik.module.impl.display;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.glfw.GLFW;
import radatiz.arwik.Client;
import radatiz.arwik.manager.Theme;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;

@ModuleInfo(
   name = "Click Gui",
   category = Category.RENDER,
   key = 0,
   desc = "Позволяет настроить вид GUI клиента",
   autoEnabled = true,
   allowDisable = false
)
@Environment(EnvType.CLIENT)
public class ClickGui extends Module {
   public MultiBooleanSetting effect = new MultiBooleanSetting(
      this, "Эффекты", new BooleanSetting("Затемнять фон", true), new BooleanSetting("Размывать фон", true), new BooleanSetting("Свечение", true)
   );
   public ModeSetting theme = new ModeSetting(this, "Тема", "Blue", "Red", "Violet", "Toxic", "White", "Aquamarine", "Rose");
   public SliderSetting size = new SliderSetting(this, "Размер", 1.0F, 0.5F, 1.5F, 0.1F);

   public ClickGui() {
      this.theme.onAction(() -> {
         String picked = this.theme.getValue();

         for (Theme t : Theme.values()) {
            if (t.getName().equalsIgnoreCase(picked)) {
               if (Client.get != null && Client.get.guiManager() != null) {
                  Client.get.guiManager().setGuiTheme(t);
               }
               break;
            }
         }
      });
   }

   @EventHandler
   public void onKey(EventKey event) {
      if (event.getKey() == GLFW.GLFW_KEY_K\n         && GLFW.glfwGetKey(mc.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS\n         && mc.currentScreen == null) {
         mc.setScreen(Client.get.clickGuiScreen());
      }
   }
}
