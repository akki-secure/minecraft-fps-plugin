package io.github.akki_secure;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

public final class Hud {

  private static final long NOTICE_MILLIS = 2000;
  private static final String SEPARATOR = "   ";

  private final WeaponItems items;
  private final Map<UUID, Message> messages = new HashMap<>();
  private final Set<UUID> shown = new HashSet<>();

  public Hud(WeaponItems items) {
    this.items = items;
  }

  public void show(Player player) {
    String text = text(player);
    if (!text.isEmpty()) {
      shown.add(player.getUniqueId());
      send(player, text);
    } else if (shown.remove(player.getUniqueId())) {
      send(player, "");
    }
  }

  private String text(Player player) {
    String debuffs = DebuffText.render(debuffs(player));
    ItemStack held = player.getInventory().getItemInMainHand();
    if (!items.isVolt(held)) {
      return debuffs;
    }
    Message message = messages.get(player.getUniqueId());
    boolean active = message != null && System.nanoTime() < message.until();
    String weapon = active ? message.text() : items.readAmmo(held).display();
    return debuffs.isEmpty() ? weapon : weapon + SEPARATOR + debuffs;
  }

  public void notice(Player player, String text) {
    put(player, text, System.nanoTime() + NOTICE_MILLIS * 1_000_000);
  }

  public void progress(Player player, String text) {
    put(player, text, Long.MAX_VALUE);
  }

  public void clear(Player player) {
    messages.remove(player.getUniqueId());
    show(player);
  }

  private void put(Player player, String text, long until) {
    messages.put(player.getUniqueId(), new Message(text, until));
    show(player);
  }

  private List<Debuff> debuffs(Player player) {
    return Arrays.stream(Debuff.values())
        .filter(debuff -> types(debuff).stream().anyMatch(player::hasPotionEffect))
        .toList();
  }

  private List<PotionEffectType> types(Debuff debuff) {
    return switch (debuff) {
      case SLOWNESS -> List.of(PotionEffectType.SLOWNESS);
      case WEAKNESS -> List.of(PotionEffectType.WEAKNESS);
      case HUNGER -> List.of(PotionEffectType.HUNGER);
      case DARKNESS -> List.of(PotionEffectType.DARKNESS, PotionEffectType.BLINDNESS);
      case MINING_FATIGUE -> List.of(PotionEffectType.MINING_FATIGUE);
      case NAUSEA -> List.of(PotionEffectType.NAUSEA);
    };
  }

  private void send(Player player, String text) {
    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacy(text));
  }

  private record Message(String text, long until) {}
}
