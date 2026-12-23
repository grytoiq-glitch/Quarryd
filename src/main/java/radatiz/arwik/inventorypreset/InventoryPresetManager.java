package radatiz.arwik.inventorypreset;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.utils.math.ChatUtils;

@Environment(EnvType.CLIENT)
public final class InventoryPresetManager {
   public static final Path DIRECTORY = Path.of("C:/nightix/client1_21_11/inventory-presets");
   public static final Path CURRENT_FILE = DIRECTORY.resolve("current.txt");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public static final EquipmentSlot[] ARMOR = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   public static final Pattern DECORATIVE_BRACKETS = Pattern.compile("^\\s*[\\[({<【〖].*?[\\])}>】〗]\\s*");
   public static final Pattern EDGE_DECORATION = Pattern.compile("^[^\\p{L}\\p{N}]+|[^\\p{L}\\p{N}]+$");
   public final MinecraftClient mc = MinecraftClient.getInstance();
   public final Map<String, InventoryPreset> presets = new LinkedHashMap<>();
   public final ArrayDeque<InventoryPresetManager.ClickStep> clickSteps = new ArrayDeque<>();
   public final Random random = new Random();
   public String activeName;
   public boolean arranging;
   public int arrangeSyncId = -1;
   public int recoverySlot = -1;
   public int missingScroll;
   public int noMovePasses;
   public long nextClickAt;

   public void init() {
      this.V5jbsMpB();
      Client.eventHandler().subscribe(this);
   }

   public List<InventoryPreset> presets() {
      return this.presets.values().stream().sorted(Comparator.comparingLong(InventoryPreset::createdAt).reversed()).toList();
   }

   public Optional<InventoryPreset> activePreset() {
      return Optional.ofNullable(this.activeName == null ? null : this.presets.get(vWTW6Zx(this.activeName)));
   }

   public String activeName() {
      return this.activeName;
   }

   public boolean isArranging() {
      return this.arranging;
   }

   public int missingScroll(int total, int visible) {
      this.missingScroll = Math.max(0, Math.min(this.missingScroll, Math.max(0, total - visible)));
      return this.missingScroll;
   }

   public void scrollMissing(int direction, int total, int visible) {
      this.missingScroll = Math.max(0, Math.min(Math.max(0, total - visible), this.missingScroll + direction));
   }

   public InventoryPreset saveCurrent(String requestedName) {
      if (this.mc.player == null) {
         return null;
      } else {
         String name = tTsiiHk7lsPL(requestedName);
         if (name.isBlank()) {
            return null;
         } else {
            List<InventoryPreset.Entry> slots = new ArrayList<>(41);

            for (int i = 0; i < 36; i++) {
               slots.add(InventoryPreset.Entry.fromStack(this.mc.player.getInventory().getStack(i)));
            }

            for (EquipmentSlot equipmentSlot : ARMOR) {
               slots.add(InventoryPreset.Entry.fromStack(this.mc.player.getEquippedStack(equipmentSlot)));
            }

            slots.add(InventoryPreset.Entry.fromStack(this.mc.player.getOffHandStack()));
            InventoryPreset preset = new InventoryPreset(name, System.currentTimeMillis(), slots);
            this.presets.put(vWTW6Zx(name), preset);
            this.ph7aTsNVPIt(preset);
            return preset;
         }
      }
   }

   public void activate(InventoryPreset preset) {
      if (preset != null) {
         this.cancelArrange(false);
         this.activeName = preset.name();
         this.missingScroll = 0;
         this.pkIdAeh2X();
      }
   }

   public void deactivate() {
      this.cancelArrange(false);
      this.activeName = null;
      this.missingScroll = 0;
      this.pkIdAeh2X();
   }

   public void delete(InventoryPreset preset) {
      if (preset != null) {
         this.presets.remove(vWTW6Zx(preset.name()));
         if (this.activeName != null && this.activeName.equalsIgnoreCase(preset.name())) {
            this.deactivate();
         }

         try {
            Files.deleteIfExists(this.hDFrkRKBDnSB(preset.name()));
         } catch (IOException var3) {
            var3.printStackTrace();
         }
      }
   }

   public ItemStack currentStack(int logicalSlot) {
      if (this.mc.player == null) {
         return ItemStack.EMPTY;
      } else if (logicalSlot >= 0 && logicalSlot < 36) {
         return this.mc.player.getInventory().getStack(logicalSlot);
      } else if (logicalSlot >= 36 && logicalSlot < 40) {
         return this.mc.player.getEquippedStack(ARMOR[logicalSlot - 36]);
      } else {
         return logicalSlot == 40 ? this.mc.player.getOffHandStack() : ItemStack.EMPTY;
      }
   }

   public InventoryPresetManager.SlotState stateFor(int logicalSlot) {
      InventoryPreset preset = this.activePreset().orElse(null);
      if (preset == null) {
         return InventoryPresetManager.SlotState.NONE;
      } else {
         InventoryPreset.Entry expected = preset.slot(logicalSlot);
         if (expected.isEmpty()) {
            return InventoryPresetManager.SlotState.CORRECT;
         } else if (expected.matches(this.currentStack(logicalSlot))) {
            return InventoryPresetManager.SlotState.CORRECT;
         } else {
            return this.fMCQyNbKvUt(preset).containsKey(expected.matchKey())
               ? InventoryPresetManager.SlotState.MISSING
               : InventoryPresetManager.SlotState.WRONG_SLOT;
         }
      }
   }

   public Map<String, InventoryPresetManager.MissingItem> missingItems() {
      InventoryPreset preset = this.activePreset().orElse(null);
      if (preset == null) {
         return Map.of();
      } else {
         Map<String, Integer> counts = this.fMCQyNbKvUt(preset);
         Map<String, InventoryPresetManager.MissingItem> result = new LinkedHashMap<>();

         for (Entry<String, Integer> entry : counts.entrySet()) {
            InventoryPreset.Entry source = preset.slots()
               .stream()
               .filter(slot -> slot.matchKey().equals(entry.getKey()))
               .findFirst()
               .orElse(InventoryPreset.Entry.EMPTY);
            result.put(entry.getKey(), new InventoryPresetManager.MissingItem(source, entry.getValue()));
         }

         return result;
      }
   }

   public boolean isComplete() {
      InventoryPreset preset = this.activePreset().orElse(null);
      if (preset != null && this.mc.player != null) {
         for (int i = 0; i < 41; i++) {
            InventoryPreset.Entry expected = preset.slot(i);
            if (!expected.isEmpty() && !expected.matches(this.currentStack(i))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean startArrange() {
      if (this.activePreset().isEmpty() || this.mc.player == null || !(this.mc.currentScreen instanceof InventoryScreen)) {
         return false;
      } else if (!this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
         ChatUtils.addChatMessage("Сначала положите предмет с курсора в слот");
         return false;
      } else {
         this.clickSteps.clear();
         this.arranging = true;
         this.arrangeSyncId = this.mc.player.currentScreenHandler.syncId;
         this.recoverySlot = -1;
         this.noMovePasses = 0;
         this.nextClickAt = 0L;
         return true;
      }
   }

   public void cancelArrange(boolean notify) {
      if (this.arranging && notify) {
         ChatUtils.addChatMessage("Раскладка пресета остановлена");
      }

      this.HOzXbEhcLmA();
      this.arranging = false;
      this.clickSteps.clear();
      this.arrangeSyncId = -1;
      this.recoverySlot = -1;
      this.noMovePasses = 0;
      this.nextClickAt = 0L;
   }

   public void searchAuction(InventoryPresetManager.MissingItem missing) {
      if (this.mc.player != null && missing != null) {
         String query = cleanSearchName(missing.entry().displayName());
         if (query.isBlank()) {
            ItemStack fallback = missing.entry().toStack();
            query = fallback.isEmpty() ? missing.entry().itemId() : fallback.getName().getString();
         }

         query = cleanSearchName(query);
         if (!query.isBlank()) {
            this.mc.player.networkHandler.sendChatCommand("ah search " + query);
         }
      }
   }

   public static String cleanSearchName(String source) {
      if (source == null) {
         return "";
      } else {
         String value = Formatting.strip(source);
         if (value == null) {
            return "";
         } else {
            value = DECORATIVE_BRACKETS.matcher(value).replaceFirst("");
            value = value.replaceAll("\\s+", " ").trim();
            String[] words = value.split(" ");
            if (words.length >= 3 && words[0].equalsIgnoreCase(words[words.length - 1])) {
               value = String.join(" ", Arrays.copyOfRange(words, 1, words.length - 1));
            }

            value = EDGE_DECORATION.matcher(value.trim()).replaceAll("").trim();
            return value.replaceAll("\\s+", " ");
         }
      }
   }

   public static int logicalToScreenSlot(int logical) {
      if (logical >= 0 && logical < 9) {
         return 36 + logical;
      } else if (logical >= 9 && logical < 36) {
         return logical;
      } else if (logical >= 36 && logical < 40) {
         return 5 + (logical - 36);
      } else {
         return logical == 40 ? 45 : -1;
      }
   }

   public static int screenToLogicalSlot(int screenSlot) {
      if (screenSlot >= 36 && screenSlot <= 44) {
         return screenSlot - 36;
      } else if (screenSlot >= 9 && screenSlot <= 35) {
         return screenSlot;
      } else if (screenSlot >= 5 && screenSlot <= 8) {
         return 36 + (screenSlot - 5);
      } else {
         return screenSlot == 45 ? 40 : -1;
      }
   }

   @EventHandler
   public void onTick(EventTick event) {
      if (this.activePreset().isPresent()
         && !this.arranging
         && this.mc.player != null
         && this.mc.player.currentScreenHandler.getCursorStack().isEmpty()
         && this.isComplete()) {
         this.activeName = null;
         this.pkIdAeh2X();
      }

      if (this.arranging) {
         if (this.mc.player != null
            && this.mc.interactionManager != null
            && this.mc.currentScreen instanceof InventoryScreen
            && this.mc.player.currentScreenHandler.syncId == this.arrangeSyncId) {
            if (System.currentTimeMillis() >= this.nextClickAt) {
               if (this.clickSteps.isEmpty() && !this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                  if (!this.mZrg5uUo()) {
                     this.nextClickAt = System.currentTimeMillis() + 150L;
                  }
               } else if (!this.clickSteps.isEmpty() || this.KPLdQbXe()) {
                  InventoryPresetManager.ClickStep step = this.clickSteps.peekFirst();
                  if (step != null) {
                     if (step.slot() >= 0 && step.slot() < this.mc.player.currentScreenHandler.slots.size()) {
                        if (!step.IjvxMkUZfInp(
                           this.mc.player.currentScreenHandler.getCursorStack(),
                           this.mc.player.currentScreenHandler.getSlot(step.slot()).getStack(),
                           step.actionType() == SlotActionType.SWAP
                              ? this.mc.player.currentScreenHandler.getSlot(logicalToScreenSlot(step.button())).getStack()
                              : ItemStack.EMPTY
                        )) {
                           this.clickSteps.clear();
                           if (!this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                              this.mZrg5uUo();
                           }

                           this.nextClickAt = System.currentTimeMillis() + 150L;
                        } else {
                           this.clickSteps.pollFirst();
                           this.mc
                              .interactionManager
                              .clickSlot(this.mc.player.currentScreenHandler.syncId, step.slot(), step.button(), step.actionType(), this.mc.player);
                           this.noMovePasses = 0;
                           long baseDelay = step.actionType() != SlotActionType.SWAP && step.button() != 1 ? 65L : 35L;
                           this.nextClickAt = System.currentTimeMillis() + baseDelay + this.random.nextInt(31);
                           if (this.clickSteps.isEmpty() && this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
                              this.recoverySlot = -1;
                           }
                        }
                     } else {
                        this.clickSteps.clear();
                        this.nextClickAt = System.currentTimeMillis() + 150L;
                     }
                  }
               } else if (this.isComplete()) {
                  this.arranging = false;
                  ChatUtils.addChatMessage("Пресет полностью разложен");
                  this.deactivate();
               } else {
                  if (++this.noMovePasses >= 20) {
                     this.arranging = false;
                     ChatUtils.addChatMessage("Нет безопасного перемещения: проверьте количество предметов и свободный слот");
                  } else {
                     this.nextClickAt = System.currentTimeMillis() + 100L;
                  }
               }
            }
         } else {
            this.cancelArrange(true);
         }
      }
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.cancelArrange(false);
   }

   public boolean KPLdQbXe() {
      InventoryPreset preset = this.activePreset().orElse(null);
      if (preset == null) {
         return false;
      } else {
         for (int target = 36; target < 40; target++) {
            if (this.QSaebjTojQK(preset, target)) {
               return true;
            }
         }

         if (this.QSaebjTojQK(preset, 40)) {
            return true;
         } else {
            for (int targetx = 0; targetx < 9; targetx++) {
               if (this.QSaebjTojQK(preset, targetx)) {
                  return true;
               }
            }

            for (int targetxx = 9; targetxx < 36; targetxx++) {
               if (this.QSaebjTojQK(preset, targetxx)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public boolean QSaebjTojQK(InventoryPreset preset, int target) {
      InventoryPreset.Entry wanted = preset.slot(target);
      ItemStack targetStack = this.currentStack(target);
      return !wanted.isEmpty() && !wanted.matches(targetStack) && this.jZYFEhRA5w4(preset, wanted, target, targetStack);
   }

   public boolean jZYFEhRA5w4(InventoryPreset preset, InventoryPreset.Entry wanted, int target, ItemStack targetStack) {
      int targetScreen = logicalToScreenSlot(target);
      if (targetScreen < 0) {
         return false;
      } else if (wanted.sameItem(targetStack)) {
         int source = this.xYBS2zK(preset, wanted, target, false);
         if (source < 0) {
            return false;
         } else {
            ItemStack sourceStack = this.currentStack(source);
            int sourceScreen = logicalToScreenSlot(source);
            if (sourceScreen < 0) {
               return false;
            } else if (!ItemStack.areItemsAndComponentsEqual(sourceStack, targetStack)) {
               return this.dTppcBVpLC(source, target, sourceStack, targetStack);
            } else {
               int needed = wanted.count() - targetStack.getCount();
               if (sourceStack.getCount() > needed) {
                  return this.j2Hag7n(sourceScreen, targetScreen, sourceStack, targetStack, needed);
               } else {
                  this.recoverySlot = sourceScreen;
                  InventoryPresetManager.StackSnapshot sourceSnapshot = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(sourceStack);
                  InventoryPresetManager.StackSnapshot targetSnapshot = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(targetStack);
                  this.LXdTgnspf(sourceScreen, InventoryPresetManager.StackSnapshot.EMPTY, sourceSnapshot);
                  this.LXdTgnspf(targetScreen, sourceSnapshot, targetSnapshot);
                  int remainder = Math.max(0, sourceStack.getCount() + targetStack.getCount() - targetStack.getMaxCount());
                  if (remainder > 0) {
                     this.LXdTgnspf(sourceScreen, sourceSnapshot.AzEmKb(remainder), InventoryPresetManager.StackSnapshot.EMPTY);
                  }

                  return true;
               }
            }
         }
      } else {
         int source = this.xYBS2zK(preset, wanted, target, true);
         if (source < 0) {
            source = this.xYBS2zK(preset, wanted, target, false);
         }

         if (source < 0) {
            return false;
         } else {
            int sourceScreen = logicalToScreenSlot(source);
            if (sourceScreen < 0) {
               return false;
            } else {
               ItemStack sourceStack = this.currentStack(source);
               return targetStack.isEmpty() && sourceStack.getCount() > wanted.count()
                  ? this.j2Hag7n(sourceScreen, targetScreen, sourceStack, targetStack, wanted.count())
                  : this.dTppcBVpLC(source, target, sourceStack, targetStack);
            }
         }
      }
   }

   public boolean dTppcBVpLC(int source, int target, ItemStack sourceStack, ItemStack targetStack) {
      int sourceScreen = logicalToScreenSlot(source);
      int targetScreen = logicalToScreenSlot(target);
      if (sourceScreen >= 0 && targetScreen >= 0) {
         this.recoverySlot = -1;
         InventoryPresetManager.StackSnapshot sourceSnapshot = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(sourceStack);
         InventoryPresetManager.StackSnapshot targetSnapshot = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(targetStack);
         if (target >= 0 && target < 9) {
            this.XwqvcQLQTpm(sourceScreen, target, sourceSnapshot, targetSnapshot);
            return true;
         } else if (source >= 0 && source < 9) {
            this.XwqvcQLQTpm(targetScreen, source, targetSnapshot, sourceSnapshot);
            return true;
         } else {
            int buffer = this.mwSGTGnNBo();
            if (buffer < 0) {
               return false;
            } else {
               int bufferScreen = logicalToScreenSlot(buffer);
               InventoryPresetManager.StackSnapshot bufferSnapshot = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(this.currentStack(buffer));
               this.XwqvcQLQTpm(sourceScreen, buffer, sourceSnapshot, bufferSnapshot);
               this.XwqvcQLQTpm(targetScreen, buffer, targetSnapshot, sourceSnapshot);
               this.XwqvcQLQTpm(sourceScreen, buffer, bufferSnapshot, targetSnapshot);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public int mwSGTGnNBo() {
      for (int logical = 0; logical < 9; logical++) {
         if (this.currentStack(logical).isEmpty()) {
            return logical;
         }
      }

      return 0;
   }

   public boolean j2Hag7n(int sourceScreen, int targetScreen, ItemStack sourceStack, ItemStack targetStack, int amount) {
      if (amount > 0 && !sourceStack.isEmpty() && sourceStack.getCount() > amount) {
         if (!targetStack.isEmpty() && !ItemStack.areItemsAndComponentsEqual(sourceStack, targetStack)) {
            return false;
         } else if (targetStack.getCount() + amount > sourceStack.getMaxCount()) {
            return false;
         } else {
            this.recoverySlot = sourceScreen;
            InventoryPresetManager.StackSnapshot source = InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(sourceStack);
            this.LXdTgnspf(sourceScreen, InventoryPresetManager.StackSnapshot.EMPTY, source);

            for (int moved = 0; moved < amount; moved++) {
               InventoryPresetManager.StackSnapshot cursorBefore = source.AzEmKb(sourceStack.getCount() - moved);
               int targetCount = targetStack.getCount() + moved;
               InventoryPresetManager.StackSnapshot targetBefore = targetCount == 0 ? InventoryPresetManager.StackSnapshot.EMPTY : source.AzEmKb(targetCount);
               this.O1RiNh9(targetScreen, 1, cursorBefore, targetBefore);
            }

            int remainder = sourceStack.getCount() - amount;
            if (remainder > 0) {
               this.LXdTgnspf(sourceScreen, source.AzEmKb(remainder), InventoryPresetManager.StackSnapshot.EMPTY);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   public int xYBS2zK(InventoryPreset preset, InventoryPreset.Entry wanted, int target, boolean requireEnoughCount) {
      for (int logical = 0; logical < 41; logical++) {
         if (logical != target) {
            ItemStack stack = this.currentStack(logical);
            if (wanted.sameItem(stack) && (!requireEnoughCount || stack.getCount() >= wanted.count())) {
               InventoryPreset.Entry expectedHere = preset.slot(logical);
               if (expectedHere.isEmpty() || !expectedHere.matches(stack)) {
                  return logical;
               }
            }
         }
      }

      return -1;
   }

   public void LXdTgnspf(int slot, InventoryPresetManager.StackSnapshot expectedCursor, InventoryPresetManager.StackSnapshot expectedSlot) {
      this.O1RiNh9(slot, 0, expectedCursor, expectedSlot);
   }

   public void O1RiNh9(int slot, int button, InventoryPresetManager.StackSnapshot expectedCursor, InventoryPresetManager.StackSnapshot expectedSlot) {
      this.clickSteps
         .add(
            new InventoryPresetManager.ClickStep(slot, button, SlotActionType.PICKUP, expectedCursor, expectedSlot, InventoryPresetManager.StackSnapshot.EMPTY)
         );
   }

   public void XwqvcQLQTpm(int slot, int hotbarSlot, InventoryPresetManager.StackSnapshot expectedSlot, InventoryPresetManager.StackSnapshot expectedHotbar) {
      this.clickSteps
         .add(
            new InventoryPresetManager.ClickStep(
               slot, hotbarSlot, SlotActionType.SWAP, InventoryPresetManager.StackSnapshot.EMPTY, expectedSlot, expectedHotbar
            )
         );
   }

   public void HOzXbEhcLmA() {
      if (this.mc.player != null
         && this.mc.interactionManager != null
         && this.mc.currentScreen instanceof InventoryScreen
         && !this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
         int destination = this.XPcENbM(this.mc.player.currentScreenHandler.getCursorStack());
         if (destination >= 0) {
            this.mc.interactionManager.clickSlot(this.mc.player.currentScreenHandler.syncId, destination, 0, SlotActionType.PICKUP, this.mc.player);
         }
      }
   }

   public boolean mZrg5uUo() {
      if (this.mc.player != null && !this.mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
         ItemStack cursor = this.mc.player.currentScreenHandler.getCursorStack();
         int destination = this.XPcENbM(cursor);
         if (destination < 0) {
            return false;
         } else {
            this.clickSteps
               .add(
                  new InventoryPresetManager.ClickStep(
                     destination,
                     0,
                     SlotActionType.PICKUP,
                     InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(cursor),
                     InventoryPresetManager.StackSnapshot.aIgmtUrqZ8(this.mc.player.currentScreenHandler.getSlot(destination).getStack()),
                     InventoryPresetManager.StackSnapshot.EMPTY
                  )
               );
            this.recoverySlot = -1;
            return true;
         }
      } else {
         return true;
      }
   }

   public int XPcENbM(ItemStack cursor) {
      if (this.recoverySlot >= 0 && this.recoverySlot < this.mc.player.currentScreenHandler.slots.size() && this.RMK3FcDieM0t(this.recoverySlot, cursor)) {
         return this.recoverySlot;
      } else {
         for (int logical = 0; logical < 36; logical++) {
            int screenSlot = logicalToScreenSlot(logical);
            if (this.RMK3FcDieM0t(screenSlot, cursor)) {
               return screenSlot;
            }
         }

         int offhand = logicalToScreenSlot(40);
         return this.RMK3FcDieM0t(offhand, cursor) ? offhand : -1;
      }
   }

   public boolean RMK3FcDieM0t(int screenSlot, ItemStack cursor) {
      if (screenSlot >= 0 && screenSlot < this.mc.player.currentScreenHandler.slots.size()) {
         Slot slot = this.mc.player.currentScreenHandler.getSlot(screenSlot);
         if (!slot.canInsert(cursor)) {
            return false;
         } else {
            ItemStack existing = slot.getStack();
            return existing.isEmpty()
               || ItemStack.areItemsAndComponentsEqual(existing, cursor) && existing.getCount() + cursor.getCount() <= existing.getMaxCount();
         }
      } else {
         return false;
      }
   }

   public Map<String, Integer> fMCQyNbKvUt(InventoryPreset preset) {
      Map<String, Integer> required = new LinkedHashMap<>();
      Map<String, Integer> available = new HashMap<>();
      List<InventoryPreset.Entry> variants = new ArrayList<>();

      for (InventoryPreset.Entry entry : preset.slots()) {
         if (!entry.isEmpty()) {
            required.merge(entry.matchKey(), entry.count(), Integer::sum);
            if (variants.stream().noneMatch(existing -> existing.matchKey().equals(entry.matchKey()))) {
               variants.add(entry);
            }
         }
      }

      for (int i = 0; i < 41; i++) {
         ItemStack stack = this.currentStack(i);
         if (!stack.isEmpty()) {
            variants.stream()
               .filter(variant -> variant.sameItem(stack))
               .findFirst()
               .ifPresent(variant -> available.merge(variant.matchKey(), stack.getCount(), Integer::sum));
         }
      }

      if (this.mc.player != null) {
         ItemStack cursor = this.mc.player.currentScreenHandler.getCursorStack();
         if (!cursor.isEmpty()) {
            variants.stream()
               .filter(variant -> variant.sameItem(cursor))
               .findFirst()
               .ifPresent(variant -> available.merge(variant.matchKey(), cursor.getCount(), Integer::sum));
         }
      }

      Map<String, Integer> missing = new LinkedHashMap<>();

      for (Entry<String, Integer> entryx : required.entrySet()) {
         int deficit = entryx.getValue() - available.getOrDefault(entryx.getKey(), 0);
         if (deficit > 0) {
            missing.put(entryx.getKey(), deficit);
         }
      }

      return missing;
   }

   public void V5jbsMpB() {
      this.presets.clear();

      try {
         Files.createDirectories(DIRECTORY);

         try (Stream<Path> files = Files.list(DIRECTORY)) {
            files.filter(path -> path.getFileName().toString().endsWith(".json")).forEach(this::nDm0JRo);
         }

         if (Files.exists(CURRENT_FILE)) {
            String selected = Files.readString(CURRENT_FILE, StandardCharsets.UTF_8).trim();
            if (this.presets.containsKey(vWTW6Zx(selected))) {
               this.activeName = this.presets.get(vWTW6Zx(selected)).name();
            }
         }
      } catch (IOException var6) {
         var6.printStackTrace();
      }
   }

   public void nDm0JRo(Path path) {
      try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
         JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
         String name = root.has("name") ? root.get("name").getAsString() : path.getFileName().toString();
         long created = root.has("createdAt") ? root.get("createdAt").getAsLong() : 0L;
         List<InventoryPreset.Entry> slots = new ArrayList<>();
         JsonArray array = root.getAsJsonArray("slots");
         if (array != null) {
            for (JsonElement element : array) {
               JsonObject object = element.getAsJsonObject();
               String item = object.has("item") ? object.get("item").getAsString() : "";
               int count = object.has("count") ? object.get("count").getAsInt() : 0;
               String displayName = object.has("displayName") ? object.get("displayName").getAsString() : "";
               String potionSignature = object.has("potionSignature") ? object.get("potionSignature").getAsString() : "";
               if (potionSignature.isBlank() && InventoryPreset.Entry.canHavePotionContents(item) && !displayName.isBlank()) {
                  potionSignature = "legacy-name:" + displayName;
               }

               String potionData = object.has("potionData") ? object.get("potionData").toString() : "";
               Identifier id = Identifier.tryParse(item);
               slots.add(
                  id != null && Registries.ITEM.containsId(id)
                     ? new InventoryPreset.Entry(item, count, displayName, potionSignature, potionData)
                     : InventoryPreset.Entry.EMPTY
               );
            }
         }

         InventoryPreset preset = new InventoryPreset(name, created, slots);
         this.presets.put(vWTW6Zx(name), preset);
      } catch (Exception var20) {
         var20.printStackTrace();
      }
   }

   public void ph7aTsNVPIt(InventoryPreset preset) {
      JsonObject root = new JsonObject();
      root.addProperty("name", preset.name());
      root.addProperty("createdAt", preset.createdAt());
      JsonArray slots = new JsonArray();

      for (InventoryPreset.Entry entry : preset.slots()) {
         JsonObject object = new JsonObject();
         object.addProperty("item", entry.itemId());
         object.addProperty("count", entry.count());
         if (!entry.displayName().isBlank()) {
            object.addProperty("displayName", entry.displayName());
         }

         if (!entry.potionSignature().isBlank()) {
            object.addProperty("potionSignature", entry.potionSignature());
         }

         if (!entry.potionData().isBlank()) {
            object.add("potionData", JsonParser.parseString(entry.potionData()));
         }

         slots.add(object);
      }

      root.add("slots", slots);

      try {
         Files.createDirectories(DIRECTORY);

         try (Writer writer = Files.newBufferedWriter(
               this.hDFrkRKBDnSB(preset.name()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING
            )) {
            GSON.toJson(root, writer);
         }
      } catch (IOException var9) {
         var9.printStackTrace();
      }
   }

   public void pkIdAeh2X() {
      try {
         Files.createDirectories(DIRECTORY);
         Files.writeString(
            CURRENT_FILE,
            this.activeName == null ? "" : this.activeName,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
         );
      } catch (IOException var2) {
         var2.printStackTrace();
      }
   }

   public Path hDFrkRKBDnSB(String name) {
      return DIRECTORY.resolve(tTsiiHk7lsPL(name).toLowerCase(Locale.ROOT).replace(' ', '_') + ".json");
   }

   public static String tTsiiHk7lsPL(String value) {
      if (value == null) {
         return "";
      } else {
         String result = value.replaceAll("[\\\\/:*?\"<>|]", "").replaceAll("\\s+", " ").trim();
         return result.length() > 32 ? result.substring(0, 32).trim() : result;
      }
   }

   public static String vWTW6Zx(String name) {
      return name == null ? "" : name.toLowerCase(Locale.ROOT);
   }

   @Environment(EnvType.CLIENT)
   public record ClickStep(
      int slot,
      int button,
      SlotActionType actionType,
      InventoryPresetManager.StackSnapshot expectedCursor,
      InventoryPresetManager.StackSnapshot expectedSlot,
      InventoryPresetManager.StackSnapshot expectedHotbar
   ) {

      public boolean IjvxMkUZfInp(ItemStack cursor, ItemStack slotStack, ItemStack hotbarStack) {
         return this.expectedCursor.bMdPBZDmbTP(cursor)
            && this.expectedSlot.bMdPBZDmbTP(slotStack)
            && (this.actionType != SlotActionType.SWAP || this.expectedHotbar.bMdPBZDmbTP(hotbarStack));
      }
   }

   @Environment(EnvType.CLIENT)
   public record MissingItem(InventoryPreset.Entry entry, int count) {

      public ItemStack stack() {
         return this.entry.toStack();
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum SlotState {
      NONE,
      CORRECT,
      WRONG_SLOT,
      MISSING;
   }

   @Environment(EnvType.CLIENT)
   public record StackSnapshot(String itemId, int count, String components, boolean empty) {
      public static final InventoryPresetManager.StackSnapshot EMPTY = new InventoryPresetManager.StackSnapshot("", 0, "", true);

      public static InventoryPresetManager.StackSnapshot aIgmtUrqZ8(ItemStack stack) {
         return stack != null && !stack.isEmpty()
            ? new InventoryPresetManager.StackSnapshot(
               Registries.ITEM.getId(stack.getItem()).toString(), stack.getCount(), stack.getComponents().toString(), false
            )
            : EMPTY;
      }

      public InventoryPresetManager.StackSnapshot AzEmKb(int newCount) {
         return !this.empty && newCount > 0 ? new InventoryPresetManager.StackSnapshot(this.itemId, newCount, this.components, false) : EMPTY;
      }

      public boolean bMdPBZDmbTP(ItemStack stack) {
         if (this.empty) {
            return stack == null || stack.isEmpty();
         } else {
            return stack != null && !stack.isEmpty() && stack.getCount() == this.count
               ? this.itemId.equals(Registries.ITEM.getId(stack.getItem()).toString()) && this.components.equals(stack.getComponents().toString())
               : false;
         }
      }
   }
}
