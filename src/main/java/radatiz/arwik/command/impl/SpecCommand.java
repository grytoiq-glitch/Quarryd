package radatiz.arwik.command.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import radatiz.arwik.Client;
import radatiz.arwik.command.Command;
import radatiz.arwik.manager.event_impl.EventTick;
import radatiz.arwik.manager.event_impl.WorldLoadEvent;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.utils.annotation.IMinecraft;
import radatiz.arwik.utils.math.ChatUtils;
import radatiz.arwik.utils.player.Spectator;

@Environment(EnvType.CLIENT)
public class SpecCommand extends Command implements IMinecraft {
   public static final List<String> ACTIONS = List.of("off", "next", "prev", "info");
   public static final int CHECK_RADIUS = 2;
   public boolean lastTerrainOk = true;

   public SpecCommand() {
      super("spec", ".spec [ник|id|off|next|prev|info]", "Вселиться в сущность (только клиент)");
      Client.eventHandler().subscribe(this);
   }

   @Override
   public void execute(String[] args) {
      if (mc.player != null && mc.world != null) {
         if (args.length != 0) {
            String arg = args[0].toLowerCase(Locale.ROOT);
            switch (arg) {
               case "off":
               case "stop":
               case "exit":
                  if (!Spectator.isActive()) {
                     ChatUtils.addChatMessage("§7Ты никого не спектуешь");
                     return;
                  }

                  this.YhFIPbSXpO2();
                  break;
               case "next":
                  this.mUFpMCxFP(1);
                  break;
               case "prev":
                  this.mUFpMCxFP(-1);
                  break;
               case "info":
                  this.dQcUXURL();
                  break;
               default:
                  Entity found = this.s3OuLm(args[0]);
                  if (found == null) {
                     ChatUtils.addChatMessage("§cНе найдено: §r" + args[0]);
                     return;
                  }

                  this.LOnHmI(found);
            }
         } else if (Spectator.isActive()) {
            this.YhFIPbSXpO2();
         } else {
            Entity looked = mc.targetedEntity;
            if (looked != null && looked != mc.player) {
               this.LOnHmI(looked);
            } else {
               ChatUtils.addChatMessage("§7Наведись на сущность или укажи ник: §f.spec <ник>");
            }
         }
      }
   }

   @EventHandler
   public void onTick(EventTick event) {
      if (Spectator.validate()) {
         ChatUtils.addChatMessage("§7Цель пропала — камера вернулась");
         this.lastTerrainOk = true;
      } else if (Spectator.isActive()) {
         boolean ok = Spectator.isTerrainLoaded(Spectator.getTarget());
         if (ok != this.lastTerrainOk) {
            ChatUtils.addChatMessage(ok ? "§aТерра вокруг цели прогрузилась" : "§eТерра вокруг цели не прогружена — сервер не шлёт эти чанки");
            this.lastTerrainOk = ok;
         }
      }
   }

   @EventHandler
   public void onWorldLoad(WorldLoadEvent event) {
      Spectator.reset();
      this.lastTerrainOk = true;
   }

   @Override
   public List<String> getSuggestions(String subPrefix) {
      String prefix = subPrefix.toLowerCase(Locale.ROOT);
      Stream<String> names = mc.world == null ? Stream.empty() : mc.world.getPlayers().stream().filter(p -> p != mc.player).map(p -> p.getName().getString());
      return Stream.concat(names, ACTIONS.stream()).filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).distinct().collect(Collectors.toList());
   }

   public void LOnHmI(Entity entity) {
      if (entity == mc.player) {
         ChatUtils.addChatMessage("§7В себя вселяться незачем");
      } else if (!Spectator.start(entity)) {
         ChatUtils.addChatMessage("§cНе получилось вселиться");
      } else {
         this.lastTerrainOk = Spectator.isTerrainLoaded(entity);
         ChatUtils.addChatMessage(
            "§7Вселился в §f"
               + entity.getName().getString()
               + " §8["
               + entity.getId()
               + "]§7, §f"
               + (int)Math.sqrt(mc.player.squaredDistanceTo(entity))
               + "§7 блоков §8| §7терра: "
               + this.GLUnkjjOT(entity)
         );
         if (!this.lastTerrainOk) {
            ChatUtils.addChatMessage("§7Сервер не шлёт чанки в той точке — подгрузить их с клиента нельзя");
         }
      }
   }

   public String GLUnkjjOT(Entity entity) {
      int total = Spectator.chunksInSquare(2);
      int loaded = Spectator.loadedChunksAround(entity, 2);
      String color = loaded == total ? "§a" : (loaded == 0 ? "§c" : "§e");
      return color + loaded + "§7/§f" + total + " §7чанков";
   }

   public void dQcUXURL() {
      Entity entity = Spectator.getTarget();
      if (entity == null) {
         ChatUtils.addChatMessage("§7Ты никого не спектуешь");
      } else {
         ChatUtils.addChatMessage("§7Цель: §f" + entity.getName().getString() + " §8[" + entity.getId() + "]");
         ChatUtils.addChatMessage("§7Дистанция: §f" + (int)Math.sqrt(mc.player.squaredDistanceTo(entity)) + " §8| §7терра: " + this.GLUnkjjOT(entity));
         ChatUtils.addChatMessage(
            "§7Всего чанков у клиента: §f"
               + mc.world.getChunkManager().getLoadedChunkCount()
               + " §8| §7прорисовка: §f"
               + (int)mc.worldRenderer.getViewDistance()
         );
      }
   }

   public void YhFIPbSXpO2() {
      Entity old = Spectator.getTarget();
      Spectator.stop();
      ChatUtils.addChatMessage("§7Камера вернулась" + (old != null ? " от §f" + old.getName().getString() : ""));
   }

   public Entity s3OuLm(String query) {
      String lower = query.toLowerCase(Locale.ROOT);

      for (AbstractClientPlayerEntity player : mc.world.getPlayers()) {
         if (player != mc.player && player.getName().getString().equalsIgnoreCase(query)) {
            return player;
         }
      }

      for (AbstractClientPlayerEntity playerx : mc.world.getPlayers()) {
         if (playerx != mc.player && playerx.getName().getString().toLowerCase(Locale.ROOT).startsWith(lower)) {
            return playerx;
         }
      }

      try {
         Entity byId = mc.world.getEntityById(Integer.parseInt(query));
         if (byId != null && byId != mc.player) {
            return byId;
         }
      } catch (NumberFormatException var5) {
      }

      for (Entity entity : mc.world.getEntities()) {
         if (entity != mc.player && entity.getName().getString().toLowerCase(Locale.ROOT).startsWith(lower)) {
            return entity;
         }
      }

      return null;
   }

   public void mUFpMCxFP(int direction) {
      List<Entity> candidates = new ArrayList<>(
         mc.world
            .getPlayers()
            .stream()
            .filter(p -> p != mc.player)
            .sorted(Comparator.comparingDouble(p -> p.squaredDistanceTo(mc.player)))
            .collect(Collectors.toList())
      );
      if (candidates.isEmpty()) {
         ChatUtils.addChatMessage("§7Рядом никого нет");
      } else {
         int index = candidates.indexOf(Spectator.getTarget());
         int next = index < 0 ? (direction > 0 ? 0 : candidates.size() - 1) : Math.floorMod(index + direction, candidates.size());
         this.LOnHmI(candidates.get(next));
      }
   }
}
