package io.github.akki_secure;

import java.time.Instant;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

  private static final long DISPLAY_INTERVAL_TICKS = 10;

  @Override
  public void onEnable() {
    WeaponItems items = new WeaponItems(this);
    AmmoDisplay display = new AmmoDisplay(items);
    VoltCommand volt = new VoltCommand(items, getLogger());
    getCommand("volt").setExecutor((sender, command, label, args) -> volt.run(sender, args));
    ReloadListener reload = new ReloadListener(this, items, display, getLogger());
    getServer().getPluginManager().registerEvents(reload, this);
    getServer()
        .getPluginManager()
        .registerEvents(new ShootListener(items, display, reload, getLogger()), this);
    getServer()
        .getScheduler()
        .runTaskTimer(
            this,
            () -> getServer().getOnlinePlayers().forEach(display::show),
            0,
            DISPLAY_INTERVAL_TICKS);
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_enabled", "server"));
  }

  @Override
  public void onDisable() {
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_disabled", "server"));
  }
}
