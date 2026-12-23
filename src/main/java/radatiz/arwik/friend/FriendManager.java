package radatiz.arwik.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;

@Environment(EnvType.CLIENT)
public class FriendManager {
   public static final Path FILE = Path.of("C:/nightix/client1_21_11/friends.json");
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public final Set<String> friends = new HashSet<>();

   public void init() {
      this.aI2E6nKhu8L();
      Client.eventHandler().subscribe(this);
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      this.aI2E6nKhu8L();
   }

   public boolean add(String name) {
      boolean added = this.friends.add(name.toLowerCase());
      if (added) {
         this.oOIVLnWqGJ();
      }

      return added;
   }

   public boolean remove(String name) {
      boolean removed = this.friends.remove(name.toLowerCase());
      if (removed) {
         this.oOIVLnWqGJ();
      }

      return removed;
   }

   public boolean isFriend(String name) {
      return this.friends.contains(name.toLowerCase());
   }

   public Set<String> getFriends() {
      return Collections.unmodifiableSet(this.friends);
   }

   public void oOIVLnWqGJ() {
      JsonArray arr = new JsonArray();
      this.friends.forEach(arr::add);

      try {
         Files.createDirectories(FILE.getParent());

         try (Writer w = new OutputStreamWriter(new FileOutputStream(FILE.toFile()), StandardCharsets.UTF_8)) {
            GSON.toJson(arr, w);
         }
      } catch (IOException var7) {
         var7.printStackTrace();
      }
   }

   public void aI2E6nKhu8L() {
      if (Files.exists(FILE)) {
         try (Reader r = new InputStreamReader(new FileInputStream(FILE.toFile()), StandardCharsets.UTF_8)) {
            JsonArray arr = JsonParser.parseReader(r).getAsJsonArray();
            this.friends.clear();
            arr.forEach(el -> this.friends.add(el.getAsString().toLowerCase()));
         } catch (IOException var6) {
            var6.printStackTrace();
         }
      }
   }
}
