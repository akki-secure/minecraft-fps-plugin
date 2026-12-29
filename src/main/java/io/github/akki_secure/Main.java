package io.github.akki_secure;

import java.time.Instant;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

  @Override
  public void onEnable() {
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_enabled", "server"));
  }

  @Override
  public void onDisable() {
    getLogger().info(EventLog.toJson(Instant.now(), "plugin_disabled", "server"));
  }
}
