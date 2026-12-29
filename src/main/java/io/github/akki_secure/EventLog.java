package io.github.akki_secure;

import com.google.gson.JsonObject;
import java.time.Instant;

public final class EventLog {

  private EventLog() {}

  public static String toJson(Instant time, String event, String actor) {
    JsonObject json = new JsonObject();
    json.addProperty("time", time.toString());
    json.addProperty("event", event);
    json.addProperty("actor", actor);
    return json.toString();
  }
}
