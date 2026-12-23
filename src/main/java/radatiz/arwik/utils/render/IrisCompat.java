package radatiz.arwik.utils.render;

import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public final class IrisCompat {
   public static boolean checked = false;
   public static boolean present = false;
   public static Object apiInstance;
   public static Method isShaderPackInUseMethod;

   public static void skXVJu() {
      if (!checked) {
         checked = true;
         boolean modPresent = FabricLoader.getInstance().isModLoaded("iris") || FabricLoader.getInstance().isModLoaded("oculus");
         if (modPresent) {
            String[] apiClasses = new String[]{"net.irisshaders.iris.api.v0.IrisApi", "net.coderbot.iris.api.v0.IrisApi"};

            for (String className : apiClasses) {
               try {
                  Class<?> apiClass = Class.forName(className);
                  Method getInstance = apiClass.getMethod("getInstance");
                  apiInstance = getInstance.invoke(null);
                  isShaderPackInUseMethod = apiClass.getMethod("isShaderPackInUse");
                  present = true;
                  return;
               } catch (Throwable var8) {
               }
            }
         }
      }
   }

   public static boolean shadersActive() {
      skXVJu();
      if (!present) {
         return false;
      } else {
         try {
            Object result = isShaderPackInUseMethod.invoke(apiInstance);
            return result instanceof Boolean && (Boolean)result;
         } catch (Throwable var1) {
            return false;
         }
      }
   }
}
