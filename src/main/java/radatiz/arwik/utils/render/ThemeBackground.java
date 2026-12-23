package radatiz.arwik.utils.render;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
public final class ThemeBackground {
   public static final Identifier DEFAULT_BG = Identifier.of("client", "textures/frame/menu.png");

   public static Identifier get() {
      String name = Client.get().guiManager().getCurrentTheme().getName().toLowerCase(Locale.ROOT);
      Identifier id = Identifier.of("client", "textures/frame/menu_" + name + ".png");
      return MinecraftClient.getInstance().getResourceManager().getResource(id).isPresent() ? id : DEFAULT_BG;
   }
}
