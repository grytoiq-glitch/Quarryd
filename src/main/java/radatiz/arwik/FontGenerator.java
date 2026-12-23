package radatiz.arwik;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class FontGenerator {
   public static final String CHARSET = "\"\\\" ¡‰·₴≠¿×ØøАБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюяє–—‘’“”„…←↑→↓ʻˌ;⁰¹³⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁱ™ʔʕ¤¥©®µ¶¼½¾·‐‚†‡•′″‴‹›‽⁂℗−∞Є♠♣♥♦♭♮♯⚀⚁⚂⚃⚄⚅ʬ❄⏏⏻⏼⏽⭘▲▶▼◀●◦�¦ᴀʙᴄᴅᴇꜰɢʜᴊᴋʟᴍɴᴏᴘꞯʀꜱᴛᴜᴠᴡʏᴢ§ʡʢʘǀǃǂǁ☂♤♧♡♢↔∑□△▷▽◁○☆★₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎∫⌀⌘⚠⓪①②③④⑤⑥⑦⑧⑨⑩⑪⑫⑬⑭⑮⑯⑰⑱⑲⑳ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ☑☒!#$%&'()*+,-./0123456789:;<=>[\\\\]^_`?@ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz{|}~£ƒªº¬«»≡±≥≤⌠⌡÷≈°∙√ⁿ²■\"";

   public static void main(String[] args) {
      String fontFolderPath = "mtsdf-font/";
      Path outputPath = Ks3KrnPZbhA(fontFolderPath);
      if (outputPath == null) {
      }

      QAhzuNU7Wlw(fontFolderPath, outputPath, "test");
   }

   public static void QAhzuNU7Wlw(String fontFolderPath, Path outputPath, String fontPath) {
      File fontFolder = new File(fontFolderPath + fontPath);
      File[] fontFiles = fontFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".ttf"));
      if (fontFiles != null && fontFiles.length > 0) {
         ExecutorService executor = Executors.newFixedThreadPool(fontFiles.length);
         List<Process> processes = new ArrayList<>();

         for (File fontFile : fontFiles) {
            executor.execute(
               () -> {
                  try {
                     String fontFileName = fontFile.getName().replaceFirst("[.][^.]+$", "");
                     String command = String.format(
                        "%s/atlas-gen.exe -font %s -charset %s/charset.txt -type mtsdf -format png -imageout %s.png -json %s.json -size 64 -square4 -pxrange 12",
                        fontFolderPath,
                        fontFile.getAbsolutePath(),
                        fontFolderPath,
                        outputPath.resolve(fontFileName.toLowerCase().replaceAll("-", "_")),
                        outputPath.resolve(fontFileName.toLowerCase().replaceAll("-", "_"))
                     );
                     Process process = Runtime.getRuntime().exec(command);
                     processes.add(process);
                     int exitCode = process.waitFor();
                     if (exitCode == 0) {
                        System.out.println("Атлас для шрифта " + fontFileName + " успешно создан.");
                     } else {
                        System.out.println("Ошибка при создании атласа для шрифта " + fontFileName);
                     }
                  } catch (InterruptedException | IOException var8) {
                     System.err.println("Ошибка при выполнении команды для шрифта " + fontFile.getName() + ": " + var8.getMessage());
                  }
               }
            );
         }

         executor.shutdown();

         try {
            if (executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS)) {
               System.out.println("Процесс завершён.");
            }
         } catch (InterruptedException var11) {
            System.err.println("Ошибка при ожидании завершения потоков: " + var11.getMessage());
         }

         for (Process process : processes) {
            process.destroy();
         }
      } else {
         System.out.println("Не найдены файлы шрифтов в указанной папке.");
      }
   }

   public static Path Ks3KrnPZbhA(String fontFolderPath) {
      Path outputPath = Path.of(fontFolderPath + "out");
      if (Files.notExists(outputPath)) {
         try {
            Files.createDirectories(outputPath);
         } catch (IOException var5) {
            System.err.println("Ошибка при создании папки: " + var5.getMessage());
            return null;
         }
      }

      Path charsetPath = Path.of(fontFolderPath + "charset.txt");
      if (Files.notExists(charsetPath)) {
         try {
            Files.createFile(charsetPath);
            Files.write(
               charsetPath,
               "\"\\\" ¡‰·₴≠¿×ØøАБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯабвгдеёжзийклмнопрстуфхцчшщъыьэюяє–—‘’“”„…←↑→↓ʻˌ;⁰¹³⁴⁵⁶⁷⁸⁹⁺⁻⁼⁽⁾ⁱ™ʔʕ¤¥©®µ¶¼½¾·‐‚†‡•′″‴‹›‽⁂℗−∞Є♠♣♥♦♭♮♯⚀⚁⚂⚃⚄⚅ʬ❄⏏⏻⏼⏽⭘▲▶▼◀●◦�¦ᴀʙᴄᴅᴇꜰɢʜᴊᴋʟᴍɴᴏᴘꞯʀꜱᴛᴜᴠᴡʏᴢ§ʡʢʘǀǃǂǁ☂♤♧♡♢↔∑□△▷▽◁○☆★₀₁₂₃₄₅₆₇₈₉₊₋₌₍₎∫⌀⌘⚠⓪①②③④⑤⑥⑦⑧⑨⑩⑪⑫⑬⑭⑮⑯⑰⑱⑲⑳ⒶⒷⒸⒹⒺⒻⒼⒽⒾⒿⓀⓁⓂⓃⓄⓅⓆⓇⓈⓉⓊⓋⓌⓍⓎⓏⓐⓑⓒⓓⓔⓕⓖⓗⓘⓙⓚⓛⓜⓝⓞⓟⓠⓡⓢⓣⓤⓥⓦⓧⓨⓩ☑☒!#$%&'()*+,-./0123456789:;<=>[\\\\]^_`?@ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz{|}~£ƒªº¬«»≡±≥≤⌠⌡÷≈°∙√ⁿ²■\""
                  .getBytes()
            );
         } catch (IOException var4) {
            System.err.println("Ошибка при создании charset.txt: " + var4.getMessage());
            return null;
         }
      }

      return outputPath;
   }
}
