package radatiz.arwik.module.impl.player;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.math.StopGPT;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Auction Helper",
   category = Category.PLAYER,
   desc = "Подсвечивает 3 самых дешёвых лота. Поиск и автопродажа по биндам."
)
@Environment(EnvType.CLIENT)
public class AuctionHelper extends Module {
   public final BindSetting searchKey = new BindSetting(this, "Клавиша поиска");
   public final BindSetting sellKey = new BindSetting(this, "Клавиша продажи");
   public final BooleanSetting autoNextPage = new BooleanSetting(this, "Листать страницы", true);
   public final SliderSetting maxPagesSetting = new SliderSetting(this, "Макс. страниц", 50.0F, 1.0F, 200.0F, 1.0F)
      .setVisible(() -> this.autoNextPage.getValue());
   public AuctionHelper.SellState sellState = AuctionHelper.SellState.IDLE;
   public final StopGPT timer = new StopGPT();
   public String savedItemName = "";
   public int savedItemCount = 1;
   public long savedSellPrice = 0L;
   public int waitTicks = 0;
   public List<String> handEnchants = new ArrayList<>();
   public ItemEnchantmentsComponent handEnchantComp = null;
   public float handDurabilityPercent = -1.0F;
   public static final float DURABILITY_TOLERANCE = 0.15F;
   public Item savedItem = null;
   public int nextPageSlot = -1;
   public int pagesScanned = 0;

   public static AuctionHelper get() {
      return Instance.get(AuctionHelper.class);
   }

   @EventHandler
   public void onKey(EventKey e) {
      if (mc.player != null && e.getKey() != -1) {
         if (this.sellState == AuctionHelper.SellState.IDLE) {
            if (e.getKey() == this.searchKey.get()) {
               this.wHZYyKg0sfQ();
            } else if (e.getKey() == this.sellKey.get()) {
               this.bTto9tFTofx();
            }
         }
      }
   }

   public void wHZYyKg0sfQ() {
      ItemStack hand = mc.player.getMainHandStack();
      if (hand.isEmpty()) {
         this.Kd0Dihsyq("§cНет предмета!");
      } else {
         String name = this.uRPrdoll4yy(hand.getName().getString());
         if (!name.isEmpty()) {
            mc.player.networkHandler.sendChatCommand("ah search " + name);
            this.Kd0Dihsyq("§aПоиск: " + name);
         }
      }
   }

   public void bTto9tFTofx() {
      ItemStack hand = mc.player.getMainHandStack();
      if (hand.isEmpty()) {
         this.Kd0Dihsyq("§cНет предмета!");
      } else {
         this.savedItemName = this.uRPrdoll4yy(hand.getName().getString());
         this.savedItemCount = hand.getCount();
         this.savedItem = hand.getItem();
         this.handEnchants = getEnchantNames(hand);
         ItemEnchantmentsComponent comp = (ItemEnchantmentsComponent)hand.get(DataComponentTypes.ENCHANTMENTS);
         this.handEnchantComp = comp != null && !comp.isEmpty() ? comp : null;
         if (!this.savedItemName.isEmpty()) {
            if (this.pAPzVAN(hand)) {
               this.handDurabilityPercent = -1.0F;
            } else {
               float dur = this.u1sls4JEd(hand);
               this.handDurabilityPercent = dur < 0.999F ? dur : -1.0F;
            }

            mc.player.networkHandler.sendChatCommand("ah search " + this.savedItemName);
            if (this.handEnchantComp != null || !this.handEnchants.isEmpty()) {
               String enchList = this.handEnchants.isEmpty() ? "ванильные зачары" : String.join(", ", this.handEnchants);
               this.sI72kAaQC("§e[AH] Зачарования: §f" + enchList);
            }

            if (this.handDurabilityPercent >= 0.0F) {
               this.sI72kAaQC("§e[AH] Прочность: §f" + (int)(this.handDurabilityPercent * 100.0F) + "%");
            }

            this.Kd0Dihsyq("§e[AH] Анализ цен...");
            this.sellState = AuctionHelper.SellState.WAITING_AH_OPEN;
            this.timer.reset();
            this.waitTicks = 0;
         }
      }
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && this.sellState != AuctionHelper.SellState.IDLE) {
         switch (this.sellState) {
            case WAITING_AH_OPEN:
               if (++this.waitTicks > 10) {
                  this.sI72kAaQC("§c[AH] Аукцион не открылся.");
                  this.T3UQqHoQsO();
                  return;
               }

               if (mc.currentScreen instanceof GenericContainerScreen) {
                  if (this.waitTicks < 4) {
                     return;
                  }

                  this.sellState = AuctionHelper.SellState.READING_PRICES;
                  this.waitTicks = 0;
               }
               break;
            case READING_PRICES:
               if (!(mc.currentScreen instanceof GenericContainerScreen screen)) {
                  this.T3UQqHoQsO();
                  return;
               }

               GenericContainerScreenHandler handler = (GenericContainerScreenHandler)screen.getScreenHandler();
               int containerSlots = handler.getRows() * 9;
               long cheapestPerOne = Long.MAX_VALUE;
               int found = 0;
               float closestDurDiff = Float.MAX_VALUE;
               long closestCheapest = Long.MAX_VALUE;
               int npSlot = 0;

               for (; npSlot < containerSlots; npSlot++) {
                  Slot slot = handler.getSlot(npSlot);
                  int price = getPrice(slot);
                  if (price > 0 && (this.savedItem == null || slot.getStack().getItem() == this.savedItem)) {
                     if (this.handEnchantComp != null) {
                        ItemEnchantmentsComponent slotComp = (ItemEnchantmentsComponent)slot.getStack().get(DataComponentTypes.ENCHANTMENTS);
                        if (!this.CcivPracnh1s(this.handEnchantComp, slotComp)) {
                           continue;
                        }
                     } else if (!this.handEnchants.isEmpty()) {
                        try {
                           if (!this.sMSUnYsQczzN(this.handEnchants, getEnchantNames(slot.getStack()))) {
                              continue;
                           }
                        } catch (Exception var18) {
                           continue;
                        }
                     }

                     long perOne = (long)price / Math.max(slot.getStack().getCount(), 1);
                     if (this.handDurabilityPercent >= 0.0F) {
                        float slotDur = this.u1sls4JEd(slot.getStack());
                        float diff = Math.abs(slotDur - this.handDurabilityPercent);
                        if (diff < closestDurDiff || diff == closestDurDiff && perOne < closestCheapest) {
                           closestDurDiff = diff;
                           closestCheapest = perOne;
                        }

                        if (diff > 0.15F) {
                           continue;
                        }
                     }

                     found++;
                     if (perOne < cheapestPerOne) {
                        cheapestPerOne = perOne;
                     }
                  }
               }

               if (found == 0 && this.handDurabilityPercent >= 0.0F && closestCheapest != Long.MAX_VALUE) {
                  this.sI72kAaQC("§e[AH] Точной прочности нет, ближайшая (" + (int)(closestDurDiff * 100.0F) + "% разница)");
                  cheapestPerOne = closestCheapest;
                  found = 1;
               }

               if (found == 0 || cheapestPerOne == Long.MAX_VALUE) {
                  npSlot = this.autoNextPage.getValue() ? this.CfyuZcWD(handler, containerSlots) : -1;
                  if (npSlot >= 0 && this.pagesScanned < this.maxPagesSetting.getValue().intValue()) {
                     this.nextPageSlot = npSlot;
                     this.pagesScanned++;
                     this.sellState = AuctionHelper.SellState.NEXT_PAGE;
                     this.waitTicks = 0;
                     return;
                  }

                  this.sI72kAaQC("§c[AH] Нет подходящих лотов (просмотрено страниц: " + this.pagesScanned + ").");
                  mc.player.closeHandledScreen();
                  this.T3UQqHoQsO();
                  return;
               }

               long totalPrice = this.jI19Enfm(cheapestPerOne * this.savedItemCount);
               this.savedSellPrice = totalPrice;
               this.sI72kAaQC("§a[AH] Нашёл " + found + " лотов. Продаю за §l$" + this.MYtRXAg(totalPrice));
               mc.player.closeHandledScreen();
               this.sellState = AuctionHelper.SellState.SEND;
               this.waitTicks = 0;
               break;
            case NEXT_PAGE:
               if (!(mc.currentScreen instanceof GenericContainerScreen screen)) {
                  this.T3UQqHoQsO();
                  return;
               }

               if (this.waitTicks == 0) {
                  GenericContainerScreenHandler handler2 = (GenericContainerScreenHandler)screen.getScreenHandler();
                  mc.interactionManager.clickSlot(handler2.syncId, this.nextPageSlot, 0, SlotActionType.PICKUP, mc.player);
               }

               if (++this.waitTicks >= 6) {
                  this.sellState = AuctionHelper.SellState.READING_PRICES;
                  this.waitTicks = 0;
               }
               break;
            case SEND:
               if (++this.waitTicks < 4) {
                  return;
               }

               if (this.savedSellPrice > 0L) {
                  mc.player.networkHandler.sendChatCommand("ah sell " + this.savedSellPrice);
               }

               this.T3UQqHoQsO();
         }
      }
   }

   public void renderSlot(DrawContext context, Slot slot, int rank) {
      int fill = switch (rank) {
         case 1 -> 1616248661;
         case 2 -> 1627389781;
         default -> 1627367936;
      };

      int outline = switch (rank) {
         case 1 -> -16720640;
         case 2 -> -2237184;
         default -> -30720;
      };
      int x = slot.x;
      int y = slot.y;
      context.fill(x, y, x + 16, y + 16, fill);
      context.fill(x, y, x + 16, y + 1, outline);
      context.fill(x, y + 15, x + 16, y + 16, outline);
      context.fill(x, y, x + 1, y + 16, outline);
      context.fill(x + 15, y, x + 16, y + 16, outline);
   }

   public static int getPrice(Slot slot) {
      if (!slot.hasStack()) {
         return 0;
      } else {
         LoreComponent lore = (LoreComponent)slot.getStack().getComponents().get(DataComponentTypes.LORE);
         if (lore == null) {
            return 0;
         } else {
            for (Text line : lore.lines()) {
               String text = line.getString();
               if (text.contains("$") || text.toLowerCase().contains("цена")) {
                  String digits = text.replaceAll("[^0-9]", "");
                  if (!digits.isEmpty()) {
                     try {
                        return Integer.parseInt(digits);
                     } catch (NumberFormatException var7) {
                     }
                  }
               }
            }

            return 0;
         }
      }
   }

   public long jI19Enfm(long price) {
      if (price <= 0L) {
         return 1L;
      } else if (price >= 1000L) {
         long thousands = price / 1000L;
         long lastDigit = price % 1000L / 100L;
         return price % 1000L >= 500L ? thousands * 1000L + 500L : thousands * 1000L;
      } else {
         return price / 10L * 10L;
      }
   }

   public static List<String> getEnchantNames(ItemStack stack) {
      List<String> result = new ArrayList<>();
      if (stack != null && !stack.isEmpty()) {
         LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
         if (lore == null) {
            return result;
         } else {
            for (Text line : lore.lines()) {
               String raw = line.getString().trim();
               if (!raw.isEmpty()
                  && !raw.contains("$")
                  && !raw.toLowerCase().contains("цена")
                  && !raw.contains("Продавец")
                  && !raw.contains("Истекает")
                  && !raw.contains("Нажмите")
                  && !raw.contains("Починка")
                  && (raw.matches(".*[IVX1-9]+$") || Xh6zLhqR8Ke(raw))) {
                  result.add(raw);
               }
            }

            return result;
         }
      } else {
         return result;
      }
   }

   public static boolean Xh6zLhqR8Ke(String s) {
      return s.contains("Острота")
         || s.contains("Эффективность")
         || s.contains("Прочность")
         || s.contains("Удача")
         || s.contains("Добыча")
         || s.contains("Небесная кара")
         || s.contains("Заговор огня")
         || s.contains("Бич")
         || s.contains("Разящий")
         || s.contains("Вампиризм")
         || s.contains("Окисление")
         || s.contains("Яд")
         || s.contains("Детекция")
         || s.contains("Бульдозер")
         || s.contains("Магнит")
         || s.contains("Авто-Плавка")
         || s.contains("Паутина")
         || s.contains("Пингер")
         || s.contains("Опытный")
         || s.contains("Шёлковое")
         || s.contains("Шелковое")
         || s.contains("Подводная")
         || s.contains("Защита")
         || s.contains("Отделка")
         || s.contains("Улучшение")
         || s.contains("Шипы")
         || s.contains("Легкость")
         || s.contains("Книга");
   }

   public boolean CcivPracnh1s(ItemEnchantmentsComponent hand, ItemEnchantmentsComponent slot) {
      if (slot != null && !slot.isEmpty()) {
         for (RegistryEntry<Enchantment> entry : hand.getEnchantments()) {
            if (hand.getLevel(entry) != slot.getLevel(entry)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean sMSUnYsQczzN(List<String> hand, List<String> slot) {
      if (hand.isEmpty()) {
         return true;
      } else if (slot.isEmpty()) {
         return false;
      } else {
         for (String he : hand) {
            String base = this.Hc3lYZw(he);
            int lvl = this.SDhaxY(he);
            boolean found = false;

            for (String se : slot) {
               if ((this.Hc3lYZw(se).contains(base) || base.contains(this.Hc3lYZw(se))) && this.SDhaxY(se) == lvl) {
                  found = true;
                  break;
               }
            }

            if (!found) {
               return false;
            }
         }

         return true;
      }
   }

   public String Hc3lYZw(String s) {
      return s.replaceAll("\\s+[IVX0-9]+$", "").trim();
   }

   public int SDhaxY(String s) {
      String trimmed = s.trim();
      int sp = trimmed.lastIndexOf(32);
      if (sp == -1) {
         return 1;
      } else {
         String suf = trimmed.substring(sp + 1);
         int r = this.VgUAmwAuRNQ(suf);
         if (r > 0) {
            return r;
         } else {
            try {
               return Integer.parseInt(suf);
            } catch (NumberFormatException var7) {
               return 1;
            }
         }
      }
   }

   public int VgUAmwAuRNQ(String r) {
      return switch (r) {
         case "I" -> 1;
         case "II" -> 2;
         case "III" -> 3;
         case "IV" -> 4;
         case "V" -> 5;
         case "VI" -> 6;
         case "VII" -> 7;
         case "VIII" -> 8;
         case "IX" -> 9;
         case "X" -> 10;
         case "XI" -> 11;
         case "XII" -> 12;
         case "XIII" -> 13;
         case "XIV" -> 14;
         case "XV" -> 15;
         default -> 0;
      };
   }

   public String uRPrdoll4yy(String name) {
      if (name != null && !name.isEmpty()) {
         name = name.replaceAll("§.", "");
         StringBuilder sb = new StringBuilder();

         for (char c : name.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == ' ' || c == '-' || c == '\'' || c == '_') {
               sb.append(c);
            }
         }

         return sb.toString()
            .trim()
            .replace("Пузырёк опыта 15 Ур", "Пузырек с уровнем 15")
            .replace("Пузырёк опыта 30 Ур", "Пузырек с уровнем 30")
            .replace("Пузырёк опыта 45 Ур", "Пузырек с уровнем 45")
            .replace("Пузырёк опыта 50 Ур", "Пузырек с уровнем 50")
            .replace("xxx", "")
            .replace("TNT - TIER WHITE", "Таер вайт")
            .replace("TNT - TIER BLACK", "Таер блэк")
            .replace("Динамит", "Динамит обычный")
            .replace("Яйцо призыва крестьянина-зомби", "яйцо зомби-крестьянина")
            .replace("Снежок заморозка", "Снежок заморозка");
      } else {
         return "";
      }
   }

   public float u1sls4JEd(ItemStack stack) {
      Integer damage = (Integer)stack.get(DataComponentTypes.DAMAGE);
      Integer maxDamage = (Integer)stack.get(DataComponentTypes.MAX_DAMAGE);
      return damage != null && maxDamage != null && maxDamage != 0 ? (float)(maxDamage - damage) / maxDamage.intValue() : 1.0F;
   }

   public boolean pAPzVAN(ItemStack stack) {
      ItemEnchantmentsComponent comp = (ItemEnchantmentsComponent)stack.get(DataComponentTypes.ENCHANTMENTS);
      if (comp != null && !comp.isEmpty()) {
         for (RegistryEntry<Enchantment> entry : comp.getEnchantments()) {
            if (entry.getIdAsString().contains("mending")) {
               return true;
            }
         }
      }

      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore != null) {
         for (Text line : lore.lines()) {
            if (line.getString().contains("Починка")) {
               return true;
            }
         }
      }

      return false;
   }

   public int CfyuZcWD(GenericContainerScreenHandler handler, int containerSlots) {
      int lastRowStart = containerSlots - 9;

      for (int i = lastRowStart; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            String name = slot.getStack().getName().getString().replaceAll("§.", "");
            if (name.contains("Следующая страница")) {
               return i;
            }
         }
      }

      return -1;
   }

   public String MYtRXAg(long n) {
      return String.format("%,d", n).replace(',', '.');
   }

   public void Kd0Dihsyq(String msg) {
      ChatUtils.addChatMessage(msg);
   }

   public void sI72kAaQC(String msg) {
      ChatUtils.addChatMessage(msg);
   }

   public void T3UQqHoQsO() {
      this.sellState = AuctionHelper.SellState.IDLE;
      this.waitTicks = 0;
      this.savedItemName = "";
      this.savedItemCount = 1;
      this.savedSellPrice = 0L;
      this.handEnchants.clear();
      this.handEnchantComp = null;
      this.handDurabilityPercent = -1.0F;
      this.savedItem = null;
      this.nextPageSlot = -1;
      this.pagesScanned = 0;
   }

   @Override
   public void onDisable() {
      this.T3UQqHoQsO();
      super.onDisable();
   }

   @Environment(EnvType.CLIENT)
   public static enum SellState {
      IDLE,
      WAITING_AH_OPEN,
      READING_PRICES,
      NEXT_PAGE,
      SEND;
   }
}
