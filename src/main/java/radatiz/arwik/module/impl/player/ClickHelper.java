package radatiz.arwik.module.impl.player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import org.joml.Vector2f;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.FreeLookUtil;
import radatiz.arwik.manager.rotation.Rotation;
import radatiz.arwik.manager.rotation.RotationProcess;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.module.impl.render.SwingAnimation;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.Keyboard;
import radatiz.arwik.utils.math.MathUtil;
import radatiz.arwik.utils.math.StopGPT;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Click Helper",
   desc = "Помогает кликать по клавише (автокликер)",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class ClickHelper extends Module {
   public BindSetting friend = new BindSetting(this, "Клавиша добавления в друзья", -1);
   public BindSetting perka = new BindSetting(this, "Клавиша кидание Эндер жемчуга", -1);
   public BindSetting coordsKey = new BindSetting(this, "Клавиша координат", -1);
   public final BindSetting chorusKey = new BindSetting(this, "Клавиша хоруса", -1);
   public final BindSetting expKey = new BindSetting(this, "Клавиша опыта", -1);
   public ModeSetting type = new ModeSetting(this, "Режим", "FunTime", "HolyWorld");
   public final BindSetting eyeKey = new BindSetting(this, "Клавиша дезки", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting sugarKey = new BindSetting(this, "Клавиша явки", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting snowKey = new BindSetting(this, "Клавиша снежка", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting plastKey = new BindSetting(this, "Клавиша пласта", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting trapKey = new BindSetting(this, "Клавиша трапки", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting windKey = new BindSetting(this, "Клавиша з.ветра", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting bojAurakey = new BindSetting(this, "Клавиша бож.ауры", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting keySerka = new BindSetting(this, "Клавиша радейки", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting keyHilka = new BindSetting(this, "Клавиша бож.воды", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting palladinKey = new BindSetting(this, "Клавиша Палладина", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting assassinKey = new BindSetting(this, "Клавиша Ассасина", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting sleepKey = new BindSetting(this, "Клавиша Снотворного", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting angerKey = new BindSetting(this, "Клавиша Гнева", -1).setVisible(() -> this.type.is("FunTime"));
   public final BindSetting holyStunKey = new BindSetting(this, "Клавиша стана", -1).setVisible(() -> this.type.is("HolyWorld"));
   public final BindSetting holyTrapKey = new BindSetting(this, "Клавиша трапки", -1).setVisible(() -> this.type.is("HolyWorld"));
   public final BindSetting holyExplosiveTrapKey = new BindSetting(this, "Клавиша взрывной трапки", -1).setVisible(() -> this.type.is("HolyWorld"));
   public final BindSetting holyExplosiveKey = new BindSetting(this, "Клавиша взрывной штуки", -1).setVisible(() -> this.type.is("HolyWorld"));
   public final BindSetting holySnowKey = new BindSetting(this, "Клавиша кома снега", -1).setVisible(() -> this.type.is("HolyWorld"));
   public boolean expHeld = false;
   public int expSlot = -1;
   public int expOldSlot = -1;
   public int expStep = 0;
   public final StopGPT expTimer = new StopGPT();
   public int oldSlot = -1;
   public int step = 0;
   public final StopGPT timer = new StopGPT();
   public boolean chorusHeld = false;
   public int chorusSlot = -1;
   public int chorusOldSlot = -1;
   public int chorusStep = 0;
   public final StopGPT chorusTimer = new StopGPT();
   public int itemSlot = -1;
   public Item targetItem = null;
   public String targetName = null;
   public final Map<Item, Float> animations = new HashMap<>();
   public final Map<Item, long[]> cdTracker = new ConcurrentHashMap<>();
   public static final int HUD_COLS = 20;
   public static final int HUD_CW = 24;
   public static final int HUD_CH = 24;
   public static final int HUD_GAP = 1;
   public static final float BADGE_PAD_X = 4.0F;
   public static final float BADGE_PAD_Y = 3.0F;
   public static final float BADGE_FONT = 5.0F;
   public final Map<Item, Animation> cdAnimations = new HashMap<>();
   public static final Item[] CD_ITEMS = new Item[]{
      Items.ENDER_EYE,
      Items.SUGAR,
      Items.SNOWBALL,
      Items.DRIED_KELP,
      Items.NETHERITE_SCRAP,
      Items.WIND_CHARGE,
      Items.PHANTOM_MEMBRANE,
      Items.NETHER_STAR,
      Items.POPPED_CHORUS_FRUIT,
      Items.PRISMARINE_SHARD,
      Items.FIRE_CHARGE
   };

   public static ClickHelper getInstance() {
      return Instance.get(ClickHelper.class);
   }

   @EventHandler
   public void onKey(EventKey e) {
      if (mc.player != null && mc.world != null) {
         this.rfVzqV(e.getKey());
      }
   }

   public void kwr7Hb() {
      this.itemSlot = -1;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (stack.getItem() == Items.ENDER_PEARL) {
            this.itemSlot = i;
            break;
         }
      }

      if (this.itemSlot == -1) {
         mc.player.sendMessage(Text.literal("Перл не найден!").formatted(Formatting.RED), true);
      } else {
         this.oldSlot = mc.player.getInventory().getSelectedSlot();
         this.timer.reset();
         this.step = 1;
      }
   }

   public void cEcLt9(boolean state) {
      KeyBinding[] movementKeys = new KeyBinding[]{mc.options.forwardKey, mc.options.backKey, mc.options.leftKey, mc.options.rightKey, mc.options.jumpKey};
      long handle = mc.getWindow().getHandle();

      for (KeyBinding keyBinding : movementKeys) {
         boolean pressed = state && InputUtil.isKeyPressed(mc.getWindow(), keyBinding.getDefaultKey().getCode());
         keyBinding.setPressed(pressed);
      }
   }

   public void D1VwSop() {
      if (mc.player != null) {
         mc.player.networkHandler.sendChatMessage("/cc " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
      }
   }

   @Override
   public void onDisable() {
      this.step = 0;
      if (this.chorusStep != 0) {
         this.uSqgniXGGHi();
      }

      this.chorusHeld = false;
      super.onDisable();
   }

   public void magUUz() {
      if (AttackAura.target == null) {
         HitResult hitResult = mc.crosshairTarget;
         if (hitResult != null && hitResult.getType() == Type.ENTITY) {
            if (((EntityHitResult)hitResult).getEntity() instanceof PlayerEntity player) {
               String name = player.getName().getString();
               if (!Client.get().friendManager().isFriend(name)) {
                  Client.get().friendManager().add(name);
               } else {
                  Client.get().friendManager().remove(name);
               }
            }
         }
      }
   }

   @EventHandler
   public void onCooldownTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         for (Item item : CD_ITEMS) {
            boolean isCD = mc.player.getItemCooldownManager().isCoolingDown(item.getDefaultStack());
            long[] info = this.cdTracker.get(item);
            if (isCD) {
               if (info == null) {
                  this.cdTracker.put(item, new long[]{mc.world.getTime(), -1L});
               } else if (info[1] < 0L) {
                  float progress = mc.player.getItemCooldownManager().getCooldownProgress(item.getDefaultStack(), 0.0F);
                  long elapsed = mc.world.getTime() - info[0];
                  if (elapsed > 0L && progress > 0.0F && progress < 1.0F) {
                     long total = Math.round((float)elapsed / (1.0F - progress));
                     if (total > 0L) {
                        info[1] = total;
                     }
                  }
               }
            } else if (info != null) {
               this.cdTracker.remove(item);
            }
         }
      }
   }

   public void rfVzqV(int key) {
      if (key == this.friend.get() && key != -1) {
         this.magUUz();
      }

      if (key != -1 && this.step == 0 && this.chorusSlot == -1) {
         Item toUse = null;
         if (key == this.perka.get()) {
            toUse = Items.ENDER_PEARL;
         }

         if (this.type.is("FunTime")) {
            if (key == this.sugarKey.get()) {
               toUse = Items.SUGAR;
            } else if (key == this.eyeKey.get()) {
               toUse = Items.ENDER_EYE;
            } else if (key == this.snowKey.get()) {
               toUse = Items.SNOWBALL;
            } else if (key == this.plastKey.get()) {
               toUse = Items.DRIED_KELP;
            } else if (key == this.trapKey.get()) {
               toUse = Items.NETHERITE_SCRAP;
            } else if (key == this.windKey.get()) {
               toUse = Items.WIND_CHARGE;
            } else if (key == this.bojAurakey.get()) {
               toUse = Items.PHANTOM_MEMBRANE;
            }

            if (key == this.keyHilka.get()) {
               RotationProcess.update(
                  new Rotation(mc.player.getYaw() + MathUtil.randomValue(-3.0F, 3.0F), 80.0F + MathUtil.randomValue(2.0F, 8.0F)), 360.0F, 360.0F, 2, 200
               );
               this.u7Ouuoovi3("Святая вода");
               return;
            }

            if (key == this.keySerka.get()) {
               this.u7Ouuoovi3("Зелье Радиации");
               return;
            }

            if (key == this.palladinKey.get()) {
               RotationProcess.update(
                  new Rotation(mc.player.getYaw() + MathUtil.randomValue(-3.0F, 3.0F), 80.0F + MathUtil.randomValue(2.0F, 8.0F)), 360.0F, 360.0F, 2, 200
               );
               this.u7Ouuoovi3("Зелье Палладина");
               return;
            }

            if (key == this.assassinKey.get()) {
               RotationProcess.update(
                  new Rotation(mc.player.getYaw() + MathUtil.randomValue(-3.0F, 3.0F), 80.0F + MathUtil.randomValue(2.0F, 8.0F)), 360.0F, 360.0F, 2, 200
               );
               this.u7Ouuoovi3("Зелье Ассасина");
               return;
            }

            if (key == this.sleepKey.get()) {
               this.u7Ouuoovi3("Снотворное");
               return;
            }

            if (key == this.angerKey.get()) {
               RotationProcess.update(
                  new Rotation(mc.player.getYaw() + MathUtil.randomValue(-3.0F, 3.0F), 80.0F + MathUtil.randomValue(2.0F, 8.0F)), 360.0F, 360.0F, 2, 200
               );
               this.u7Ouuoovi3("Зелье Гнева");
               return;
            }

            if (toUse != null) {
               this.eCSXXMl(toUse);
            }
         } else if (this.type.is("HolyWorld")) {
            if (key == this.holyStunKey.get()) {
               toUse = Items.NETHER_STAR;
            } else if (key == this.holyTrapKey.get()) {
               toUse = Items.POPPED_CHORUS_FRUIT;
            } else if (key == this.holyExplosiveTrapKey.get()) {
               toUse = Items.PRISMARINE_SHARD;
            } else if (key == this.holyExplosiveKey.get()) {
               toUse = Items.FIRE_CHARGE;
            } else if (key == this.holySnowKey.get()) {
               toUse = Items.SNOWBALL;
            }

            if (toUse != null) {
               this.eCSXXMl(toUse);
            }
         }
      }
   }

   public void IDPr3w9Eo() {
      if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
         int ek = this.expKey.get();
         if (ek == -1) {
            if (this.expStep != 0) {
               this.GvNIoM();
            }

            this.expHeld = false;
         } else {
            boolean nowPressed = InputUtil.isKeyPressed(mc.getWindow(), ek);
            if (!this.expHeld && nowPressed && this.step == 0 && this.expStep == 0) {
               int slot = -1;

               for (int i = 0; i < 36; i++) {
                  if (mc.player.getInventory().getStack(i).getItem() == Items.EXPERIENCE_BOTTLE) {
                     slot = i;
                     break;
                  }
               }

               if (slot == -1) {
                  mc.player.sendMessage(Text.literal("Опыт не найден!").formatted(Formatting.RED), true);
               } else {
                  this.expSlot = slot;
                  this.expOldSlot = mc.player.getInventory().getSelectedSlot();
                  this.expStep = 1;
                  this.expTimer.reset();
               }
            }

            this.expHeld = nowPressed;
            if (this.expStep == 2 && !nowPressed) {
               this.expStep = 3;
               this.expTimer.reset();
            }

            switch (this.expStep) {
               case 1:
                  if (this.expSlot > 9) {
                     this.cEcLt9(false);
                  }

                  if (this.expTimer.hasTimePassed(50L)) {
                     if (this.expSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.expSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        this.cEcLt9(true);
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.expSlot, this.expOldSlot, SlotActionType.SWAP, mc.player);
                     }

                     this.expStep = 2;
                  }
                  break;
               case 2:
                  mc.options.useKey.setPressed(true);
                  RotationProcess.update(new Rotation(FreeLookUtil.freeYaw, 90.0F), 90.0F, 90.0F, 2, 25);
                  break;
               case 3:
                  mc.options.useKey.setPressed(false);
                  if (this.expSlot > 9) {
                     this.cEcLt9(false);
                  }

                  if (this.expTimer.hasTimePassed(50L)) {
                     if (this.expSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.expOldSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.expSlot, this.expOldSlot, SlotActionType.SWAP, mc.player);
                        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                        mc.player.closeHandledScreen();
                        this.cEcLt9(true);
                     }

                     this.expSlot = -1;
                     this.expStep = 0;
                  }
            }
         }
      }
   }

   public void GvNIoM() {
      if (mc.player != null && this.expSlot != -1) {
         if (this.expSlot < 9) {
            mc.player.getInventory().setSelectedSlot(this.expOldSlot);
            mc.interactionManager.syncSelectedSlot();
         } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.expSlot, this.expOldSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            mc.player.closeHandledScreen();
         }

         this.cEcLt9(true);
      }

      this.expSlot = -1;
      this.expStep = 0;
   }

   public void eCSXXMl(Item item) {
      if (mc.player != null) {
         this.targetName = null;
         this.targetItem = item;
         this.AThy9SYqxy();
      }
   }

   public void u7Ouuoovi3(String name) {
      if (mc.player != null) {
         this.targetItem = null;
         this.targetName = name.toLowerCase();
         this.AThy9SYqxy();
      }
   }

   public void AThy9SYqxy() {
      this.itemSlot = -1;

      for (int i = 0; i < 36; i++) {
         ItemStack stack = mc.player.getInventory().getStack(i);
         if (!stack.isEmpty()) {
            if (this.targetName != null) {
               String stackName = stack.getName().getString().toLowerCase();
               if (stackName.contains(this.targetName)) {
                  this.itemSlot = i;
                  break;
               }
            } else if (this.targetItem != null && stack.getItem() == this.targetItem) {
               this.itemSlot = i;
               break;
            }
         }
      }

      if (this.itemSlot == -1) {
         String msg = this.targetName != null ? this.targetName : this.targetItem.getName().getString();
         mc.player.sendMessage(Text.literal("Предмет [" + msg + "] не найден!").formatted(Formatting.RED), true);
      } else {
         this.oldSlot = mc.player.getInventory().getSelectedSlot();
         this.timer.reset();
         this.step = 1;
      }
   }

   public BindSetting[] tAbOeRRr() {
      return this.type.is("HolyWorld")
         ? new BindSetting[]{
            this.perka, this.holyStunKey, this.holyTrapKey, this.holyExplosiveTrapKey, this.holyExplosiveKey, this.holySnowKey, this.chorusKey
         }
         : new BindSetting[]{this.perka, this.eyeKey, this.sugarKey, this.snowKey, this.plastKey, this.trapKey, this.windKey, this.bojAurakey, this.chorusKey};
   }

   public Item[] XvOebxoqTZ7() {
      return this.type.is("HolyWorld")
         ? new Item[]{
            Items.ENDER_PEARL, Items.NETHER_STAR, Items.POPPED_CHORUS_FRUIT, Items.PRISMARINE_SHARD, Items.FIRE_CHARGE, Items.SNOWBALL, Items.CHORUS_FRUIT
         }
         : new Item[]{
            Items.ENDER_PEARL,
            Items.ENDER_EYE,
            Items.SUGAR,
            Items.SNOWBALL,
            Items.DRIED_KELP,
            Items.NETHERITE_SCRAP,
            Items.WIND_CHARGE,
            Items.PHANTOM_MEMBRANE,
            Items.CHORUS_FRUIT
         };
   }

   public List<Integer> LwUQV9(BindSetting[] keys) {
      List<Integer> active = new ArrayList<>();

      for (int i = 0; i < keys.length; i++) {
         if (keys[i].get() != -1) {
            active.add(i);
         }
      }

      return active;
   }

   public float gbR82lLqK(int key) {
      return Fonts.sf_regular.getWidth(Keyboard.keyName(key), 5.0F) + 8.0F;
   }

   public float[] OmJADlW7(List<Integer> active, BindSetting[] keys) {
      float[] xs = new float[active.size()];
      float x = 0.0F;

      for (int n = 0; n < active.size(); n++) {
         if (n % 20 == 0) {
            x = 0.0F;
         } else {
            float prev = this.gbR82lLqK(keys[active.get(n - 1)].get());
            float cur = this.gbR82lLqK(keys[active.get(n)].get());
            x += Math.max(24.0F, (prev + cur) / 2.0F) + 1.0F;
         }

         xs[n] = x;
      }

      return xs;
   }

   public Vector2f getHudSize() {
      BindSetting[] keys = this.tAbOeRRr();
      List<Integer> active = this.LwUQV9(keys);
      if (active.isEmpty()) {
         return new Vector2f(0.0F, 0.0F);
      } else {
         float S = InterFace.getInstance().sizeHud.getValue();
         float[] xs = this.OmJADlW7(active, keys);
         float scaledHUD_CW = 24.0F * S;
         float scaledHUD_CH = 24.0F * S;
         float scaledHUD_GAP = 1.0F * S;
         float width = 0.0F;

         for (int n = 0; n < active.size(); n++) {
            float bw = this.gbR82lLqK(keys[active.get(n)].get()) * S;
            float scaledX = xs[n] * S;
            width = Math.max(width, scaledX + Math.max(scaledHUD_CW, scaledHUD_CW / 2.0F + bw / 2.0F));
         }

         int rows = (active.size() + 20 - 1) / 20;
         return new Vector2f(width, rows * scaledHUD_CH + (rows - 1) * scaledHUD_GAP);
      }
   }

   public void renderHud(DrawContext ctx, float sx, float sy) {
      if (mc.player != null && mc.world != null) {
         BindSetting[] keys = this.tAbOeRRr();
         Item[] its = this.XvOebxoqTZ7();
         List<Integer> active = this.LwUQV9(keys);
         if (!active.isEmpty()) {
            float S = InterFace.getInstance().sizeHud.getValue();
            float CW = 20.0F * S;
            float CH = 20.0F * S;
            float TH = 0.0F * S;
            float GAP = 1.0F * S;
            float[] xs = this.OmJADlW7(active, keys);

            for (int n = 0; n < active.size(); n++) {
               int idx = active.get(n);
               int key = keys[idx].get();
               Item item = its[idx];
               int row = n / 20;
               float cx = sx + xs[n] * S;
               float cy = sy + row * (CH + TH + GAP);
               RenderUtil.Render2D.glow(cx, cy, CW, CH - 0.5F * S, ColorUtil.getColor(0, 0.1F), 5.0F * S, 12.0F * S, 1.0F);
               RenderUtil.Blur.blur(cx, cy, CW, CH, 1.0F, 5.0F * S, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue()));
               Animation cdAnim = this.cdAnimations.computeIfAbsent(item, i -> new Animation());
               cdAnim.update();
               cdAnim.run(mc.player.getItemCooldownManager().getCooldownProgress(item.getDefaultStack(), 0.0F), 0.12F, Easings.LINEAR);
               float fill = MathUtil.clamp(cdAnim.get(), 0.0F, 1.0F);
               if (fill > 0.001F) {
                  float fh = CH * fill;
                  float top = 5.0F * S * MathUtil.clamp((fill - 0.85F) / 0.15F, 0.0F, 1.0F);
                  RenderUtil.Render2D.rect(cx, cy + CH - fh, CW, fh, ColorUtil.getColor(80, 10, 10, 0.7F), top, top, 5.0F * S, 5.0F * S);
               }

               float targetScale = 2.0F;
               float currentScale = mc.getWindow().getScaleFactor();
               float scaleFix = targetScale / currentScale;
               ctx.getMatrices().pushMatrix();
               ctx.getMatrices().translate((cx + CW / 2.0F) * scaleFix, (cy + CH / 2.0F - 1.0F * S) * scaleFix);
               ctx.getMatrices().scale(scaleFix * 0.5F * S, scaleFix * 0.5F * S);
               ctx.drawItem(new ItemStack(item), -8, -9);
               ctx.getMatrices().popMatrix();
               String cnt = "x" + this.Xhwm5YP(item);
               float cntSize = 5.0F * S;
               float cntW = Fonts.sf_regular.getWidth(cnt, cntSize);
               Fonts.sf_regular.draw(cnt, cx + CW - cntW - 3.0F * S, cy + CH - 8.0F * S, cntSize, ThemeColor.getTextColor());
               float ty = cy + CH + GAP;
               RenderUtil.Render2D.rect(cx, ty, CW, TH, -870835936, 2.0F * S);
               boolean onCD = mc.player.getItemCooldownManager().isCoolingDown(item.getDefaultStack());
               float remain = 0.0F;
               float maxSec = 0.0F;
               if (onCD) {
                  long[] info = this.cdTracker.get(item);
                  if (info != null && info[1] > 0L) {
                     float progress = mc.player.getItemCooldownManager().getCooldownProgress(item.getDefaultStack(), 0.0F);
                     maxSec = (float)info[1] / 20.0F;
                     remain = progress * maxSec;
                  }
               }

               String keyText = Keyboard.keyName(key);
               float scaledBadgeFont = 5.0F * S;
               float textHeight = Fonts.sf_regular.getHeight(scaledBadgeFont);
               float CW2 = this.gbR82lLqK(key) * S;
               float CH2 = textHeight + 6.0F * S;
               float rectX = cx - CW2 / 2.0F + CW / 2.0F;
               float rectY = cy - CH2 / 2.0F - 9.0F * S;
               RenderUtil.Render2D.glow(rectX, rectY, CW2, CH2 - 0.5F * S, ColorUtil.getColor(0, 0.1F), 4.0F * S, 7.0F * S, 1.0F);
               RenderUtil.Blur.blur(rectX, rectY, CW2, CH2, 1.0F, 4.0F * S, ColorUtil.replAlpha(-16777216, InterFace.getInstance().alphaHUD.getValue()));
               Fonts.sf_regular.drawCentered(keyText, cx + CW / 2.0F, cy - textHeight / 2.0F - 9.0F * S, scaledBadgeFont, ThemeColor.getTextColor());
            }
         }
      }
   }

   public String kLuvrEyI(int key) {
      if (key <= 0) {
         return "";
      } else {
         try {
            String name = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString();
            return (name.length() <= 3 ? name : String.valueOf(name.charAt(0))).toUpperCase();
         } catch (Exception var3) {
            return "?";
         }
      }
   }

   public int Xhwm5YP(Item item) {
      if (mc.player == null) {
         return 0;
      } else {
         int n = 0;

         for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.getItem() == item) {
               n += s.getCount();
            }
         }

         return n;
      }
   }

   public void txVutelkXVO() {
      if (mc.player != null && mc.interactionManager != null && mc.currentScreen == null) {
         int ck = this.chorusKey.get();
         if (ck == -1) {
            if (this.chorusStep != 0) {
               this.uSqgniXGGHi();
            }

            this.chorusHeld = false;
         } else {
            boolean nowPressed = InputUtil.isKeyPressed(mc.getWindow(), ck);
            if (!this.chorusHeld && nowPressed && this.step == 0 && this.chorusStep == 0) {
               int slot = -1;

               for (int i = 0; i < 36; i++) {
                  if (mc.player.getInventory().getStack(i).getItem() == Items.CHORUS_FRUIT) {
                     slot = i;
                     break;
                  }
               }

               if (slot == -1) {
                  mc.player.sendMessage(Text.literal("Хорус не найден!").formatted(Formatting.RED), true);
               } else {
                  this.chorusSlot = slot;
                  this.chorusOldSlot = mc.player.getInventory().getSelectedSlot();
                  this.chorusStep = 1;
                  this.chorusTimer.reset();
               }
            }

            this.chorusHeld = nowPressed;
            if (this.chorusStep == 2 && !nowPressed) {
               this.chorusStep = 3;
               this.chorusTimer.reset();
            }

            switch (this.chorusStep) {
               case 1:
                  if (this.chorusSlot > 9) {
                     this.cEcLt9(false);
                  }

                  if (this.chorusTimer.hasTimePassed(50L)) {
                     if (this.chorusSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.chorusSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        this.cEcLt9(true);
                        mc.interactionManager
                           .clickSlot(mc.player.playerScreenHandler.syncId, this.chorusSlot, this.chorusOldSlot, SlotActionType.SWAP, mc.player);
                     }

                     this.chorusStep = 2;
                  }
                  break;
               case 2:
                  mc.options.useKey.setPressed(true);
                  break;
               case 3:
                  mc.options.useKey.setPressed(false);
                  if (this.chorusSlot > 9) {
                     this.cEcLt9(false);
                  }

                  if (this.chorusTimer.hasTimePassed(50L)) {
                     if (this.chorusSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.chorusOldSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        mc.interactionManager
                           .clickSlot(mc.player.playerScreenHandler.syncId, this.chorusSlot, this.chorusOldSlot, SlotActionType.SWAP, mc.player);
                        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                        mc.player.closeHandledScreen();
                        this.cEcLt9(true);
                     }

                     this.chorusSlot = -1;
                     this.chorusStep = 0;
                  }
            }
         }
      }
   }

   public void uSqgniXGGHi() {
      if (mc.player != null && this.chorusSlot != -1) {
         if (this.chorusSlot < 9) {
            mc.player.getInventory().setSelectedSlot(this.chorusOldSlot);
            mc.interactionManager.syncSelectedSlot();
         } else {
            mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.chorusSlot, this.chorusOldSlot, SlotActionType.SWAP, mc.player);
            mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
            mc.player.closeHandledScreen();
         }

         this.cEcLt9(true);
      }

      this.chorusSlot = -1;
      this.chorusStep = 0;
   }

   @EventHandler
   public void onUpdate2(EventUpdate e) {
      if (mc.player != null && mc.interactionManager != null) {
         this.txVutelkXVO();
         this.IDPr3w9Eo();
         if (this.step != 0) {
            this.cEcLt9(false);
            AttackAura.stoptick = 3;
            if (this.timer.hasTimePassed(50L)) {
               this.timer.reset();
               switch (this.step) {
                  case 1:
                     RotationProcess.update(
                        new Rotation(mc.gameRenderer.getCamera().getYaw(), mc.gameRenderer.getCamera().getPitch()),
                        MathUtil.randomLerp(400.0F, 900.0F),
                        MathUtil.randomLerp(400.0F, 900.0F),
                        (int)MathUtil.randomLerp(4.0F, 7.0F),
                        100
                     );
                     if (this.itemSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.itemSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.itemSlot, this.oldSlot, SlotActionType.SWAP, mc.player);
                     }

                     this.step = 2;
                     break;
                  case 2:
                     SwingAnimation.interactItem(Hand.MAIN_HAND);
                     this.step = 3;
                     break;
                  case 3:
                     if (this.itemSlot < 9) {
                        mc.player.getInventory().setSelectedSlot(this.oldSlot);
                        mc.interactionManager.syncSelectedSlot();
                     } else {
                        mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, this.itemSlot, this.oldSlot, SlotActionType.SWAP, mc.player);
                     }

                     this.step = 4;
                     break;
                  case 4:
                     if (this.itemSlot >= 9) {
                        mc.player.networkHandler.sendPacket(new CloseHandledScreenC2SPacket(mc.player.playerScreenHandler.syncId));
                        mc.player.closeHandledScreen();
                     }

                     this.cEcLt9(true);
                     this.step = 0;
                     this.targetItem = null;
                     this.targetName = null;
               }
            }
         }
      }
   }
}
