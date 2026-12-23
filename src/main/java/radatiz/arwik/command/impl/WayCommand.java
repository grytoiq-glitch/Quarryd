package radatiz.arwik.command.impl;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.command.Command;
import radatiz.arwik.manager.event_impl.EventDisplay;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.theme.ThemeColor;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorFormatting;
import radatiz.arwik.utils.colors.ColorUtil;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.other.Projection;
import radatiz.arwik.utils.render.RenderUtil;
import radatiz.arwik.utils.render.font.Font;
import radatiz.arwik.utils.render.font.Fonts;

@Environment(EnvType.CLIENT)
public class WayCommand extends Command implements IMinecraft {
   public static final Path FILE = Path.of("C:/nightix/client1_21_11/waypoints.json");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public final Map<String, WayCommand.Waypoint> waypoints = new ConcurrentHashMap<>();

   public WayCommand() {
      super("way", ".way <add|delete|clear|list>", "Вейпоинты — метки на координатах");
      this.sWH9QkjOXKsj();
      Client.eventHandler().subscribe(this);
   }

   @Override
   public void execute(String[] args) {
      if (args.length == 0) {
         this.JUFSPkiOw();
      } else {
         String var2 = args[0].toLowerCase();
         switch (var2) {
            case "add":
               if (args.length < 2) {
                  ChatUtils.addChatMessage("§7Использование: §f.way add <имя> [x y z]");
                  return;
               }

               String name = args[1];
               Vec3d pos;
               if (args.length >= 5) {
                  try {
                     pos = new Vec3d(Double.parseDouble(args[2]), Double.parseDouble(args[3]), Double.parseDouble(args[4]));
                  } catch (NumberFormatException var7) {
                     ChatUtils.addChatMessage("§cОшибка: неверные координаты");
                     return;
                  }
               } else {
                  if (mc.player == null) {
                     ChatUtils.addChatMessage("§cВы не в мире, укажите координаты: §f.way add <имя> <x> <y> <z>");
                     return;
                  }

                  pos = mc.player.getEntityPos();
               }

               boolean replaced = this.waypoints.put(name.toLowerCase(), new WayCommand.Waypoint(name, pos)) != null;
               this.Mg7JOJb();
               ChatUtils.addChatMessage(
                  (replaced ? "§aВейпоинт обновлён: §f" : "§aВейпоинт добавлен: §f") + name + " §7(" + (int)pos.x + ", " + (int)pos.y + ", " + (int)pos.z + ")"
               );
               break;
            case "delete":
            case "del":
            case "remove":
               if (args.length < 2) {
                  ChatUtils.addChatMessage("§7Использование: §f.way delete <имя>");
                  return;
               }

               if (this.waypoints.remove(args[1].toLowerCase()) != null) {
                  this.Mg7JOJb();
                  ChatUtils.addChatMessage("§aВейпоинт удалён: §f" + args[1]);
               } else {
                  ChatUtils.addChatMessage("§cВейпоинт не найден: §f" + args[1]);
               }
               break;
            case "clear":
               int count = this.waypoints.size();
               this.waypoints.clear();
               this.Mg7JOJb();
               ChatUtils.addChatMessage("§aУдалено вейпоинтов: §f" + count);
               break;
            case "list":
               if (this.waypoints.isEmpty()) {
                  ChatUtils.addChatMessage("§7Вейпоинтов нет");
                  return;
               }

               ChatUtils.addChatMessage("§7Вейпоинты (§f" + this.waypoints.size() + "§7):");

               for (WayCommand.Waypoint w : this.waypoints.values()) {
                  ChatUtils.addChatMessage("§8• §f" + w.name() + " §7— §f" + (int)w.pos().x + ", " + (int)w.pos().y + ", " + (int)w.pos().z);
               }
               break;
            default:
               this.JUFSPkiOw();
         }
      }
   }

   @Override
   public List<String> getSuggestions(String subPrefix) {
      String lower = subPrefix.toLowerCase();
      if (!lower.startsWith("delete ") && !lower.startsWith("del ") && !lower.startsWith("remove ")) {
         return Stream.of("add", "delete", "clear", "list").filter(s -> s.startsWith(lower)).toList();
      } else {
         String sub = lower.substring(0, lower.indexOf(32));
         String namePart = lower.substring(sub.length() + 1);
         return this.waypoints.values().stream().filter(w -> w.name().toLowerCase().startsWith(namePart)).map(w -> sub + " " + w.name()).toList();
      }
   }

   @EventHandler
   public void onDisplay(EventDisplay e) {
      if (mc.player != null && mc.world != null && !this.waypoints.isEmpty()) {
         if (!mc.options.hudHidden) {
            Font font = Fonts.sf_medium;
            float fontSize = 8.0F;
            Vec3d camPos = mc.gameRenderer.getCamera().getCameraPos();
            float maxRenderDist = Math.max(64, (Integer)mc.options.getViewDistance().getValue() * 16 - 16);

            for (WayCommand.Waypoint w : this.waypoints.values()) {
               float dist = (float)camPos.distanceTo(w.pos());
               Vec3d renderPos = w.pos();
               boolean clamped = dist > maxRenderDist;
               if (clamped) {
                  renderPos = camPos.add(w.pos().subtract(camPos).normalize().multiply(maxRenderDist));
               }

               Vec3d screen = Projection.worldSpaceToScreenSpace(renderPos);
               if (!(screen.z <= 0.0) && !(screen.z >= 1.0)) {
                  String text = w.name() + " " + ColorFormatting.getColor(ThemeColor.getDarkTextColor(1.0F)) + (int)dist + "м";
                  float wr = font.getWidth(text, fontSize) + 10.0F;
                  float h = 13.0F;
                  float x = (float)screen.x - wr / 2.0F;
                  float y = (float)screen.y - h - 6.0F;
                  RenderUtil.Blur.blur(x, y, wr, h, 1.0F, 4.0F, ColorUtil.getRectColor(1.0F));
                  RenderUtil.Render2D.outline(x, y, wr, h, 0.5F, ThemeColor.getOutlineColor(1.0F), 4.0F);
                  font.drawCentered(text, x + wr / 2.0F, y + 1.8F, fontSize, ThemeColor.getTextColor(1.0F));
                  if (!clamped) {
                     RenderUtil.Render2D.rect((float)screen.x - 1.5F, (float)screen.y - 1.5F, 3.0F, 3.0F, ColorUtil.getClientColor1(1), 1.5F);
                  }
               }
            }
         }
      }
   }

   public void Mg7JOJb() {
      JsonArray arr = new JsonArray();

      for (WayCommand.Waypoint w : this.waypoints.values()) {
         JsonObject obj = new JsonObject();
         obj.addProperty("name", w.name());
         obj.addProperty("x", w.pos().x);
         obj.addProperty("y", w.pos().y);
         obj.addProperty("z", w.pos().z);
         arr.add(obj);
      }

      try {
         Files.createDirectories(FILE.getParent());

         try (Writer wtr = new OutputStreamWriter(new FileOutputStream(FILE.toFile()), StandardCharsets.UTF_8)) {
            GSON.toJson(arr, wtr);
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }
   }

   public void sWH9QkjOXKsj() {
      if (Files.exists(FILE)) {
         try (Reader r = new InputStreamReader(new FileInputStream(FILE.toFile()), StandardCharsets.UTF_8)) {
            JsonArray arr = JsonParser.parseReader(r).getAsJsonArray();
            this.waypoints.clear();

            for (JsonElement el : arr) {
               JsonObject obj = el.getAsJsonObject();
               String name = obj.get("name").getAsString();
               Vec3d pos = new Vec3d(obj.get("x").getAsDouble(), obj.get("y").getAsDouble(), obj.get("z").getAsDouble());
               this.waypoints.put(name.toLowerCase(), new WayCommand.Waypoint(name, pos));
            }
         } catch (Exception var10) {
            var10.printStackTrace();
         }
      }
   }

   public void JUFSPkiOw() {
      ChatUtils.addChatMessage("§7.way §fadd §7<имя> [x y z] §8| §7.way §fdelete §7<имя> §8| §7.way §fclear §8| §7.way §flist");
   }

   @Environment(EnvType.CLIENT)
   public record Waypoint(String name, Vec3d pos) {
   }
}
