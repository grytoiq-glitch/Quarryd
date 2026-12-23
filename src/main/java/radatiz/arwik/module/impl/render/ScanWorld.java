package radatiz.arwik.module.impl.render;

import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.manager.event_impl.AttackEvent;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.shader.ScanWorldRenderer;

@ModuleInfo(
   name = "Scan World",
   category = Category.RENDER,
   desc = "Сканирующая волна по миру"
)
@Environment(EnvType.CLIENT)
public class ScanWorld extends Module {
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -11477761).setVisible(() -> this.typeColor.is("Свой"));
   public BooleanSetting periodic = new BooleanSetting(this, "Периодически", true);
   public SliderSetting interval = new SliderSetting(this, "Интервал", 3.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.periodic.getValue());
   public BooleanSetting onTotem = new BooleanSetting(this, "При тотеме", true);
   public BooleanSetting onKill = new BooleanSetting(this, "При убийстве", true);
   public SliderSetting duration = new SliderSetting(this, "Длительность", 2.5F, 0.5F, 8.0F, 0.1F);
   public SliderSetting width = new SliderSetting(this, "Ширина", 10.0F, 1.0F, 32.0F, 1.0F);
   public SliderSetting maxRadius = new SliderSetting(this, "Радиус", 80.0F, 10.0F, 256.0F, 2.0F);
   public static final byte DEATH_STATUS = 3;
   public static final byte TOTEM_STATUS = 35;
   public static final long KILL_WINDOW_MS = 6500L;
   public long lastTriggerTime;
   public int lastTargetId = -1;
   public long lastAttackTime;

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void onEnable() {
      this.lastTargetId = -1;
      if (mc.player != null) {
         this.lastTriggerTime = System.currentTimeMillis();
         ScanWorldRenderer.getInstance().startScan(mc.player.getEntityPos());
      }
   }

   @Override
   public void onDisable() {
      ScanWorldRenderer.getInstance().stopScan();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent e) {
      this.lastTargetId = -1;
      ScanWorldRenderer.getInstance().stopScan();
   }

   @EventHandler
   public void onTick(EventTick e) {
      if (mc.player != null && mc.world != null) {
         if (this.periodic.getValue()) {
            long now = System.currentTimeMillis();
            long intervalMs = (long)(this.interval.getValue() * 1000.0F);
            if (now - this.lastTriggerTime >= intervalMs) {
               Vec3d center = mc.player.getEntityPos();
               ScanWorldRenderer.getInstance().startScan(center);
               this.lastTriggerTime = now;
            }
         }
      }
   }

   @EventHandler
   public void onAttack(AttackEvent e) {
      if (e.getTarget() instanceof LivingEntity living && living != mc.player) {
         this.lastTargetId = living.getId();
         this.lastAttackTime = System.currentTimeMillis();
      }
   }

   @EventHandler
   public void onPacket(EventPacket e) {
      if (e.getPacket() instanceof EntityStatusS2CPacket packet) {
         if (mc.world != null) {
            if (packet.getStatus() == 35 && this.onTotem.getValue()) {
               Entity entity = packet.getEntity(mc.world);
               if (entity == null) {
                  return;
               }

               ScanWorldRenderer.getInstance().startScan(entity.getEntityPos());
            } else if (packet.getStatus() == 3 && this.onKill.getValue()) {
               if (!(packet.getEntity(mc.world) instanceof LivingEntity living)) {
                  return;
               }

               if (living.getId() != this.lastTargetId) {
                  return;
               }

               if (System.currentTimeMillis() - this.lastAttackTime > 6500L) {
                  return;
               }

               this.lastTargetId = -1;
               ScanWorldRenderer.getInstance().startScan(living.getEntityPos());
            }
         }
      }
   }

   @EventHandler
   public void onRender3D(EventRender3D e) {
      if (mc.player != null && mc.world != null) {
         int col = this.getColor();
         int r = col >> 16 & 0xFF;
         int g = col >> 8 & 0xFF;
         int b = col & 0xFF;
         ScanWorldRenderer renderer = ScanWorldRenderer.getInstance();
         renderer.setDuration(this.duration.getValue());
         renderer.setWidth(this.width.getValue());
         renderer.setMaxRadius(this.maxRadius.getValue());
         renderer.setOuterColor(new Color(r, g, b, 90));
         renderer.setMidColor(new Color(r, g, b, 90));
         renderer.setInnerColor(new Color(r, g, b, 180));
         renderer.setScanlineColor(new Color(r, g, b, 90));
         renderer.render(
            e.getMatrixStack().peek().getPositionMatrix(), mc.gameRenderer.getBasicProjectionMatrix(((Integer)mc.options.getFov().getValue()).floatValue())
         );
      }
   }
}
