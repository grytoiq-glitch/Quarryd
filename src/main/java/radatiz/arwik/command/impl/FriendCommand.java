package radatiz.arwik.command.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.command.Command;
import radatiz.arwik.utils.math.ChatUtils;

@Environment(EnvType.CLIENT)
public class FriendCommand extends Command {
   public static final List<String> SUBCOMMANDS = List.of("add", "remove", "list");

   public FriendCommand() {
      super("friend", ".friend <add|remove|list> [name]", "Список друзей");
   }

   @Override
   public void execute(String[] args) {
      if (args.length == 0) {
         this.NQhCxqdmr();
      } else {
         String var2 = args[0].toLowerCase();
         switch (var2) {
            case "add":
               if (args.length < 2) {
                  ChatUtils.addChatMessage("Использование: .friend add <ник>");
                  return;
               }

               String name = args[1];
               boolean ok = Client.get().friendManager().add(name);
               if (ok) {
                  ChatUtils.addChatMessage("§a" + name + "§r добавлен в друзья");
               } else {
                  ChatUtils.addChatMessage("§7" + name + " уже в друзьях");
               }
               break;
            case "remove":
               if (args.length < 2) {
                  ChatUtils.addChatMessage("Использование: .friend remove <ник>");
                  return;
               }

               String name2 = args[1];
               boolean ok2 = Client.get().friendManager().remove(name2);
               if (ok2) {
                  ChatUtils.addChatMessage("§c" + name2 + "§r удалён из друзей");
               } else {
                  ChatUtils.addChatMessage("§7" + name2 + " не в друзьях");
               }
               break;
            case "list":
               Set<String> list = Client.get().friendManager().getFriends();
               if (list.isEmpty()) {
                  ChatUtils.addChatMessage("§7Список друзей пуст");
               } else {
                  String names = list.stream().collect(Collectors.joining("§7, §a"));
                  ChatUtils.addChatMessage("§7Друзья §8[" + list.size() + "§8]§r: §a" + names);
               }
               break;
            default:
               this.NQhCxqdmr();
         }
      }
   }

   @Override
   public List<String> getSuggestions(String subPrefix) {
      return SUBCOMMANDS.stream().filter(s -> s.startsWith(subPrefix.toLowerCase())).collect(Collectors.toList());
   }

   public void NQhCxqdmr() {
      ChatUtils.addChatMessage("§7.friend add/remove §f<ник> §8| §7.friend list");
   }
}
