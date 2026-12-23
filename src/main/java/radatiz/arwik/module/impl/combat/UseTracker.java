package radatiz.arwik.module.impl.combat;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.notification.NotificationManager;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.other.UseCooldowns;

@ModuleInfo(
   name = "Use Tracker",
   desc = "Кулдауны хилок цели и её баффы",
   category = Category.COMBAT
)
@Environment(EnvType.CLIENT)
public class UseTracker extends Module {
   public final MultiBooleanSetting items = new MultiBooleanSetting(
      this,
      "Предметы",
      new BooleanSetting(UseCooldowns.Item.NOTCH.label, true),
      new BooleanSetting(UseCooldowns.Item.GAPPLE.label, true),
      new BooleanSetting(UseCooldowns.Item.HEAL.label, true),
      new BooleanSetting(UseCooldowns.Item.NAUSEA.label, true),
      new BooleanSetting(UseCooldowns.Item.CHORUS.label, true),
      new BooleanSetting(UseCooldowns.Item.KELP.label, false),
      new BooleanSetting(UseCooldowns.Item.SCRAP.label, false)
   );
   public final MultiBooleanSetting buffs = new MultiBooleanSetting(
      this,
      "Баффы цели",
      new BooleanSetting(UseCooldowns.Buff.STRENGTH.label, true),
      new BooleanSetting(UseCooldowns.Buff.SPEED.label, true),
      new BooleanSetting(UseCooldowns.Buff.RESISTANCE.label, true),
      new BooleanSetting(UseCooldowns.Buff.REGENERATION.label, true),
      new BooleanSetting(UseCooldowns.Buff.FIRE_RESISTANCE.label, true),
      new BooleanSetting(UseCooldowns.Buff.ABSORPTION.label, true)
   );
   public final BooleanSetting notifications = new BooleanSetting(this, "Уведомления", true);
   public final SliderSetting forget = new SliderSetting(this, "Забывать цель, сек", 60.0F, 10.0F, 300.0F, 10.0F);
   public UUID target;
   public String targetName;
   public long lastAttack;
   public boolean wasNausea;

   public static UseTracker getInstance() {
      return Instance.get(UseTracker.class);
   }

   public UseTracker() {
      UseCooldowns.listen(this::bQiaZs6Mx8);
   }

   @Override
   public void onDisable() {
      this.target = null;
      this.targetName = null;
      this.lastAttack = 0L;
      this.wasNausea = false;
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.onDisable();
      UseCooldowns.clear();
   }

   @EventHandler
   public void onAttack(AttackEvent event) {
      if (event.getTarget() instanceof PlayerEntity player && player != mc.player) {
         this.target = player.getUuid();
         this.targetName = player.getName().getString();
         this.lastAttack = System.currentTimeMillis();
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      UseCooldowns.tick(event);
      if (mc.player != null && mc.world != null) {
         boolean nausea = mc.player.hasStatusEffect(StatusEffects.NAUSEA);
         if (nausea && !this.wasNausea && this.hasTarget()) {
            PlayerEntity player = this.getTargetPlayer();
            if (player != null) {
               UseCooldowns.trigger(player, UseCooldowns.Item.NAUSEA);
            }
         }

         this.wasNausea = nausea;
      }
   }

   public void bQiaZs6Mx8(PlayerEntity player, UseCooldowns.Item item) {
      if (this.isEnabled() && this.notifications.getValue()) {
         if (player.getUuid().equals(this.target)) {
            if (this.items.getValue(item.label)) {
               NotificationManager.send(player.getName().getString() + " — " + item.label, NotificationManager.Type.INFO, new ItemStack(item.icon));
            }
         }
      }
   }

   public boolean hasTarget() {
      return this.isEnabled() && this.target != null && System.currentTimeMillis() - this.lastAttack < (long)(this.forget.getValue() * 1000.0F);
   }

   public String getTargetName() {
      return this.targetName == null ? "" : this.targetName;
   }

   public UUID getTargetUuid() {
      return this.target;
   }

   public PlayerEntity getTargetPlayer() {
      return this.target != null && mc.world != null ? mc.world.getPlayerByUuid(this.target) : null;
   }

   public int remaining(UseCooldowns.Item item) {
      return !this.items.getValue(item.label) ? 0 : UseCooldowns.remaining(this.target, item);
   }
}
