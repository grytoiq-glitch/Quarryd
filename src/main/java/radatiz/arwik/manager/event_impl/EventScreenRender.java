package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class EventScreenRender extends Event {
   public DrawContext drawContext;
   public HandledScreen<?> screen;
   public int mouseX;
   public int mouseY;

   @Generated
   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   @Generated
   public HandledScreen<?> getScreen() {
      return this.screen;
   }

   @Generated
   public int getMouseX() {
      return this.mouseX;
   }

   @Generated
   public int getMouseY() {
      return this.mouseY;
   }

   @Generated
   public EventScreenRender(DrawContext drawContext, HandledScreen<?> screen, int mouseX, int mouseY) {
      this.drawContext = drawContext;
      this.screen = screen;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
   }
}
