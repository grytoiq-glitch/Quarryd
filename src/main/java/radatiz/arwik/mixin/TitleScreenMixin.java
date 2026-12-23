package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.Client;
import radatiz.arwik.module.impl.utils.UnHook;
import radatiz.arwik.screen.MainMenuScreen;

@Environment(EnvType.CLIENT)
@Mixin({TitleScreen.class})
public class TitleScreenMixin {
   @Inject(
      method = {"init"},
      at = {@At("HEAD")}
   )
   private void onInit(CallbackInfo ci) {
      if (!Client.get().moduleManager().get(UnHook.class).isEnabled()) {
         MinecraftClient.getInstance().setScreen(new MainMenuScreen());
      }
   }
}
