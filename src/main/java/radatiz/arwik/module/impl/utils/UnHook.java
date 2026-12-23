package radatiz.arwik.module.impl.utils;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.Generated;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import radatiz.arwik.Client;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;

@ModuleInfo(
   name = "Un Hook",
   desc = "Убирает сторонние хуки и инжекты",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class UnHook extends Module {
   public final String path = System.getProperty("user.home") + "/AppData/Roaming/.tlauncher/legacy/Minecraft/game/";
   public static String code = "1";
   public static boolean unhooked = false;
   public static File resourcePackFolder;
   public final List<Module> savedModules = new ArrayList<>();

   @Override
   public void onEnable() {
      super.onEnable();
      unhooked = true;
      if (mc.player != null) {
         Client.get().commandManager().setPrefix('!');
         if (mc.inGameHud != null && mc.inGameHud.getChatHud() != null) {
            mc.inGameHud.getChatHud().clear(false);
         }
      }

      String minecraftPath = this.path;
      if (minecraftPath != null && !minecraftPath.isEmpty()) {
         resourcePackFolder = new File(minecraftPath, "resourcepacks");
      }

      this.savedModules.clear();

      for (Module m : Client.get().moduleManager().values()) {
         if (m != this && m.isEnabled()) {
            this.savedModules.add(m);
            m.setEnabled(false, false);
         }
      }

      this.HEu5hYvnuBkn();
      this.uz7xEyEO();
      this.ZEHtLlI9a0N();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      unhooked = false;
      if (mc.player != null) {
         Client.get().commandManager().setPrefix('.');
      }

      for (Module m : this.savedModules) {
         if (!m.isEnabled()) {
            m.setEnabled(true, false);
         }
      }

      this.savedModules.clear();
   }

   public void HEu5hYvnuBkn() {
      try {
         Path cfg = Client.get().configManager().getConfigDir();
         if (!Files.exists(cfg)) {
            return;
         }

         Random rng = new Random();
         long dirTime = this.bLN7qV(rng);
         this.cdNW9XzVlOZ(cfg, dirTime);

         try (Stream<Path> stream = Files.list(cfg)) {
            stream.forEach(file -> this.cdNW9XzVlOZ(file, this.bLN7qV(rng)));
         }
      } catch (Exception var10) {
      }
   }

   public long bLN7qV(Random rng) {
      long maxOffset = 345600000L;
      return System.currentTimeMillis() - (long)(rng.nextDouble() * maxOffset);
   }

   public void cdNW9XzVlOZ(Path path, long millis) {
      try {
         FileTime ft = FileTime.fromMillis(millis);
         Files.setAttribute(path, "basic:lastModifiedTime", ft);
         Files.setAttribute(path, "basic:lastAccessTime", ft);
      } catch (Exception var5) {
      }
   }

   public void uz7xEyEO() {
      try {
         Path sourceLog = MinecraftClient.getInstance().runDirectory.toPath().resolve("logs/latest.log");
         if (!Files.exists(sourceLog)) {
            return;
         }

         String targetDirStr = this.path;
         Path targetDir = Paths.get(targetDirStr, "logs");
         Path targetLog = targetDir.resolve("latest.log");
         if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
         }

         List<String> lines = Files.readAllLines(sourceLog, StandardCharsets.UTF_8);
         List<String> cleanedLines = lines.stream()
            .filter(line -> !line.contains("NightShift »"))
            .filter(line -> !line.contains("[NightShift]"))
            .filter(line -> !line.contains("[Config]"))
            .filter(line -> !line.contains("[Manager]"))
            .filter(line -> !line.contains("[Baritone]"))
            .filter(line -> !line.contains("baritone"))
            .filter(line -> !line.contains("- white"))
            .filter(line -> !line.contains("mod white"))
            .filter(line -> !line.contains("white,"))
            .filter(line -> !line.contains("Execution-1.21.4"))
            .collect(Collectors.toList());
         Files.write(targetLog, cleanedLines, StandardCharsets.UTF_8);
         Files.write(sourceLog, new byte[0]);
         System.out.println("Logs sanitized.");
      } catch (Exception var7) {
         var7.printStackTrace();
      }
   }

   public void ZEHtLlI9a0N() {
      try {
         String mcPath = MinecraftClient.getInstance().runDirectory.getAbsolutePath().replace("\\", "\\\\");
         String globalHidePattern = "*FunTime*;*Litka*;*Execution*;*baritone*;*bariton*";
         File psScript = File.createTempFile("sys_cleaner_v2", ".ps1");
         List<String> scriptLines = new ArrayList<>();
         scriptLines.add("$everythingIni = \"$env:APPDATA\\Everything\\Everything.ini\"");
         scriptLines.add("if (Test-Path $everythingIni) {");
         scriptLines.add("    $content = Get-Content $everythingIni");
         scriptLines.add("    $foldersToAdd = \"" + mcPath + ";" + globalHidePattern + "\"");
         scriptLines.add("    if ($content -match \"exclude_folders=(.*)\") {");
         scriptLines.add("        $current = $matches[1]");
         scriptLines.add("        if ($current -notlike \"*$foldersToAdd*\") {");
         scriptLines.add("            $newExcludes = if ($current) { \"$current;$foldersToAdd\" } else { $foldersToAdd }");
         scriptLines.add("            $content = $content -replace \"exclude_folders=.*\", \"exclude_folders=$newExcludes\"");
         scriptLines.add("        }");
         scriptLines.add("    }");
         scriptLines.add("    $filesToAdd = \"" + globalHidePattern + "\"");
         scriptLines.add("    if ($content -match \"exclude_files=(.*)\") {");
         scriptLines.add("        $currentFiles = $matches[1]");
         scriptLines.add("        if ($currentFiles -notlike \"*$filesToAdd*\") {");
         scriptLines.add("            $newFileExcludes = if ($currentFiles) { \"$currentFiles;$filesToAdd\" } else { $filesToAdd }");
         scriptLines.add("            $content = $content -replace \"exclude_files=.*\", \"exclude_files=$newFileExcludes\"");
         scriptLines.add("        }");
         scriptLines.add("    }");
         scriptLines.add("    $content | Set-Content $everythingIni");
         scriptLines.add("    Stop-Process -Name \"Everything\" -Force -ErrorAction SilentlyContinue");
         scriptLines.add("    Start-Process \"Everything.exe\" -WindowStyle Hidden -ErrorAction SilentlyContinue");
         scriptLines.add("}");
         scriptLines.add("Remove-Item \"$env:APPDATA\\Microsoft\\Windows\\Recent\\*FunTime*\" -Force -ErrorAction SilentlyContinue");
         scriptLines.add("Remove-Item \"$env:APPDATA\\Microsoft\\Windows\\Recent\\*Litka*\" -Force -ErrorAction SilentlyContinue");
         scriptLines.add("Remove-Item \"$env:APPDATA\\Microsoft\\Windows\\Recent\\*Execution*\" -Force -ErrorAction SilentlyContinue");
         scriptLines.add("Remove-Item \"$env:APPDATA\\Microsoft\\Windows\\Recent\\*bariton*\" -Force -ErrorAction SilentlyContinue");
         scriptLines.add("$rbPath = \"$env:SystemDrive\\`$Recycle.Bin\"");
         scriptLines.add("$sidFolders = @()");
         scriptLines.add("if (Test-Path $rbPath) { $sidFolders = Get-ChildItem -Path $rbPath -Force -Directory -ErrorAction SilentlyContinue }");
         scriptLines.add("Clear-RecycleBin -Force -ErrorAction SilentlyContinue");
         scriptLines.add("Start-Sleep -Milliseconds 1500");
         scriptLines.add("$targetTime = (Get-Date).AddHours(-1)");
         scriptLines.add("if ($sidFolders) {");
         scriptLines.add("    foreach ($folder in $sidFolders) {");
         scriptLines.add("        try {");
         scriptLines.add("            $fItem = Get-Item -Path $folder.FullName -Force -ErrorAction Stop");
         scriptLines.add("            $fItem.LastWriteTime = $targetTime");
         scriptLines.add("            $fItem.LastAccessTime = $targetTime");
         scriptLines.add("        } catch {}");
         scriptLines.add("    }");
         scriptLines.add("}");
         Files.write(psScript.toPath(), scriptLines, StandardCharsets.UTF_8);
         String command = "powershell.exe -WindowStyle Hidden -ExecutionPolicy Bypass -File \"" + psScript.getAbsolutePath() + "\"";
         Runtime.getRuntime().exec(command);
         psScript.deleteOnExit();
      } catch (Exception var6) {
         var6.printStackTrace();
      }
   }

   @Generated
   public static String getCode() {
      return code;
   }
}
