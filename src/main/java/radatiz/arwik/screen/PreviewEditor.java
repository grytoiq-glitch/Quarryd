package radatiz.arwik.screen;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.preview.ModulePreview;
import radatiz.arwik.module.api.preview.PreviewContext;
import radatiz.arwik.module.api.preview.PreviewSettings;
import radatiz.arwik.screen.editor.EditorButton;
import radatiz.arwik.screen.editor.EditorWidgets;
import radatiz.arwik.screen.editor.OverlayEditor;
import radatiz.arwik.screen.editor.Rect;
import radatiz.arwik.screen.editor.SettingsPanel;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.Easings;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public final class PreviewEditor implements OverlayEditor, IMinecraft {
   public static final PreviewEditor INSTANCE = new PreviewEditor();
   public static final UUID DUMMY_UUID = UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000101");
   public static final String DUMMY_NAME = "NIGHT_PREVIEW";
   public final EditorWidgets widgets = new EditorWidgets();
   public final SettingsPanel panel = new SettingsPanel();
   public final PreviewContext context = new PreviewContext();
   public final EditorButton saveButton = new EditorButton("Выйти и сохранить", true);
   public final EditorButton spawnButton = new EditorButton("Показать сейчас", false);
   public final Animation visibility = new Animation();
   public boolean active;
   public Module module;
   public ModulePreview preview;
   public boolean restoreEnabled;
   public OtherClientPlayerEntity dummy;
   public long nextSpawnAt;
   public boolean freeCamera;
   public Rect freeCameraBounds = Rect.EMPTY;
   public boolean draggingCamera;
   public float lastCameraMouseX;
   public float lastCameraMouseY;
   public Vec3d frozenOrigin;
   public double frozenForwardX;
   public double frozenForwardZ;
   public float frozenFacingYaw;

   public static PreviewEditor getInstance() {
      return INSTANCE;
   }

   @Override
   public boolean isActive() {
      return this.active;
   }

   public boolean isEditing(Module candidate) {
      return this.active && this.module == candidate;
   }

   public Module module() {
      return this.module;
   }

   public void open(Module target) {
      if (target instanceof ModulePreview modulePreview) {
         if (this.active) {
            this.nKfUlvluC();
         }

         this.active = true;
         this.module = target;
         this.preview = modulePreview;
         this.restoreEnabled = target.isEnabled();
         if (!target.isEnabled()) {
            target.setEnabled(true, false);
         }

         this.context.reset();
         this.panel.reset();
         this.panel.unplace();
         this.EA6tPzSiVhp(false);
         this.oDyAkHssO();
         if (modulePreview.previewNeedsDummy()) {
            this.uugcLZnapffm();
         }

         this.context.setDummy(this.dummy);
         modulePreview.previewStart(this.context);
         this.nextSpawnAt = System.currentTimeMillis() + 250L;
         this.visibility.set(0.0);
         this.visibility.run(1.0, 0.24F, Easings.EXPO_OUT);
      }
   }

   @Override
   public void saveAndExit() {
      if (this.active) {
         if (Client.get() != null && Client.get().configManager() != null) {
            Client.get().configManager().autoSave();
         }

         this.nKfUlvluC();
      }
   }

   @Override
   public void closeFromMenuRemoval() {
      this.saveAndExit();
   }

   public void nKfUlvluC() {
      if (this.preview != null) {
         this.preview.previewStop();
      }

      this.EA6tPzSiVhp(false);
      this.s8Bp1PC();
      if (this.module != null && this.module.isEnabled() != this.restoreEnabled) {
         this.module.setEnabled(this.restoreEnabled, false);
      }

      this.panel.releaseDrag();
      this.panel.closePickers();
      this.active = false;
      this.module = null;
      this.preview = null;
      this.context.reset();
   }

   public void uugcLZnapffm() {
      if (mc.world != null && mc.player != null) {
         this.s8Bp1PC();
         OtherClientPlayerEntity entity = new OtherClientPlayerEntity(mc.world, new GameProfile(DUMMY_UUID, "NIGHT_PREVIEW"));
         Vec3d anchor = this.context.anchor();
         entity.refreshPositionAndAngles(anchor.x, anchor.y, anchor.z, this.wTatdSEYcM(), 0.0F);
         entity.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_SWORD));
         entity.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
         entity.setHealth(20.0F);
         entity.setAbsorptionAmount(0.0F);
         mc.world.addEntity(entity);
         this.dummy = entity;
         this.context.setDummy(entity);
      }
   }

   public void s8Bp1PC() {
      if (this.dummy != null) {
         this.dummy.discard();
         this.dummy = null;
      }

      this.context.setDummy(null);
   }

   public float wTatdSEYcM() {
      if (this.frozenOrigin != null) {
         return this.frozenFacingYaw;
      } else {
         return mc.player == null ? 0.0F : MathHelper.wrapDegrees(mc.player.getYaw() + 180.0F);
      }
   }

   public void oDyAkHssO() {
      if (this.module != null && this.preview != null && mc.player != null) {
         PreviewSettings settings = this.preview.previewSettings();
         float distance = settings.distance(4.0F);
         float height = settings.height(0.0F);
         Vec3d origin = this.frozenOrigin != null ? this.frozenOrigin : mc.player.getEntityPos();
         double forwardX;
         double forwardZ;
         if (this.frozenOrigin != null) {
            forwardX = this.frozenForwardX;
            forwardZ = this.frozenForwardZ;
         } else {
            double rad = Math.toRadians(mc.player.getYaw());
            forwardX = -Math.sin(rad);
            forwardZ = Math.cos(rad);
         }

         this.context.setDistance(distance);
         this.context.setHeight(height);
         this.context.setAnchor(new Vec3d(origin.x + forwardX * distance, origin.y + height, origin.z + forwardZ * distance));
      }
   }

   public void EA6tPzSiVhp(boolean enabled) {
      this.freeCamera = enabled;
      this.draggingCamera = false;
      if (enabled && mc.player != null) {
         double rad = Math.toRadians(mc.player.getYaw());
         this.frozenOrigin = mc.player.getEntityPos();
         this.frozenForwardX = -Math.sin(rad);
         this.frozenForwardZ = Math.cos(rad);
         this.frozenFacingYaw = MathHelper.wrapDegrees(mc.player.getYaw() + 180.0F);
      } else {
         this.frozenOrigin = null;
      }
   }

   public void vcYFXM(float mouseX, float mouseY) {
      if (mc.player != null) {
         float dx = (mouseX - this.lastCameraMouseX) * 0.6F;
         float dy = (mouseY - this.lastCameraMouseY) * 0.6F;
         this.lastCameraMouseX = mouseX;
         this.lastCameraMouseY = mouseY;
         float yaw = mc.player.getYaw() + dx;
         float pitch = MathHelper.clamp(mc.player.getPitch() + dy, -90.0F, 90.0F);
         mc.player.setYaw(yaw);
         mc.player.setPitch(pitch);
         mc.player.lastYaw = yaw;
         mc.player.lastPitch = pitch;
         mc.player.setHeadYaw(yaw);
      }
   }

   public void oUnQTXmBW() {
      if (this.active && this.preview != null) {
         if (mc.world != null && mc.player != null) {
            this.oDyAkHssO();
            if (this.preview.previewNeedsDummy()) {
               if (this.dummy == null || this.dummy.isRemoved()) {
                  this.uugcLZnapffm();
               } else if (!this.preview.previewControlsDummy()) {
                  Vec3d anchor = this.context.anchor();
                  this.dummy.setPosition(anchor.x, anchor.y, anchor.z);
                  float yaw = this.wTatdSEYcM();
                  this.dummy.setYaw(yaw);
                  this.dummy.setBodyYaw(yaw);
                  this.dummy.setHeadYaw(yaw);
                  this.dummy.setPitch(0.0F);
               }
            }

            this.preview.previewTick(this.context);
            if (this.preview.previewSettings().repeats()) {
               long now = System.currentTimeMillis();
               if (now >= this.nextSpawnAt) {
                  this.preview.previewSpawn(this.context);
                  this.context.nextPhase();
                  this.nextSpawnAt = now + Math.max(200L, this.preview.previewSettings().intervalMs());
               }
            }
         }
      }
   }

   @Override
   public void render(float width, float height, float mouseX, float mouseY, float parentAlpha) {
      if (this.active && this.module != null) {
         this.widgets.setMouse(mouseX, mouseY);
         this.oUnQTXmBW();
         this.panel.layout(this.module, this.module.getBigName(), width - 168.0F - 16.0F, 14.0F, width, height, this.widgets);
         boolean repeats = this.preview.previewSettings().repeats();
         this.ZePApk(width, height, repeats);
         this.saveButton.update(mouseX, mouseY);
         if (repeats) {
            this.spawnButton.update(mouseX, mouseY);
         }

         this.visibility.update();
         float alpha = this.visibility.get() * parentAlpha;
         this.JVKuKHiUBtn(0.0F, 0.0F, width, 62.0F, alpha, true);
         this.JVKuKHiUBtn(0.0F, height - 62.0F, width, 62.0F, alpha, false);
         Client.get().render2D().flushAll();
         Fonts.sf_regular.drawCentered(Lang.tr("Предпоказ") + " — " + this.module.getBigName(), width / 2.0F, 16.0F, 8.0F, ColorUtil.getColor(240, alpha));
         Fonts.sf_regular
            .drawCentered(
               Lang.tr(repeats ? "Эффект повторяется сам — крутите настройки справа" : "Эффект виден постоянно — крутите настройки справа"),
               width / 2.0F,
               29.0F,
               6.0F,
               ColorUtil.getColor(255, alpha * 0.45F)
            );
         Fonts.sf_regular
            .drawCentered(
               Lang.tr(this.freeCamera ? "Тащите по пустому месту, чтобы осмотреться" : "Настройки предпоказа — в самом низу панели")
                  + "   •   "
                  + Lang.tr("Esc — выйти"),
               width / 2.0F,
               39.0F,
               5.5F,
               ColorUtil.getColor(255, alpha * 0.3F)
            );
         this.widgets.drawToggleRow(this.freeCameraBounds, Lang.tr("Свободная камера"), this.freeCamera, "preview:freecamera", alpha);
         if (repeats) {
            this.widgets.drawButton(this.spawnButton, alpha);
         }

         this.widgets.drawButton(this.saveButton, alpha);
         this.panel.draw(this.widgets, alpha);
      }
   }

   public void JVKuKHiUBtn(float x, float y, float width, float height, float alpha, boolean fadeDown) {
      int solid = ColorUtil.getColor(0, 0.55F * alpha);
      int clear = ColorUtil.getColor(0, 0.0F);
      int top = fadeDown ? solid : clear;
      int bottom = fadeDown ? clear : solid;
      RenderUtil.Render2D.gradientRect(x, y, width, height, new int[]{top, top, bottom, bottom}, 0.0F);
   }

   public void ZePApk(float width, float height, boolean repeats) {
      float buttonH = 18.0F;
      float saveW = 120.0F;
      float spawnW = 118.0F;
      float bottomY = height - 30.0F;
      this.saveButton.set(width / 2.0F - saveW / 2.0F, bottomY, saveW, buttonH);
      this.spawnButton.set(width / 2.0F - spawnW / 2.0F, bottomY - 24.0F, spawnW, repeats ? buttonH : 0.0F);
      float rowY = bottomY - 24.0F - (repeats ? 22.0F : 0.0F);
      this.freeCameraBounds = new Rect(width / 2.0F - 80.0F, rowY, 160.0F, 13.0F);
   }

   @Override
   public boolean mouseClicked(float mouseX, float mouseY, int button) {
      if (!this.active) {
         return false;
      } else if ((button == 0 || button == 1) && this.panel.handleClick(mouseX, mouseY, button)) {
         return true;
      } else {
         if (button == 0) {
            if (this.freeCameraBounds.contains(mouseX, mouseY)) {
               this.EA6tPzSiVhp(!this.freeCamera);
            } else if (this.saveButton.contains(mouseX, mouseY)) {
               this.saveButton.press();
               this.saveAndExit();
            } else if (this.spawnButton.contains(mouseX, mouseY)) {
               this.spawnButton.press();
               this.JoUc36nstJd();
            }
         }

         return true;
      }
   }

   public boolean Zro4v6E4(float mouseX, float mouseY) {
      return this.panel.bounds().contains(mouseX, mouseY)
         || this.freeCameraBounds.contains(mouseX, mouseY)
         || this.saveButton.contains(mouseX, mouseY)
         || this.spawnButton.contains(mouseX, mouseY);
   }

   public void JoUc36nstJd() {
      if (this.preview != null && mc.player != null) {
         if (this.preview.previewSettings().repeats()) {
            this.oDyAkHssO();
            this.preview.previewSpawn(this.context);
            this.context.nextPhase();
            this.nextSpawnAt = System.currentTimeMillis() + Math.max(200L, this.preview.previewSettings().intervalMs());
         }
      }
   }

   @Override
   public boolean mouseReleased(int button) {
      if (!this.active) {
         return false;
      } else {
         if (button == 0) {
            this.panel.releaseDrag();
            this.draggingCamera = false;
         }

         return true;
      }
   }

   @Override
   public boolean mouseScrolled(float mouseX, float mouseY, double verticalAmount) {
      if (!this.active) {
         return false;
      } else {
         this.panel.handleScroll(mouseX, mouseY, verticalAmount);
         return true;
      }
   }

   @Override
   public void rawMouseButton(float mouseX, float mouseY, int button, boolean pressed) {
      if (this.active) {
         if (!pressed) {
            if (button == 0) {
               this.panel.releaseDrag();
               this.draggingCamera = false;
            }
         } else {
            if (this.freeCamera && button == 0 && !this.Zro4v6E4(mouseX, mouseY)) {
               this.draggingCamera = true;
               this.lastCameraMouseX = mouseX;
               this.lastCameraMouseY = mouseY;
            }
         }
      }
   }

   @Override
   public void rawMouseMoved(float mouseX, float mouseY) {
      if (this.active) {
         if (!this.panel.rawMouseMoved(mouseX, mouseY)) {
            if (this.draggingCamera) {
               this.vcYFXM(mouseX, mouseY);
            }
         }
      }
   }

   public Rect panelBounds() {
      return this.panel.bounds();
   }
}
