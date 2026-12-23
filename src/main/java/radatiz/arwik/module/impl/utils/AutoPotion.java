package radatiz.arwik.module.impl.utils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Hand;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.other.TimerUtil;

@ModuleInfo(
   name = "Auto Potion",
   desc = "Смотрит вниз и кидает все нужные зелья сразу (Сила, Скорость, Огнестойкость), когда эффекта нет",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoPotion extends Module {
   public final MultiBooleanSetting potions = new MultiBooleanSetting(
      this, "Зелья", new BooleanSetting("Сила", true), new BooleanSetting("Скорость", true), new BooleanSetting("Огнестойкость", true)
   );
   public final SliderSetting delay = new SliderSetting(this, "Задержка", 500.0F, 100.0F, 2000.0F, 50.0F);
   public final TimerUtil throwCooldown = new TimerUtil();
   public int oldSlot = -1;

   @Override
   public void onDisable() {
      this.MvCbQl4e();
   }

   @EventHandler
   public void onUpdate(EventUpdate e) {
      if (mc.player != null && mc.world != null && mc.interactionManager != null && mc.player.networkHandler != null) {
         if (mc.currentScreen == null && !mc.player.isUsingItem()) {
            List<Integer> slots = this.tRvPTB7();
            if (slots.isEmpty()) {
               this.MvCbQl4e();
            } else {
               RotationProcess.update(new Rotation(mc.player.getYaw(), 90.0F), 180.0F, 180.0F, 2, 90);
               if (!(mc.player.getPitch() < 88.0F)) {
                  if (this.throwCooldown.isReached((long)this.delay.getValue().floatValue())) {
                     this.oldSlot = mc.player.getInventory().getSelectedSlot();

                     for (int slot : slots) {
                        mc.player.getInventory().setSelectedSlot(slot);
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(slot));
                        mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                        mc.player.swingHand(Hand.MAIN_HAND);
                     }

                     this.MvCbQl4e();
                     this.throwCooldown.reset();
                  }
               }
            }
         }
      }
   }

   public void MvCbQl4e() {
      if (this.oldSlot != -1 && mc.player != null) {
         mc.player.getInventory().setSelectedSlot(this.oldSlot);
         if (mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(this.oldSlot));
         }

         this.oldSlot = -1;
      }
   }

   public List<Integer> tRvPTB7() {
      List<Integer> slots = new ArrayList<>();
      Set<String> queued = new HashSet<>();

      for (int i = 0; i <= 8; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == Items.SPLASH_POTION) {
            List<String> eligible = this.FxW9lRc(stack);
            if (!eligible.isEmpty()) {
               boolean useful = false;

               for (String key : eligible) {
                  if (!queued.contains(key)) {
                     useful = true;
                     break;
                  }
               }

               if (useful) {
                  slots.add(i);
                  queued.addAll(eligible);
               }
            }
         }
      }

      return slots;
   }

   public List<String> FxW9lRc(ItemStack stack) {
      List<String> keys = new ArrayList<>();
      PotionContentsComponent contents = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
      if (contents == null) {
         return keys;
      } else {
         for (StatusEffectInstance instance : contents.getEffects()) {
            RegistryEntry<StatusEffect> type = instance.getEffectType();
            String key = this.MfHwdR(type);
            if (key != null && this.potions.getValue(key) && !mc.player.hasStatusEffect(type)) {
               keys.add(key);
            }
         }

         return keys;
      }
   }

   public String MfHwdR(RegistryEntry<StatusEffect> type) {
      if (type.value() == StatusEffects.STRENGTH.value()) {
         return "Сила";
      } else if (type.value() == StatusEffects.SPEED.value()) {
         return "Скорость";
      } else {
         return type.value() == StatusEffects.FIRE_RESISTANCE.value() ? "Огнестойкость" : null;
      }
   }
}
