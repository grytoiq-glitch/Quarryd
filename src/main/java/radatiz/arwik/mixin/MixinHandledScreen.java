package radatiz.arwik.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;
import radatiz.arwik.inventorypreset.InventoryPresetManager;
import radatiz.arwik.module.impl.player.LockSlot;
import radatiz.arwik.module.impl.utils.ItemScroller;
import radatiz.arwik.screen.InventoryPresetScreen;

@Environment(EnvType.CLIENT)
@Mixin({HandledScreen.class})
public abstract class MixinHandledScreen<T extends ScreenHandler> extends Screen {
   @Shadow
   @Final
   protected T handler;
   @Shadow
   @Nullable
   protected Slot focusedSlot;
   private long time = 0L;
   @Unique
   private static final int PRESET_BUTTON_SIZE = 18;
   @Unique
   private ButtonWidget presetButton;

   @Shadow
   protected abstract void onMouseClick(Slot var1, int var2, int var3, SlotActionType var4);

   protected MixinHandledScreen(Text title) {
      super(title);
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void initPresetButton(CallbackInfo ci) {
      if ((Object)this instanceof InventoryScreen && this.client != null) {
         HandledScreenAccessor accessor = (HandledScreenAccessor)(Object)this;
         this.presetButton = ButtonWidget.builder(Text.empty(), button -> this.client.setScreen(new InventoryPresetScreen(this)))
            .dimensions(accessor.getScreenX() + 151, accessor.getScreenY() - 20, 18, 18)
            .build();
         this.addDrawableChild(this.presetButton);
      }
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void clickPresetUi(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof InventoryScreen && this.client != null && click.button() == 0 && Client.get() != null) {
         InventoryPresetManager manager = Client.get().inventoryPresetManager();
         if (manager != null && !manager.activePreset().isEmpty()) {
            HandledScreenAccessor accessor = (HandledScreenAccessor)(Object)this;
            int guiX = accessor.getScreenX();
            int guiY = accessor.getScreenY();
            double mouseX = click.x();
            double mouseY = click.y();
            Map<String, InventoryPresetManager.MissingItem> missing = manager.missingItems();
            List<InventoryPresetManager.MissingItem> missingItems = new ArrayList<>(missing.values());
            int visibleRows = Math.min(8, Math.max(1, missingItems.size()));
            int missingScroll = manager.missingScroll(missingItems.size(), visibleRows);
            int panelX = guiX + 182;
            int panelY = guiY + 8;
            int panelW = 118;
            int rowH = 21;
            int rowY = panelY + 25;

            for (int index = missingScroll; index < Math.min(missingItems.size(), missingScroll + visibleRows); index++) {
               InventoryPresetManager.MissingItem item = missingItems.get(index);
               if (inside(mouseX, mouseY, panelX + 4, rowY, panelW - 8, rowH - 2)) {
                  manager.searchAuction(item);
                  cir.setReturnValue(true);
                  return;
               }

               rowY += rowH;
            }

            if (missing.isEmpty()) {
               rowY += rowH;
            }

            int panelH = 31 + visibleRows * rowH + 27;
            int arrangeY = panelY + panelH - 23;
            if (inside(mouseX, mouseY, panelX + 5, arrangeY, panelW - 10, 18)) {
               if (manager.isArranging()) {
                  manager.cancelArrange(true);
               } else {
                  manager.startArrange();
               }

               cir.setReturnValue(true);
            }
         }
      }
   }

   @Inject(
      method = {"mouseScrolled"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void scrollPresetMissing(double mouseX, double mouseY, double horizontal, double vertical, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof InventoryScreen && Client.get() != null) {
         InventoryPresetManager manager = Client.get().inventoryPresetManager();
         if (manager != null && !manager.activePreset().isEmpty()) {
            int size = manager.missingItems().size();
            if (size > 8) {
               HandledScreenAccessor accessor = (HandledScreenAccessor)(Object)this;
               int panelX = accessor.getScreenX() + 182;
               int panelY = accessor.getScreenY() + 8;
               int panelH = 226;
               if (inside(mouseX, mouseY, panelX, panelY, 118, panelH)) {
                  manager.scrollMissing(vertical < 0.0 ? 1 : -1, size, 8);
                  cir.setReturnValue(true);
               }
            }
         }
      }
   }

   @Unique
   private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
      return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void onRender(CallbackInfo ci) {
      ItemScroller itemScroller = ItemScroller.getInstance();
      if (this.client != null && itemScroller.isEnabled()) {
         boolean isShiftDown = this.hasShiftDown();
         if (GLFW.glfwGetMouseButton(this.client.getWindow().getHandle(), 0) == 1
            && isShiftDown
            && this.focusedSlot != null
            && this.focusedSlot.hasStack()
            && (float)(System.currentTimeMillis() - this.time) > itemScroller.delay.getValue()) {
            this.onMouseClick(this.focusedSlot, this.focusedSlot.id, 0, SlotActionType.QUICK_MOVE);
            this.time = System.currentTimeMillis();
         }
      }
   }

   @Unique
   private boolean hasShiftDown() {
      return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), 340) || InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), 344);
   }

   @Unique
   private boolean hasControlDown() {
      return InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), 341) || InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), 345);
   }

   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onKeyPressed(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
      if (this.client != null && this.client.player != null) {
         LockSlot lockSlot = Client.get().moduleManager().get(LockSlot.class);
         if (this.client.options.dropKey.matchesKey(input)
            && this.focusedSlot != null
            && this.focusedSlot.hasStack()
            && lockSlot != null
            && lockSlot.isDropProtected(this.focusedSlot.getStack(), this.toInventorySlot(this.focusedSlot.id))) {
            cir.setReturnValue(true);
            cir.cancel();
         } else {
            ItemScroller itemScroller = ItemScroller.getInstance();
            if (itemScroller != null && itemScroller.isEnabled()) {
               if (this.client.options.dropKey.matchesKey(input)
                  && this.hasControlDown()
                  && this.hasShiftDown()
                  && this.focusedSlot != null
                  && this.focusedSlot.hasStack()) {
                  ItemStack hoveredStack = this.focusedSlot.getStack();
                  Item itemToDrop = hoveredStack.getItem();

                  for (Slot slot : this.handler.slots) {
                     int inventorySlot = this.toInventorySlot(slot.id);
                     if (slot.hasStack()
                        && slot.getStack().getItem() == itemToDrop
                        && (lockSlot == null || !lockSlot.isDropProtected(slot.getStack(), inventorySlot))) {
                        this.onMouseClick(slot, slot.id, 1, SlotActionType.THROW);
                     }
                  }

                  cir.setReturnValue(true);
                  cir.cancel();
               }
            }
         }
      }
   }

   @Unique
   private int toInventorySlot(int screenSlot) {
      if ((Object)this instanceof InventoryScreen) {
         return InventoryPresetManager.screenToLogicalSlot(screenSlot);
      } else {
         if ((Object)this instanceof GenericContainerScreen screen) {
            int containerSlots = ((GenericContainerScreenHandler)screen.getScreenHandler()).getRows() * 9;
            int relative = screenSlot - containerSlots;
            if (relative >= 0 && relative < 27) {
               return 9 + relative;
            }

            if (relative >= 27 && relative < 36) {
               return relative - 27;
            }
         }

         return -1;
      }
   }
}
