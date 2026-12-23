package radatiz.arwik.module.impl.display;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector2f;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.MousePressEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.DragSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.module.impl.display.interfaceimpl.ArrayListHud;
import radatiz.arwik.module.impl.display.interfaceimpl.Information;
import radatiz.arwik.module.impl.display.interfaceimpl.KeyBinds;
import radatiz.arwik.module.impl.display.interfaceimpl.MusicHud;
import radatiz.arwik.module.impl.display.interfaceimpl.Notify;
import radatiz.arwik.module.impl.display.interfaceimpl.Potions;
import radatiz.arwik.module.impl.display.interfaceimpl.TargetHud;
import radatiz.arwik.module.impl.display.interfaceimpl.UseTrackerHud;
import radatiz.arwik.module.impl.display.interfaceimpl.WaterMark;
import radatiz.arwik.module.impl.player.ClickHelper;
import radatiz.arwik.utils.other.Instance;

@ModuleInfo(
   name = "Inter Face",
   desc = "Настройка интерфейса (HUD) клиента",
   category = Category.RENDER,
   autoEnabled = true
)
@Environment(EnvType.CLIENT)
public class InterFace extends Module {
   public static final int HUD_BLACK = -16777216;
   public MultiBooleanSetting element = new MultiBooleanSetting(
      this,
      "Элементы",
      new BooleanSetting("Water mark", true),
      new BooleanSetting("Information", true),
      new BooleanSetting("Key Binds", true),
      new BooleanSetting("Potions", true),
      new BooleanSetting("Music Player", true),
      new BooleanSetting("ArrayList", true),
      new BooleanSetting("Notifications", true),
      new BooleanSetting("Target Hud", true),
      new BooleanSetting("Item hud", true),
      new BooleanSetting("Use Tracker", true)
   );
   public SliderSetting volume = new SliderSetting(this, "Громкость уведомления", 0.5F, 0.1F, 1.0F, 0.1F);
   public ModeSetting typeNotify = new ModeSetting(this, "Тип уведомления", "Первый", "Второй", "Третий");
   public SliderSetting sizeHud = new SliderSetting(this, "Размер интерфейса", 1.0F, 0.5F, 1.5F, 0.05F);
   public SliderSetting alphaHUD = new SliderSetting(this, "Прозрачность худа", 0.6F, 0.0F, 0.9F, 0.1F);
   public BooleanSetting notifyEffects = new BooleanSetting(this, "эффектах", true);
   public BooleanSetting notifyModules = new BooleanSetting(this, "модулях", true);
   public BooleanSetting notifyArmor = new BooleanSetting(this, "броне", true);
   public DragSetting waterMark = new DragSetting(this, "WaterMark", new Vector2f(10.0F, 10.0F));
   public DragSetting information = new DragSetting(this, "Information", new Vector2f(10.0F, 30.0F));
   public DragSetting keyBind = new DragSetting(this, "Key Binds", new Vector2f(10.0F, 50.0F));
   public DragSetting potion = new DragSetting(this, "Potions", new Vector2f(90.0F, 50.0F));
   public DragSetting music = new DragSetting(this, "Music Player", new Vector2f(10.0F, 400.0F));
   public DragSetting arrayList = new DragSetting(this, "ArrayList", new Vector2f(90.0F, 40.0F));
   public DragSetting notifications = new DragSetting(this, "Notifications", new Vector2f(0.0F, 200.0F));
   public DragSetting targetHudDrag = new DragSetting(this, "Target Hud", new Vector2f(90.0F, 40.0F));
   public DragSetting itemHud = new DragSetting(this, "Item hud", new Vector2f(200.0F, 90.0F));
   public DragSetting useTracker = new DragSetting(this, "Use Tracker", new Vector2f(200.0F, 120.0F));
   public final WaterMark waterMarkElemnt = new WaterMark();
   public final Information informationElemnt = new Information();
   public final KeyBinds keyBinds = new KeyBinds();
   public final Potions potions = new Potions();
   public final MusicHud musicHud = new MusicHud();
   public final ArrayListHud arrayListHud = new ArrayListHud();
   public final Notify notifyHud = new Notify();
   public final TargetHud targetHud = new TargetHud();
   public final UseTrackerHud useTrackerHud = new UseTrackerHud();

   public static InterFace getInstance() {
      return Instance.get(InterFace.class);
   }

   public InterFace() {
      this.notifications.lockX = true;
   }

   @Override
   public void onDisable() {
      this.musicHud.shutdown();
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      if (mc.player != null && mc.world != null && this.isEnabled()) {
         if (this.element.getValue("Music Player")) {
            this.musicHud.onTick();
         }

         if (this.element.getValue("Notifications")) {
            this.notifyHud.onTick(this.notifyModules, this.notifyArmor, this.notifyEffects);
         }
      }
   }

   @EventHandler
   public void onMousePress(MousePressEvent event) {
      if (this.isEnabled()) {
         if (this.element.getValue("Music Player")) {
            this.musicHud.onMouseClick(event);
         }
      }
   }

   @EventHandler
   public void onDisplayEvent(EventDisplay eventDisplay) {
      if (mc.player != null && mc.world != null && this.isEnabled()) {
         if (this.element.getValue("Potions")) {
            this.potions.onRender(this.potion, this, eventDisplay);
         }

         if (this.element.getValue("Information")) {
            this.informationElemnt.onRender(this.information, this);
         }

         if (this.element.getValue("Key Binds")) {
            this.keyBinds.onRender(this.keyBind, this);
         }

         if (this.element.getValue("Water mark")) {
            this.waterMarkElemnt.onRender(this.waterMark, this);
         }

         if (this.element.getValue("Music Player")) {
            this.musicHud.onRender(this.music, this);
         }

         if (this.element.getValue("ArrayList")) {
            this.arrayListHud.onRender(this.arrayList, this);
         }

         if (this.element.getValue("Notifications")) {
            this.notifyHud.onRender(this.notifications, this, eventDisplay);
         }

         if (this.element.getValue("Target Hud")) {
            this.targetHud.onRender(this.targetHudDrag, this, eventDisplay);
         }

         if (this.element.getValue("Use Tracker")) {
            this.useTrackerHud.onRender(this.useTracker, this);
         }

         if (this.element.getValue("Item hud")) {
            Vector2f size = ClickHelper.getInstance().getHudSize();
            this.itemHud.size.set(size.x, size.y);
            ClickHelper.getInstance().renderHud(eventDisplay.getDrawContext(), this.itemHud.position.x, this.itemHud.position.y);
         }
      }
   }
}
