package radatiz.arwik.module.api.settings;

import java.util.function.Supplier;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.utils.animation.Animation;
import radatiz.arwik.utils.animation.satoshi.EaseInOutQuad;
import radatiz.arwik.utils.annotation.IMinecraft;

@Environment(EnvType.CLIENT)
public class Setting<Value> implements ISetting, IMinecraft {
   public Runnable onAction;
   public Runnable onSetVisible;
   public Value value;
   public final String name;
   public Supplier<Boolean> visible = () -> true;
   public Module parent;
   public final Animation animation = new Animation();
   public final radatiz.arwik.utils.animation.satoshi.Animation animation1 = new EaseInOutQuad(300, 1.0);

   public Setting(String name, Value value) {
      this.name = name;
      this.value = value;
   }

   public Setting(Module parent, String name, Value value) {
      this.parent = parent;
      this.name = name;
      this.value = value;
      parent.getSettings().add(this);
   }

   public Setting<?> set(Value value) {
      this.value = value;
      if (mc.world != null && mc.player != null && this.onAction != null) {
         this.onAction.run();
      }

      return this;
   }

   @Override
   public Setting<?> setVisible(Supplier<Boolean> value) {
      this.visible = value;
      if (mc.world != null && mc.player != null && this.onSetVisible != null) {
         this.onSetVisible.run();
      }

      return this;
   }

   public Setting<?> onAction(Runnable action) {
      this.onAction = action;
      return this;
   }

   public Setting<?> onSetVisible(Runnable action) {
      this.onSetVisible = action;
      return this;
   }

   @Generated
   public Runnable getOnAction() {
      return this.onAction;
   }

   @Generated
   public Runnable getOnSetVisible() {
      return this.onSetVisible;
   }

   @Generated
   public Value getValue() {
      return this.value;
   }

   @Generated
   public Supplier<Boolean> getVisible() {
      return this.visible;
   }

   @Generated
   public Module getParent() {
      return this.parent;
   }

   @Generated
   public Animation getAnimation() {
      return this.animation;
   }

   @Generated
   public radatiz.arwik.utils.animation.satoshi.Animation getAnimation1() {
      return this.animation1;
   }

   @Generated
   public String getName() {
      return this.name;
   }
}
