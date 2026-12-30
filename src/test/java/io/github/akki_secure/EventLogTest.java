package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class EventLogTest {

  @Test
  void 誰がいつ何をしたかをJSONで出力する() {
    String actual = EventLog.toJson(Instant.parse("2026-12-29T04:00:00Z"), "plugin_enabled", "server");

    assertEquals(
        "{\"time\":\"2026-12-29T04:00:00Z\",\"event\":\"plugin_enabled\",\"actor\":\"server\"}",
        actual);
  }

  @Test
  void 命中は相手と残り体力も出力する() {
    String actual =
        EventLog.toJson(
            Instant.parse("2026-12-29T04:00:00Z"), "volt_hit", "player1", "ZOMBIE", 80);

    assertEquals(
        "{\"time\":\"2026-12-29T04:00:00Z\",\"event\":\"volt_hit\",\"actor\":\"player1\","
            + "\"target\":\"ZOMBIE\",\"health\":80.0}",
        actual);
  }
}
