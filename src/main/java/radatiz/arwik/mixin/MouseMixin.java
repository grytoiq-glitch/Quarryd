package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventLook;
import radatiz.arwik.manager.event_impl.MousePressEvent;
import radatiz.arwik.manager.event_impl.MouseReleaseEvent;
import radatiz.arwik.screen.editor.OverlayEditor;
import radatiz.arwik.screen.editor.OverlayEditors;

@Environment(EnvType.CLIENT)
@Mixin({Mouse.class})
public class MouseMixin {
   @Shadow
   @Final
   private MinecraftClient client;

   @Inject(
      method = {"onMouseButton"},
      at = {@At("HEAD")}
   )
   private void onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null && (action == 1 || action == 0)) {
         editor.rawMouseButton(this.editorMouseX(this.client.mouse.getX()), this.editorMouseY(this.client.mouse.getY()), input.button(), action == 1);
      }

      if (action == 1 && this.client.currentScreen == null || action == 1 && this.client.currentScreen instanceof ChatScreen) {
         EventKey event = new EventKey(input.getKeycode());
         event.hook();
      }

      if (action == 1 && this.client.currentScreen == null || action == 1 && this.client.currentScreen instanceof ChatScreen) {
         double mouseX = this.client.mouse.getX();
         double mouseY = this.client.mouse.getY();
         double d0 = mouseX * this.client.getWindow().getScaledWidth() / this.client.getWindow().getWidth();
         double d1 = mouseY * this.client.getWindow().getScaledHeight() / this.client.getWindow().getHeight();
         Screen screen = this.client.currentScreen;
         MousePressEvent event = new MousePressEvent(input.button(), action, input.modifiers(), screen, d0, d1);
         event.hook();
      }

      if (action == 0) {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc.currentScreen != null) {
            double x = mc.mouse.getX() * mc.getWindow().getScaledWidth() / mc.getWindow().getWidth();
            double y = mc.mouse.getY() * mc.getWindow().getScaledHeight() / mc.getWindow().getHeight();
            new MouseReleaseEvent(x, y, input.button(), mc.currentScreen).hook();
         }
      }
   }

   @Inject(
      method = {"onCursorPos"},
      at = {@At("TAIL")}
   )
   private void onEditorCursorPos(long window, double x, double y, CallbackInfo ci) {
      OverlayEditor editor = OverlayEditors.active();
      if (editor != null) {
         editor.rawMouseMoved(this.editorMouseX(x), this.editorMouseY(y));
      }
   }

   @Unique
   private float editorMouseX(double rawX) {
      float scaleFix = 2.0F / this.client.getWindow().getScaleFactor();
      return (float)(Mouse.scaleX(this.client.getWindow(), rawX) / scaleFix);
   }

   @Unique
   private float editorMouseY(double rawY) {
      float scaleFix = 2.0F / this.client.getWindow().getScaleFactor();
      return (float)(Mouse.scaleY(this.client.getWindow(), rawY) / scaleFix);
   }

   @Inject(
      method = {"updateMouse"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
      )},
      locals = LocalCapture.CAPTURE_FAILHARD,
      cancellable = true
   )
   private void onLook(double timeDelta, CallbackInfo ci, double i, double j) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.player != null) {
         EventLook event = new EventLook(i, j);
         event.hook();
         if (!event.isCancelled()) {
            client.player.changeLookDirection(event.yaw, event.pitch);
         }

         ci.cancel();
      }
   }
}
