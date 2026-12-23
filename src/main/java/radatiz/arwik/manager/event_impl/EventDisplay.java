package radatiz.arwik.manager.event_impl;

import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import radatiz.arwik.manager.events.Event;

@Environment(EnvType.CLIENT)
public class EventDisplay extends Event {
   public DrawContext drawContext;
   public float partialTicks;

   @Generated
   public DrawContext getDrawContext() {
      return this.drawContext;
   }

   @Generated
   public float getPartialTicks() {
      return this.partialTicks;
   }

   @Generated
   public EventDisplay(DrawContext drawContext, float partialTicks) {
      this.drawContext = drawContext;
      this.partialTicks = partialTicks;
   }
}
