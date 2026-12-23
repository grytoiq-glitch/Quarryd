package radatiz.arwik.lang;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Lang {
   public static final Path LANG_FILE = Path.of("C:/nightix/client1_21_11/language.txt");
   public static final Map<String, String> DICT = Translations.build();
   public static Lang.Language current = wVMVwKgNU();

   public static void init() {
      System.out.println("[Lang] переводов в словаре: " + DICT.size() + ", язык: " + tag());
   }

   public static Lang.Language getLanguage() {
      return current;
   }

   public static boolean isEnglish() {
      return current == Lang.Language.ENGLISH;
   }

   public static String tag() {
      return current == Lang.Language.ENGLISH ? "EN" : "RU";
   }

   public static void setLanguage(Lang.Language language) {
      if (language != null && language != current) {
         current = language;
         moUkhMcsKtX();
      }
   }

   public static void toggle() {
      setLanguage(current == Lang.Language.ENGLISH ? Lang.Language.RUSSIAN : Lang.Language.ENGLISH);
   }

   public static void reloadDict() {
   }

   public static String tr(String ru) {
      if (ru != null && current == Lang.Language.ENGLISH) {
         String en = DICT.get(ru);
         return en != null ? en : ru;
      } else {
         return ru;
      }
   }

   public static String pick(String ru, String en) {
      return current == Lang.Language.ENGLISH ? en : ru;
   }

   public static Lang.Language wVMVwKgNU() {
      try {
         if (Files.exists(LANG_FILE)) {
            String s = Files.readString(LANG_FILE, StandardCharsets.UTF_8).trim();
            if (s.equalsIgnoreCase("EN") || s.equalsIgnoreCase("ENGLISH")) {
               return Lang.Language.ENGLISH;
            }
         }
      } catch (Exception var1) {
      }

      return Lang.Language.RUSSIAN;
   }

   public static void moUkhMcsKtX() {
      try {
         Files.createDirectories(LANG_FILE.getParent());
         Files.writeString(LANG_FILE, current == Lang.Language.ENGLISH ? "EN" : "RU", StandardCharsets.UTF_8);
      } catch (Exception var1) {
      }
   }

   @Environment(EnvType.CLIENT)
   public static enum Language {
      RUSSIAN,
      ENGLISH;
   }
}
