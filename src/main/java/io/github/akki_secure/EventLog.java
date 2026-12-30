package io.github.akki_secure;

import com.google.gson.JsonObject;
import java.time.Instant;

public final class EventLog {

  private EventLog() {}

  public static String toJson(Instant time, String event, String actor) {
    return base(time, event, actor).toString();
  }

  public static String toJson(
      Instant time, String event, String actor, String target, double health) {
    JsonObject json = base(time, event, actor);
    json.addProperty("target", target);
    json.addProperty("health", health);
    return json.toString();
  }

  private static JsonObject base(Instant time, String event, String actor) {
    JsonObject json = new JsonObject();
    json.addProperty("time", time.toString());
    json.addProperty("event", event);
    json.addProperty("actor", actor);
    return json;
  }
}
