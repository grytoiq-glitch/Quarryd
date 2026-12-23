package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.api.settings.impl.StringSetting;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.notification.NotificationManager;

@ModuleInfo(
   name = "Auto Invest",
   desc = "Автоматический инвестиции в клан по бинду или авто-порогу",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class AutoInvest extends Module {
   public final ModeSetting mode = new ModeSetting(this, "Режим", "Бинд", "Авто");
   public final BindSetting investKey = new BindSetting(this, "Клавиша инвеста", -1).setVisible(() -> this.mode.is("Бинд"));
   public final SliderSetting bindPercent = new SliderSetting(this, "% от баланса (Бинд)", 50.0F, 1.0F, 100.0F, 1.0F).setVisible(() -> this.mode.is("Бинд"));
   public final StringSetting triggerAmount = new StringSetting(this, "Триггер монет", "10000000").setVisible(() -> this.mode.is("Авто"));
   public final SliderSetting autoPercent = new SliderSetting(this, "% от баланса (Авто)", 50.0F, 1.0F, 100.0F, 1.0F).setVisible(() -> this.mode.is("Авто"));
   public int cooldownTicks = 0;

   @EventHandler
   public void onKey(EventKey e) {
      if (mc.player != null && e.getKey() != -1) {
         if (this.mode.is("Бинд")) {
            if (e.getKey() == this.investKey.get()) {
               int balance = this.aebLIFI();
               if (balance <= 0) {
                  this.phFTSHnf("§cНе удалось определить баланс!");
                  return;
               }

               int amount = (int)(balance * (this.bindPercent.getValue() / 100.0F));
               if (amount <= 0) {
                  this.phFTSHnf("§cСумма инвеста = 0!");
                  return;
               }

               mc.player.networkHandler.sendChatCommand("clan invest " + amount);
               this.phFTSHnf("§aИнвестировано §f" + amount + " §aмонет (" + this.bindPercent.getValue().intValue() + "% от " + balance + ")");
            }
         }
      }
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         if (this.mode.is("Авто")) {
            if (this.cooldownTicks > 0) {
               this.cooldownTicks--;
            } else {
               int balance = this.aebLIFI();
               if (balance > 0) {
                  int trigger;
                  try {
                     String tv = this.triggerAmount.getValue().trim();
                     trigger = tv.isEmpty() ? 0 : Integer.parseInt(tv);
                  } catch (NumberFormatException var5) {
                     return;
                  }

                  if (balance >= trigger) {
                     int amount = (int)(balance * (this.autoPercent.getValue() / 100.0F));
                     if (amount > 0) {
                        mc.player.networkHandler.sendChatCommand("clan invest " + amount);
                        this.phFTSHnf("§aАвто-инвест: §f" + amount + " §aмонет (" + this.autoPercent.getValue().intValue() + "% от " + balance + ")");
                        this.cooldownTicks = 100;
                     }
                  }
               }
            }
         }
      }
   }

   public int aebLIFI() {
      if (mc.world != null && mc.player != null) {
         Scoreboard scoreboard = mc.world.getScoreboard();
         ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
         if (objective == null) {
            return -1;
         } else {
            for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
               String line = Team.decorateName(scoreboard.getScoreHolderTeam(entry.owner()), entry.name()).getString();
               int balance = this.hGwUKr(line);
               if (balance > 0) {
                  return balance;
               }
            }

            return -1;
         }
      } else {
         return -1;
      }
   }

   public int hGwUKr(String line) {
      if (line == null) {
         return -1;
      } else {
         String text = line.replaceAll("§.", "").replaceAll("[\\u00A7].", "").toLowerCase();
         if (!text.contains("монет") && !text.contains("баланс")) {
            return -1;
         } else {
            String digits = text.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
               return -1;
            } else {
               try {
                  return Integer.parseInt(digits);
               } catch (NumberFormatException var5) {
                  return -1;
               }
            }
         }
      }
   }

   public void phFTSHnf(String text) {
      ChatUtils.addChatMessage("§6[AutoInvest] " + text);
      NotificationManager.send(text, NotificationManager.Type.INFO);
   }

   @Override
   public void onDisable() {
      this.cooldownTicks = 0;
      super.onDisable();
   }
}
