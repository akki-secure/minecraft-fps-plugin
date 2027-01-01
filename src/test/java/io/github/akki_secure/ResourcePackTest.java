package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ResourcePackTest {

  private static final Path ASSETS = Path.of("resourcepack", "assets");

  @Test
  void 目印があれば専用モデルを表示する() throws IOException {
    for (ItemKind kind : ItemKind.values()) {
      JsonObject first = definition(kind).getAsJsonArray("cases").get(0).getAsJsonObject();
      assertEquals(kind.id(), first.get("when").getAsString());
      assertTrue(references(first.get("model")).contains("fpsgame:item/" + kind.id()), kind.id());
    }
  }

  @Test
  void ヴォルトは狙いと部品で見た目が変わる() throws IOException {
    assertEquals(
        Set.of(
            "fpsgame:item/volt",
            "fpsgame:item/volt_aim",
            "fpsgame:item/volt_scoped",
            "fpsgame:item/volt_lit",
            "fpsgame:item/volt_lit_aim",
            "fpsgame:item/volt_scoped_lit",
            "fpsgame:item/volt_scoped_aim"),
        references(definition(ItemKind.VOLT).getAsJsonArray("cases")));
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
      for (String reference : references(definition(kind).getAsJsonArray("cases"))) {
        assertModelComplete(reference);
      }
    }
  }

  private void assertModelComplete(String reference) throws IOException {
    String file = reference.replace("fpsgame:", "") + ".json";
    JsonObject model = read(ASSETS.resolve("fpsgame/models/" + file));
    if (model.has("parent")) {
      assertModelComplete(model.get("parent").getAsString());
      return;
    }
    for (var texture : model.getAsJsonObject("textures").entrySet()) {
      String name = texture.getValue().getAsString().replace("fpsgame:", "");
      assertTrue(Files.exists(ASSETS.resolve("fpsgame/textures/" + name + ".png")), name);
    }
  }

  private Set<String> references(JsonElement element) {
    Set<String> found = new HashSet<>();
    if (element.isJsonArray()) {
      element.getAsJsonArray().forEach(child -> found.addAll(references(child)));
    }
    if (element.isJsonObject()) {
      for (var entry : element.getAsJsonObject().entrySet()) {
        if (entry.getKey().equals("model") && entry.getValue().isJsonPrimitive()) {
          found.add(entry.getValue().getAsString());
        }
        found.addAll(references(entry.getValue()));
      }
    }
    return found;
  }

  @Test
  void ハートの場所に出すバーの画像がそろっている() {
    Path heart = ASSETS.resolve("minecraft/textures/gui/sprites/hud/heart");
    List<String> names = new ArrayList<>();
    for (String hardcore : List.of("", "_hardcore")) {
      names.add("container" + hardcore);
      names.add("container" + hardcore + "_blinking");
    }
    for (String state : List.of("", "poisoned_", "withered_", "frozen_", "absorbing_")) {
      for (String hardcore : List.of("", "hardcore_")) {
        for (String name : List.of("full", "half")) {
          names.add(state + hardcore + name);
          names.add(state + hardcore + name + "_blinking");
        }
      }
    }
    for (String name : names) {
      assertTrue(Files.exists(heart.resolve(name + ".png")), name);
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
