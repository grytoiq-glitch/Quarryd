package radatiz.arwik;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import lombok.Generated;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import radatiz.arwik.command.CommandManager;
import radatiz.arwik.config.ConfigManager;
import radatiz.arwik.friend.FriendManager;
import radatiz.arwik.inventorypreset.InventoryPresetManager;
import radatiz.arwik.lang.Lang;
import radatiz.arwik.manager.GuiManager;
import radatiz.arwik.manager.events.orbit.EventBus;
import radatiz.arwik.manager.rotation.ComponentManager;
import radatiz.arwik.module.api.ModuleManager;
import radatiz.arwik.screen.dropdown.DropDownClickGui;
import radatiz.arwik.utils.render.Render2D;
import radatiz.arwik.utils.render.font.FontInitializer;
import radatiz.arwik.utils.render.zenith.ZenithPipelineCache;
import radatiz.arwik.utils.render.zenith.ZenithPostUniforms;
import radatiz.arwik.utils.render.zenith.ZenithShaderEntry;

@Environment(EnvType.CLIENT)
public class Client implements ClientModInitializer {
   public static Client get;
   public static final EventBus eventHandler = EventBus.threadSafe();
   public ModuleManager moduleManager;
   public Render2D render2D;
   public DropDownClickGui clickGuiScreen;
   public ComponentManager componentManager;
   public CommandManager commandManager;
   public ConfigManager configManager;
   public FriendManager friendManager;
   public InventoryPresetManager inventoryPresetManager;
   public static String build = "4.0";
   public GuiManager guiManager;

   public static Client get() {
      return get;
   }

   public void start() {
      eventHandler.registerLambdaFactory("", (lookupInMethod, klass) -> (Lookup)lookupInMethod.invoke(null, klass, MethodHandles.lookup()));
      FontInitializer.register();
   }

   public void onInitializeClient() {
      System.out.print("Вход");
      get = this;
      Lang.init();
      this.start();
      this.configManager = new ConfigManager();
      this.configManager.setup();
      this.friendManager = new FriendManager();
      this.friendManager.init();
      this.inventoryPresetManager = new InventoryPresetManager();
      this.inventoryPresetManager.init();
      this.moduleManager = new ModuleManager();
      this.moduleManager.init();
      this.componentManager = new ComponentManager();
      this.componentManager.init();
      this.commandManager = new CommandManager();
      this.commandManager.init();
      this.configManager.init();
      this.guiManager = new GuiManager();
      this.guiManager.init();
      this.render2D = new Render2D();
      this.clickGuiScreen = new DropDownClickGui();
      GuiManager.selectedTheme = this.guiManager.getCurrentTheme();
      GuiManager.preSelectedTheme = this.guiManager.getCurrentTheme();
      ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
         public Identifier getFabricId() {
            return Identifier.of("zenith", "worldtweaks_shader_reload");
         }

         public void reload(ResourceManager manager) {
            ZenithPipelineCache.invalidate();
            ZenithPostUniforms.II1I1l11l1l1ll1I1IIll11();
            ZenithShaderEntry.IlIII11II11Il1I11I1IIlll();
         }
      });
      Runtime.getRuntime().addShutdownHook(new Thread(this::unload));
   }

   public void unload() {
      if (this.configManager != null) {
         this.configManager.autoSave();
      }
   }

   @Generated
   public ModuleManager moduleManager() {
      return this.moduleManager;
   }

   @Generated
   public Render2D render2D() {
      return this.render2D;
   }

   @Generated
   public DropDownClickGui clickGuiScreen() {
      return this.clickGuiScreen;
   }

   @Generated
   public ComponentManager componentManager() {
      return this.componentManager;
   }

   @Generated
   public CommandManager commandManager() {
      return this.commandManager;
   }

   @Generated
   public ConfigManager configManager() {
      return this.configManager;
   }

   @Generated
   public FriendManager friendManager() {
      return this.friendManager;
   }

   @Generated
   public InventoryPresetManager inventoryPresetManager() {
      return this.inventoryPresetManager;
   }

   @Generated
   public GuiManager guiManager() {
      return this.guiManager;
   }

   @Generated
   public static EventBus eventHandler() {
      return eventHandler;
   }
}
