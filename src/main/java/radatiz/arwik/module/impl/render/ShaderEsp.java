package radatiz.arwik.module.impl.render;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.preview.ModulePreview;
import radatiz.arwik.module.api.preview.PreviewContext;
import radatiz.arwik.module.api.preview.PreviewSettings;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.ButtonSetting;
import radatiz.arwik.module.api.settings.impl.ColorSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.api.settings.impl.SliderSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.ShaderEspOutlinePipeline;
import radatiz.arwik.utils.render.ShaderEspRenderer;

@ModuleInfo(
   name = "Shader ESP",
   category = Category.RENDER,
   desc = "Шейдерный ESP с ореолом свечения для сущностей"
)
@Environment(EnvType.CLIENT)
public class ShaderEsp extends Module implements ModulePreview {
   public static ShaderEsp instance;
   public ButtonSetting previewButton = PreviewSettings.button(this);
   public BooleanSetting localPlayer = new BooleanSetting(this, "Локальный игрок", true);
   public BooleanSetting players = new BooleanSetting(this, "Игроки", true);
   public BooleanSetting ignoreNaked = new BooleanSetting(this, "Игнорировать голых", false).setVisible(() -> this.players.getValue());
   public BooleanSetting mobs = new BooleanSetting(this, "Мобы", true);
   public BooleanSetting items = new BooleanSetting(this, "Предметы", false);
   public ModeSetting typeColor = new ModeSetting(this, "Режим цвета", "Тема", "Свой");
   public ColorSetting tintColor = new ColorSetting(this, "Цвет", -52395).setVisible(() -> this.typeColor.is("Свой"));
   public SliderSetting saturation = new SliderSetting(this, "Насыщенность", 1.15F, 0.0F, 2.0F, 0.05F);
   public SliderSetting opacity = new SliderSetting(this, "Прозрачность", 1.0F, 0.05F, 1.0F, 0.01F);
   public BooleanSetting friendColor = new BooleanSetting(this, "Цвет друзей", true);
   public ColorSetting friendTint = new ColorSetting(this, "Цвет друга", -11141291).setVisible(() -> this.friendColor.getValue());
   public BooleanSetting glow = new BooleanSetting(this, "Свечение", true);
   public SliderSetting glowRadius = new SliderSetting(this, "Радиус свечения", 0.55F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.glow.getValue());
   public SliderSetting glowStrength = new SliderSetting(this, "Сила свечения", 1.6F, 0.0F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
   public SliderSetting glowFalloff = new SliderSetting(this, "Спад свечения", 1.1F, 0.2F, 4.0F, 0.05F).setVisible(() -> this.glow.getValue());
   public BooleanSetting fill = new BooleanSetting(this, "Заливка", true);
   public SliderSetting fillOpacity = new SliderSetting(this, "Плотность заливки", 0.45F, 0.0F, 1.5F, 0.01F).setVisible(() -> this.fill.getValue());
   public SliderSetting innerGlow = new SliderSetting(this, "Внутреннее свечение", 0.6F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.fill.getValue());
   public BooleanSetting outline = new BooleanSetting(this, "Обводка", true);
   public ModeSetting outlineMode = new ModeSetting(this, "Тип обводки", "Снаружи", "Внутри", "Обе").setVisible(() -> this.outline.getValue());
   public SliderSetting outlineWidth = new SliderSetting(this, "Ширина обводки", 2.0F, 1.0F, 5.0F, 1.0F).setVisible(() -> this.outline.getValue());
   public SliderSetting outlineStrength = new SliderSetting(this, "Яркость обводки", 1.8F, 0.0F, 3.0F, 0.05F).setVisible(() -> this.outline.getValue());
   public SliderSetting outlineWhite = new SliderSetting(this, "Белизна обводки", 0.45F, 0.0F, 1.0F, 0.01F).setVisible(() -> this.outline.getValue());
   public BooleanSetting pulse = new BooleanSetting(this, "Пульсация", false);
   public SliderSetting pulseSpeed = new SliderSetting(this, "Скорость пульсации", 1.0F, 0.1F, 5.0F, 0.1F).setVisible(() -> this.pulse.getValue());
   public SliderSetting pulseAmount = new SliderSetting(this, "Сила пульсации", 0.3F, 0.0F, 1.0F, 0.05F).setVisible(() -> this.pulse.getValue());
   public BooleanSetting shimmer = new BooleanSetting(this, "Шиммер", false);
   public SliderSetting shimmerWidth = new SliderSetting(this, "Ширина шиммера", 0.04F, 0.01F, 0.15F, 0.01F).setVisible(() -> this.shimmer.getValue());
   public SliderSetting shimmerPeriod = new SliderSetting(this, "Период шиммера", 5.0F, 1.0F, 15.0F, 0.5F).setVisible(() -> this.shimmer.getValue());
   public SliderSetting shimmerBrightness = new SliderSetting(this, "Яркость шиммера", 0.8F, 0.0F, 2.0F, 0.05F).setVisible(() -> this.shimmer.getValue());
   public final PreviewSettings previewSettings = PreviewSettings.withoutInterval(this, 4.0F, 0.0F);
   public static final Set<Entity> allTargets = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
   public Framebuffer customFboReference;
   public Entity previewDummy;

   public ShaderEsp() {
      instance = this;
   }

   public static ShaderEsp getInstance() {
      return instance;
   }

   public static boolean isEspTarget(Entity entity) {
      return allTargets.contains(entity);
   }

   public static Set<Entity> getAllTargets() {
      return allTargets;
   }

   public int getColor() {
      return this.typeColor.is("Тема") ? ColorUtil.getClientColor1(1) : this.tintColor.getValue();
   }

   @Override
   public void onEnable() {
      ShaderEspRenderer.getInstance().invalidate();
   }

   @Override
   public void onDisable() {
      allTargets.clear();
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      allTargets.clear();
      if (this.isEnabled()) {
         ShaderEspRenderer.getInstance().invalidate();
      }
   }

   @EventHandler
   public void onTick(EventTick event) {
      allTargets.clear();
      if (mc.world != null && mc.player != null) {
         for (Entity entity : mc.world.getEntities()) {
            if (this.mfvRbfaYF(entity)) {
               allTargets.add(entity);
            }
         }

         if (this.previewDummy != null && !this.previewDummy.isRemoved()) {
            allTargets.add(this.previewDummy);
         }
      }
   }

   @Override
   public PreviewSettings previewSettings() {
      return this.previewSettings;
   }

   @Override
   public boolean previewNeedsDummy() {
      return true;
   }

   @Override
   public void previewStart(PreviewContext ctx) {
      this.previewDummy = ctx.dummy();
   }

   @Override
   public void previewTick(PreviewContext ctx) {
      this.previewDummy = ctx.dummy();
   }

   @Override
   public void previewSpawn(PreviewContext ctx) {
   }

   @Override
   public void previewStop() {
      this.previewDummy = null;
      allTargets.clear();
   }

   public void onRender3D() {
      if (mc.world != null && mc.player != null) {
         if (!allTargets.isEmpty()) {
            Framebuffer fb = mc.getFramebuffer();
            if (fb != null) {
               Framebuffer outlineFbo = this.customFboReference;
               if (outlineFbo != null && outlineFbo.getColorAttachmentView() != null) {
                  ShaderEspRenderer renderer = ShaderEspRenderer.getInstance();
                  this.z5i82LPWJato(renderer.params);
                  renderer.renderFromFbo(outlineFbo, fb.textureWidth, fb.textureHeight);
               }
            }
         }
      }
   }

   public void z5i82LPWJato(ShaderEspOutlinePipeline.Params p) {
      p.color = this.getColor();
      p.friendEnabled = this.friendColor.getValue();
      p.friendColor = this.friendTint.getValue();
      p.opacity = this.opacity.getValue();
      p.saturation = this.saturation.getValue();
      p.glowEnabled = this.glow.getValue();
      p.glowRadius = this.glowRadius.getValue();
      p.glowStrength = this.glowStrength.getValue();
      p.glowFalloff = this.glowFalloff.getValue();
      p.fillEnabled = this.fill.getValue();
      p.fillOpacity = this.fillOpacity.getValue();
      p.innerGlow = this.innerGlow.getValue();
      p.outlineEnabled = this.outline.getValue();
      p.outlineMode = this.outlineMode.getIndex();
      p.outlineWidth = this.outlineWidth.getValue().intValue();
      p.outlineStrength = this.outlineStrength.getValue();
      p.outlineWhite = this.outlineWhite.getValue();
      p.pulseEnabled = this.pulse.getValue();
      p.pulseSpeed = this.pulseSpeed.getValue();
      p.pulseAmount = this.pulseAmount.getValue();
      p.shimmerEnabled = this.shimmer.getValue();
      p.shimmerWidth = this.shimmerWidth.getValue();
      p.shimmerPeriodSec = this.shimmerPeriod.getValue();
      p.shimmerBrightness = this.shimmerBrightness.getValue();
   }

   public boolean mfvRbfaYF(Entity entity) {
      if (entity instanceof PlayerEntity p) {
         if (p.getCustomName() != null && p.getCustomName().getString().startsWith("Ghost_")) {
            return false;
         } else {
            return !this.players.getValue() ? false : !this.ignoreNaked.getValue() || YCcTxZ9OP4Lp(p);
         }
      } else if (entity instanceof ClientPlayerEntity) {
         return this.localPlayer.getValue();
      } else if (entity instanceof LivingEntity) {
         return this.mobs.getValue();
      } else {
         return entity instanceof ItemEntity ? this.items.getValue() : false;
      }
   }

   public static boolean YCcTxZ9OP4Lp(PlayerEntity p) {
      return !p.getEquippedStack(EquipmentSlot.HEAD).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.CHEST).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.LEGS).isEmpty()
         || !p.getEquippedStack(EquipmentSlot.FEET).isEmpty();
   }
}
