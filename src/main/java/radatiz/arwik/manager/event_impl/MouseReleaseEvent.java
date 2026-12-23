package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class MouseReleaseEvent extends Event {
   public final double mouseX;
   public final double mouseY;
   public final int button;
   public final Screen screen;

   public MouseReleaseEvent(double mouseX, double mouseY, int button, Screen screen) {
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.button = button;
      this.screen = screen;
   }

   @Generated
   public double getMouseX() {
      return this.mouseX;
   }

   @Generated
   public double getMouseY() {
      return this.mouseY;
   }

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public Screen getScreen() {
      return this.screen;
   }
}
