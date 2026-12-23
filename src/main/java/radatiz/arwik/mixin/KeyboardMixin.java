package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.manager.event_impl.EventKey;

@Environment(EnvType.CLIENT)
@Mixin({Keyboard.class})
public class KeyboardMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(
      method = {"onKey"},
      at = {@At("HEAD")}
   )
   private void onKey(long window, int action, KeyInput input, CallbackInfo ci) {
      Screen screen = this.client.currentScreen;
      int key = input.key();
      if (key != -1 && key != 0) {
         if (key < 0 || key > 7) {
            if (action == 1 && screen == null) {
               EventKey event = new EventKey(key);
               event.hook();
            }
         }
      }
   }
}
