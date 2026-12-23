package radatiz.arwik.module.impl.player;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventUpdate;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.api.settings.impl.BooleanSetting;
import radatiz.arwik.module.api.settings.impl.MultiBooleanSetting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.other.Instance;
import radatiz.arwik.utils.other.UseCooldowns;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@ModuleInfo(
   name = "Use World Tracker",
   desc = "Кулдауны хилок всех игроков в мире прямо над ником",
   category = Category.PLAYER
)
@Environment(EnvType.CLIENT)
public class WorldTracker extends Module {
   public static final float FONT_SIZE = 6.0F;
   public static final float PADDING = 3.5F;
   public static final float GAP = 4.0F;
   public static final float ROW_H = 12.0F;
   public final MultiBooleanSetting items = new MultiBooleanSetting(
      this,
      "Предметы",
      new BooleanSetting(UseCooldowns.Item.NOTCH.label, true),
      new BooleanSetting(UseCooldowns.Item.GAPPLE.label, true),
      new BooleanSetting(UseCooldowns.Item.HEAL.label, true),
      new BooleanSetting(UseCooldowns.Item.NAUSEA.label, true),
      new BooleanSetting(UseCooldowns.Item.CHORUS.label, true),
      new BooleanSetting(UseCooldowns.Item.KELP.label, false),
      new BooleanSetting(UseCooldowns.Item.SCRAP.label, false)
   );
   public final BooleanSetting names = new BooleanSetting(this, "Названия", true);
   public final BooleanSetting background = new BooleanSetting(this, "Фон", true);
   public final BooleanSetting blur = new BooleanSetting(this, "Блюр фон", true).setVisible(() -> this.background.getValue());
   public final BooleanSetting debug = new BooleanSetting(this, "Логи детекта", false).onAction(() -> UseCooldowns.debug = get().debug.getValue());

   public static WorldTracker get() {
      return Instance.get(WorldTracker.class);
   }

   @EventHandler
   public void onUpdate(EventUpdate event) {
      UseCooldowns.tick(event);
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      UseCooldowns.clear();
   }

   @Override
   public void onDisable() {
      UseCooldowns.debug = false;
   }

   @Override
   public void onEnable() {
      UseCooldowns.debug = this.debug.getValue();
   }

   public void render(DrawContext context, PlayerEntity player, float centerX, float topY) {
      if (this.isEnabled()) {
         List<UseCooldowns.Item> active = new ArrayList<>();

         for (UseCooldowns.Item item : UseCooldowns.of(player.getUuid()).keySet()) {
            if (this.items.getValue(item.label)) {
               active.add(item);
            }
         }

         if (!active.isEmpty()) {
            Font font = Fonts.sf_regular;
            List<String> labels = new ArrayList<>();
            List<String> times = new ArrayList<>();
            float w = 3.0F;

            for (UseCooldowns.Item itemx : active) {
               String label = this.names.getValue() ? itemx.label + " " : "";
               String time = UseCooldowns.format(UseCooldowns.remaining(player.getUuid(), itemx));
               labels.add(label);
               times.add(time);
               w += font.getWidth(label, 6.0F) + font.getWidth(time, 6.0F) + 4.0F;
            }

            float bgX = centerX - w / 2.0F;
            float bgY = topY - 12.0F - 2.0F;
            if (this.background.getValue() && this.blur.getValue()) {
               RenderUtil.Blur.blur(bgX, bgY, w, 12.0F, 1.0F, 4.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.2F));
            } else if (this.background.getValue()) {
               RenderUtil.Render2D.rect(bgX, bgY, w, 12.0F, ColorUtil.multAlpha(ColorUtil.getColor(0), 0.4F), 4.0F);
            }

            Client.get().render2D().flushAll();
            float cx = bgX + 3.5F;
            float textY = bgY + 6.0F - 3.65F;

            for (int i = 0; i < active.size(); i++) {
               String label = labels.get(i);
               String time = times.get(i);
               if (!label.isEmpty()) {
                  font.draw(label, cx, textY, 6.0F, ColorUtil.getColor(220));
                  cx += font.getWidth(label, 6.0F);
               }

               font.draw(time, cx, textY, 6.0F, ColorUtil.client());
               cx += font.getWidth(time, 6.0F) + 4.0F;
            }
         }
      }
   }
}
