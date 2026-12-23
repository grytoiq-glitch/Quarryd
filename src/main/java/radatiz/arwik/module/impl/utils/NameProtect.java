package radatiz.arwik.module.impl.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.TextFactoryEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;

@ModuleInfo(
   name = "Name Protect",
   category = Category.OTHER,
   desc = "Скрывает ваш никнейм"
)
@Environment(EnvType.CLIENT)
public class NameProtect extends Module {
   public BooleanSetting friends = new BooleanSetting(this, "Скрывать друзей", true);
   public BooleanSetting anarhy = new BooleanSetting(this, "Анархию", false);

   @EventHandler
   public void onEvent(TextFactoryEvent e) {
      if (this.anarhy.getValue()) {
         e.replaceRegex("(?ui)Анархия-(?:(?:1\\d{3})|(?:[1-9]\\d{0,2})|2000)", "nightix.fun");
      }

      e.replaceText(mc.getSession().getUsername(), "nightshift");
      e.replaceRegex("funtime", "Успешный проект");
      e.replaceRegex("FunTime.su", "Успешный проект");
      e.replaceRegex("Анархия", "HvH");
      if (this.friends.getValue()) {
         this.W1sTLMbb3QO(e);
      }
   }

   public void W1sTLMbb3QO(TextFactoryEvent e) {
      Client.get().friendManager().getFriends().forEach(friend -> e.replaceText(friend, "Friend"));
   }
}
