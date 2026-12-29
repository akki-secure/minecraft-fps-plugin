package io.github.akki_secure;

import java.time.Instant;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

  @Override
  public void onEnable() {
    VoltCommand volt = new VoltCommand(new WeaponItems(this), getLogger());
    getCommand("volt").setExecutor((sender, command, label, args) -> volt.run(sender));
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_enabled", "server"));
  }

  @Override
  public void onDisable() {
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_disabled", "server"));
  }
}
