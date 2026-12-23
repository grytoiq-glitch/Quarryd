package radatiz.arwik.module.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Anti Bot",
   desc = "Не дает Attack Aura ударить бота",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class AntiBot extends Module {
   public final List<PlayerEntity> bots = new ArrayList<>();

   public static AntiBot getInstance() {
      return Instance.get(AntiBot.class);
   }

   @EventHandler
   public void onTick(EventUpdate event) {
      this.rVVr3cafZs();
   }

   public void rVVr3cafZs() {
      if (mc.player != null && mc.world != null) {
         for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != null && player != mc.player) {
               boolean armorCheck = false;
               boolean enchantCheck = false;
               boolean armorDamagedCheck = false;
               boolean offHandCheck = player.getOffHandStack().getItem() == Items.AIR;
               boolean equipCheck = player.getEquippedStack(EquipmentSlot.FEET).getItem() == Items.LEATHER_BOOTS
                  || player.getEquippedStack(EquipmentSlot.FEET).getItem() == Items.IRON_BOOTS
                  || player.getEquippedStack(EquipmentSlot.LEGS).getItem() == Items.LEATHER_LEGGINGS
                  || player.getEquippedStack(EquipmentSlot.LEGS).getItem() == Items.IRON_LEGGINGS
                  || player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.LEATHER_CHESTPLATE
                  || player.getEquippedStack(EquipmentSlot.CHEST).getItem() == Items.IRON_CHESTPLATE
                  || player.getEquippedStack(EquipmentSlot.HEAD).getItem() == Items.LEATHER_HELMET
                  || player.getEquippedStack(EquipmentSlot.HEAD).getItem() == Items.IRON_HELMET;
               boolean mainHandCheck = player.getMainHandStack().getItem() != Items.AIR;
               boolean foodCheck = player.getHungerManager().getFoodLevel() == 20;

               for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
                  ItemStack armorPiece = player.getEquippedStack(slot);
                  if (!armorCheck && armorPiece.getItem() != Items.AIR) {
                     armorCheck = true;
                  }

                  if (!enchantCheck && armorPiece.isEnchantable()) {
                     enchantCheck = true;
                  }

                  if (!armorDamagedCheck && !armorPiece.isDamaged()) {
                     armorDamagedCheck = true;
                  }
               }

               if (!armorCheck || !enchantCheck || !armorDamagedCheck || !offHandCheck || !equipCheck || !mainHandCheck || !foodCheck) {
                  this.bots.remove(player);
               } else if (!this.bots.contains(player)) {
                  this.bots.add(player);
               }
            }
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.bots.clear();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.bots.clear();
   }

   public boolean isBot(Entity entity) {
      return entity instanceof PlayerEntity player && this.bots.contains(player);
   }

   public boolean isBot(LivingEntity entity) {
      return entity instanceof PlayerEntity player && this.bots.contains(player);
   }

   public boolean checkBot(Entity entity) {
      return this.isBot(entity);
   }
}
