package radatiz.arwik.module.api;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventKey;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.impl.combat.AimBot;
import radatiz.arwik.module.impl.combat.AntiBot;
import radatiz.arwik.module.impl.combat.AttackAura;
import radatiz.arwik.module.impl.combat.AutoSwap;
import radatiz.arwik.module.impl.combat.AutoTotem;
import radatiz.arwik.module.impl.combat.Criticals;
import radatiz.arwik.module.impl.combat.CrystalAura;
import radatiz.arwik.module.impl.combat.HitBoxes;
import radatiz.arwik.module.impl.combat.NoFriendDamage;
import radatiz.arwik.module.impl.combat.NoSlotChange;
import radatiz.arwik.module.impl.combat.ProjectileAimBot;
import radatiz.arwik.module.impl.combat.TriggerBot;
import radatiz.arwik.module.impl.combat.UseTracker;
import radatiz.arwik.module.impl.display.Arrows;
import radatiz.arwik.module.impl.display.ClickGui;
import radatiz.arwik.module.impl.display.InterFace;
import radatiz.arwik.module.impl.movement.AirStuck;
import radatiz.arwik.module.impl.movement.NoSlow;
import radatiz.arwik.module.impl.movement.NoWeb;
import radatiz.arwik.module.impl.movement.Speed;
import radatiz.arwik.module.impl.movement.Spider;
import radatiz.arwik.module.impl.movement.Sprint;
import radatiz.arwik.module.impl.player.AuctionHelper;
import radatiz.arwik.module.impl.player.AutoAccept;
import radatiz.arwik.module.impl.player.AutoLeave;
import radatiz.arwik.module.impl.player.AutoTool;
import radatiz.arwik.module.impl.player.ClickHelper;
import radatiz.arwik.module.impl.player.ElytraHelper;
import radatiz.arwik.module.impl.player.FreeCamera;
import radatiz.arwik.module.impl.player.FreeLook;
import radatiz.arwik.module.impl.player.InventoryMove;
import radatiz.arwik.module.impl.player.LockSlot;
import radatiz.arwik.module.impl.player.NoDelay;
import radatiz.arwik.module.impl.player.NoPush;
import radatiz.arwik.module.impl.player.PvpSafe;
import radatiz.arwik.module.impl.player.WorldTracker;
import radatiz.arwik.module.impl.render.BlockEsp;
import radatiz.arwik.module.impl.render.ChinaHat;
import radatiz.arwik.module.impl.render.ColorGrade;
import radatiz.arwik.module.impl.render.CrossHair;
import radatiz.arwik.module.impl.render.EntityEsp;
import radatiz.arwik.module.impl.render.FireFlies;
import radatiz.arwik.module.impl.render.FogBlur;
import radatiz.arwik.module.impl.render.Gamma;
import radatiz.arwik.module.impl.render.GlassBlock;
import radatiz.arwik.module.impl.render.GlassHands;
import radatiz.arwik.module.impl.render.Hands;
import radatiz.arwik.module.impl.render.HealthAlert;
import radatiz.arwik.module.impl.render.JumpCircle;
import radatiz.arwik.module.impl.render.JumpCube;
import radatiz.arwik.module.impl.render.KillEffect;
import radatiz.arwik.module.impl.render.NameTag;
import radatiz.arwik.module.impl.render.NoRender;
import radatiz.arwik.module.impl.render.Particles;
import radatiz.arwik.module.impl.render.ScanWorld;
import radatiz.arwik.module.impl.render.SeeInvisible;
import radatiz.arwik.module.impl.render.ShaderEsp;
import radatiz.arwik.module.impl.render.ShaderSky;
import radatiz.arwik.module.impl.render.Svetoch;
import radatiz.arwik.module.impl.render.SwingAnimation;
import radatiz.arwik.module.impl.render.TotemGhost;
import radatiz.arwik.module.impl.render.Trails;
import radatiz.arwik.module.impl.render.Trajectories;
import radatiz.arwik.module.impl.render.WorldCubes;
import radatiz.arwik.module.impl.render.WorldTweaks;
import radatiz.arwik.module.impl.utils.AppleFarmer;
import radatiz.arwik.module.impl.utils.AuraCrafter;
import radatiz.arwik.module.impl.utils.AutoClanUpgrade;
import radatiz.arwik.module.impl.utils.AutoDuel;
import radatiz.arwik.module.impl.utils.AutoInvest;
import radatiz.arwik.module.impl.utils.AutoPotion;
import radatiz.arwik.module.impl.utils.AutoResell;
import radatiz.arwik.module.impl.utils.AutoStorage;
import radatiz.arwik.module.impl.utils.ChestStealer;
import radatiz.arwik.module.impl.utils.DanjHelper;
import radatiz.arwik.module.impl.utils.FakePlayer;
import radatiz.arwik.module.impl.utils.GlassFarmer;
import radatiz.arwik.module.impl.utils.ItemScroller;
import radatiz.arwik.module.impl.utils.NameProtect;
import radatiz.arwik.module.impl.utils.PotionFarmer;
import radatiz.arwik.module.impl.utils.ReportHelper;
import radatiz.arwik.module.impl.utils.SPJoiner;
import radatiz.arwik.module.impl.utils.UnHook;
import radatiz.arwik.module.impl.utils.WardenHelper;

@Environment(EnvType.CLIENT)
public final class ModuleManager extends LinkedHashMap<Class<? extends Module>, Module> {
   public void init() {
      this.addSorted(
         new AttackAura(),
         new AutoSwap(),
         new AutoTotem(),
         new AimBot(),
         new ProjectileAimBot(),
         new NoFriendDamage(),
         new NoSlotChange(),
         new HitBoxes(),
         new Criticals(),
         new CrystalAura(),
         new AntiBot(),
         new TriggerBot(),
         new UseTracker(),
         new Sprint(),
         new NoSlow(),
         new Spider(),
         new NoWeb(),
         new Speed(),
         new AirStuck(),
         new ClickGui(),
         new Arrows(),
         new EntityEsp(),
         new NameTag(),
         new NoRender(),
         new SwingAnimation(),
         new GlassHands(),
         new GlassBlock(),
         new ShaderEsp(),
         new ShaderSky(),
         new WorldTweaks(),
         new Gamma(),
         new Particles(),
         new HealthAlert(),
         new BlockEsp(),
         new ChinaHat(),
         new JumpCircle(),
         new JumpCube(),
         new CrossHair(),
         new Trails(),
         new WorldCubes(),
         new Trajectories(),
         new ColorGrade(),
         new FireFlies(),
         new Svetoch(),
         new ScanWorld(),
         new FogBlur(),
         new TotemGhost(),
         new KillEffect(),
         new Hands(),
         new InterFace(),
         new SeeInvisible(),
         new ReportHelper(),
         new AutoAccept(),
         new NoPush(),
         new NoDelay(),
         new ClickHelper(),
         new WorldTracker(),
         new InventoryMove(),
         new ElytraHelper(),
         new AutoLeave(),
         new AutoTool(),
         new AuctionHelper(),
         new LockSlot(),
         new FreeCamera(),
         new FreeLook(),
         new PvpSafe(),
         new AppleFarmer(),
         new UnHook(),
         new NameProtect(),
         new GlassFarmer(),
         new PotionFarmer(),
         new SPJoiner(),
         new FakePlayer(),
         new ChestStealer(),
         new AutoClanUpgrade(),
         new AutoStorage(),
         new WardenHelper(),
         new AuraCrafter(),
         new AutoResell(),
         new ItemScroller(),
         new AutoDuel(),
         new AutoPotion(),
         new DanjHelper(),
         new AutoInvest()
      );
      this.values().stream().filter(Module::isAutoEnabled).forEach(module -> module.setEnabled(true, false));
      Client.eventHandler().subscribe(this);
   }

   public void addSorted(Module... modules) {
      Arrays.stream(modules).forEach(module -> this.put((Class<? extends Module>)module.getClass(), module));
   }

   public void unregister(Module... modules) {
      Arrays.stream(modules).forEach(module -> this.remove(module.getClass()));
   }

   @EventHandler
   public void onKeyboardPress(EventKey event) {
      this.values().stream().filter(module -> module.getKey() == event.getKey()).forEach(Module::toggle);
   }

   public <T extends Module> T get(String name) {
      return this.values().stream().filter(module -> module.getName().equalsIgnoreCase(name)).map(module -> (T)module).findFirst().orElse(null);
   }

   public <T extends Module> T get(Class<T> clazz) {
      return this.values().stream().filter(module -> clazz.isAssignableFrom(module.getClass())).map(clazz::cast).findFirst().orElse(null);
   }

   public List<Module> get(Category category) {
      return this.values().stream().filter(module -> module.getCategory() == category).collect(Collectors.toList());
   }

   public Module getModule(String name) {
      return this.values().stream().filter(module -> module.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
   }

   @Override
   public Collection<Module> values() {
      return super.values().stream().sorted(Comparator.comparing(Module::getName, String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
   }
}
