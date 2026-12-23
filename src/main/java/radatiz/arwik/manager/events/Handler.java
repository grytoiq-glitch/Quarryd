package radatiz.arwik.manager.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;

@Environment(EnvType.CLIENT)
public abstract class Handler {
   public Handler() {
      Client.eventHandler().subscribe(this);
   }
}
