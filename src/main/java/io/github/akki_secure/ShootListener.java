package io.github.akki_secure;

import java.time.Instant;
import java.util.logging.Logger;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.block.Container;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

public final class ShootListener implements Listener {

  private static final double RANGE = 50;
  private static final double DAMAGE = 20;

  private final WeaponItems items;
  private final Hud display;
  private final ReloadListener reload;
  private final Casings casings;
  private final Logger logger;
  private final FireRate fireRate = new FireRate();

  public ShootListener(
      WeaponItems items,
      Hud display,
      ReloadListener reload,
      Casings casings,
      Logger logger) {
    this.items = items;
    this.display = display;
    this.reload = reload;
    this.casings = casings;
    this.logger = logger;
  }

  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    Action action = event.getAction();
    if (event.getHand() != EquipmentSlot.HAND
        || (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK)) {
      return;
    }
    if (action == Action.RIGHT_CLICK_BLOCK
        && !event.getPlayer().isSneaking()
        && event.getClickedBlock().getState() instanceof Container) {
      return;
    }
    if (!items.isVolt(event.getPlayer().getInventory().getItemInMainHand())) {
      return;
    }
    event.setCancelled(true);
    shoot(event.getPlayer());
  }

  @EventHandler
  public void onInteractEntity(PlayerInteractEntityEvent event) {
    if (event.getHand() != EquipmentSlot.HAND
        || !items.isVolt(event.getPlayer().getInventory().getItemInMainHand())) {
      return;
    }
    event.setCancelled(true);
    shoot(event.getPlayer());
  }

  @EventHandler
  public void onBlockBreak(BlockBreakEvent event) {
    if (items.isVolt(event.getPlayer().getInventory().getItemInMainHand())) {
      event.setCancelled(true);
    }
  }

  @EventHandler
  public void onMelee(EntityDamageByEntityEvent event) {
    if (event.getDamager() instanceof Player player
        && event.getDamageSource().getDamageType() == DamageType.PLAYER_ATTACK
        && items.isVolt(player.getInventory().getItemInMainHand())) {
      event.setCancelled(true);
    }
  }

  private void shoot(Player player) {
    if (reload.isReloading(player)) {
      return;
    }
    if (!fireRate.tryFire(player.getUniqueId(), System.nanoTime() / 1_000_000)) {
      return;
    }
    ItemStack volt = player.getInventory().getItemInMainHand();
    Ammo ammo = items.readAmmo(volt);
    Location eye = player.getEyeLocation();
    if (ammo.isEmpty()) {
      player.getWorld().playSound(eye, Sound.BLOCK_LEVER_CLICK, 1.0f, 2.0f);
      return;
    }
    items.writeAmmo(volt, ammo.consume());
    player.getInventory().setItemInMainHand(volt);
    player.getWorld().playSound(eye, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0f, 1.0f);
    display.show(player);
    casings.eject(player);
    hit(player, eye);
  }

  private void hit(Player shooter, Location eye) {
    RayTraceResult result =
        shooter
            .getWorld()
            .rayTrace(
                eye,
                eye.getDirection(),
                RANGE,
                FluidCollisionMode.NEVER,
                true,
                0.0,
                entity -> isTarget(shooter, entity));
    if (result == null || !(result.getHitEntity() instanceof LivingEntity target)) {
      return;
    }
    DamageSource source =
        DamageSource.builder(DamageType.MAGIC)
            .withCausingEntity(shooter)
            .withDirectEntity(shooter)
            .build();
    target.setNoDamageTicks(0);
    target.damage(DAMAGE, source);
    logger.info(
        EventLog.toJson(
            Instant.now(),
            "volt_hit",
            shooter.getName(),
            target instanceof Player ? target.getName() : target.getType().name(),
            target.getHealth()));
  }

  private boolean isTarget(Player shooter, Entity entity) {
    if (entity instanceof Player player) {
      return TargetRule.canHitPlayer(player.equals(shooter), player.getGameMode());
    }
    return entity instanceof LivingEntity && !(entity instanceof ArmorStand);
  }
}
