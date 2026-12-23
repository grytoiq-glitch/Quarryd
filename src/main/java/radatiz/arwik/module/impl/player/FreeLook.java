package radatiz.arwik.module.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.Perspective;
import org.lwjgl.glfw.GLFW;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.manager.rotation.FreeLookUtil;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BindSetting;
import radatiz.arwik.module.api.settings.impl.ModeSetting;
import radatiz.arwik.module.impl.combat.AttackAura;

@ModuleInfo(
   name = "Free Look",
   desc = "Позволяет крутить свободно камерой.",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class FreeLook extends Module {
   public ModeSetting type = new ModeSetting(this, "Режим", "Зажать", "Нажать");
   public BindSetting bind = new BindSetting(this, "Клавиша", -1);
   public boolean looking;

   @Override
   public void onDisable() {
      if (this.looking) {
         this.gkm87C();
      }
   }

   @EventHandler
   public void onKey(EventKey event) {
      int key = this.bind.get();
      if (key > 0 && event.getKey() == key) {
         if (this.type.is("Нажать")) {
            if (this.looking) {
               this.gkm87C();
            } else {
               this.CbeMjv();
            }
         } else if (!this.looking) {
            this.CbeMjv();
         }
      }
   }

   @EventHandler
   public void onTick(EventTick event) {
      int key = this.bind.get();
      if (key <= 0) {
         if (this.looking) {
            this.gkm87C();
         }
      } else {
         if (this.type.is("Зажать")) {
            boolean down = mc.getWindow() != null && GLFW.glfwGetKey(mc.getWindow().getHandle(), key) == 1;
            if (down && !this.looking) {
               this.CbeMjv();
            } else if (!down && this.looking) {
               this.gkm87C();
            }
         }

         if (this.looking) {
            FreeLookUtil.active = true;
         }
      }
   }

   public void CbeMjv() {
      if (mc.player != null) {
         this.looking = true;
         FreeLookUtil.freeYaw = mc.player.getYaw();
         FreeLookUtil.freePitch = mc.player.getPitch();
         FreeLookUtil.forced = true;
         FreeLookUtil.active = true;
         mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
      }
   }

   public void gkm87C() {
      this.looking = false;
      FreeLookUtil.forced = false;
      AttackAura aura = AttackAura.get();
      if (aura == null || !aura.isEnabled()) {
         FreeLookUtil.active = false;
      }

      if (mc.options != null) {
         mc.options.setPerspective(Perspective.FIRST_PERSON);
      }
   }
}
