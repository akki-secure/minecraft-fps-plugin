package io.github.akki_secure;

import java.time.Instant;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

  private static final long DISPLAY_INTERVAL_TICKS = 10;

  private Aim aim;
  private Flashlight flashlight;

  @Override
  public void onEnable() {
    WeaponItems items = new WeaponItems(this);
    Hud display = new Hud(items);
    VoltCommand volt = new VoltCommand(items, getLogger());
    getCommand("volt").setExecutor((sender, command, label, args) -> volt.run(sender, args));
    ReloadListener reload = new ReloadListener(this, items, display, getLogger());
    getServer().getPluginManager().registerEvents(reload, this);
    getServer().getPluginManager().registerEvents(new AttachListener(items, getLogger()), this);
    Casings casings = new Casings(this, items);
    getServer().getPluginManager().registerEvents(casings, this);
    getServer()
        .getPluginManager()
        .registerEvents(new ShootListener(items, display, reload, casings, getLogger()), this);
    getServer()
        .getScheduler()
        .runTaskTimer(
            this,
            () -> getServer().getOnlinePlayers().forEach(display::show),
            0,
            DISPLAY_INTERVAL_TICKS);
    aim = new Aim(this, items);
    getServer().getPluginManager().registerEvents(aim, this);
    getServer()
        .getScheduler()
        .runTaskTimer(this, () -> getServer().getOnlinePlayers().forEach(aim::update), 0, 1);
    flashlight = new Flashlight(items, getLogger());
    getServer().getPluginManager().registerEvents(flashlight, this);
    getServer()
        .getScheduler()
        .runTaskTimer(
            this, () -> getServer().getOnlinePlayers().forEach(flashlight::update), 0, 2);
    PlayerHealth health = new PlayerHealth();
    getServer().getPluginManager().registerEvents(health, this);
    getServer().getOnlinePlayers().forEach(health::apply);
    getServer().getPluginManager().registerEvents(new ZombieBar(this), this);
    Downed downed = new Downed(this, getLogger());
    getServer().getPluginManager().registerEvents(downed, this);
    getServer().getWorlds().forEach(downed::apply);
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_enabled", "server"));
  }

  @Override
  public void onDisable() {
    getServer().getOnlinePlayers().forEach(aim::clear);
    getServer().getOnlinePlayers().forEach(flashlight::clear);
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_disabled", "server"));
  }
}
