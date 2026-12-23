package radatiz.arwik.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.FogRenderer;
import net.minecraft.client.render.fog.FogRenderer.FogType;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;
import radatiz.arwik.inventorypreset.InventoryPresetOverlay;
import radatiz.arwik.module.impl.render.NoRender;
import radatiz.arwik.module.impl.render.worldtweaks.WorldGradeState;
import radatiz.arwik.screen.HandsEditor;
import radatiz.arwik.screen.dropdown.DropDownClickGui;
import radatiz.arwik.utils.player.Spectator;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.zenith.ZenithFovTracker;

@Environment(EnvType.CLIENT)
@Mixin({GameRenderer.class})
public abstract class GameRenderMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private GuiRenderer guiRenderer;
   @Shadow
   @Final
   private FogRenderer fogRenderer;
   @Shadow
   @Final
   GuiRenderState guiState;
   @Shadow
   @Final
   private Camera camera;

   @Inject(
      method = {"close"},
      at = {@At("RETURN")}
   )
   private void onClose(CallbackInfo ci) {
      if (Client.get() != null && Client.get().render2D() != null) {
         Client.get().render2D().close();
      }
   }

   @Inject(
      method = {"render"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;render(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V",
         shift = Shift.AFTER
      )}
   )
   private void afterGuiRender(RenderTickCounter tickCounter, boolean tick, CallbackInfo ci) {
      if (this.client.world != null && this.client.player != null) {
         if (!this.isLoadingScreen(this.client.currentScreen)) {
            if (this.client.getOverlay() == null) {
               if (this.shouldRenderOnTop(this.client.currentScreen)) {
                  this.guiState.clear();
                  int mouseX = (int)this.client.mouse.getScaledX(this.client.getWindow());
                  int mouseY = (int)this.client.mouse.getScaledY(this.client.getWindow());
                  float tickDelta = tickCounter.getTickProgress(false);
                  DrawContext context = new DrawContext(this.client, this.guiState, mouseX, mouseY);
                  if (this.client.currentScreen instanceof DropDownClickGui gui) {
                     gui.renderOverlay(context, tickCounter);
                  }

                  if (this.client.currentScreen instanceof InventoryScreen) {
                     InventoryPresetOverlay.render(context, mouseX, mouseY);
                  }

                  this.guiRenderer.render(this.fogRenderer.getFogBuffer(FogType.NONE));
               }
            }
         }
      }
   }

   @ModifyExpressionValue(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Math;max(FF)F",
         ordinal = 0
      )}
   )
   private float onNauseaDistortion(float original) {
      NoRender noRender = NoRender.getInstance();
      return noRender != null && noRender.isEnabled() && noRender.ignoreZalupa.getValue() ? 0.0F : original;
   }

   @Inject(
      method = {"showFloatingItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onShowFloatingItem(ItemStack stack, CallbackInfo ci) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled() && noRender.ignoreTotemPop.getValue()) {
         ci.cancel();
      }
   }

   @Unique
   private boolean shouldRenderOnTop(Screen screen) {
      if (screen == null) {
         return true;
      } else if (screen instanceof DropDownClickGui) {
         return true;
      } else {
         return screen instanceof ChatScreen ? true : screen instanceof InventoryScreen;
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

   @Shadow
   public abstract float getFov(Camera var1, float var2, boolean var3);

   @Inject(
      method = {"renderHand"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void spectator$hideHand(CallbackInfo ci) {
      if (Spectator.isActive()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw()V",
         shift = Shift.AFTER
      )}
   )
   private void captureHandsForEditor(RenderTickCounter tickCounter, CallbackInfo ci) {
      HandsEditor editor = HandsEditor.getInstance();
      if (editor.isActive()) {
         editor.captureAfterHands();
      }
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE_STRING",
         target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
         args = {"ldc=hand"}
      )}
   )
   public void hookWorldRender(
      RenderTickCounter tickCounter,
      CallbackInfo ci,
      @Local(ordinal = 0) Matrix4f projection,
      @Local(ordinal = 1) Matrix4f view,
      @Local(ordinal = 0) float tickDelta,
      @Local MatrixStack matrixStack
   ) {
      if (this.client.world != null && this.client.player != null) {
         MatrixStack worldSpaceStack = new MatrixStack();
         worldSpaceStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(this.camera.getPitch()));
         worldSpaceStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(this.camera.getYaw() + 180.0F));
         RenderUtil.Render3D.lastProjMat.set(this.client.gameRenderer.getBasicProjectionMatrix(this.getFov(this.camera, tickDelta, true)));
         RenderUtil.Render3D.lastModMat.set(RenderSystem.getModelViewMatrix());
         RenderUtil.Render3D.lastWorldSpaceMatrix.set(worldSpaceStack.peek().getPositionMatrix());
      }
   }

   @Inject(
      method = {"getFov"},
      at = {@At("RETURN")}
   )
   private void nightshift$captureFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
      if (changingFov) {
         ZenithFovTracker.lllIIlI1l1II11I1lII1(cir.getReturnValueF());
      }
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At("HEAD")}
   )
   private void nightshift$beginWorldGrade(RenderTickCounter tickCounter, CallbackInfo ci) {
      WorldGradeState.beginFrame();
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At("RETURN")}
   )
   private void nightshift$endWorldGrade(RenderTickCounter tickCounter, CallbackInfo ci) {
      WorldGradeState.endFrame();
   }
}
