package radatiz.arwik.mixin;

import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
@Mixin({ChatScreen.class})
public class ChatScreenMixin {
   @Shadow
   protected TextFieldWidget chatField;
   @Unique
   private List<String> nightix$suggestions = Collections.emptyList();
   @Unique
   private int nightix$selected = 0;
   @Unique
   private int nightix$boxX;
   @Unique
   private int nightix$boxY;
   @Unique
   private int nightix$boxW;
   @Unique
   private int nightix$boxCount;
   @Unique
   private static final int NIGHTIX_LINE_H = 12;

   @Inject(
      method = {"sendMessage"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void interceptMessage(String message, boolean addToHistory, CallbackInfo ci) {
      if (!message.isEmpty()) {
         char prefix = Client.get().commandManager().getPrefix();
         if (message.charAt(0) == prefix) {
            ci.cancel();
            Client.get().commandManager().handleMessage(message);
         }
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void nightix$renderSuggestions(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      this.nightix$boxCount = 0;
      String text = this.chatField.getText();
      char prefix = Client.get().commandManager().getPrefix();
      if (!text.isEmpty() && text.charAt(0) == prefix) {
         this.nightix$suggestions = Client.get().commandManager().getSuggestions(text);
         if (!this.nightix$suggestions.isEmpty()) {
            if (this.nightix$selected >= this.nightix$suggestions.size()) {
               this.nightix$selected = 0;
            }

            TextRenderer tr = MinecraftClient.getInstance().textRenderer;
            int count = Math.min(this.nightix$suggestions.size(), 10);
            int width = 0;

            for (int i = 0; i < count; i++) {
               width = Math.max(width, tr.getWidth(this.nightix$suggestions.get(i)));
            }

            width += 6;
            int boxH = count * 12;
            int x = this.chatField.getX() - 2;
            int y = this.chatField.getY() - boxH - 1;
            this.nightix$boxX = x;
            this.nightix$boxY = y;
            this.nightix$boxW = width;
            this.nightix$boxCount = count;
            context.fill(x, y, x + width, y + boxH, -436207616);
            context.fill(x, y, x + width, y + 1, 1090519039);

            for (int i = 0; i < count; i++) {
               int ly = y + i * 12;
               boolean sel = i == this.nightix$selected;
               if (sel) {
                  context.fill(x, ly, x + width, ly + 12, 1442840575);
               }

               context.drawText(tr, this.nightix$suggestions.get(i), x + 3, ly + 2, sel ? -171 : -4473925, false);
            }
         }
      } else {
         this.nightix$suggestions = Collections.emptyList();
      }
   }

   @Inject(
      method = {"keyPressed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightix$keyPressed(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
      if (!this.nightix$suggestions.isEmpty()) {
         int n = this.nightix$suggestions.size();
         switch (input.getKeycode()) {
            case 258:
               this.nightix$apply(this.nightix$suggestions.get(Math.min(this.nightix$selected, n - 1)));
               cir.setReturnValue(true);
               break;
            case 264:
               this.nightix$selected = (this.nightix$selected + 1) % n;
               cir.setReturnValue(true);
               break;
            case 265:
               this.nightix$selected = (this.nightix$selected - 1 + n) % n;
               cir.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"mouseClicked"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void nightix$mouseClicked(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
      int button = click.button();
      double mouseX = click.x();
      double mouseY = click.y();
      if (!this.nightix$suggestions.isEmpty() && this.nightix$boxCount != 0 && button == 0) {
         if (mouseX >= this.nightix$boxX
            && mouseX <= this.nightix$boxX + this.nightix$boxW
            && mouseY >= this.nightix$boxY
            && mouseY <= this.nightix$boxY + this.nightix$boxCount * 12) {
            int idx = (int)((mouseY - this.nightix$boxY) / 12.0);
            if (idx >= 0 && idx < this.nightix$boxCount && idx < this.nightix$suggestions.size()) {
               this.nightix$apply(this.nightix$suggestions.get(idx));
               cir.setReturnValue(true);
            }
         }
      }
   }

   @Unique
   private void nightix$apply(String suggestion) {
      this.chatField.setText(suggestion);
      this.chatField.setCursorToEnd(false);
      this.nightix$selected = 0;
   }
}
