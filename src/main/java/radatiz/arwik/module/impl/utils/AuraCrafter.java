package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.ingame.CraftingScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector2f;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.api.settings.impl.StringSetting;
import radatiz.arwik.module.impl.display.Hud;
import radatiz.arwik.module.impl.render.EntityEsp;
import radatiz.arwik.utils.aura.RayTraceUtil;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.math.ServerUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Aura Crafter",
   category = Category.OTHER,
   desc = "Крафт Божьей ауры, простая закупка и простая продажа по биндам."
)
@Environment(EnvType.CLIENT)
public class AuraCrafter extends Module {
   public static final String AURA_NAME = "Божья аура";
   public static final int TICK_DELAY = 6;
   public static final int JOIN_AH_DELAY = 200;
   public static final int NETHERITE_SWITCH_TICKS = 1800;
   public static final int AH_SEARCH_RETRY_TICKS = 100;
   public static final int AUTO_INVIS_CHECK_TICKS = 80;
   public static final int INVIS_DRINK_TIMEOUT_TICKS = 60;
   public static final int BALANCE_REFRESH_CALLS = 55;
   public static final int MAX_MILK_BUCKET_USES = 8;
   public static final int STORAGE_REOPEN_TIMEOUT_TICKS = 180;
   public static final int STORAGE_EMPTY_SETTLE_TICKS = 60;
   public static final int PLAYER_PAUSE_RETURN_TICKS = 6000;
   public static final String INVIS_SEARCH_QUERY = "инвиз";
   public static final double COW_INTERACT_RANGE = 4.5;
   public final BindSetting craftBind = new BindSetting(this, "Бинд крафта");
   public final BindSetting sellBind = new BindSetting(this, "Бинд продажи");
   public final BindSetting fullAutoBind = new BindSetting(this, "Бинд фулл авто");
   public final BindSetting buyNetheriteBind = new BindSetting(this, "Бинд незера");
   public final BindSetting buyDiamondsBind = new BindSetting(this, "Бинд алмазов");
   public final StringSetting buyItem = new StringSetting(this, "Что покупать", "Незеритовый слиток");
   public final StringSetting maxBuyPrice = new StringSetting(this, "Макс цена 1шт", "325000", true);
   public final StringSetting diamondStackPrice = new StringSetting(this, "Алмазы 64шт", "250000", true);
   public final StringSetting reserveMoney = new StringSetting(this, "Резерв денег", "3000000", true);
   public final StringSetting anarchyList = new StringSetting(this, "Анки закупа", "320,322,323");
   public final BooleanSetting clanInvest = new BooleanSetting(this, "Clan invest", false);
   public final StringSetting clanInvestAt = new StringSetting(this, "Invest порог", "10000000", true).setVisible(() -> this.clanInvest.getValue());
   public final StringSetting clanInvestAmount = new StringSetting(this, "Invest сумма", "1000000", true).setVisible(() -> this.clanInvest.getValue());
   public final BooleanSetting autoInvis = new BooleanSetting(this, "Авто инвиз", false);
   public final ModeSetting autoInvisType = new ModeSetting(this, "Тип инвиза", "3m", "8m", "8+").setVisible(() -> this.autoInvis.getValue());
   public final StringSetting sellItem = new StringSetting(this, "Что продавать", "Божья аура");
   public final StringSetting sellPrice = new StringSetting(this, "Цена продажи", "420000", true);
   public final BooleanSetting randomSellPrice = new BooleanSetting(this, "Рандом цены", false);
   public final StringSetting randomSellPriceRange = new StringSetting(this, "Разброс цены", "10000", true).setVisible(() -> this.randomSellPrice.getValue());
   public final BooleanSetting autoPausePlayers = new BooleanSetting(this, "Авто пауза игроки", true);
   public final SliderSetting autoPauseRange = new SliderSetting(this, "Радиус игроков", 64.0F, 8.0F, 128.0F, 1.0F)
      .setVisible(() -> this.autoPausePlayers.getValue());
   public final SliderSetting sellSlots = new SliderSetting(this, "Слотов AH", 5.0F, 1.0F, 50.0F, 1.0F);
   public final DragSetting infoDrag = new DragSetting(this, "Инфо панель", new Vector2f(8.0F, 145.0F));
   public AuraCrafter.Mode mode = AuraCrafter.Mode.IDLE;
   public int waitTicks;
   public int listed;
   public int sellAttemptsLeft;
   public int lastScreenSyncId = -1;
   public int noScreenTicks;
   public int fullSellTicks;
   public boolean fullAuto;
   public String activeBuyName;
   public long activeMaxUnitPrice = -1L;
   public Item activeBuyItem;
   public int activeBuyTarget;
   public int buySearchTicks;
   public int buyOpenTicks;
   public int ignoredSearchScreenSyncId = -1;
   public int balanceRefreshTicks;
   public long balance = -1L;
   public int homeAnarchy = -1;
   public int targetAnarchy = -1;
   public int autoPauseAnarchy = -1;
   public int playerPauseTicks;
   public int playerPauseReturnTicks;
   public boolean playerPauseReturning;
   public AuraCrafter.Mode resumeModeAfterPlayerPause = AuraCrafter.Mode.IDLE;
   public String playerPauseName;
   public String lastPlayerPauseName;
   public int anarchyIndex;
   public AuraCrafter.JoinAction joinAction = AuraCrafter.JoinAction.NONE;
   public boolean allowAwayAnarchy;
   public int antiAfkTicks;
   public String pendingCommand;
   public String lastCommand;
   public int antiAfkStage;
   public boolean buyConfirmClicked;
   public int buyConfirmHoldTicks;
   public long selectedBuyPrice;
   public boolean balanceReservedForConfirm;
   public boolean afkBlocked;
   public String lastProgressSignature = "";
   public int stuckTicks;
   public AuraCrafter.Mode timedMode = AuraCrafter.Mode.IDLE;
   public int stateTicks;
   public String buyRejectReason = "";
   public boolean resumeCraftAfterDiamondBuy;
   public long sessionStartMillis;
   public long sessionStartBalance = -1L;
   public long sessionSellEarned;
   public long sessionBuySpent;
   public long sessionClanInvested;
   public int investCooldownTicks;
   public boolean storageTookSellLot;
   public boolean checkedStorageForSell;
   public int emptyStorageChecks;
   public int storageTakeClicks;
   public boolean autoInvisWasEnabled;
   public int autoInvisAnarchy = -1;
   public int autoInvisCheckTicks;
   public AuraCrafter.Mode resumeModeAfterInvis = AuraCrafter.Mode.IDLE;
   public int resumeWaitAfterInvis;
   public int invisOpenTicks;
   public boolean invisConfirmClicked;
   public int invisConfirmHoldTicks;
   public boolean invisUseStarted;
   public int invisDrinkTicks;
   public int invisPreviousSlot = -1;
   public int humanMoveTicks;
   public int nextHumanMoveTicks;
   public int humanLookTicks;
   public int humanSneakTicks;
   public String delayedAhCommand;
   public int delayedAhTicks;
   public int inventoryActionTicks;
   public int tableAimTicks;
   public int cowAimTicks;

   @EventHandler
   public void onKey(EventKey event) {
      if (mc.player != null && event.getKey() != -1) {
         if (event.getKey() == this.craftBind.get()) {
            this.jcUWnJYUq();
         } else if (event.getKey() == this.sellBind.get()) {
            this.kba5bfb();
         } else if (event.getKey() == this.buyNetheriteBind.get()) {
            this.pSvFHnL();
         } else if (event.getKey() == this.buyDiamondsBind.get()) {
            this.HTfYSAjTy();
         } else if (event.getKey() == this.fullAutoBind.get()) {
            if (this.fullAuto) {
               this.qSoKGfr();
            } else {
               this.hzZNEKdgjEa();
            }
         }
      }
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player != null && mc.world != null && mc.interactionManager != null) {
         this.BVAATk();
         this.A4prpSp();
         this.KNgggpqoy();
         this.djGjNPLWf();
         if (!this.yMKmezuJw8D()) {
            if (!this.ZmrRFKPyho()) {
               if (!this.G6h1zA()) {
                  if (this.mode != AuraCrafter.Mode.IDLE) {
                     if (!this.JUupGKy()) {
                        this.RaR1TciH1();
                        if (this.fullAuto && this.homeAnarchy <= 0) {
                           this.homeAnarchy = this.fQ9TUDqpHC();
                        }

                        if (!this.fullAuto || !this.WyZcF6MrgLP()) {
                           if (this.waitTicks > 0) {
                              this.waitTicks--;
                           } else {
                              switch (this.mode) {
                                 case IDLE:
                                 default:
                                    break;
                                 case PLAYER_PAUSE:
                                    this.pvXIwncjp6hL();
                                    break;
                                 case AUTO_WAIT_JOIN:
                                    this.TPSqmD();
                                    break;
                                 case AUTO_WAIT_BUDGET:
                                    this.tFfEPy();
                                    break;
                                 case BUY_OPEN:
                                    this.tAesPxFLmd();
                                    break;
                                 case BUY_READ:
                                    this.BpgNPd();
                                    break;
                                 case BUY_CONFIRM:
                                    this.a4LTCve();
                                    break;
                                 case CRAFT:
                                    this.lYwYXh();
                                    break;
                                 case CRAFT_MILK:
                                    this.qOf1vpG();
                                    break;
                                 case CRAFT_OPEN_TABLE:
                                    this.yuVItlXL();
                                    break;
                                 case CRAFT_FILL:
                                    this.pxOBQZVR1();
                                    break;
                                 case INVIS_OPEN:
                                    this.xecwosaEh();
                                    break;
                                 case INVIS_READ:
                                    this.QvdAmd();
                                    break;
                                 case INVIS_CONFIRM:
                                    this.LSPwuNbO3n();
                                    break;
                                 case INVIS_DRINK:
                                    this.QA7MQ0MT();
                                    break;
                                 case SELL_PREPARE:
                                    this.ArJt8l();
                                    break;
                                 case SELL_SEND:
                                    this.nBvaRZ8bT();
                                    break;
                                 case STORAGE_OPEN:
                                    this.ZgQKPQ();
                                    break;
                                 case STORAGE_CLICK:
                                    this.nDRy2vzP4Y();
                                    break;
                                 case STORAGE_TAKE:
                                    this.AEoqWASU();
                                    break;
                                 case SELL:
                                    this.vaPgJldFU8Jv();
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventHandler
   public void onDisplay(EventDisplay event) {
      if (mc.player != null) {
         this.LY5MEIhd6E7(event);
      }
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (mc.player != null && !event.isSend()) {
         if (event.getPacket() instanceof GameMessageS2CPacket packet) {
            String var8 = packet.content().getString();
            String lower = this.PDCFbhCzX(var8);
            String target = this.PDCFbhCzX(this.sellItem.getValue());
            long money = this.dUxYdIC(var8);
            if ((lower.contains("ваш баланс") || lower.contains("баланс")) && money > 0L) {
               this.balance = money;
               this.balanceRefreshTicks = 0;
            }

            if ((lower.contains("успешно купили") || lower.contains("вы успешно купили")) && money > 0L && this.balance > 0L) {
               this.sessionBuySpent += money;
               if (!this.balanceReservedForConfirm) {
                  this.balance = Math.max(0L, this.balance - money);
               }

               this.balanceReservedForConfirm = false;
               this.balanceRefreshTicks = 0;
            }

            if (lower.contains("данная команда недоступна в режиме afk")) {
               this.afkBlocked = true;
               this.VGijcWpz3e(this.lastCommand);
            } else if ((lower.contains("хаб") || lower.contains("lobby")) && this.fullAuto) {
               this.Gf6wUthCJXyz();
            } else {
               if (this.balanceReservedForConfirm && this.eOHSLxAj84(lower)) {
                  this.A89PXMNkc();
                  this.WU2NbfCDsk("money");
               }

               if ((lower.contains("не хватает") || lower.contains("не хвататет")) && lower.contains("монет") && this.fullAuto) {
                  this.A89PXMNkc();
                  this.wiVoXUopqcdS();
               } else {
                  if ((lower.contains("у вас купили") || lower.contains("купили")) && lower.contains(target)) {
                     if (money > 0L) {
                        this.sessionSellEarned += money;
                        if (this.balance > 0L) {
                           this.balance += money;
                        } else {
                           this.balance = money;
                        }
                     }

                     if (this.fullAuto) {
                        this.zesxl7w1(false);
                     }

                     this.listed = Math.max(0, this.listed - 1);
                     this.fullSellTicks = 0;
                     if (this.mode == AuraCrafter.Mode.SELL || this.mode == AuraCrafter.Mode.SELL_PREPARE || this.mode == AuraCrafter.Mode.SELL_SEND) {
                        this.sellAttemptsLeft++;
                     }
                  }

                  if ((lower.contains("выставлен") || lower.contains("выставили")) && lower.contains(target)) {
                     this.listed++;
                  }

                  if (lower.contains("не удалось выставить") && lower.contains(target) && !this.Cmi9Dqez(lower)) {
                     this.listed = this.sellSlots.getValue().intValue();
                     this.aBbWy0();
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.WTGhHmsEQW();
      this.autoInvisWasEnabled = false;
      this.autoInvisAnarchy = -1;
      super.onDisable();
   }

   public void jcUWnJYUq() {
      this.WTGhHmsEQW();
      this.IsFiJlZlpG();
      this.mode = AuraCrafter.Mode.CRAFT;
      this.oAEGyneutk("§e[AuraCrafter] Крафт запущен.");
   }

   public void pSvFHnL() {
      if (!this.fullAuto && this.wxH7vgJ(Items.NETHERITE_INGOT)) {
         this.yTKzQV2gRm();
      } else {
         this.WTGhHmsEQW();
         this.IsFiJlZlpG();
         this.ozsS2BaoXQtN(this.buyItem.getValue().trim(), this.yr4frUNSQ(this.maxBuyPrice.getValue(), 325000L), Items.NETHERITE_INGOT, 0);
         this.oAEGyneutk("§e[AuraCrafter] Закуп незера до $" + this.maxBuyPrice.getValue());
      }
   }

   public void HTfYSAjTy() {
      if (!this.fullAuto && this.wxH7vgJ(Items.DIAMOND)) {
         this.yTKzQV2gRm();
      } else {
         this.WTGhHmsEQW();
         this.IsFiJlZlpG();
         long diamondUnit = Math.max(1L, this.yr4frUNSQ(this.diamondStackPrice.getValue(), 250000L) / 64L);
         this.ozsS2BaoXQtN("Алмаз", diamondUnit, Items.DIAMOND, 256);
         this.oAEGyneutk("§e[AuraCrafter] Закуп алмазов до $" + this.diamondStackPrice.getValue() + " за 64шт.");
      }
   }

   public boolean wxH7vgJ(Item item) {
      return (this.mode == AuraCrafter.Mode.BUY_OPEN || this.mode == AuraCrafter.Mode.BUY_READ || this.mode == AuraCrafter.Mode.BUY_CONFIRM)
         && this.activeBuyItem == item;
   }

   public void yTKzQV2gRm() {
      this.WTGhHmsEQW();
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
      }

      this.oAEGyneutk("§7[AuraCrafter] Закуп выключен.");
   }

   public void kba5bfb() {
      if (!this.fullAuto
         && (
            this.mode == AuraCrafter.Mode.SELL
               || this.mode == AuraCrafter.Mode.SELL_PREPARE
               || this.mode == AuraCrafter.Mode.SELL_SEND
               || this.mode == AuraCrafter.Mode.STORAGE_OPEN
               || this.mode == AuraCrafter.Mode.STORAGE_CLICK
               || this.mode == AuraCrafter.Mode.STORAGE_TAKE
         )) {
         this.WTGhHmsEQW();
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
         }

         this.oAEGyneutk("§7[AuraCrafter] Продажа выключена.");
      } else {
         this.WTGhHmsEQW();
         this.IsFiJlZlpG();
         this.mode = AuraCrafter.Mode.SELL;
         this.sellAttemptsLeft = this.sellSlots.getValue().intValue();
         this.oAEGyneutk("§e[AuraCrafter] Продажа: " + this.sellItem.getValue() + " по $" + this.sellPrice.getValue() + this.VEVcuO());
      }
   }

   public void hzZNEKdgjEa() {
      this.WTGhHmsEQW();
      this.fullAuto = true;
      this.homeAnarchy = this.fQ9TUDqpHC();
      this.balance = this.frQpcsrYiuL();
      this.IsFiJlZlpG();
      this.WU2NbfCDsk("money");
      this.oAEGyneutk("§e[AuraCrafter] Фулл авто: анка " + this.homeAnarchy + ", старт цикла.");
      this.AVeuYrY();
   }

   public void qSoKGfr() {
      this.WTGhHmsEQW();
      this.oAEGyneutk("§7[AuraCrafter] Фулл авто выключен.");
   }

   public void AVeuYrY() {
      if (this.fullAuto) {
         this.allowAwayAnarchy = false;
         this.resumeCraftAfterDiamondBuy = false;
         if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0) {
            if (this.hlM8rqxjg(Items.DIAMOND) < 4) {
               this.RpUe9Wr8tV();
            } else {
               this.nGDNiryg();
            }
         } else if (this.hlM8rqxjg(Items.DIAMOND) < 256) {
            long diamondUnit = Math.max(1L, this.yr4frUNSQ(this.diamondStackPrice.getValue(), 250000L) / 64L);
            this.ozsS2BaoXQtN("Алмаз", diamondUnit, Items.DIAMOND, 256);
         } else {
            this.A0jPSe8v();
         }
      }
   }

   public void A0jPSe8v() {
      this.resumeCraftAfterDiamondBuy = false;
      this.allowAwayAnarchy = true;
      if (this.fullAuto && !this.JrKzF0p(0L)) {
         this.QqcEMHFST2();
      } else {
         this.ozsS2BaoXQtN(this.buyItem.getValue().trim(), this.yr4frUNSQ(this.maxBuyPrice.getValue(), 325000L), Items.NETHERITE_INGOT, 0);
      }
   }

   public void RpUe9Wr8tV() {
      this.resumeCraftAfterDiamondBuy = true;
      this.allowAwayAnarchy = false;
      long diamondUnit = Math.max(1L, this.yr4frUNSQ(this.diamondStackPrice.getValue(), 250000L) / 64L);
      this.ozsS2BaoXQtN("Алмаз", diamondUnit, Items.DIAMOND, 256);
      this.oAEGyneutk("§e[AuraCrafter] Алмазы кончились, докупаю из резерва и вернусь к крафту.");
   }

   public boolean JrKzF0p(long nextPrice) {
      long currentBalance = this.faEXPq();
      if (currentBalance <= 0L) {
         return true;
      } else {
         long reserve = this.yr4frUNSQ(this.reserveMoney.getValue(), 3000000L);
         long needed = nextPrice > 0L ? nextPrice : Math.max(1L, this.yr4frUNSQ(this.maxBuyPrice.getValue(), 325000L));
         return currentBalance - needed >= reserve;
      }
   }

   public long faEXPq() {
      if (this.balance <= 0L) {
         long currentBalance = this.frQpcsrYiuL();
         if (currentBalance > 0L) {
            this.balance = currentBalance;
            this.balanceRefreshTicks = 0;
         }
      }

      return this.balance;
   }

   public void QqcEMHFST2() {
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
      }

      this.A89PXMNkc();
      this.activeBuyName = null;
      this.activeBuyItem = null;
      this.activeBuyTarget = 0;
      this.activeMaxUnitPrice = -1L;
      this.buySearchTicks = 0;
      this.buyOpenTicks = 0;
      this.allowAwayAnarchy = false;
      if (this.cXCh7fPGLLmY() <= 0 && this.listed <= 0) {
         if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0 && this.hlM8rqxjg(Items.DIAMOND) >= 4) {
            this.nGDNiryg();
         } else {
            this.mode = AuraCrafter.Mode.AUTO_WAIT_BUDGET;
            this.waitTicks = 40;
         }
      } else {
         this.mode = AuraCrafter.Mode.SELL;
         this.waitTicks = 6;
      }
   }

   public void ozsS2BaoXQtN(String name, long maxUnitPrice, Item item, int targetCount) {
      this.activeBuyName = name;
      this.activeMaxUnitPrice = maxUnitPrice;
      this.activeBuyItem = item;
      this.activeBuyTarget = targetCount;
      this.MRoXehLiSmU();
      this.buySearchTicks = 0;
      this.buyRejectReason = "";
      this.lastScreenSyncId = -1;
      this.noScreenTicks = 0;
      this.T7naeTfh();
      this.mode = AuraCrafter.Mode.BUY_OPEN;
      this.waitTicks = 20;
   }

   public void T7naeTfh() {
      this.MRoXehLiSmU();
      String name = this.activeBuyName == null ? this.buyItem.getValue().trim() : this.activeBuyName;
      this.OqusPywJ4YH();
      this.lastScreenSyncId = -1;
      this.noScreenTicks = 0;
      this.buyOpenTicks = 0;
      this.MEpzkeHyOFLU("ah search " + name);
   }

   public void MRoXehLiSmU() {
      if (this.activeBuyName != null) {
         String name = this.PDCFbhCzX(this.activeBuyName);
         boolean diamondSearch = name.contains("алмаз") || name.contains("diamond");
         if (diamondSearch) {
            this.activeBuyItem = Items.DIAMOND;
            if (this.activeBuyTarget <= 0) {
               this.activeBuyTarget = 256;
            }
         } else {
            if (this.activeBuyItem != Items.NETHERITE_INGOT || this.activeBuyTarget > 0) {
               this.activeBuyItem = Items.NETHERITE_INGOT;
               this.activeBuyTarget = 0;
               this.activeMaxUnitPrice = this.yr4frUNSQ(this.maxBuyPrice.getValue(), 325000L);
               this.buyRejectReason = "";
            }
         }
      }
   }

   public void OqusPywJ4YH() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         this.ignoredSearchScreenSyncId = ((GenericContainerScreenHandler)screen.getScreenHandler()).syncId;
         mc.player.closeHandledScreen();
      } else {
         this.ignoredSearchScreenSyncId = -1;
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
         }
      }
   }

   public boolean ADmxiNYMTx() {
      return this.ignoredSearchScreenSyncId != -1
         && mc.currentScreen instanceof GenericContainerScreen screen
         && ((GenericContainerScreenHandler)screen.getScreenHandler()).syncId == this.ignoredSearchScreenSyncId;
   }

   public boolean JUupGKy() {
      if (this.mode == AuraCrafter.Mode.INVIS_OPEN) {
         if (mc.currentScreen instanceof GenericContainerScreen) {
            if (this.ADmxiNYMTx()) {
               this.OqusPywJ4YH();
               this.waitTicks = 2;
               return true;
            } else {
               this.ignoredSearchScreenSyncId = -1;
               this.invisOpenTicks = 0;
               return false;
            }
         } else if (++this.invisOpenTicks < 100) {
            return false;
         } else {
            this.kTkidouZYIM5();
            this.waitTicks = 20;
            return true;
         }
      } else if (this.mode != AuraCrafter.Mode.BUY_OPEN) {
         return false;
      } else if (mc.currentScreen instanceof GenericContainerScreen) {
         if (this.ADmxiNYMTx()) {
            this.OqusPywJ4YH();
            this.waitTicks = 2;
            return true;
         } else {
            this.ignoredSearchScreenSyncId = -1;
            this.buyOpenTicks = 0;
            return false;
         }
      } else if (++this.buyOpenTicks < 100) {
         return false;
      } else if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && !this.JrKzF0p(0L)) {
         this.QqcEMHFST2();
         return true;
      } else {
         this.T7naeTfh();
         this.waitTicks = 20;
         return true;
      }
   }

   public void TPSqmD() {
      int current = this.fQ9TUDqpHC();
      if (this.targetAnarchy > 0 && current != this.targetAnarchy) {
         this.WU2NbfCDsk("an" + this.targetAnarchy);
         this.waitTicks = 200;
      } else if (this.joinAction == AuraCrafter.JoinAction.SEARCH) {
         this.targetAnarchy = -1;
         this.T7naeTfh();
         this.mode = AuraCrafter.Mode.BUY_OPEN;
         this.waitTicks = 20;
      } else if (this.joinAction == AuraCrafter.JoinAction.CRAFT) {
         this.targetAnarchy = -1;
         this.mode = AuraCrafter.Mode.CRAFT;
         this.waitTicks = 6;
      } else {
         this.mode = AuraCrafter.Mode.IDLE;
      }
   }

   public void tFfEPy() {
      if (!this.fullAuto) {
         this.mode = AuraCrafter.Mode.IDLE;
         this.waitTicks = 0;
      } else {
         this.allowAwayAnarchy = false;
         this.zesxl7w1(false);
         if (this.cXCh7fPGLLmY() > 0 || this.listed > 0) {
            this.mode = AuraCrafter.Mode.SELL;
            this.waitTicks = 6;
         } else if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0) {
            if (this.hlM8rqxjg(Items.DIAMOND) < 4) {
               this.RpUe9Wr8tV();
            } else {
               this.nGDNiryg();
            }
         } else if (this.hlM8rqxjg(Items.DIAMOND) < 256) {
            long diamondUnit = Math.max(1L, this.yr4frUNSQ(this.diamondStackPrice.getValue(), 250000L) / 64L);
            this.ozsS2BaoXQtN("Алмаз", diamondUnit, Items.DIAMOND, 256);
         } else if (this.JrKzF0p(0L)) {
            this.A0jPSe8v();
         } else {
            this.waitTicks = 40;
         }
      }
   }

   public void tAesPxFLmd() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         if (this.ADmxiNYMTx()) {
            this.OqusPywJ4YH();
            this.waitTicks = 2;
         } else {
            this.ignoredSearchScreenSyncId = -1;
            this.lastScreenSyncId = ((GenericContainerScreenHandler)screen.getScreenHandler()).syncId;
            this.noScreenTicks = 0;
            this.mode = AuraCrafter.Mode.BUY_READ;
            this.waitTicks = 6;
         }
      } else {
         this.noScreenTicks++;
         if (this.lastScreenSyncId == -1 && this.noScreenTicks > 17) {
            this.T7naeTfh();
            this.waitTicks = 20;
         } else if (this.lastScreenSyncId != -1 && this.noScreenTicks > 20) {
            if (this.fullAuto) {
               this.wiVoXUopqcdS();
            } else {
               this.CYunMKqKIJw("§7[AuraCrafter] Закуп остановлен: AH закрыт.");
            }
         } else {
            this.waitTicks = 6;
         }
      }
   }

   public void BpgNPd() {
      this.MRoXehLiSmU();
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         if (this.lastScreenSyncId != -1 && var4.syncId != this.lastScreenSyncId) {
            this.lastScreenSyncId = var4.syncId;
         }

         if (this.yY1ceruRW(screen, var4)) {
            this.mode = AuraCrafter.Mode.BUY_CONFIRM;
            this.waitTicks = 6;
         } else if (this.activeBuyItem != null && this.activeBuyTarget > 0 && this.hlM8rqxjg(this.activeBuyItem) >= this.activeBuyTarget) {
            this.wiVoXUopqcdS();
         } else {
            if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT) {
               this.zesxl7w1(false);
               if (!this.JrKzF0p(0L)) {
                  if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0) {
                     this.wiVoXUopqcdS();
                  } else {
                     this.QqcEMHFST2();
                  }

                  return;
               }
            }

            if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && this.balance <= 0L && this.balance <= 0L) {
               this.WU2NbfCDsk("money");
               this.waitTicks = 20;
            } else {
               int slot = this.L4ODPwL(var4);
               if (slot == -1) {
                  if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && "резерв".equals(this.buyRejectReason)) {
                     if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0) {
                        this.wiVoXUopqcdS();
                     } else {
                        this.QqcEMHFST2();
                     }
                  } else if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && (this.buySearchTicks += 10) >= 1800) {
                     this.FuNnX1PNO();
                  } else {
                     this.mzGCxwvhOIs(var4);
                     this.waitTicks = 10;
                  }
               } else if (!this.fullAuto
                  || this.activeBuyItem != Items.NETHERITE_INGOT
                  || this.balance <= 0L
                  || this.balance - this.selectedBuyPrice >= this.yr4frUNSQ(this.reserveMoney.getValue(), 3000000L)) {
                  this.eduikR(var4.syncId, slot, 0, SlotActionType.QUICK_MOVE);
                  this.mode = AuraCrafter.Mode.BUY_CONFIRM;
                  this.waitTicks = 10;
               } else if (this.hlM8rqxjg(Items.NETHERITE_INGOT) > 0) {
                  this.wiVoXUopqcdS();
               } else {
                  this.QqcEMHFST2();
               }
            }
         }
      } else {
         if (this.fullAuto) {
            this.wiVoXUopqcdS();
         } else {
            this.CYunMKqKIJw("§7[AuraCrafter] Закуп остановлен: AH закрыт.");
         }
      }
   }

   public void a4LTCve() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         if (!this.yY1ceruRW(screen, var4)) {
            this.A89PXMNkc();
            this.buyConfirmClicked = false;
            this.buyConfirmHoldTicks = 0;
            this.mode = AuraCrafter.Mode.BUY_READ;
            this.waitTicks = 10;
         } else if (this.buyConfirmClicked) {
            if (++this.buyConfirmHoldTicks < 20) {
               this.waitTicks = 2;
            } else {
               this.A89PXMNkc();
               this.buyConfirmClicked = false;
               this.buyConfirmHoldTicks = 0;
               this.mode = AuraCrafter.Mode.BUY_READ;
               this.waitTicks = 10;
            }
         } else {
            int confirm = this.Lz9FAyefIxHA(var4);
            if (confirm >= 0) {
               this.eduikR(var4.syncId, confirm, 0, SlotActionType.PICKUP);
               if (this.balance > 0L && this.selectedBuyPrice > 0L) {
                  this.balance = Math.max(0L, this.balance - this.selectedBuyPrice);
                  this.balanceReservedForConfirm = true;
               }

               this.buyConfirmClicked = true;
               this.buyConfirmHoldTicks = 0;
               this.waitTicks = 10;
            } else {
               this.mode = AuraCrafter.Mode.BUY_CONFIRM;
               this.waitTicks = 6;
            }
         }
      } else {
         this.A89PXMNkc();
         this.buyConfirmClicked = false;
         this.buyConfirmHoldTicks = 0;
         this.mode = AuraCrafter.Mode.BUY_OPEN;
         this.waitTicks = 6;
      }
   }

   public void lYwYXh() {
      if (this.hlM8rqxjg(Items.NETHERITE_INGOT) <= 0) {
         if (this.fullAuto) {
            this.Y0kuVz();
         } else {
            this.CYunMKqKIJw("§a[AuraCrafter] Крафт закончен: незеритовые слитки закончились.");
         }
      } else if (this.hlM8rqxjg(Items.DIAMOND) < 4) {
         if (this.fullAuto) {
            this.RpUe9Wr8tV();
         } else {
            this.CYunMKqKIJw("§c[AuraCrafter] Нет алмазов для следующей Божки.");
         }
      } else if (this.hlM8rqxjg(Items.MILK_BUCKET) < this.sfIgViBBazq()) {
         if (this.hlM8rqxjg(Items.BUCKET) <= 0) {
            this.CYunMKqKIJw("§c[AuraCrafter] Нет молока и пустых ведер.");
         } else {
            this.mode = AuraCrafter.Mode.CRAFT_MILK;
            this.waitTicks = 6;
         }
      } else {
         this.mode = mc.currentScreen instanceof CraftingScreen ? AuraCrafter.Mode.CRAFT_FILL : AuraCrafter.Mode.CRAFT_OPEN_TABLE;
         this.waitTicks = 6;
      }
   }

   public void qOf1vpG() {
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
         this.waitTicks = 1;
      } else if (this.hlM8rqxjg(Items.MILK_BUCKET) < this.sfIgViBBazq() && this.hlM8rqxjg(Items.BUCKET) > 0) {
         int bucketSlot = this.wSZqegY(Items.BUCKET);
         if (bucketSlot == -1) {
            this.mode = AuraCrafter.Mode.CRAFT;
            this.waitTicks = 6;
         } else {
            CowEntity cow = this.Hi9gduHYQO();
            if (cow == null) {
               this.cowAimTicks = 0;
               if (this.fullAuto) {
                  this.waitTicks = 40;
               } else {
                  this.CYunMKqKIJw("§c[AuraCrafter] Коровы рядом нет.");
               }
            } else {
               this.SSy46g3a(cow);
               if (this.cowAimTicks++ < 1) {
                  this.waitTicks = 1;
               } else if (!RayTraceUtil.rayTraceEntity(MathHelper.wrapDegrees(mc.player.getYaw()), mc.player.getPitch(), 4.5, cow)) {
                  this.waitTicks = 1;
               } else {
                  this.kvpFLRlPpG(bucketSlot, 0);
                  mc.player.getInventory().setSelectedSlot(0);
                  mc.interactionManager.interactEntity(mc.player, cow, Hand.MAIN_HAND);
                  this.cowAimTicks = 0;
                  this.waitTicks = 1;
               }
            }
         }
      } else {
         this.mode = AuraCrafter.Mode.CRAFT;
         this.waitTicks = 6;
      }
   }

   public void yuVItlXL() {
      if (mc.currentScreen instanceof CraftingScreen) {
         this.mode = AuraCrafter.Mode.CRAFT_FILL;
         this.tableAimTicks = 0;
         this.waitTicks = this.GcNw33lop(1, 3);
      } else {
         BlockHitResult hit = mc.crosshairTarget instanceof BlockHitResult blockHit
               && mc.world.getBlockState(blockHit.getBlockPos()).isOf(Blocks.CRAFTING_TABLE)
            ? blockHit
            : null;
         BlockPos table = hit != null ? hit.getBlockPos() : this.ENtOrsU3();
         if (table == null) {
            this.tableAimTicks = 0;
            if (this.fullAuto) {
               this.waitTicks = this.GcNw33lop(8, 16);
            } else {
               this.CYunMKqKIJw("§c[AuraCrafter] Наведись на верстак.");
            }
         } else {
            this.edQEaCGtxF(table);
            if (hit == null && this.tableAimTicks++ < this.GcNw33lop(1, 2)) {
               this.waitTicks = 1;
            } else {
               if (hit == null) {
                  Vec3d hitVec = new Vec3d(table.getX() + 0.5, table.getY() + 1.0, table.getZ() + 0.5);
                  hit = new BlockHitResult(hitVec, Direction.UP, table, false);
               }

               mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
               this.tableAimTicks = 0;
               this.waitTicks = this.GcNw33lop(2, 4);
            }
         }
      }
   }

   public void pxOBQZVR1() {
      if (!(mc.currentScreen instanceof CraftingScreen && mc.player.currentScreenHandler instanceof CraftingScreenHandler handler)) {
         this.mode = AuraCrafter.Mode.CRAFT_OPEN_TABLE;
         this.waitTicks = 6;
      } else if (this.h2IjzxcXzR(handler)) {
         this.eduikR(handler.syncId, 0, 0, SlotActionType.QUICK_MOVE);
         this.waitTicks = this.GcNw33lop(1, 3);
         this.mode = AuraCrafter.Mode.CRAFT;
      } else if (!this.Ll5bRcJ(handler)) {
         this.gD5CtY4GDm(handler);
         this.mode = AuraCrafter.Mode.CRAFT;
         this.waitTicks = this.GcNw33lop(2, 4);
      } else {
         this.waitTicks = 1;
      }
   }

   public boolean G6h1zA() {
      this.RLsWePSG();
      if (this.wKCNV0hvo()) {
         return false;
      } else if (this.autoInvis.getValue() && !this.GSmJxPmsLVDP()) {
         if (++this.autoInvisCheckTicks < 80) {
            return false;
         } else {
            this.autoInvisCheckTicks = 0;
            if (!this.SAx4tE()) {
               return false;
            } else {
               this.cIswopnpI();
               if (this.ke512j() >= 0) {
                  this.mode = AuraCrafter.Mode.INVIS_DRINK;
                  this.waitTicks = 0;
               } else {
                  this.kTkidouZYIM5();
                  this.mode = AuraCrafter.Mode.INVIS_OPEN;
                  this.waitTicks = 20;
               }

               return true;
            }
         }
      } else {
         this.autoInvisCheckTicks = 0;
         return false;
      }
   }

   public boolean yMKmezuJw8D() {
      if (this.mode == AuraCrafter.Mode.PLAYER_PAUSE) {
         this.pvXIwncjp6hL();
         return true;
      } else if (this.autoPausePlayers.getValue() && this.mode != AuraCrafter.Mode.IDLE && this.autoPauseAnarchy > 0) {
         if (this.fQ9TUDqpHC() != this.autoPauseAnarchy) {
            return false;
         } else {
            PlayerEntity player = this.yju6CJVRH();
            if (player == null) {
               return false;
            } else {
               String name = player.getName().getString();
               if (this.lastPlayerPauseName != null && this.lastPlayerPauseName.equalsIgnoreCase(name)) {
                  if (mc.currentScreen != null) {
                     mc.player.closeHandledScreen();
                  }

                  this.BVrpuMNmP();
                  this.pCXJZvoKQi();
                  this.MGzaktF();
                  this.WU2NbfCDsk("hub");
                  this.oAEGyneutk("Â§c[AuraCrafter] Ð˜Ð³Ñ€Ð¾Ðº " + name + " Ñ\u0081Ð½Ð¾Ð²Ð° Ñ€Ñ\u008fÐ´Ð¾Ð¼, Ð²Ñ‹Ñ…Ð¾Ð¶Ñƒ Ð¸ Ð²Ñ‹ÐºÐ»ÑŽÑ‡Ð°ÑŽÑ\u0081ÑŒ.");
                  this.setEnabled(false);
                  return true;
               } else {
                  if (mc.currentScreen != null) {
                     mc.player.closeHandledScreen();
                  }

                  this.BVrpuMNmP();
                  this.pCXJZvoKQi();
                  this.MGzaktF();
                  this.A89PXMNkc();
                  this.resumeModeAfterPlayerPause = this.mode;
                  this.playerPauseName = name;
                  this.lastPlayerPauseName = name;
                  this.playerPauseTicks = 0;
                  this.playerPauseReturnTicks = 0;
                  this.playerPauseReturning = false;
                  this.WU2NbfCDsk("hub");
                  this.mode = AuraCrafter.Mode.PLAYER_PAUSE;
                  this.waitTicks = 0;
                  this.oAEGyneutk("Â§e[AuraCrafter] Ð˜Ð³Ñ€Ð¾Ðº " + name + " Ñ€Ñ\u008fÐ´Ð¾Ð¼, Ð¿Ð°ÑƒÐ·Ð° 5 Ð¼Ð¸Ð½ÑƒÑ‚.");
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   public void pvXIwncjp6hL() {
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
      }

      if (!this.playerPauseReturning) {
         if (++this.playerPauseTicks >= 6000) {
            if (this.autoPauseAnarchy > 0) {
               this.WU2NbfCDsk("an" + this.autoPauseAnarchy);
            }

            this.playerPauseReturning = true;
            this.playerPauseReturnTicks = 0;
         }
      } else if (++this.playerPauseReturnTicks >= 200) {
         this.KUS8uqv();
      }
   }

   public void KUS8uqv() {
      AuraCrafter.Mode resume = this.resumeModeAfterPlayerPause == null ? AuraCrafter.Mode.CRAFT : this.resumeModeAfterPlayerPause;
      this.playerPauseName = null;
      this.playerPauseTicks = 0;
      this.playerPauseReturnTicks = 0;
      this.playerPauseReturning = false;
      this.resumeModeAfterPlayerPause = AuraCrafter.Mode.IDLE;
      this.noScreenTicks = 0;
      this.stateTicks = 0;
      this.lastProgressSignature = "";
      this.stuckTicks = 0;
      switch (resume) {
         case BUY_OPEN:
         case BUY_READ:
         case BUY_CONFIRM:
            if (this.activeBuyName == null && this.activeBuyItem == null) {
               this.mode = AuraCrafter.Mode.CRAFT;
               this.waitTicks = 6;
            } else {
               if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && !this.JrKzF0p(0L)) {
                  this.QqcEMHFST2();
                  return;
               }

               this.T7naeTfh();
               this.mode = AuraCrafter.Mode.BUY_OPEN;
               this.waitTicks = 20;
            }
            break;
         case CRAFT:
         case CRAFT_MILK:
         case CRAFT_OPEN_TABLE:
         case CRAFT_FILL:
            this.mode = AuraCrafter.Mode.CRAFT;
            this.waitTicks = 6;
            break;
         case INVIS_OPEN:
         case INVIS_READ:
         case INVIS_CONFIRM:
         case INVIS_DRINK:
         default:
            this.mode = AuraCrafter.Mode.CRAFT;
            this.waitTicks = 6;
            break;
         case SELL_PREPARE:
         case SELL_SEND:
         case SELL:
            this.mode = AuraCrafter.Mode.SELL;
            this.waitTicks = 6;
            break;
         case STORAGE_OPEN:
         case STORAGE_CLICK:
         case STORAGE_TAKE:
            this.aBbWy0();
      }

      this.oAEGyneutk("Â§a[AuraCrafter] ÐŸÐ°ÑƒÐ·Ð° Ð·Ð°ÐºÐ¾Ð½Ñ‡Ð¸Ð»Ð°Ñ\u0081ÑŒ, Ð²ÐµÑ€Ð½ÑƒÐ»Ñ\u0081Ñ\u008f Ð½Ð° Ð°Ð½ÐºÑƒ " + this.autoPauseAnarchy + ".");
   }

   public PlayerEntity yju6CJVRH() {
      EntityEsp esp = EntityEsp.get();
      if (esp != null && esp.isEnabled() && esp.player.getValue()) {
         if (mc.world != null && mc.player != null) {
            double maxDistance = this.autoPauseRange.getValue().doubleValue();
            double maxSq = maxDistance * maxDistance;
            PlayerEntity best = null;
            double bestDistance = maxSq;

            for (PlayerEntity player : mc.world.getPlayers()) {
               if (player != mc.player) {
                  String name = player.getName().getString();
                  if (name != null
                     && !name.isEmpty()
                     && (player.getCustomName() == null || !player.getCustomName().getString().startsWith("Ghost_"))
                     && !Client.get().friendManager().isFriend(name)
                     && (!esp.ignoreNaked.getValue() || EntityEsp.hasArmor(player))) {
                     double distance = player.squaredDistanceTo(mc.player);
                     if (distance <= bestDistance) {
                        bestDistance = distance;
                        best = player;
                     }
                  }
               }
            }

            return best;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public void RLsWePSG() {
      if (!this.autoInvis.getValue()) {
         this.autoInvisWasEnabled = false;
         this.autoInvisAnarchy = -1;
      } else {
         if (!this.autoInvisWasEnabled) {
            this.autoInvisWasEnabled = true;
            this.autoInvisAnarchy = this.fQ9TUDqpHC();
         }

         if (this.autoInvisAnarchy <= 0) {
            this.autoInvisAnarchy = this.fQ9TUDqpHC();
         }
      }
   }

   public boolean SAx4tE() {
      if (this.pendingCommand != null || mc.player.isUsingItem()) {
         return false;
      } else if (!this.allowAwayAnarchy
         && this.targetAnarchy <= 0
         && this.mode != AuraCrafter.Mode.AUTO_WAIT_JOIN
         && this.mode != AuraCrafter.Mode.AUTO_WAIT_BUDGET) {
         int current = this.fQ9TUDqpHC();
         return this.autoInvisAnarchy > 0 && current == this.autoInvisAnarchy;
      } else {
         return false;
      }
   }

   public void cIswopnpI() {
      this.resumeModeAfterInvis = this.mode;
      this.resumeWaitAfterInvis = this.waitTicks;
      this.A89PXMNkc();
      this.invisOpenTicks = 0;
      this.invisConfirmClicked = false;
      this.invisConfirmHoldTicks = 0;
      this.invisUseStarted = false;
      this.invisDrinkTicks = 0;
      this.invisPreviousSlot = -1;
      this.lastProgressSignature = "";
      this.stuckTicks = 0;
      if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
      }

      this.buyConfirmClicked = false;
      this.buyConfirmHoldTicks = 0;
   }

   public void kTkidouZYIM5() {
      this.OqusPywJ4YH();
      this.noScreenTicks = 0;
      this.invisOpenTicks = 0;
      this.MEpzkeHyOFLU("ah search инвиз");
   }

   public void xecwosaEh() {
      if (mc.currentScreen instanceof GenericContainerScreen) {
         if (this.ADmxiNYMTx()) {
            this.OqusPywJ4YH();
            this.waitTicks = 2;
         } else {
            this.ignoredSearchScreenSyncId = -1;
            this.noScreenTicks = 0;
            this.invisOpenTicks = 0;
            this.mode = AuraCrafter.Mode.INVIS_READ;
            this.waitTicks = 6;
         }
      } else if (++this.noScreenTicks > 17) {
         this.kTkidouZYIM5();
         this.waitTicks = 20;
      } else {
         this.waitTicks = 6;
      }
   }

   public void QvdAmd() {
      if (this.ke512j() >= 0) {
         this.mode = AuraCrafter.Mode.INVIS_DRINK;
         this.waitTicks = 0;
      } else if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         if (this.yY1ceruRW(screen, var4)) {
            this.mode = AuraCrafter.Mode.INVIS_CONFIRM;
            this.waitTicks = 6;
         } else {
            int slot = this.ZBZCyYzA88(var4);
            if (slot == -1) {
               this.mzGCxwvhOIs(var4);
               this.waitTicks = 10;
            } else {
               this.eduikR(var4.syncId, slot, 0, SlotActionType.QUICK_MOVE);
               this.mode = AuraCrafter.Mode.INVIS_CONFIRM;
               this.waitTicks = 10;
            }
         }
      } else {
         this.mode = AuraCrafter.Mode.INVIS_OPEN;
         this.waitTicks = 6;
      }
   }

   public void LSPwuNbO3n() {
      if (this.ke512j() >= 0) {
         this.mode = AuraCrafter.Mode.INVIS_DRINK;
         this.waitTicks = 0;
      } else if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         if (!this.yY1ceruRW(screen, var4)) {
            this.invisConfirmClicked = false;
            this.invisConfirmHoldTicks = 0;
            this.mode = AuraCrafter.Mode.INVIS_READ;
            this.waitTicks = 10;
         } else if (this.invisConfirmClicked) {
            if (++this.invisConfirmHoldTicks < 20) {
               this.waitTicks = 2;
            } else {
               this.invisConfirmClicked = false;
               this.invisConfirmHoldTicks = 0;
               this.mode = AuraCrafter.Mode.INVIS_DRINK;
               this.waitTicks = 4;
            }
         } else {
            int confirm = this.Lz9FAyefIxHA(var4);
            if (confirm >= 0) {
               this.eduikR(var4.syncId, confirm, 0, SlotActionType.PICKUP);
               this.invisConfirmClicked = true;
               this.invisConfirmHoldTicks = 0;
               this.waitTicks = 10;
            } else {
               this.waitTicks = 6;
            }
         }
      } else {
         this.mode = AuraCrafter.Mode.INVIS_DRINK;
         this.waitTicks = 4;
      }
   }

   public void QA7MQ0MT() {
      if (this.GSmJxPmsLVDP()) {
         this.owedNK();
      } else if (mc.currentScreen != null) {
         mc.player.closeHandledScreen();
         this.waitTicks = 2;
      } else {
         int potionSlot = this.ke512j();
         if (!this.invisUseStarted) {
            if (potionSlot == -1) {
               if (++this.invisDrinkTicks > 40) {
                  this.kTkidouZYIM5();
                  this.mode = AuraCrafter.Mode.INVIS_OPEN;
                  this.waitTicks = 20;
               } else {
                  this.waitTicks = 2;
               }
            } else {
               this.invisPreviousSlot = mc.player.getInventory().getSelectedSlot();
               int hotbarSlot = this.nuWxmBavW(potionSlot);
               if (hotbarSlot < 0) {
                  this.waitTicks = 5;
               } else {
                  mc.player.getInventory().setSelectedSlot(hotbarSlot);
                  mc.options.useKey.setPressed(true);
                  mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
                  this.invisUseStarted = true;
                  this.invisDrinkTicks = 0;
                  this.waitTicks = 1;
               }
            }
         } else {
            mc.options.useKey.setPressed(true);
            if (++this.invisDrinkTicks <= 60) {
               this.waitTicks = 1;
            } else {
               this.BVrpuMNmP();
               this.invisUseStarted = false;
               this.invisDrinkTicks = 0;
               if (this.ke512j() == -1) {
                  this.kTkidouZYIM5();
                  this.mode = AuraCrafter.Mode.INVIS_OPEN;
                  this.waitTicks = 20;
               } else {
                  this.waitTicks = 4;
               }
            }
         }
      }
   }

   public void vaPgJldFU8Jv() {
      if (this.listed >= this.sellSlots.getValue().intValue()) {
         if (++this.fullSellTicks >= 34) {
            this.aBbWy0();
         } else {
            this.waitTicks = 2;
         }
      } else {
         this.fullSellTicks = 0;
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
            this.waitTicks = 6;
         } else {
            this.mode = AuraCrafter.Mode.SELL_PREPARE;
         }
      }
   }

   public void ArJt8l() {
      if (!this.EmQQPwSFVo()) {
         if (this.fullAuto) {
            this.AVeuYrY();
         } else {
            if (this.checkedStorageForSell && !this.storageTookSellLot && this.listed <= 0) {
               this.emptyStorageChecks++;
               if (this.emptyStorageChecks >= 3) {
                  this.CYunMKqKIJw("§a[AuraCrafter] Продажа выключена: хранилище пустое 3 раза.");
                  return;
               }
            }

            this.aBbWy0();
         }
      } else {
         this.checkedStorageForSell = false;
         this.emptyStorageChecks = 0;
         mc.player.getInventory().setSelectedSlot(0);
         this.mode = AuraCrafter.Mode.SELL_SEND;
         this.waitTicks = this.GcNw33lop(2, 7);
      }
   }

   public void nBvaRZ8bT() {
      mc.player.getInventory().setSelectedSlot(0);
      ItemStack hand = mc.player.getMainHandStack();
      if (this.wQXEys(hand) && hand.getCount() == 1) {
         this.WU2NbfCDsk("ah sell " + this.BkudPQ0());
         this.mode = AuraCrafter.Mode.SELL;
         this.waitTicks = this.GcNw33lop(8, 18);
      } else {
         this.mode = AuraCrafter.Mode.SELL_PREPARE;
         this.waitTicks = 3;
      }
   }

   public void LY5MEIhd6E7(EventDisplay event) {
      int diamonds = this.hlM8rqxjg(Items.DIAMOND);
      int netherite = this.hlM8rqxjg(Items.NETHERITE_INGOT);
      int milk = this.hlM8rqxjg(Items.MILK_BUCKET);
      int buckets = this.hlM8rqxjg(Items.BUCKET);
      int possibleCrafts = Math.min(netherite, diamonds / 4);
      int milkTarget = this.sfIgViBBazq();
      int slotsMax = this.sellSlots.getValue().intValue();
      String[] left = new String[]{
         "Режим", "Авто", "Анка", "Баланс", "Крафтов", "Алмазы", "Незер", "Молоко", "Пустые", "Закуп", "Резерв", "Клан", "Фильтр", "Продажа", "Лоты"
      };
      String[] right = new String[]{
         this.aNtBBHKanpJQ(),
         this.fullAuto ? "ON" : "OFF",
         (this.homeAnarchy > 0 ? String.valueOf(this.homeAnarchy) : "?") + (this.targetAnarchy > 0 ? " -> " + this.targetAnarchy : ""),
         this.balance > 0L ? "$" + this.lezyUMRzFu(this.balance) : "?",
         this.lezyUMRzFu(possibleCrafts),
         this.lezyUMRzFu(diamonds),
         this.lezyUMRzFu(netherite),
         this.lezyUMRzFu(milk) + "/" + this.lezyUMRzFu(milkTarget),
         this.lezyUMRzFu(buckets),
         (this.activeBuyName == null ? this.buyItem.getValue() : this.activeBuyName)
            + " <= $"
            + this.lezyUMRzFu(this.activeMaxUnitPrice > 0L ? this.activeMaxUnitPrice : this.yr4frUNSQ(this.maxBuyPrice.getValue(), 0L)),
         "$" + this.lezyUMRzFu(this.yr4frUNSQ(this.reserveMoney.getValue(), 0L)),
         this.clanInvest.getValue()
            ? this.lezyUMRzFu(this.yr4frUNSQ(this.clanInvestAmount.getValue(), 0L))
               + " от "
               + this.lezyUMRzFu(this.yr4frUNSQ(this.clanInvestAt.getValue(), 0L))
            : "OFF",
         this.buyRejectReason.isEmpty() ? "ok" : this.buyRejectReason,
         this.sellItem.getValue() + " $" + this.lezyUMRzFu(this.yr4frUNSQ(this.sellPrice.getValue(), 0L)) + this.VEVcuO(),
         this.listed + "/" + slotsMax
      };
      String[] statLeft = new String[]{"Время", "Заработал", "Продажи", "В клан", "Вёдра"};
      String[] statRight = new String[]{
         this.UdgZ4uMjy(),
         this.GYu09Mq(this.Ay2OWZj()),
         "$" + this.lezyUMRzFu(this.sessionSellEarned),
         "$" + this.lezyUMRzFu(this.sessionClanInvested),
         milkTarget + "/8"
      };
      float width = 130.0F;

      for (int i = 0; i < statLeft.length; i++) {
         width = Math.max(width, 16.0F + Fonts.sf_medium.getWidth(statLeft[i], 5.0F) + Fonts.sf_medium.getWidth(statRight[i], 5.0F) + 16.0F);
      }

      for (int i = 0; i < left.length; i++) {
         width = Math.max(width, 16.0F + Fonts.sf_medium.getWidth(left[i], 5.0F) + Fonts.sf_medium.getWidth(right[i], 5.0F) + 16.0F);
      }

      float rowH = 8.0F;
      float height = 24.0F + (left.length + statLeft.length) * rowH;
      float x = this.infoDrag.position.x;
      float y = this.infoDrag.position.y;
      this.infoDrag.size.set(width, height);
      if (Hud.getAlpha() != 1.0F) {
         RenderUtil.Blur.glass(x, y, width, height, 1.0F, 7.0F, ColorUtil.getRectColor(Hud.getAlpha()), 15.0F, 1.0F, 1.0F, 3.0F);
      }

      String state = this.mode == AuraCrafter.Mode.IDLE ? "IDLE" : "ACTIVE";
      float stateW = Fonts.sf_medium.getWidth(state, 6.5F);
      Fonts.sf_medium.draw("Aura Crafter", x + 6.5F, y + 7.0F, 6.5F, ColorUtil.getColor(255));
      Fonts.sf_medium
         .draw(
            state,
            x + width - 6.5F - stateW,
            y + 7.0F,
            6.5F,
            this.mode == AuraCrafter.Mode.IDLE ? ColorUtil.getColor(170) : ColorUtil.getColor(85, 255, 119, 1.0F)
         );
      float sy = y + 18.0F;

      for (int i = 0; i < statLeft.length; i++) {
         float rowY = sy + i * rowH;
         Fonts.sf_medium.draw(statLeft[i], x + 6.5F, rowY + 2.0F, 6.0F, this.qMLuvBM(statLeft[i]));
         Fonts.sf_medium
            .draw(statRight[i], x + width - 6.5F - Fonts.sf_medium.getWidth(statRight[i], 6.0F), rowY + 2.0F, 6.0F, this.HGNUZLss(statLeft[i], statRight[i]));
      }

      sy += statLeft.length * rowH;

      for (int i = 0; i < left.length; i++) {
         float rowY = sy + i * rowH;
         int leftColor = i == 0 ? ColorUtil.getClientColor(255) : ColorUtil.getColor(180);
         int rightColor = i == 1 && this.fullAuto ? ColorUtil.getColor(85, 255, 119, 1.0F) : ColorUtil.getColor(220);
         Fonts.sf_medium.draw(left[i], x + 6.5F, rowY + 2.0F, 6.0F, leftColor);
         Fonts.sf_medium.draw(right[i], x + width - 6.5F - Fonts.sf_medium.getWidth(right[i], 6.0F), rowY + 2.0F, 6.0F, rightColor);
      }
   }

   public void gfQByWubFQx7(float x, float y, float w, float h, int value, int max, int color) {
      float fill = Math.max(0.0F, Math.min(w, w * ((float)value / max)));
      RenderUtil.Render2D.rect(x, y, w, h, ColorUtil.getColor(0, 0.18F), 2.0F);
      RenderUtil.Render2D.rect(x, y, fill, h, color, 2.0F);
      RenderUtil.Render2D.outline(x, y, w, h, 0.5F, ColorUtil.getColor(255, 0.08F), 2.0F);
   }

   public int qMLuvBM(String label) {
      if ("Время".equals(label)) {
         return ColorUtil.getColor(135, 214, 255, 1.0F);
      } else if ("Заработал".equals(label)) {
         return ColorUtil.getColor(159, 238, 188, 1.0F);
      } else {
         return "В клан".equals(label) ? ColorUtil.getColor(255, 220, 132, 1.0F) : ColorUtil.getColor(205);
      }
   }

   public int HGNUZLss(String label, String value) {
      if ("Заработал".equals(label)) {
         return value.startsWith("-") ? ColorUtil.getColor(255, 120, 120, 1.0F) : ColorUtil.getColor(105, 255, 156, 1.0F);
      } else if ("Время".equals(label)) {
         return ColorUtil.getColor(150, 225, 255, 1.0F);
      } else if ("В клан".equals(label)) {
         return ColorUtil.getColor(255, 229, 148, 1.0F);
      } else {
         return "Вёдра".equals(label) ? ColorUtil.getColor(172, 210, 255, 1.0F) : ColorUtil.getColor(230);
      }
   }

   public void aBbWy0() {
      if (this.listed <= 0 && this.cXCh7fPGLLmY() <= 0) {
         this.storageTookSellLot = false;
         this.checkedStorageForSell = true;
         this.storageTakeClicks = 0;
         if (this.fullAuto) {
            this.AVeuYrY();
         } else {
            this.CYunMKqKIJw("§a[AuraCrafter] Продажа выключена: лотов и предметов для продажи нет.");
         }
      } else {
         this.storageTookSellLot = false;
         this.checkedStorageForSell = true;
         this.storageTakeClicks = 0;
         this.MEpzkeHyOFLU("ah");
         this.mode = AuraCrafter.Mode.STORAGE_OPEN;
         this.noScreenTicks = 0;
         this.stateTicks = 0;
         this.waitTicks = 20;
      }
   }

   public void ZgQKPQ() {
      if (mc.currentScreen instanceof GenericContainerScreen) {
         this.noScreenTicks = 0;
         this.mode = AuraCrafter.Mode.STORAGE_CLICK;
         this.waitTicks = 2;
      } else if (++this.noScreenTicks > 180) {
         this.MEpzkeHyOFLU("ah");
         this.noScreenTicks = 0;
         this.waitTicks = 20;
      } else {
         this.waitTicks = 6;
      }
   }

   public void nDRy2vzP4Y() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         int storage = this.QTvLj2Fmaww(var4);
         if (storage == -1) {
            if (++this.noScreenTicks > 180) {
               mc.player.closeHandledScreen();
               this.aBbWy0();
            } else {
               this.waitTicks = 5;
            }
         } else {
            this.noScreenTicks = 0;
            this.eduikR(var4.syncId, storage, 0, SlotActionType.PICKUP);
            this.mode = AuraCrafter.Mode.STORAGE_TAKE;
            this.storageTakeClicks = 0;
            this.waitTicks = 6;
         }
      } else {
         this.mode = AuraCrafter.Mode.STORAGE_OPEN;
         this.waitTicks = 6;
      }
   }

   public void AEoqWASU() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         GenericContainerScreenHandler var4 = (GenericContainerScreenHandler)screen.getScreenHandler();
         int slot = this.EfdvflfN(var4);
         if (slot != -1) {
            this.noScreenTicks = 0;
            this.stateTicks = 0;
            this.eduikR(var4.syncId, slot, 0, SlotActionType.PICKUP);
            this.storageTookSellLot = true;
            this.emptyStorageChecks = 0;
            this.storageTakeClicks++;
            this.listed = Math.max(0, this.listed - 1);
            if (this.listed > 0 && this.storageTakeClicks < this.sellSlots.getValue().intValue() + 2) {
               this.waitTicks = 2;
            } else {
               mc.player.closeHandledScreen();
               this.mode = AuraCrafter.Mode.SELL;
               this.noScreenTicks = 0;
               this.stateTicks = 0;
               this.waitTicks = 6;
            }
         } else if (this.storageTookSellLot) {
            if (this.listed > 0 && ++this.noScreenTicks <= 20) {
               this.waitTicks = 3;
            } else {
               this.listed = 0;
               mc.player.closeHandledScreen();
               this.mode = AuraCrafter.Mode.SELL;
               this.noScreenTicks = 0;
               this.stateTicks = 0;
               this.waitTicks = 6;
            }
         } else {
            if (this.listed > 0 && ++this.noScreenTicks <= 60) {
               this.waitTicks = 5;
            } else {
               this.listed = 0;
               mc.player.closeHandledScreen();
               this.mode = AuraCrafter.Mode.SELL;
               this.waitTicks = 6;
            }
         }
      } else {
         this.mode = AuraCrafter.Mode.SELL;
         this.waitTicks = 6;
      }
   }

   public boolean Ll5bRcJ(CraftingScreenHandler handler) {
      this.NfubeeUY5Kz(handler);
      if (!this.VGEwjwG(handler, 1, Items.DIAMOND)) {
         return false;
      } else if (!this.VGEwjwG(handler, 2, Items.MILK_BUCKET)) {
         return false;
      } else if (!this.VGEwjwG(handler, 3, Items.DIAMOND)) {
         return false;
      } else if (!this.VGEwjwG(handler, 4, Items.MILK_BUCKET)) {
         return false;
      } else if (!this.VGEwjwG(handler, 5, Items.NETHERITE_INGOT)) {
         return false;
      } else if (!this.VGEwjwG(handler, 6, Items.MILK_BUCKET)) {
         return false;
      } else if (!this.VGEwjwG(handler, 7, Items.DIAMOND)) {
         return false;
      } else {
         return !this.VGEwjwG(handler, 8, Items.MILK_BUCKET) ? false : this.VGEwjwG(handler, 9, Items.DIAMOND);
      }
   }

   public boolean VGEwjwG(CraftingScreenHandler handler, int craftSlot, Item item) {
      ItemStack current = handler.getSlot(craftSlot).getStack();
      if (current.getItem() == item) {
         return true;
      } else if (!current.isEmpty()) {
         return false;
      } else {
         int invSlot = this.wSZqegY(item);
         if (invSlot == -1) {
            return false;
         } else {
            int screenSlot = this.jrcqCx(invSlot);
            this.eduikR(handler.syncId, screenSlot, 0, SlotActionType.PICKUP);
            this.eduikR(handler.syncId, craftSlot, 1, SlotActionType.PICKUP);
            this.eduikR(handler.syncId, screenSlot, 0, SlotActionType.PICKUP);
            return true;
         }
      }
   }

   public void NfubeeUY5Kz(CraftingScreenHandler handler) {
      for (int i = 1; i <= 9; i++) {
         Item expected = this.k80APPEpnkBU(i);
         ItemStack stack = handler.getSlot(i).getStack();
         if (!stack.isEmpty() && stack.getItem() != expected) {
            this.eduikR(handler.syncId, i, 0, SlotActionType.QUICK_MOVE);
         }
      }
   }

   public void gD5CtY4GDm(CraftingScreenHandler handler) {
      for (int i = 1; i <= 9; i++) {
         if (!handler.getSlot(i).getStack().isEmpty()) {
            this.eduikR(handler.syncId, i, 0, SlotActionType.QUICK_MOVE);
         }
      }
   }

   public Item k80APPEpnkBU(int slot) {
      return switch (slot) {
         case 1, 3, 7, 9 -> Items.DIAMOND;
         case 2, 4, 6, 8 -> Items.MILK_BUCKET;
         case 5 -> Items.NETHERITE_INGOT;
         default -> Items.AIR;
      };
   }

   public boolean h2IjzxcXzR(CraftingScreenHandler handler) {
      ItemStack result = handler.getSlot(0).getStack();
      return !result.isEmpty() && this.PDCFbhCzX(result.getName().getString()).contains("Божья аура".toLowerCase());
   }

   public boolean wKCNV0hvo() {
      return this.mode == AuraCrafter.Mode.INVIS_OPEN
         || this.mode == AuraCrafter.Mode.INVIS_READ
         || this.mode == AuraCrafter.Mode.INVIS_CONFIRM
         || this.mode == AuraCrafter.Mode.INVIS_DRINK;
   }

   public boolean GSmJxPmsLVDP() {
      return mc.player != null && mc.player.hasStatusEffect(StatusEffects.INVISIBILITY);
   }

   public int ke512j() {
      int fallback = -1;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (this.UlChFix(stack, true)) {
            return i;
         }

         if (fallback == -1 && this.UlChFix(stack, false)) {
            fallback = i;
         }
      }

      return fallback;
   }

   public int ZBZCyYzA88(GenericContainerScreenHandler handler) {
      int strict = this.YgQp1CxcXV(handler, true);
      return strict >= 0 ? strict : this.YgQp1CxcXV(handler, false);
   }

   public int YgQp1CxcXV(GenericContainerScreenHandler handler, boolean strictPlus) {
      int containerSlots = handler.getRows() * 9;
      int bestSlot = -1;
      long bestPrice = Long.MAX_VALUE;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            if (stack.getCount() == 1 && this.UlChFix(stack, strictPlus)) {
               long price = this.GpfdRUDcxPU(stack);
               if (price > 0L && price < bestPrice) {
                  bestPrice = price;
                  bestSlot = i;
               }
            }
         }
      }

      return bestSlot;
   }

   public boolean UlChFix(ItemStack stack, boolean strictPlus) {
      if (!stack.isEmpty() && stack.getItem() == Items.POTION) {
         String type = this.autoInvisType.getValue();
         String text = this.HOi92KT(stack);
         boolean textLooksInvis = text.contains("инвиз") || text.contains("невид");
         boolean shortInvis = this.cLL9IfRHX(stack, Potions.INVISIBILITY);
         boolean longInvis = this.cLL9IfRHX(stack, Potions.LONG_INVISIBILITY);
         if ("3m".equalsIgnoreCase(type)) {
            return shortInvis || textLooksInvis && text.contains("3") && !text.contains("8");
         } else if (!"8+".equalsIgnoreCase(type)) {
            return longInvis || textLooksInvis && text.contains("8");
         } else {
            return strictPlus ? (longInvis || textLooksInvis) && this.eBkKpHGKMfBV(stack) : longInvis || textLooksInvis && text.contains("8");
         }
      } else {
         return false;
      }
   }

   public boolean cLL9IfRHX(ItemStack stack, RegistryEntry<Potion> potion) {
      PotionContentsComponent potionContents = (PotionContentsComponent)stack.get(DataComponentTypes.POTION_CONTENTS);
      return potionContents != null && potionContents.potion().isPresent() && ((RegistryEntry)potionContents.potion().get()).equals(potion);
   }

   public boolean eBkKpHGKMfBV(ItemStack stack) {
      String text = this.HOi92KT(stack);
      boolean hasExtraDurationLine = text.matches(".*\\+\\s*\\d{1,2}\\s*[:：]\\s*\\d{2}.*");
      return hasExtraDurationLine || text.contains("8+") || text.contains("+8") || text.contains("усилен") || text.contains("plus");
   }

   public int nuWxmBavW(int inventorySlot) {
      if (inventorySlot < 0) {
         return -1;
      } else if (inventorySlot < 9) {
         return inventorySlot;
      } else {
         int hotbarSlot = this.tn11RKcdCGu();
         if (hotbarSlot == -1) {
            hotbarSlot = 8;
         }

         this.kvpFLRlPpG(inventorySlot, hotbarSlot);
         return hotbarSlot;
      }
   }

   public int tn11RKcdCGu() {
      for (int i = 8; i >= 0; i--) {
         if (mc.player.getInventory().getStack(i).isEmpty()) {
            return i;
         }
      }

      return -1;
   }

   public void BVrpuMNmP() {
      if (mc.options != null) {
         mc.options.useKey.setPressed(false);
      }
   }

   public void owedNK() {
      AuraCrafter.Mode resume = this.resumeModeAfterInvis == null ? AuraCrafter.Mode.IDLE : this.resumeModeAfterInvis;
      int savedWait = this.resumeWaitAfterInvis;
      this.BVrpuMNmP();
      if (this.invisPreviousSlot >= 0) {
         mc.player.getInventory().setSelectedSlot(this.invisPreviousSlot);
      }

      this.resumeModeAfterInvis = AuraCrafter.Mode.IDLE;
      this.resumeWaitAfterInvis = 0;
      this.invisOpenTicks = 0;
      this.invisConfirmClicked = false;
      this.invisConfirmHoldTicks = 0;
      this.invisUseStarted = false;
      this.invisDrinkTicks = 0;
      this.invisPreviousSlot = -1;
      this.lastProgressSignature = "";
      this.stuckTicks = 0;
      this.XjCUbuEicdi(resume, savedWait);
   }

   public void XjCUbuEicdi(AuraCrafter.Mode resume, int savedWait) {
      switch (resume) {
         case BUY_OPEN:
         case BUY_READ:
         case BUY_CONFIRM:
            if (this.activeBuyName == null && this.activeBuyItem == null) {
               this.mode = AuraCrafter.Mode.IDLE;
               this.waitTicks = 0;
            } else {
               if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && !this.JrKzF0p(0L)) {
                  this.QqcEMHFST2();
                  return;
               }

               this.T7naeTfh();
               this.mode = AuraCrafter.Mode.BUY_OPEN;
               this.waitTicks = 20;
            }
            break;
         case CRAFT:
         default:
            this.mode = resume;
            this.waitTicks = Math.max(6, savedWait);
            break;
         case CRAFT_MILK:
         case CRAFT_OPEN_TABLE:
         case CRAFT_FILL:
            this.mode = AuraCrafter.Mode.CRAFT;
            this.waitTicks = 6;
            break;
         case INVIS_OPEN:
         case INVIS_READ:
         case INVIS_CONFIRM:
         case INVIS_DRINK:
            this.mode = AuraCrafter.Mode.IDLE;
            this.waitTicks = 0;
            break;
         case SELL_PREPARE:
         case SELL_SEND:
            this.mode = AuraCrafter.Mode.SELL;
            this.waitTicks = 6;
            break;
         case STORAGE_OPEN:
         case STORAGE_CLICK:
         case STORAGE_TAKE:
            this.aBbWy0();
      }
   }

   public int L4ODPwL(GenericContainerScreenHandler handler) {
      this.MRoXehLiSmU();
      String target = this.PDCFbhCzX(this.activeBuyName == null ? this.buyItem.getValue() : this.activeBuyName);
      long maxPrice = this.activeMaxUnitPrice > 0L ? this.activeMaxUnitPrice : this.yr4frUNSQ(this.maxBuyPrice.getValue(), Long.MAX_VALUE);
      int containerSlots = handler.getRows() * 9;
      int bestSlot = -1;
      long bestUnit = Long.MAX_VALUE;
      long bestPrice = 0L;
      long reserve = this.yr4frUNSQ(this.reserveMoney.getValue(), 3000000L);
      int seen = 0;
      int wrongItem = 0;
      int wrongName = 0;
      int noPrice = 0;
      int reserveBlocked = 0;
      int expensive = 0;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            seen++;
            if (this.activeBuyItem != null && stack.getItem() != this.activeBuyItem) {
               wrongItem++;
            } else if (!this.PDCFbhCzX(stack.getName().getString()).contains(target)) {
               wrongName++;
            } else {
               long price = this.GpfdRUDcxPU(stack);
               if (price <= 0L) {
                  noPrice++;
               } else if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && this.balance > 0L && this.balance - price < reserve) {
                  reserveBlocked++;
               } else {
                  long unit = price / Math.max(1, stack.getCount());
                  if (unit <= maxPrice && unit < bestUnit) {
                     bestUnit = unit;
                     bestSlot = i;
                     bestPrice = price;
                  } else {
                     expensive++;
                  }
               }
            }
         }
      }

      this.selectedBuyPrice = bestPrice;
      this.buyRejectReason = bestSlot >= 0
         ? "$" + this.lezyUMRzFu(bestPrice) + "/" + this.lezyUMRzFu(bestUnit)
         : (
            seen == 0
               ? "нет лотов"
               : (
                  wrongItem >= seen
                     ? "item-id"
                     : (
                        wrongName >= seen - wrongItem
                           ? "имя"
                           : (noPrice > 0 ? "нет цены" : (reserveBlocked > 0 ? "резерв" : (expensive > 0 ? "дорого" : "нет слота")))
                     )
               )
         );
      return bestSlot;
   }

   public void mzGCxwvhOIs(GenericContainerScreenHandler handler) {
      int refresh = this.aJHe6MOsgQ(handler);
      if (refresh >= 0) {
         this.eduikR(handler.syncId, refresh, 0, SlotActionType.PICKUP);
      }
   }

   public boolean yY1ceruRW(GenericContainerScreen screen, GenericContainerScreenHandler handler) {
      String title = this.PDCFbhCzX(screen.getTitle().getString());
      return title.contains("подтверждение") || title.contains("подозрительная цена") || this.fJFJmVPy(handler) >= 0;
   }

   public int Lz9FAyefIxHA(GenericContainerScreenHandler handler) {
      int suspicious = this.MatJLl(handler);
      return suspicious >= 0 ? suspicious : this.fJFJmVPy(handler);
   }

   public int fJFJmVPy(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            if (stack.getItem() == Items.LIME_STAINED_GLASS_PANE && this.HOi92KT(stack).contains("купить")) {
               return i;
            }
         }
      }

      return -1;
   }

   public int MatJLl(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;
      int rows = Math.max(1, handler.getRows());

      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < 4; col++) {
            int i = row * 9 + col;
            if (i < containerSlots) {
               Slot slot = handler.getSlot(i);
               if (slot.hasStack() && slot.getStack().getItem() == Items.GREEN_STAINED_GLASS_PANE) {
                  return i;
               }
            }
         }
      }

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && slot.getStack().getItem() == Items.GREEN_STAINED_GLASS_PANE) {
            return i;
         }
      }

      return -1;
   }

   public int aJHe6MOsgQ(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;
      int lastRowStart = Math.max(0, containerSlots - 9);

      for (int i = lastRowStart; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && slot.getStack().getItem() == Items.NETHER_STAR) {
            return i;
         }
      }

      for (int ix = 0; ix < containerSlots; ix++) {
         Slot slot = handler.getSlot(ix);
         if (slot.hasStack() && slot.getStack().getItem() == Items.NETHER_STAR) {
            return ix;
         }
      }

      return -1;
   }

   public int iegeqkFN(GenericContainerScreenHandler handler, String name) {
      String needle = name.toLowerCase();
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && this.HOi92KT(slot.getStack()).contains(needle)) {
            return i;
         }
      }

      return -1;
   }

   public int QTvLj2Fmaww(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack() && slot.getStack().getItem() == Items.ENDER_CHEST) {
            return i;
         }
      }

      int named = this.iegeqkFN(handler, "Хранилище");
      return named >= 0 ? named : -1;
   }

   public int EfdvflfN(GenericContainerScreenHandler handler) {
      int containerSlots = handler.getRows() * 9;

      for (int i = 0; i < containerSlots; i++) {
         Slot slot = handler.getSlot(i);
         if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            if (this.wQXEys(stack) && this.HOi92KT(stack).contains("продается")) {
               return i;
            }
         }
      }

      for (int ix = 0; ix < containerSlots; ix++) {
         Slot slot = handler.getSlot(ix);
         if (slot.hasStack() && this.wQXEys(slot.getStack())) {
            return ix;
         }
      }

      return -1;
   }

   public long GpfdRUDcxPU(ItemStack stack) {
      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore == null) {
         return 0L;
      } else {
         for (Text line : lore.lines()) {
            String text = line.getString();
            if (text.contains("$") || text.toLowerCase().contains("цена")) {
               String digits = text.replaceAll("[^0-9]", "");
               if (!digits.isEmpty()) {
                  return this.yr4frUNSQ(digits, 0L);
               }
            }
         }

         return 0L;
      }
   }

   public BlockPos ENtOrsU3() {
      if (mc.player != null && mc.world != null) {
         BlockPos origin = mc.player.getBlockPos();
         BlockPos best = null;
         double bestDistance = Double.MAX_VALUE;

         for (int y = -2; y <= 2; y++) {
            for (int x = -4; x <= 4; x++) {
               for (int z = -4; z <= 4; z++) {
                  BlockPos pos = origin.add(x, y, z);
                  if (mc.world.getBlockState(pos).isOf(Blocks.CRAFTING_TABLE)) {
                     double distance = mc.player.squaredDistanceTo(Vec3d.ofCenter(pos));
                     if (distance < bestDistance) {
                        bestDistance = distance;
                        best = pos;
                     }
                  }
               }
            }
         }

         return best;
      } else {
         return null;
      }
   }

   public void edQEaCGtxF(BlockPos pos) {
      Vec3d target = Vec3d.ofCenter(pos).add(this.KYRM4Y7Gu(-0.12, 0.12), this.KYRM4Y7Gu(-0.08, 0.1), this.KYRM4Y7Gu(-0.12, 0.12));
      Vec3d eyes = mc.player.getEyePos();
      double dx = target.x - eyes.x;
      double dy = target.y - eyes.y;
      double dz = target.z - eyes.z;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      float yaw = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float pitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(dy, horizontal)), -90.0, 90.0);
      RotationProcess.update(this.uphTV7Y(yaw, pitch, 0.62F, 0.86F), this.AxJhS9nl(14.0F, 26.0F), this.AxJhS9nl(12.0F, 22.0F), this.GcNw33lop(1, 2), 2);
   }

   public Rotation uphTV7Y(float targetYaw, float targetPitch, float minFactor, float maxFactor) {
      float factor = this.AxJhS9nl(minFactor, maxFactor);
      float yaw = mc.player.getYaw() + MathHelper.wrapDegrees(targetYaw - mc.player.getYaw()) * factor;
      float pitch = mc.player.getPitch() + (targetPitch - mc.player.getPitch()) * factor;
      return new Rotation(MathHelper.wrapDegrees(yaw), MathHelper.clamp(pitch, -90.0F, 90.0F));
   }

   public void SSy46g3a(CowEntity cow) {
      Vec3d target = new Vec3d(cow.getX(), cow.getY(), cow.getZ())
         .add(this.KYRM4Y7Gu(-0.18, 0.18), MathHelper.clamp(cow.getHeight() * this.KYRM4Y7Gu(0.45, 0.78), 0.45, 1.35), this.KYRM4Y7Gu(-0.18, 0.18));
      Vec3d eyes = mc.player.getEyePos();
      double dx = target.x - eyes.x;
      double dy = target.y - eyes.y;
      double dz = target.z - eyes.z;
      double horizontal = Math.sqrt(dx * dx + dz * dz);
      float yaw = (float)MathHelper.wrapDegrees(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
      float pitch = (float)MathHelper.clamp(-Math.toDegrees(Math.atan2(dy, horizontal)), -90.0, 90.0);
      RotationProcess.update(this.uphTV7Y(yaw, pitch, 0.58F, 0.82F), this.AxJhS9nl(13.0F, 24.0F), this.AxJhS9nl(11.0F, 21.0F), this.GcNw33lop(1, 2), 2);
   }

   public CowEntity Hi9gduHYQO() {
      CowEntity best = null;
      double bestDistance = 36.0;

      for (Entity entity : mc.world.getEntities()) {
         if (entity instanceof CowEntity cow) {
            double distance = cow.squaredDistanceTo(mc.player);
            if (distance < bestDistance) {
               bestDistance = distance;
               best = cow;
            }
         }
      }

      return best;
   }

   public int hlM8rqxjg(Item item) {
      int count = 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == item) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public int sfIgViBBazq() {
      int possibleCrafts = Math.min(this.hlM8rqxjg(Items.NETHERITE_INGOT), this.hlM8rqxjg(Items.DIAMOND) / 4);
      if (possibleCrafts <= 0) {
         return 4;
      } else {
         int buckets = this.hlM8rqxjg(Items.BUCKET) + this.hlM8rqxjg(Items.MILK_BUCKET);
         return Math.min(Math.min(buckets, possibleCrafts * 4), 8);
      }
   }

   public void v8VAUkkjtk() {
      this.inventoryActionTicks = Math.max(this.inventoryActionTicks, 8);
      this.pCXJZvoKQi();
      this.humanLookTicks = Math.max(this.humanLookTicks, 3);
   }

   public void eduikR(int syncId, int slot, int button, SlotActionType actionType) {
      this.v8VAUkkjtk();
      mc.interactionManager.clickSlot(syncId, slot, button, actionType, mc.player);
   }

   public void KNgggpqoy() {
      if (this.inventoryActionTicks > 0) {
         this.inventoryActionTicks--;
         this.pCXJZvoKQi();
         this.humanMoveTicks = 0;
      } else if (this.pendingCommand == null) {
         if (this.mode != AuraCrafter.Mode.IDLE
            && this.mode != AuraCrafter.Mode.PLAYER_PAUSE
            && mc.currentScreen == null
            && !mc.player.isUsingItem()
            && this.mode != AuraCrafter.Mode.CRAFT_OPEN_TABLE
            && this.mode != AuraCrafter.Mode.CRAFT_FILL
            && this.mode != AuraCrafter.Mode.CRAFT_MILK) {
            if (this.humanMoveTicks > 0) {
               this.humanMoveTicks--;
               if (this.humanMoveTicks <= 0) {
                  this.pCXJZvoKQi();
                  this.nextHumanMoveTicks = this.GcNw33lop(120, 520);
               }
            } else if (this.nextHumanMoveTicks > 0) {
               this.nextHumanMoveTicks--;
            } else {
               this.pCXJZvoKQi();
               int pattern = this.GcNw33lop(0, 8);
               mc.options.forwardKey.setPressed(pattern == 0 || pattern == 4 || pattern == 6);
               mc.options.backKey.setPressed(pattern == 1);
               mc.options.leftKey.setPressed(pattern == 2 || pattern == 4 || pattern == 7);
               mc.options.rightKey.setPressed(pattern == 3 || pattern == 5 || pattern == 6);
               mc.options.jumpKey.setPressed(pattern == 7 && Math.random() < 0.35);
               mc.options.sneakKey.setPressed(pattern == 8 || Math.random() < 0.12);
               this.humanMoveTicks = this.GcNw33lop(5, 32);
               if (Math.random() < 0.45) {
                  float targetYaw = mc.player.getYaw() + this.AxJhS9nl(-14.0F, 14.0F);
                  float targetPitch = MathHelper.clamp(mc.player.getPitch() + this.AxJhS9nl(-4.5F, 4.5F), -75.0F, 75.0F);
                  RotationProcess.update(
                     this.uphTV7Y(targetYaw, targetPitch, 0.28F, 0.48F), this.AxJhS9nl(5.0F, 14.0F), this.AxJhS9nl(5.0F, 13.0F), this.GcNw33lop(3, 7), 1
                  );
               }
            }
         } else {
            if (this.humanMoveTicks > 0) {
               this.pCXJZvoKQi();
            }

            this.humanMoveTicks = 0;
            if (this.nextHumanMoveTicks <= 0) {
               this.nextHumanMoveTicks = this.GcNw33lop(130, 380);
            }
         }
      }
   }

   public void pCXJZvoKQi() {
      if (mc.options != null) {
         mc.options.forwardKey.setPressed(false);
         mc.options.backKey.setPressed(false);
         mc.options.leftKey.setPressed(false);
         mc.options.rightKey.setPressed(false);
         mc.options.jumpKey.setPressed(false);
         mc.options.sneakKey.setPressed(false);
      }
   }

   public void djGjNPLWf() {
      if (this.mode != AuraCrafter.Mode.IDLE && this.mode != AuraCrafter.Mode.PLAYER_PAUSE && mc.player != null) {
         if (this.inventoryActionTicks <= 0 || this.mode == AuraCrafter.Mode.CRAFT_MILK || this.mode == AuraCrafter.Mode.STORAGE_OPEN) {
            if (this.humanSneakTicks > 0) {
               this.humanSneakTicks--;
               mc.options.sneakKey.setPressed(true);
            }

            if (this.humanLookTicks > 0) {
               this.humanLookTicks--;
            } else if (this.SnfDRHzcCSO() || mc.currentScreen instanceof GenericContainerScreen) {
               this.humanLookTicks = this.GcNw33lop(5, mc.currentScreen instanceof GenericContainerScreen ? 12 : 26);
               float targetYaw = mc.player.getYaw() + this.AxJhS9nl(-14.0F, 14.0F);
               float targetPitch = MathHelper.clamp(mc.player.getPitch() + this.AxJhS9nl(-4.5F, 4.5F), -78.0F, 78.0F);
               RotationProcess.update(
                  this.uphTV7Y(targetYaw, targetPitch, 0.24F, 0.44F), this.AxJhS9nl(4.0F, 12.0F), this.AxJhS9nl(4.0F, 11.0F), this.GcNw33lop(3, 7), 0
               );
            }
         }
      }
   }

   public boolean ZmrRFKPyho() {
      if (this.delayedAhCommand == null) {
         return false;
      } else {
         if (this.humanSneakTicks <= 0 && Math.random() < 0.35) {
            this.humanSneakTicks = this.GcNw33lop(3, 11);
         }

         if (this.delayedAhTicks-- > 0) {
            if (Math.random() < 0.18) {
               mc.options.sneakKey.setPressed(true);
            }

            return true;
         } else {
            String command = this.delayedAhCommand;
            this.delayedAhCommand = null;
            this.delayedAhTicks = 0;
            this.WU2NbfCDsk(command);
            this.waitTicks = Math.max(this.waitTicks, this.GcNw33lop(8, 22));
            return true;
         }
      }
   }

   public void MEpzkeHyOFLU(String command) {
      if (command != null && !command.isEmpty()) {
         if (this.delayedAhCommand != null) {
            this.delayedAhCommand = command;
         } else {
            this.delayedAhCommand = command;
            this.delayedAhTicks = this.GcNw33lop(4, 18);
            this.humanLookTicks = 0;
            this.humanSneakTicks = Math.random() < 0.65 ? this.GcNw33lop(3, 13) : 0;
         }
      }
   }

   public boolean SnfDRHzcCSO() {
      return this.mode == AuraCrafter.Mode.BUY_OPEN
         || this.mode == AuraCrafter.Mode.BUY_READ
         || this.mode == AuraCrafter.Mode.BUY_CONFIRM
         || this.mode == AuraCrafter.Mode.INVIS_OPEN
         || this.mode == AuraCrafter.Mode.INVIS_READ
         || this.mode == AuraCrafter.Mode.INVIS_CONFIRM
         || this.mode == AuraCrafter.Mode.SELL
         || this.mode == AuraCrafter.Mode.SELL_PREPARE
         || this.mode == AuraCrafter.Mode.SELL_SEND
         || this.mode == AuraCrafter.Mode.STORAGE_OPEN
         || this.mode == AuraCrafter.Mode.STORAGE_CLICK
         || this.mode == AuraCrafter.Mode.STORAGE_TAKE;
   }

   public int wSZqegY(Item item) {
      for (int i = 0; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).getItem() == item) {
            return i;
         }
      }

      return -1;
   }

   public int smBkx2F(String name) {
      String needle = name.trim().toLowerCase();

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty() && this.PDCFbhCzX(stack.getName().getString()).contains(needle)) {
            return i;
         }
      }

      return -1;
   }

   public boolean EmQQPwSFVo() {
      String name = this.sellItem.getValue();
      ItemStack hotbar = mc.player.getInventory().getStack(0);
      if (this.wQXEys(hotbar) && hotbar.getCount() == 1) {
         return true;
      } else {
         int syncId = mc.player.currentScreenHandler.syncId;
         int hotbarScreenSlot = this.MvQSzdtdG(0);
         if (!hotbar.isEmpty()) {
            int emptyScreenSlot = this.hSxcKtdf();
            if (emptyScreenSlot == -1) {
               return false;
            }

            if (this.wQXEys(hotbar) && hotbar.getCount() > 1) {
               this.eduikR(syncId, hotbarScreenSlot, 0, SlotActionType.PICKUP);
               this.eduikR(syncId, hotbarScreenSlot, 1, SlotActionType.PICKUP);
               this.eduikR(syncId, emptyScreenSlot, 0, SlotActionType.PICKUP);
               return true;
            }

            this.eduikR(syncId, hotbarScreenSlot, 0, SlotActionType.PICKUP);
            this.eduikR(syncId, emptyScreenSlot, 0, SlotActionType.PICKUP);
         }

         int source = this.smBkx2F(name);
         if (source == -1) {
            return false;
         } else {
            ItemStack stack = mc.player.getInventory().getStack(source);
            if (stack.getCount() == 1) {
               this.kvpFLRlPpG(source, 0);
               return true;
            } else {
               int sourceScreenSlot = this.MvQSzdtdG(source);
               this.eduikR(syncId, sourceScreenSlot, 0, SlotActionType.PICKUP);
               this.eduikR(syncId, hotbarScreenSlot, 1, SlotActionType.PICKUP);
               this.eduikR(syncId, sourceScreenSlot, 0, SlotActionType.PICKUP);
               return true;
            }
         }
      }
   }

   public int hSxcKtdf() {
      for (int i = 9; i < 36; i++) {
         if (mc.player.getInventory().getStack(i).isEmpty()) {
            return this.MvQSzdtdG(i);
         }
      }

      for (int ix = 1; ix < 9; ix++) {
         if (mc.player.getInventory().getStack(ix).isEmpty()) {
            return this.MvQSzdtdG(ix);
         }
      }

      return -1;
   }

   public void kvpFLRlPpG(int inventorySlot, int hotbarSlot) {
      if (inventorySlot != hotbarSlot) {
         int screenSlot = this.MvQSzdtdG(inventorySlot);
         this.eduikR(mc.player.currentScreenHandler.syncId, screenSlot, hotbarSlot, SlotActionType.SWAP);
      }
   }

   public int MvQSzdtdG(int inventorySlot) {
      return inventorySlot < 9 ? inventorySlot + 36 : inventorySlot;
   }

   public int jrcqCx(int inventorySlot) {
      return inventorySlot < 9 ? inventorySlot + 37 : inventorySlot + 1;
   }

   public long yr4frUNSQ(String value, long fallback) {
      String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
      if (digits.isEmpty()) {
         return fallback;
      } else {
         try {
            return Long.parseLong(digits);
         } catch (NumberFormatException var6) {
            return fallback;
         }
      }
   }

   public long BkudPQ0() {
      long base = this.yr4frUNSQ(this.sellPrice.getValue(), 1L);
      if (!this.randomSellPrice.getValue()) {
         return Math.max(1L, base);
      } else {
         long range = this.yr4frUNSQ(this.randomSellPriceRange.getValue(), 0L);
         if (range <= 0L) {
            return Math.max(1L, base);
         } else {
            long min = Math.max(1L, base - range);
            long max = Math.max(min, base + range);
            long spread = max - min + 1L;
            return min + (long)Math.floor(Math.random() * spread);
         }
      }
   }

   public String VEVcuO() {
      if (!this.randomSellPrice.getValue()) {
         return "";
      } else {
         long range = this.yr4frUNSQ(this.randomSellPriceRange.getValue(), 0L);
         return range > 0L ? " ±$" + this.lezyUMRzFu(range) : "";
      }
   }

   public int GcNw33lop(int min, int max) {
      return max <= min ? min : min + (int)Math.floor(Math.random() * (max - min + 1));
   }

   public float AxJhS9nl(float min, float max) {
      return min + (float)Math.random() * (max - min);
   }

   public double KYRM4Y7Gu(double min, double max) {
      return min + Math.random() * (max - min);
   }

   public void IsFiJlZlpG() {
      this.sessionStartMillis = System.currentTimeMillis();
      this.sessionStartBalance = this.balance > 0L ? this.balance : this.frQpcsrYiuL();
      this.autoPauseAnarchy = this.fQ9TUDqpHC();
      this.playerPauseTicks = 0;
      this.playerPauseReturnTicks = 0;
      this.playerPauseReturning = false;
      this.resumeModeAfterPlayerPause = AuraCrafter.Mode.IDLE;
      this.playerPauseName = null;
      this.lastPlayerPauseName = null;
      this.sessionSellEarned = 0L;
      this.sessionBuySpent = 0L;
      this.sessionClanInvested = 0L;
   }

   public long Ay2OWZj() {
      return this.sessionStartBalance > 0L && this.balance >= 0L
         ? this.balance - this.sessionStartBalance + this.sessionClanInvested
         : this.sessionSellEarned - this.sessionBuySpent;
   }

   public String UdgZ4uMjy() {
      long started = this.sessionStartMillis <= 0L ? System.currentTimeMillis() : this.sessionStartMillis;
      long seconds = Math.max(0L, (System.currentTimeMillis() - started) / 1000L);
      long hours = seconds / 3600L;
      long minutes = seconds % 3600L / 60L;
      long secs = seconds % 60L;
      return hours > 0L ? String.format("%d:%02d:%02d", hours, minutes, secs) : String.format("%02d:%02d", minutes, secs);
   }

   public String GYu09Mq(long value) {
      return (value >= 0L ? "+$" : "-$") + this.lezyUMRzFu(Math.abs(value));
   }

   public String lezyUMRzFu(long value) {
      String raw = Long.toString(Math.max(0L, value));
      StringBuilder out = new StringBuilder(raw);

      for (int i = out.length() - 3; i > 0; i -= 3) {
         out.insert(i, '.');
      }

      return out.toString();
   }

   public void RaR1TciH1() {
      if (this.timedMode != this.mode) {
         this.timedMode = this.mode;
         this.stateTicks = 0;
         this.lastProgressSignature = "";
      }

      String signature = this.mode
         + "|s"
         + (mc.currentScreen == null ? "none" : mc.currentScreen.getClass().getSimpleName())
         + "|sid"
         + (mc.player == null ? -1 : mc.player.currentScreenHandler.syncId)
         + "|l"
         + this.listed
         + "|d"
         + this.hlM8rqxjg(Items.DIAMOND)
         + "|n"
         + this.hlM8rqxjg(Items.NETHERITE_INGOT)
         + "|m"
         + this.hlM8rqxjg(Items.MILK_BUCKET)
         + "|a"
         + this.cXCh7fPGLLmY()
         + "|cmd"
         + this.pendingCommand;
      if (!signature.equals(this.lastProgressSignature)) {
         this.lastProgressSignature = signature;
         this.stuckTicks = 0;
         this.stateTicks = 0;
      } else {
         this.stateTicks++;
         int stateTimeout = this.JN9AhStmkmh(this.mode);
         if (stateTimeout > 0 && this.stateTicks > stateTimeout) {
            this.stateTicks = 0;
            this.gPJkN4A();
         } else if (++this.stuckTicks >= 1200) {
            this.stuckTicks = 0;
            this.gPJkN4A();
         }
      }
   }

   public int JN9AhStmkmh(AuraCrafter.Mode mode) {
      return switch (mode) {
         case PLAYER_PAUSE -> 0;
         default -> 0;
         case BUY_OPEN, INVIS_OPEN -> 160;
         case BUY_CONFIRM, INVIS_CONFIRM -> 140;
         case CRAFT_OPEN_TABLE -> 140;
         case CRAFT_FILL -> 180;
         case INVIS_DRINK -> 100;
         case SELL_PREPARE, SELL_SEND -> 120;
         case STORAGE_OPEN, STORAGE_CLICK, STORAGE_TAKE -> 220;
      };
   }

   public void gPJkN4A() {
      this.oAEGyneutk("§e[AuraCrafter] Слишком долго без прогресса, перезапускаю этап.");
      switch (this.mode) {
         case IDLE:
         case PLAYER_PAUSE:
         default:
            break;
         case AUTO_WAIT_JOIN:
            if (this.targetAnarchy > 0) {
               this.WU2NbfCDsk("an" + this.targetAnarchy);
            }

            this.waitTicks = 200;
            break;
         case AUTO_WAIT_BUDGET:
            this.zesxl7w1(true);
            this.waitTicks = 40;
            break;
         case BUY_OPEN:
         case BUY_READ:
         case BUY_CONFIRM:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            this.buyConfirmClicked = false;
            this.buyConfirmHoldTicks = 0;
            if (this.fullAuto && this.activeBuyItem == Items.NETHERITE_INGOT && !this.JrKzF0p(0L)) {
               this.QqcEMHFST2();
               return;
            }

            this.T7naeTfh();
            this.mode = AuraCrafter.Mode.BUY_OPEN;
            this.waitTicks = 20;
            break;
         case CRAFT:
         case CRAFT_MILK:
         case CRAFT_OPEN_TABLE:
         case CRAFT_FILL:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            this.mode = AuraCrafter.Mode.CRAFT;
            this.waitTicks = 20;
            break;
         case INVIS_OPEN:
         case INVIS_READ:
         case INVIS_CONFIRM:
         case INVIS_DRINK:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            this.BVrpuMNmP();
            this.invisConfirmClicked = false;
            this.invisConfirmHoldTicks = 0;
            this.invisUseStarted = false;
            this.invisDrinkTicks = 0;
            this.kTkidouZYIM5();
            this.mode = AuraCrafter.Mode.INVIS_OPEN;
            this.waitTicks = 20;
            break;
         case SELL_PREPARE:
         case SELL_SEND:
         case SELL:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            this.mode = AuraCrafter.Mode.SELL;
            this.waitTicks = 10;
            break;
         case STORAGE_OPEN:
         case STORAGE_CLICK:
         case STORAGE_TAKE:
            if (mc.currentScreen != null) {
               mc.player.closeHandledScreen();
            }

            if (this.storageTookSellLot) {
               this.listed = 0;
               this.mode = AuraCrafter.Mode.SELL;
               this.noScreenTicks = 0;
               this.waitTicks = 10;
            } else {
               this.aBbWy0();
            }
      }
   }

   public void A4prpSp() {
      if (this.investCooldownTicks > 0) {
         this.investCooldownTicks--;
      } else if (this.clanInvest.getValue() && mc.currentScreen == null) {
         long currentBalance = this.frQpcsrYiuL();
         if (currentBalance > 0L) {
            this.balance = currentBalance;
         }

         if (this.balance > 0L) {
            long threshold = this.yr4frUNSQ(this.clanInvestAt.getValue(), Long.MAX_VALUE);
            long amount = this.yr4frUNSQ(this.clanInvestAmount.getValue(), 0L);
            if (amount > 0L && this.balance >= threshold && this.balance - amount >= 0L) {
               this.WU2NbfCDsk("clan invest " + amount);
               this.sessionClanInvested += amount;
               this.balance = Math.max(0L, this.balance - amount);
               this.investCooldownTicks = 1200;
            }
         }
      }
   }

   public void zesxl7w1(boolean forceCommand) {
      if (!forceCommand && this.balance <= 0L) {
         long currentBalance = this.frQpcsrYiuL();
         if (currentBalance > 0L) {
            this.balance = currentBalance;
            this.balanceRefreshTicks = 0;
         }
      }

      if (forceCommand || ++this.balanceRefreshTicks >= 55 + this.GcNw33lop(0, 18)) {
         this.WU2NbfCDsk("money");
         this.balanceRefreshTicks = 0;
      }
   }

   public void A89PXMNkc() {
      if (this.balanceReservedForConfirm) {
         if (this.balance >= 0L && this.selectedBuyPrice > 0L) {
            this.balance = this.balance + this.selectedBuyPrice;
         }

         this.balanceReservedForConfirm = false;
         this.selectedBuyPrice = 0L;
      }
   }

   public boolean eOHSLxAj84(String lower) {
      return lower.contains("не удалось купить")
         || lower.contains("уже куп")
         || lower.contains("куплен")
         || lower.contains("истек")
         || lower.contains("нет в наличии");
   }

   public boolean Cmi9Dqez(String lower) {
      return lower.contains("баланс") && lower.contains("аукцион") && lower.contains("монет");
   }

   public long dUxYdIC(String text) {
      if (text == null) {
         return 0L;
      } else {
         int dollar = text.indexOf(36);
         if (dollar < 0) {
            return 0L;
         } else {
            String tail = text.substring(dollar).replaceAll("[^0-9]", "");
            return this.yr4frUNSQ(tail, 0L);
         }
      }
   }

   public long frQpcsrYiuL() {
      if (mc.world == null) {
         return -1L;
      } else {
         Scoreboard scoreboard = mc.world.getScoreboard();
         ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
         if (objective == null) {
            return -1L;
         } else {
            long titleMoney = this.VCewnJ(objective.getDisplayName().getString());
            if (titleMoney > 0L) {
               return titleMoney;
            } else {
               for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
                  String line = Team.decorateName(scoreboard.getScoreHolderTeam(entry.owner()), entry.name()).getString();
                  long money = this.VCewnJ(line);
                  if (money > 0L) {
                     return money;
                  }
               }

               return -1L;
            }
         }
      }
   }

   public int fQ9TUDqpHC() {
      int scoreboard = this.EIeJLPGWaYX();
      if (scoreboard > 0) {
         return scoreboard;
      } else {
         int cached = ServerUtil.getAnarchy();
         return cached > 0 ? cached : -1;
      }
   }

   public int EIeJLPGWaYX() {
      if (mc.world == null) {
         return -1;
      } else {
         Scoreboard scoreboard = mc.world.getScoreboard();
         ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
         if (objective == null) {
            return -1;
         } else {
            int title = this.STlnomNEwEIx(objective.getDisplayName().getString());
            if (title > 0) {
               return title;
            } else {
               for (ScoreboardEntry entry : scoreboard.getScoreboardEntries(objective)) {
                  String line = Team.decorateName(scoreboard.getScoreHolderTeam(entry.owner()), entry.name()).getString();
                  int anarchy = this.STlnomNEwEIx(line);
                  if (anarchy > 0) {
                     return anarchy;
                  }
               }

               return -1;
            }
         }
      }
   }

   public int STlnomNEwEIx(String line) {
      String text = this.PDCFbhCzX(line);
      int index = text.indexOf("анархия");
      if (index < 0) {
         return -1;
      } else {
         String tail = text.substring(index).replaceAll("[^0-9]", "");
         return (int)this.yr4frUNSQ(tail, -1L);
      }
   }

   public long VCewnJ(String line) {
      String text = this.PDCFbhCzX(line);
      return !text.contains("монет") && !text.contains("баланс") ? -1L : this.yr4frUNSQ(text, -1L);
   }

   public void wiVoXUopqcdS() {
      this.MRoXehLiSmU();
      if (!this.fullAuto) {
         this.WTGhHmsEQW();
      } else {
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
         }

         if (this.resumeCraftAfterDiamondBuy) {
            this.resumeCraftAfterDiamondBuy = false;
            this.activeBuyName = null;
            this.activeBuyItem = null;
            this.activeBuyTarget = 0;
            this.activeMaxUnitPrice = -1L;
            this.nGDNiryg();
         } else if (this.activeBuyItem == Items.DIAMOND) {
            this.A0jPSe8v();
         } else {
            this.nGDNiryg();
         }
      }
   }

   public void nGDNiryg() {
      this.allowAwayAnarchy = false;
      if (this.homeAnarchy <= 0) {
         this.homeAnarchy = this.fQ9TUDqpHC();
      }

      int current = this.fQ9TUDqpHC();
      if (this.homeAnarchy > 0 && current != this.homeAnarchy) {
         this.PIYGSn(this.homeAnarchy, AuraCrafter.JoinAction.CRAFT);
      } else {
         this.mode = AuraCrafter.Mode.CRAFT;
         this.waitTicks = 6;
      }
   }

   public void Y0kuVz() {
      if (this.cXCh7fPGLLmY() <= 0 && this.listed <= 0) {
         this.AVeuYrY();
      } else {
         this.mode = AuraCrafter.Mode.SELL;
         this.waitTicks = 6;
      }
   }

   public int cXCh7fPGLLmY() {
      int count = 0;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (this.wQXEys(stack)) {
            count += stack.getCount();
         }
      }

      return count;
   }

   public void FuNnX1PNO() {
      int next = this.DbTrFH0Xe();
      if (next <= 0) {
         this.buySearchTicks = 0;
         this.ezNwqbllKK();
      } else {
         if (mc.currentScreen != null) {
            mc.player.closeHandledScreen();
         }

         this.allowAwayAnarchy = true;
         this.oAEGyneutk("§e[AuraCrafter] Нету подходящих лотов, меняю анку на " + next + ".");
         this.PIYGSn(next, AuraCrafter.JoinAction.SEARCH);
      }
   }

   public int DbTrFH0Xe() {
      String[] parts = this.anarchyList.getValue().split("[,; ]+");

      for (int attempts = 0; attempts < parts.length; attempts++) {
         String part = parts[this.anarchyIndex++ % Math.max(1, parts.length)].replaceAll("[^0-9]", "");
         if (!part.isEmpty()) {
            int value = (int)this.yr4frUNSQ(part, -1L);
            if (value > 0 && value != this.EIeJLPGWaYX()) {
               return value;
            }
         }
      }

      return -1;
   }

   public void ezNwqbllKK() {
      if (mc.currentScreen instanceof GenericContainerScreen screen) {
         this.mzGCxwvhOIs((GenericContainerScreenHandler)screen.getScreenHandler());
      }

      this.waitTicks = 20;
   }

   public boolean WyZcF6MrgLP() {
      if (this.homeAnarchy > 0 && !this.allowAwayAnarchy && this.mode != AuraCrafter.Mode.AUTO_WAIT_JOIN) {
         int current = this.fQ9TUDqpHC();
         if (current == this.homeAnarchy) {
            return false;
         } else {
            this.Gf6wUthCJXyz();
            return true;
         }
      } else {
         return false;
      }
   }

   public void Gf6wUthCJXyz() {
      if (this.homeAnarchy <= 0) {
         this.homeAnarchy = this.fQ9TUDqpHC();
      }

      if (this.homeAnarchy > 0) {
         this.PIYGSn(this.homeAnarchy, AuraCrafter.JoinAction.CRAFT);
      }
   }

   public void PIYGSn(int anarchy, AuraCrafter.JoinAction action) {
      this.targetAnarchy = anarchy;
      this.joinAction = action;
      this.buySearchTicks = 0;
      this.noScreenTicks = 0;
      this.WU2NbfCDsk("an" + anarchy);
      this.mode = AuraCrafter.Mode.AUTO_WAIT_JOIN;
      this.waitTicks = 200;
   }

   public void BVAATk() {
      if (this.pendingCommand != null) {
         this.antiAfkTicks++;
         mc.options.forwardKey.setPressed(this.antiAfkTicks < 10);
         mc.options.leftKey.setPressed(this.antiAfkTicks >= 10 && this.antiAfkTicks < 22);
         mc.options.rightKey.setPressed(this.antiAfkTicks >= 22 && this.antiAfkTicks < 34);
         mc.options.jumpKey.setPressed(this.antiAfkTicks == 8 || this.antiAfkTicks == 24);
         if (this.antiAfkTicks >= 38) {
            this.MGzaktF();
            this.lastCommand = this.pendingCommand;
            mc.player.networkHandler.sendChatCommand(this.pendingCommand.startsWith("/") ? this.pendingCommand.substring(1) : this.pendingCommand);
            this.pendingCommand = null;
            this.afkBlocked = false;
            this.antiAfkTicks = 0;
            this.antiAfkStage = 0;
         }
      }
   }

   public void VGijcWpz3e(String command) {
      if (command == null || command.isEmpty()) {
         command = this.lastCommand;
      }

      if (command != null && !command.isEmpty()) {
         if (!command.equals(this.pendingCommand)) {
            this.pendingCommand = command;
            this.antiAfkTicks = 0;
            this.antiAfkStage++;
            this.MGzaktF();
         }
      }
   }

   public void MGzaktF() {
      if (mc.options != null) {
         mc.options.forwardKey.setPressed(false);
         mc.options.leftKey.setPressed(false);
         mc.options.rightKey.setPressed(false);
         mc.options.jumpKey.setPressed(false);
         mc.options.sneakKey.setPressed(false);
      }
   }

   public String aNtBBHKanpJQ() {
      if (this.mode == AuraCrafter.Mode.PLAYER_PAUSE) {
         return "пауза игрок";
      } else {
         return switch (this.mode) {
            case IDLE -> "ожидает бинда";
            case PLAYER_PAUSE -> "пауза игрок";
            case AUTO_WAIT_JOIN -> "ждет анку";
            case AUTO_WAIT_BUDGET -> "ждет баланс";
            case BUY_OPEN, BUY_READ, BUY_CONFIRM -> "закупает";
            case CRAFT, CRAFT_MILK, CRAFT_OPEN_TABLE, CRAFT_FILL -> "крафтит";
            case INVIS_OPEN, INVIS_READ, INVIS_CONFIRM, INVIS_DRINK -> "инвиз";
            case SELL_PREPARE, SELL_SEND, SELL -> "продает";
            case STORAGE_OPEN, STORAGE_CLICK, STORAGE_TAKE -> "перевыставляет";
         };
      }
   }

   public boolean wQXEys(ItemStack stack) {
      return !stack.isEmpty() && this.PDCFbhCzX(stack.getName().getString()).contains(this.sellItem.getValue().trim().toLowerCase());
   }

   public String HOi92KT(ItemStack stack) {
      StringBuilder text = new StringBuilder(this.PDCFbhCzX(stack.getName().getString()));
      LoreComponent lore = (LoreComponent)stack.getComponents().get(DataComponentTypes.LORE);
      if (lore != null) {
         for (Text line : lore.lines()) {
            text.append(' ').append(this.PDCFbhCzX(line.getString()));
         }
      }

      return text.toString();
   }

   public String PDCFbhCzX(String text) {
      return text == null ? "" : text.replaceAll("§.", "").trim().toLowerCase();
   }

   public void WU2NbfCDsk(String command) {
      if (command != null && !command.isEmpty()) {
         this.lastCommand = command;
         if (this.afkBlocked) {
            this.VGijcWpz3e(command);
         } else {
            mc.player.networkHandler.sendChatCommand(command.startsWith("/") ? command.substring(1) : command);
         }
      }
   }

   public void CYunMKqKIJw(String message) {
      this.oAEGyneutk(message);
      this.WTGhHmsEQW();
   }

   public void WTGhHmsEQW() {
      this.mode = AuraCrafter.Mode.IDLE;
      this.waitTicks = 0;
      this.listed = 0;
      this.sellAttemptsLeft = 0;
      this.lastScreenSyncId = -1;
      this.noScreenTicks = 0;
      this.fullSellTicks = 0;
      this.fullAuto = false;
      this.activeBuyName = null;
      this.activeMaxUnitPrice = -1L;
      this.activeBuyItem = null;
      this.activeBuyTarget = 0;
      this.buySearchTicks = 0;
      this.buyOpenTicks = 0;
      this.ignoredSearchScreenSyncId = -1;
      this.balanceRefreshTicks = 0;
      this.homeAnarchy = -1;
      this.targetAnarchy = -1;
      this.autoPauseAnarchy = -1;
      this.playerPauseTicks = 0;
      this.playerPauseReturnTicks = 0;
      this.playerPauseReturning = false;
      this.resumeModeAfterPlayerPause = AuraCrafter.Mode.IDLE;
      this.playerPauseName = null;
      this.lastPlayerPauseName = null;
      this.anarchyIndex = 0;
      this.joinAction = AuraCrafter.JoinAction.NONE;
      this.allowAwayAnarchy = false;
      this.antiAfkTicks = 0;
      this.pendingCommand = null;
      this.lastCommand = null;
      this.antiAfkStage = 0;
      this.buyConfirmClicked = false;
      this.buyConfirmHoldTicks = 0;
      this.selectedBuyPrice = 0L;
      this.balanceReservedForConfirm = false;
      this.afkBlocked = false;
      this.lastProgressSignature = "";
      this.stuckTicks = 0;
      this.timedMode = AuraCrafter.Mode.IDLE;
      this.stateTicks = 0;
      this.buyRejectReason = "";
      this.resumeCraftAfterDiamondBuy = false;
      this.investCooldownTicks = 0;
      this.storageTookSellLot = false;
      this.checkedStorageForSell = false;
      this.emptyStorageChecks = 0;
      this.storageTakeClicks = 0;
      this.autoInvisCheckTicks = 0;
      this.resumeModeAfterInvis = AuraCrafter.Mode.IDLE;
      this.resumeWaitAfterInvis = 0;
      this.invisOpenTicks = 0;
      this.invisConfirmClicked = false;
      this.invisConfirmHoldTicks = 0;
      this.invisUseStarted = false;
      this.invisDrinkTicks = 0;
      this.invisPreviousSlot = -1;
      this.humanMoveTicks = 0;
      this.nextHumanMoveTicks = 0;
      this.humanLookTicks = 0;
      this.humanSneakTicks = 0;
      this.delayedAhCommand = null;
      this.delayedAhTicks = 0;
      this.inventoryActionTicks = 0;
      this.tableAimTicks = 0;
      this.cowAimTicks = 0;
      this.BVrpuMNmP();
      this.pCXJZvoKQi();
      this.MGzaktF();
   }

   public void oAEGyneutk(String text) {
      ChatUtils.addChatMessage(text);
   }

   @Environment(EnvType.CLIENT)
   public static enum JoinAction {
      NONE,
      SEARCH,
      CRAFT;
   }

   @Environment(EnvType.CLIENT)
   public static enum Mode {
      IDLE,
      PLAYER_PAUSE,
      AUTO_WAIT_JOIN,
      AUTO_WAIT_BUDGET,
      BUY_OPEN,
      BUY_READ,
      BUY_CONFIRM,
      CRAFT,
      CRAFT_MILK,
      CRAFT_OPEN_TABLE,
      CRAFT_FILL,
      INVIS_OPEN,
      INVIS_READ,
      INVIS_CONFIRM,
      INVIS_DRINK,
      SELL_PREPARE,
      SELL_SEND,
      STORAGE_OPEN,
      STORAGE_CLICK,
      STORAGE_TAKE,
      SELL;
   }
}
