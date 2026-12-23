package radatiz.arwik.module.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.ItemRender;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class TriplePickerScreen extends Screen {
   public float scaleFix = 1.0F;
   public final AutoSwap module;
   public final int slotIndex;
   public final Screen parent;
   public static final float CELL_SIZE = 20.0F;
   public static final float CELL_GAP = 4.0F;
   public static final float PAD = 5.0F;
   public static final float TITLE_H = 14.0F;
   public static final float BTN_H = 14.0F;
   public static final float BTN_W = 44.0F;
   public static final int MAX_COLS = 7;
   public final List<ItemStack> items = new ArrayList<>();

   public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
   }

   public TriplePickerScreen(AutoSwap module, int slotIndex) {
      this(module, slotIndex, null);
   }

   public TriplePickerScreen(AutoSwap module, int slotIndex, Screen parent) {
      super(Text.literal("Выбор предмета"));
      this.module = module;
      this.slotIndex = slotIndex;
      this.parent = parent;
   }

   public void a2dvnECsR() {
      this.items.clear();

      for (int i = 0; i < 36; i++) {
         ItemStack s = IMinecraft.mc.player.getInventory().getStack(i);
         if (!s.isEmpty()) {
            this.items.add(s);
         }
      }
   }

   public int BEHukIeBi() {
      return Math.min(7, Math.max(1, this.items.size()));
   }

   public int mxRrH9aipBB() {
      return this.items.isEmpty() ? 0 : (int)Math.ceil((double)this.items.size() / this.BEHukIeBi());
   }

   public float KKgkZYfjvZ() {
      return this.BEHukIeBi() * 20.0F + (this.BEHukIeBi() - 1) * 4.0F;
   }

   public float skGcenF() {
      return this.mxRrH9aipBB() * 20.0F + Math.max(0, this.mxRrH9aipBB() - 1) * 4.0F;
   }

   public float iBWjJLux() {
      return Math.max(this.KKgkZYfjvZ(), 44.0F) + 10.0F;
   }

   public float wI5x1G() {
      return 23.0F + (this.items.isEmpty() ? 20.0F : this.skGcenF()) + 6.0F + 14.0F + 5.0F;
   }

   public float vPI2kr4oE() {
      return (this.width / this.scaleFix - this.iBWjJLux()) / 2.0F;
   }

   public float k9Domb5() {
      return (this.height / this.scaleFix - this.wI5x1G()) / 2.0F;
   }

   public float mICkEDvGo() {
      return this.vPI2kr4oE() + (this.iBWjJLux() - this.KKgkZYfjvZ()) / 2.0F;
   }

   public float UYMGq35uRu() {
      return this.k9Domb5() + 5.0F + 14.0F + 4.0F;
   }

   public float RojURf(int i) {
      return this.mICkEDvGo() + i % this.BEHukIeBi() * 24.0F;
   }

   public float LNrdIREVaNrv(int i) {
      return this.UYMGq35uRu() + i / this.BEHukIeBi() * 24.0F;
   }

   public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
      this.scaleFix = 2.0F / IMinecraft.mc.getWindow().getScaleFactor();
      mouseX = (int)(mouseX / this.scaleFix);
      mouseY = (int)(mouseY / this.scaleFix);
      this.a2dvnECsR();
      float px = this.vPI2kr4oE();
      float py = this.k9Domb5();
      float pw = this.iBWjJLux();
      float ph = this.wI5x1G();
      RenderUtil.Blur.blur(px, py, pw, ph, 1.0F, 8.0F, 0);
      RenderUtil.Render2D.rect(px, py, pw, ph, ColorUtil.getColor(0, 0.7F), 8.0F);
      String title = "Слот " + (this.slotIndex + 1) + " — выберите предмет";
      float tw = Fonts.sf_regular.getWidth(title, 7.0F);
      Fonts.sf_regular.draw(title, px + (pw - tw) / 2.0F, py + 5.0F + 2.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
      if (this.items.isEmpty()) {
         String empty = "Инвентарь пуст";
         float ew = Fonts.sf_regular.getWidth(empty, 7.0F);
         Fonts.sf_regular.draw(empty, px + (pw - ew) / 2.0F, this.UYMGq35uRu() + 4.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
      } else {
         ItemStack selectedItem = this.module.tripleSlotItems[this.slotIndex];

         for (int idx = 0; idx < this.items.size(); idx++) {
            ItemStack stack = this.items.get(idx);
            float cx = this.RojURf(idx);
            float cy = this.LNrdIREVaNrv(idx);
            boolean hover = mouseX >= cx && mouseX <= cx + 20.0F && mouseY >= cy && mouseY <= cy + 20.0F;
            boolean selected = selectedItem != null && ItemStack.areItemsAndComponentsEqual(stack, selectedItem);
            int bg = selected
               ? ColorUtil.getColor(255, 255, 255, 0.15F)
               : (hover ? ColorUtil.getColor(255, 255, 255, 0.12F) : ColorUtil.getColor(255, 255, 255, 0.05F));
            RenderUtil.Render2D.rect(cx, cy, 20.0F, 20.0F, bg, 4.0F);
            if (selected || hover) {
               RenderUtil.Render2D.outline(cx, cy, 20.0F, 20.0F, selected ? 0.6F : 0.5F, ColorUtil.getColor(255, 255, 255, selected ? 0.3F : 0.2F), 4.0F);
            }

            ItemRender.drawItemCenteredWithContext(context, stack, (cx + 10.0F) * this.scaleFix, (cy + 10.0F) * this.scaleFix, 0.85F, 1.0F);
            if (hover) {
               String name = stack.getName().getString();
               float nw = Fonts.sf_bold.getWidth(name, 7.0F);
               Fonts.sf_bold.draw(name, px + (pw - nw) / 2.0F, this.UYMGq35uRu() + this.skGcenF() + 30.0F, 7.0F, ColorUtil.getColor(255, 1.0F));
            }
         }
      }

      float btnX = px + (pw - 44.0F) / 2.0F;
      float btnY = this.UYMGq35uRu() + (this.items.isEmpty() ? 20.0F : this.skGcenF()) + 6.0F;
      boolean btnHov = mouseX >= btnX && mouseX <= btnX + 44.0F && mouseY >= btnY && mouseY <= btnY + 14.0F;
      RenderUtil.Render2D.rect(btnX, btnY, 44.0F, 14.0F, ColorUtil.getColor(255, 255, 255, btnHov ? 0.12F : 0.06F), 4.0F);
      RenderUtil.Render2D.outline(btnX, btnY, 44.0F, 14.0F, 0.6F, ColorUtil.getColor(255, 255, 255, btnHov ? 0.3F : 0.1F), 4.0F);
      float clw = Fonts.sf_regular.getWidth("Сброс", 6.0F);
      Fonts.sf_regular.draw("Сброс", btnX + (44.0F - clw) / 2.0F, btnY + 3.5F, 6.0F, ColorUtil.getColor(255, btnHov ? 0.9F : 0.45F));
      super.render(context, mouseX, mouseY, deltaTicks);
   }

   public boolean mouseClicked(Click click, boolean doubled) {
      double mouseX = click.x() / this.scaleFix;
      double mouseY = click.y() / this.scaleFix;
      if (click.button() != 0) {
         return super.mouseClicked(click, doubled);
      } else {
         float px = this.vPI2kr4oE();
         float py = this.k9Domb5();

         for (int idx = 0; idx < this.items.size(); idx++) {
            float cx = this.RojURf(idx);
            float cy = this.LNrdIREVaNrv(idx);
            if (mouseX >= cx && mouseX <= cx + 20.0F && mouseY >= cy && mouseY <= cy + 20.0F) {
               this.module.tripleSlotItems[this.slotIndex] = this.items.get(idx).copy();
               this.close();
               return true;
            }
         }

         float btnX = px + (this.iBWjJLux() - 44.0F) / 2.0F;
         float btnY = this.UYMGq35uRu() + (this.items.isEmpty() ? 20.0F : this.skGcenF()) + 6.0F;
         if (mouseX >= btnX && mouseX <= btnX + 44.0F && mouseY >= btnY && mouseY <= btnY + 14.0F) {
            this.module.tripleSlotItems[this.slotIndex] = null;
            this.close();
            return true;
         } else {
            if (mouseX < px || mouseX > px + this.iBWjJLux() || mouseY < py || mouseY > py + this.wI5x1G()) {
               this.close();
            }

            return super.mouseClicked(click, doubled);
         }
      }
   }

   public void close() {
      IMinecraft.mc.setScreen(this.parent);
   }

   public boolean shouldPause() {
      return false;
   }
}
