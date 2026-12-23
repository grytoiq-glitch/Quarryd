package radatiz.arwik.command.impl;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.Identifier;
import org.joml.Vector2f;
import radatiz.arwik.Client;
import radatiz.arwik.command.Command;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class GpsCommand extends Command implements IMinecraft {
   public static final Identifier ARROW_TEX = Identifier.of("client", "textures/arrow.png");
   public static final float SIZE = 20.0F;
   public static final float RADIUS = 30.0F;
   public Vector2f target = null;

   public GpsCommand() {
      super("gps", ".gps <set|off> <x> <z>", "Стрелка на экране ведущая к координатам");
      Client.eventHandler().subscribe(this);
   }

   @Override
   public void execute(String[] args) {
      if (args.length == 0) {
         this.WGxPKS5cw();
      } else {
         String var2 = args[0].toLowerCase();
         switch (var2) {
            case "set":
               if (args.length < 3) {
                  ChatUtils.addChatMessage("§7Использование: §f.gps set <x> <z>");
                  return;
               }

               try {
                  float x = Float.parseFloat(args[1]);
                  float z = Float.parseFloat(args[2]);
                  this.target = new Vector2f(x, z);
                  ChatUtils.addChatMessage("§aGPS §7→ §f" + (int)x + "§7, §f" + (int)z);
               } catch (NumberFormatException var6) {
                  ChatUtils.addChatMessage("§cОшибка: неверные координаты");
               }
               break;
            case "off":
               this.target = null;
               ChatUtils.addChatMessage("§7GPS сброшен");
               break;
            default:
               this.WGxPKS5cw();
         }
      }
   }

   @Override
   public List<String> getSuggestions(String subPrefix) {
      return List.of("set", "off").stream().filter(s -> s.startsWith(subPrefix.toLowerCase())).toList();
   }

   @EventHandler(
      priority = -500
   )
   public void onDisplay(EventDisplay e) {
      if (mc.player != null && mc.world != null) {
         if (this.target != null) {
            if (!mc.options.hudHidden) {
               if (mc.options.getPerspective().equals(Perspective.FIRST_PERSON)) {
                  double dx = this.target.x + 0.5 - mc.player.getX();
                  double dz = this.target.y + 0.5 - mc.player.getZ();
                  int dst = (int)Math.sqrt(dx * dx + dz * dz);
                  float targetScale = 2.0F;
                  float currentScale = mc.getWindow().getScaleFactor();
                  float scaleFix = targetScale / currentScale;
                  int screenWidth = (int)(mc.getWindow().getScaledWidth() / scaleFix);
                  int screenHeight = (int)(mc.getWindow().getScaledHeight() / scaleFix);
                  float middleW = screenWidth / 2.0F;
                  float middleH = screenHeight / 2.0F - 90.0F;
                  float angleToTarget = (float)(-(Math.atan2(dx, dz) * (180.0 / Math.PI)));
                  float realYaw = angleToTarget - mc.gameRenderer.getCamera().getYaw();
                  float rad = (float)Math.toRadians(realYaw);
                  float posY = middleH - 30.0F;
                  float offset = posY + 10.0F - middleH;
                  float cx = middleW - offset * (float)Math.sin(rad);
                  float cy = middleH + offset * (float)Math.cos(rad);
                  int color = ColorUtil.fade(1);
                  Client.get()
                     .render2D()
                     .getTexturePipeline()
                     .drawGlowTexture(
                        ARROW_TEX,
                        cx - 10.0F,
                        cy - 10.0F,
                        20.0F,
                        20.0F,
                        0.0F,
                        0.0F,
                        1.0F,
                        1.0F,
                        new int[]{color, color, color, color},
                        new float[]{0.0F, 0.0F, 0.0F, 0.0F},
                        1.0F,
                        realYaw
                     );
                  Fonts.sf_regular.drawCentered(dst + "м", cx, cy + 10.0F + 4.0F, 6.0F, ColorUtil.getColor(255, 0.85F));
               }
            }
         }
      }
   }

   public void WGxPKS5cw() {
      ChatUtils.addChatMessage("§7.gps §fset §7<x> <z> §8| §7.gps §foff");
   }
}
