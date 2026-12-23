package radatiz.arwik.utils.render.shader;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public final class ShaderStore {
   public static final byte[] KEY = "Nightix//shader-veil//2026".getBytes(StandardCharsets.UTF_8);
   public static final String NAMESPACE = "client";
   public static final String INCLUDE_DIR = "shaders/include/";

   public static String getSource(Identifier id, ShaderType type) {
      if (id != null && "client".equals(id.getNamespace())) {
         String ext = type == ShaderType.VERTEX ? "vsh" : "fsh";
         String key = id.getPath() + "|" + ext;
         String enc = ShaderData.SOURCES.get(key);
         if (enc == null) {
            return null;
         } else {
            String raw = qhRGELPVS(enc);
            Identifier owner = Identifier.of(id.getNamespace(), "shaders/" + id.getPath() + "." + ext);
            String resolved = xHswRA(raw, owner, new HashSet<>());
            return glwYmIydiKkh(resolved);
         }
      } else {
         return null;
      }
   }

   public static String glwYmIydiKkh(String source) {
      StringBuilder out = new StringBuilder(source.length());
      boolean versionSeen = false;

      for (String line : source.split("\n", -1)) {
         if (line.trim().startsWith("#version")) {
            if (versionSeen) {
               continue;
            }

            versionSeen = true;
         }

         out.append(line).append('\n');
      }

      return out.toString();
   }

   public static String qhRGELPVS(String base64) {
      byte[] data = Base64.getDecoder().decode(base64);
      byte[] out = new byte[data.length];

      for (int i = 0; i < data.length; i++) {
         out[i] = (byte)(data[i] ^ KEY[i % KEY.length]);
      }

      return new String(out, StandardCharsets.UTF_8);
   }

   public static String xHswRA(String source, Identifier owner, Set<String> seen) {
      StringBuilder out = new StringBuilder(source.length() + 256);

      for (String line : source.split("\n", -1)) {
         String trimmed = line.trim();
         if (trimmed.startsWith("#moj_import")) {
            Identifier inc = TuQjisvAKRii(trimmed, owner);
            if (inc != null) {
               if (seen.add(inc.toString())) {
                  String incSrc = XdEfKpgu(inc);
                  if (incSrc != null) {
                     out.append(xHswRA(incSrc, inc, seen));
                     if (out.length() > 0 && out.charAt(out.length() - 1) != '\n') {
                        out.append('\n');
                     }
                  }
               }
               continue;
            }
         }

         out.append(line).append('\n');
      }

      return out.toString();
   }

   public static Identifier TuQjisvAKRii(String line, Identifier owner) {
      int lt = line.indexOf(60);
      int gt = line.indexOf(62);
      if (lt >= 0 && gt > lt) {
         String ref = line.substring(lt + 1, gt).trim();
         Identifier id = Identifier.of(ref);
         return Identifier.of(id.getNamespace(), "shaders/include/" + id.getPath());
      } else {
         int q1 = line.indexOf(34);
         int q2 = line.lastIndexOf(34);
         if (q1 >= 0 && q2 > q1) {
            String ref = line.substring(q1 + 1, q2).trim();
            String ownerPath = owner.getPath();
            int slash = ownerPath.lastIndexOf(47);
            String dir = slash >= 0 ? ownerPath.substring(0, slash + 1) : "";
            return Identifier.of(owner.getNamespace(), dir + ref);
         } else {
            return null;
         }
      }
   }

   public static String XdEfKpgu(Identifier id) {
      try {
         MinecraftClient mc = MinecraftClient.getInstance();
         if (mc == null) {
            return null;
         } else {
            ResourceManager rm = mc.getResourceManager();
            if (rm == null) {
               return null;
            } else {
               Optional<Resource> res = rm.getResource(id);
               if (res.isEmpty()) {
                  return null;
               } else {
                  String var5;
                  try (InputStream in = res.get().getInputStream()) {
                     var5 = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                  }

                  return var5;
               }
            }
         }
      } catch (Exception var9) {
         return null;
      }
   }
}
