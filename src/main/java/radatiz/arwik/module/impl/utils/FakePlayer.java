package radatiz.arwik.module.impl.utils;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.StrayEntity;
import net.minecraft.entity.mob.WitherSkeletonEntity;
import net.minecraft.entity.mob.ZoglinEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombieHorseEntity;
import net.minecraft.entity.mob.ZombieVillagerEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Handler;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import radatiz.arwik.Client;
import radatiz.arwik.manager.event_impl.EventPacket;
import radatiz.arwik.manager.event_impl.EventRender3D;
import radatiz.arwik.manager.events.orbit.EventHandler;
import radatiz.arwik.module.api.Category;
import radatiz.arwik.module.api.Module;
import radatiz.arwik.module.api.ModuleInfo;
import radatiz.arwik.module.impl.render.Particles;
import radatiz.arwik.module.impl.render.TotemGhost;
import radatiz.arwik.utils.math.MathUtil;

@ModuleInfo(
   name = "Fake Player",
   desc = "Создает фейк игрока [Бан на SP / HW]",
   category = Category.OTHER
)
@Environment(EnvType.CLIENT)
public class FakePlayer extends Module {
   public static OtherClientPlayerEntity fakePlayer;
   public int fakeRegenTicks = 0;
   public long lastSoundTime = 0L;

   @EventHandler
   public void onRender(EventRender3D event) {
      if (mc.player != null && mc.world != null && fakePlayer != null) {
         fakePlayer.setYaw(0.0F);
         fakePlayer.setPitch(0.0F);
         fakePlayer.setHeadYaw(0.0F);
         fakePlayer.setBodyYaw(0.0F);
         fakePlayer.setMainArm(mc.player.getMainArm());
         if (this.fakeRegenTicks > 0) {
            this.fakeRegenTicks--;
            if (this.fakeRegenTicks % 20 == 0) {
               fakePlayer.setHealth(Math.min(fakePlayer.getHealth() + 1.0F, 20.0F));
            }
         }
      }
   }

   @EventHandler
   public void onPacket(EventPacket event) {
      if (mc.player != null && mc.world != null && fakePlayer != null) {
         if (event.isSend()) {
            if (event.getPacket() instanceof PlayerInteractEntityC2SPacket packet && mc.crosshairTarget instanceof EntityHitResult entityHit) {
               Entity targetEntity = entityHit.getEntity();
               if (targetEntity != null && targetEntity.getId() == fakePlayer.getId()) {
                  packet.handle(new Handler() {
                     public void attack() {
                        FakePlayer.this.N2lAvNBvxe();
                     }

                     public void interact(Hand hand) {
                     }

                     public void interactAt(Hand hand, Vec3d pos) {
                     }
                  });
               }
            }

            if (event.getPacket() instanceof ExplosionS2CPacket explosion) {
               this.sAWVhKo(explosion);
            }
         }
      }
   }

   public void N2lAvNBvxe() {
      if (!(mc.player.squaredDistanceTo(fakePlayer) > 36.0)) {
         float damage = this.crpbJgfZfH(mc.player, fakePlayer);
         long currentTime = System.currentTimeMillis();
         if (currentTime - this.lastSoundTime >= 100L) {
            boolean crit = mc.player.getVelocity().y < -0.08 && !mc.player.isOnGround() && !mc.player.isSprinting();
            mc.player.playSound(crit ? SoundEvents.ENTITY_PLAYER_ATTACK_CRIT : SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1.0F, 1.0F);
            this.lastSoundTime = currentTime;
         }

         this.PqndWND(fakePlayer, damage);
      }
   }

   public float crpbJgfZfH(PlayerEntity attacker, LivingEntity target) {
      ItemStack weapon = attacker.getMainHandStack();
      double base = attacker.getAttributeValue(EntityAttributes.ATTACK_DAMAGE);
      float cooled = attacker.getAttackCooldownProgress(0.5F);
      float damage = (float)(base * (0.2F + cooled * cooled * 0.8F));
      boolean crit = attacker.getVelocity().y < -0.08 && !attacker.isOnGround() && !attacker.isSprinting();
      if (crit) {
         damage *= 1.5F;
      }

      DynamicRegistryManager registryManager = attacker.getEntityWorld().getRegistryManager();
      Registry<Enchantment> enchantmentRegistry = registryManager.getOrThrow(RegistryKeys.ENCHANTMENT);
      int sharp = enchantmentRegistry.getEntry(Enchantments.SHARPNESS.getValue()).map(entry -> EnchantmentHelper.getLevel(entry, weapon)).orElse(0);
      if (sharp > 0) {
         float sharpBonus = 0.5F + 0.5F * sharp;
         damage += sharpBonus;
      }

      int smite = enchantmentRegistry.getEntry(Enchantments.SMITE.getValue()).map(entry -> EnchantmentHelper.getLevel(entry, weapon)).orElse(0);
      if (smite > 0 && this.A7GUMAnWgGzO(target)) {
         float smiteBonus = 2.5F * smite;
         damage += smiteBonus;
      }

      int bane = enchantmentRegistry.getEntry(Enchantments.BANE_OF_ARTHROPODS.getValue()).map(entry -> EnchantmentHelper.getLevel(entry, weapon)).orElse(0);
      if (bane > 0 && this.HK0ohsv0bRiV(target)) {
         float baneBonus = 2.5F * bane;
         damage += baneBonus;
      }

      return damage;
   }

   public boolean A7GUMAnWgGzO(Entity e) {
      return e instanceof ZombieEntity
         || e instanceof SkeletonEntity
         || e instanceof WitherSkeletonEntity
         || e instanceof WitherEntity
         || e instanceof ZoglinEntity
         || e instanceof ZombieHorseEntity
         || e instanceof ZombieVillagerEntity
         || e instanceof HuskEntity
         || e instanceof StrayEntity
         || e instanceof DrownedEntity
         || e instanceof PhantomEntity;
   }

   public boolean HK0ohsv0bRiV(Entity e) {
      return e instanceof SpiderEntity
         || e instanceof CaveSpiderEntity
         || e instanceof SilverfishEntity
         || e instanceof EndermiteEntity
         || e instanceof BeeEntity;
   }

   public void PqndWND(OtherClientPlayerEntity target, float damage) {
      float absorption = target.getAbsorptionAmount();
      if (absorption > 0.0F) {
         float used = Math.min(absorption, damage);
         target.setAbsorptionAmount(absorption - used);
         damage -= used;
      }

      if (damage > 0.0F) {
         float oldHealth = target.getHealth();
         float newHealth = Math.max(target.getHealth() - damage, 0.5F);
         target.setHealth(newHealth);
      }

      target.hurtTime = 10;
      target.timeUntilRegen = 10;
      if (!target.hasStatusEffect(StatusEffects.REGENERATION) || target.getStatusEffect(StatusEffects.REGENERATION).getDuration() < 100) {
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 900, 1));
      }

      if (!target.hasStatusEffect(StatusEffects.ABSORPTION) || target.getStatusEffect(StatusEffects.ABSORPTION).getDuration() < 20) {
         target.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 100, 1));
      }

      if (target.getHealth() <= 1.0F && target.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) {
         this.LkdbvJZa(target);
      }
   }

   public void LkdbvJZa(OtherClientPlayerEntity target) {
      mc.player.playSound(SoundEvents.ITEM_TOTEM_USE, 1.0F, 1.0F);
      TotemGhost totemGhost = Client.get().moduleManager().get(TotemGhost.class);
      if (totemGhost != null) {
         totemGhost.spawnGhost(target);
      }

      Particles particles = Client.get().moduleManager().get(Particles.class);
      if (particles.totem.getValue()) {
         for (int i = 0; i < particles.onTtSizs.getValue(); i++) {
            double angle = MathUtil.randomValue(0.0, Math.PI * 2);
            double speedXZ = MathUtil.randomValue(2.5, 4.0);
            double motionX = Math.cos(angle) * speedXZ;
            double motionZ = Math.sin(angle) * speedXZ;
            double motionY = MathUtil.randomValue(0.0, (double)(target.getHeight() / 2.0F));
            particles.spawnParticleTotem(
               particles.totemParticles,
               new Vec3d(
                  target.getX() + MathUtil.randomValue(-0.2, 0.2),
                  target.getY() + MathUtil.randomValue(0.1F, target.getHeight()),
                  target.getZ() + MathUtil.randomValue(-0.2, 0.2)
               ),
               new Vec3d(motionX, motionY, motionZ)
            );
         }
      } else {
         mc.particleManager.addEmitter(target, ParticleTypes.TOTEM_OF_UNDYING, 30);
      }

      target.clearStatusEffects();
      target.setHealth(4.0F);
      target.setAbsorptionAmount(12.0F);
      this.fakeRegenTicks = 1400;
   }

   public void sAWVhKo(ExplosionS2CPacket explosion) {
      Vec3d expPos = explosion.center();
      double dist = fakePlayer.getEntityPos().distanceTo(expPos);
      if (!(dist > 11.0)) {
         float damage = (float)((1.0 - dist / 11.0) * 12.0);
         this.PqndWND(fakePlayer, damage);
         mc.player.playSound((SoundEvent)SoundEvents.ENTITY_GENERIC_EXPLODE.value(), 0.7F, 1.0F);
      }
   }

   public void onToggled(boolean active) {
      if (mc.player != null && mc.world != null) {
         if (!active) {
            if (fakePlayer != null) {
               fakePlayer.discard();
               fakePlayer = null;
            }
         } else {
            GameProfile profile = new GameProfile(UUID.fromString("32d0a964-137a-2c03-7cc9-df6700000000"), "NIGHT_NPC");
            fakePlayer = new OtherClientPlayerEntity(mc.world, profile);
            fakePlayer.refreshPositionAndAngles(mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getYaw(), mc.player.getPitch());
            fakePlayer.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.NETHERITE_SWORD));
            fakePlayer.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
            fakePlayer.setHealth(20.0F);
            fakePlayer.setAbsorptionAmount(0.0F);
            mc.world.addEntity(fakePlayer);
         }
      }
   }

   @Override
   public void onEnable() {
      this.onToggled(true);
      super.onEnable();
   }

   @Override
   public void onDisable() {
      this.onToggled(false);
      super.onDisable();
   }
}
