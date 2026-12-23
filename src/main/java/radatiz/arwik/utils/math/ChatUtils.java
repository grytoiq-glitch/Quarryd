package radatiz.arwik.utils.math;

import java.awt.Color;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.colors.ColorUtil;

@Environment(EnvType.CLIENT)
public final class ChatUtils implements IMinecraft {
   public static void addChatMessage(String text) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.inGameHud != null && mc.inGameHud.getChatHud() != null) {
         Text message = Text.literal("")
            .append(gradientText("NightShift", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
            .append(Text.literal(" » ").formatted(Formatting.GRAY))
            .append(Text.literal(text).formatted(Formatting.WHITE));
         mc.inGameHud.getChatHud().addMessage(message);
      } else {
         System.out.println("[Nightly Logs] " + text);
      }
   }

   public static void addChatMessageDev(String text) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (mc.inGameHud != null && mc.inGameHud.getChatHud() != null) {
         Text message = Text.literal("")
            .append(gradientText("NightShift [Dev]", new Color(ColorUtil.fade(90)), new Color(ColorUtil.fade(180))))
            .append(Text.literal(" » ").formatted(Formatting.GRAY))
            .append(Text.literal(text).formatted(Formatting.WHITE));
         mc.inGameHud.getChatHud().addMessage(message);
      } else {
         System.out.println("[Nightly Logs] " + text);
      }
   }

   public static Text gradientText(String text, Color start, Color end) {
      Text result = Text.empty();
      int length = text.length();

      for (int i = 0; i < length; i++) {
         float ratio = (float)i / (length - 1);
         int r = (int)(start.getRed() * (1.0F - ratio) + end.getRed() * ratio);
         int g = (int)(start.getGreen() * (1.0F - ratio) + end.getGreen() * ratio);
         int b = (int)(start.getBlue() * (1.0F - ratio) + end.getBlue() * ratio);
         TextColor mcColor = TextColor.fromRgb(r << 16 | g << 8 | b);
         Text charText = Text.literal(String.valueOf(text.charAt(i))).copy().styled(style -> style.withColor(mcColor));
         result = result.copy().append(charText);
      }

      return result;
   }

   public static Text solidText(String text, int color) {
      TextColor mcColor = TextColor.fromRgb(color);
      return Text.literal(text).styled(style -> style.withColor(mcColor));
   }

   @Generated
   public ChatUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
