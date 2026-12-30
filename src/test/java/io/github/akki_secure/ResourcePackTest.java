package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class ResourcePackTest {

  private static final Path ASSETS = Path.of("resourcepack", "assets");

  @Test
  void 目印があれば専用モデルを表示する() throws IOException {
    for (ItemKind kind : ItemKind.values()) {
      JsonObject first = definition(kind).getAsJsonArray("cases").get(0).getAsJsonObject();
      assertEquals(kind.id(), first.get("when").getAsString());
      assertEquals(
          "fpsgame:item/" + kind.id(),
          first.getAsJsonObject("model").get("model").getAsString());
    }
  }

  @Test
  void 目印がなければ元のアイテムを表示する() throws IOException {
    for (ItemKind kind : ItemKind.values()) {
      assertEquals(
          "minecraft:item/" + materialName(kind),
          definition(kind).getAsJsonObject("fallback").get("model").getAsString());
    }
  }

  @Test
  void モデルと画像のファイルがある() throws IOException {
    for (ItemKind kind : ItemKind.values()) {
      JsonObject model = read(ASSETS.resolve("fpsgame/models/item/" + kind.id() + ".json"));
      for (var texture : model.getAsJsonObject("textures").entrySet()) {
        String name = texture.getValue().getAsString().replace("fpsgame:", "");
        assertTrue(Files.exists(ASSETS.resolve("fpsgame/textures/" + name + ".png")), name);
      }
    }
  }

  @Test
  void 残弾が変わっても銃が揺れない() throws IOException {
    JsonObject volt = read(ASSETS.resolve("minecraft/items/iron_hoe.json"));
    assertFalse(volt.get("hand_animation_on_swap").getAsBoolean());
  }

  private JsonObject definition(ItemKind kind) throws IOException {
    Path path = ASSETS.resolve("minecraft/items/" + materialName(kind) + ".json");
    return read(path).getAsJsonObject("model");
  }

  private String materialName(ItemKind kind) {
    return kind.material().name().toLowerCase(Locale.ROOT);
  }

  private JsonObject read(Path path) throws IOException {
    return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
  }
}
