package radatiz.arwik.screen.dropdown;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.utils.math.Keyboard;

@Environment(EnvType.CLIENT)
public record KeyBind(int code) {
   public static final KeyBind NONE = new KeyBind(-1);

   public static KeyBind keyboard(int key) {
      return key < 0 ? NONE : new KeyBind(key);
   }

   public static KeyBind mouse(int button) {
      return button != 0 && button != 1 && button >= 0 ? new KeyBind(button) : NONE;
   }

   public boolean isNone() {
      return this.code < 0;
   }

   public String label() {
      if (this.code < 0) {
         return "NONE";
      } else {
         String name = Keyboard.keyName(this.code);
         return name != null && !name.isEmpty() && !"NONE".equalsIgnoreCase(name) ? name : "KEY_" + this.code;
      }
   }
}
