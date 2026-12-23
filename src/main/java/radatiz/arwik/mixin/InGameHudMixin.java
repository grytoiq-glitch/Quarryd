package radatiz.arwik.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import radatiz.arwik.Client;
import radatiz.arwik.manager.DragComponent;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.module.impl.render.CrossHair;
import radatiz.arwik.module.impl.render.NoRender;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.ScreenBlur;

@Environment(EnvType.CLIENT)
@Mixin({InGameHud.class})
public abstract class InGameHudMixin {
   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   public void onRender(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.world != null) {
         ScreenBlur.frame();
         Screen screen = mc.currentScreen;
         if (!this.isLoadingScreen(screen)) {
            context.createNewRootLayer();
            Render2D.beginOverlay();
            context.getMatrices().pushMatrix();
            EventDisplay event = new EventDisplay(context, tickCounter.getTickProgress(false));
            Client.get().componentManager().get(DragComponent.class).post(context.getMatrices());
            event.hook();
            Client.get().render2D().flushAll();
            context.getMatrices().popMatrix();
            Render2D.endOverlay();
         }
      }
   }

   @Inject(
      method = {"renderStatusEffectOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderStatusEffectOverlay(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderCrosshair"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void removeVanillaCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      try {
         CrossHair crosshairModule = CrossHair.getInstance();
         if (crosshairModule.isEnabled()) {
            ci.cancel();
         }
      } catch (Exception var5) {
      }
   }

   @Unique
   private boolean isLoadingScreen(Screen screen) {
      if (screen == null) {
         return false;
      } else {
         String className = screen.getClass().getSimpleName().toLowerCase();
         String fullName = screen.getClass().getName().toLowerCase();
         if (className.contains("loading")) {
            return true;
         } else if (className.contains("progress")) {
            return true;
         } else if (className.contains("connecting")) {
            return true;
         } else if (className.contains("downloading")) {
            return true;
         } else if (className.contains("terrain")) {
            return true;
         } else if (className.contains("generating")) {
            return true;
         } else if (className.contains("saving")) {
            return true;
         } else if (className.contains("reload")) {
            return true;
         } else if (className.contains("resource")) {
            return true;
         } else {
            return className.contains("pack") ? true : fullName.contains("mojang");
         }
      }
   }

   @Inject(
      method = {"renderNauseaOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderNauseaOverlay(DrawContext context, float nauseaStrength, CallbackInfo ci) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled() && noRender.ignoreZalupa.getValue()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderScoreboard(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled() && noRender.ignoreScoreboard.getValue()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderBossBarHud"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderBossBar(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled() && noRender.ignoreBossBar.getValue()) {
         ci.cancel();
      }
   }
}
