package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import radatiz.arwik.manager.events.CancellableEvent;

@Environment(EnvType.CLIENT)
public class ScreenCloseEvent extends CancellableEvent {
   public Screen screen;
   public int windowId;

   @Generated
   public Screen getScreen() {
      return this.screen;
   }

   @Generated
   public int getWindowId() {
      return this.windowId;
   }

   @Generated
   public ScreenCloseEvent(Screen screen, int windowId) {
      this.screen = screen;
      this.windowId = windowId;
   }
}
