package zeliusdev.lambdaAttackPlus;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Shared log filtering and disconnect summaries for the isolated protocol modules. */
public final class SessionLogSupport {

  private static final long CHAT_DUPLICATE_WINDOW_NANOS = 10_000_000_000L;
  private static final int MAX_RECENT_CHAT_MESSAGES = 4096;
  private static final Map<String, Long> RECENT_CHAT_MESSAGES = new LinkedHashMap<>(128, 0.75f, true);

  private SessionLogSupport() {
  }

  public static synchronized boolean shouldLogChatMessage(String message) {
    if (message == null || message.isBlank()) {
      return false;
    }

    long now = System.nanoTime();
    String key = message.strip().replaceAll("\\s+", " ");
    Long previous = RECENT_CHAT_MESSAGES.get(key);
    if (previous != null && now - previous < CHAT_DUPLICATE_WINDOW_NANOS) {
      return false;
    }

    RECENT_CHAT_MESSAGES.put(key, now);
    Iterator<Map.Entry<String, Long>> iterator = RECENT_CHAT_MESSAGES.entrySet().iterator();
    while (iterator.hasNext()) {
      Map.Entry<String, Long> entry = iterator.next();
      if (now - entry.getValue() >= CHAT_DUPLICATE_WINDOW_NANOS
          || RECENT_CHAT_MESSAGES.size() > MAX_RECENT_CHAT_MESSAGES) {
        iterator.remove();
      }
    }
    return true;
  }

  public static void logDisconnect(Logger logger, boolean loggedIn, String serverReason, Throwable cause) {
    String reason = serverReason == null || serverReason.isBlank()
        ? "server did not provide a disconnect reason"
        : serverReason.strip();
    StringBuilder message = new StringBuilder(loggedIn
        ? "Disconnected after login: "
        : "Disconnected before login: ");
    message.append(reason);

    if (cause != null) {
      message.append(" | Cause: ").append(describeCause(cause));
    }

    boolean requestedDisconnect = reason.toLowerCase(Locale.ROOT).contains("manual disconnect");
    Level level = cause != null || !requestedDisconnect ? Level.WARNING : Level.INFO;
    if (cause == null) {
      logger.log(level, message.toString());
    } else {
      logger.log(level, message.toString(), cause);
    }
  }

  private static String describeCause(Throwable cause) {
    StringBuilder description = new StringBuilder();
    Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
    Throwable current = cause;
    while (current != null && seen.add(current) && seen.size() <= 5) {
      if (!description.isEmpty()) {
        description.append(" <- ");
      }
      description.append(current.getClass().getSimpleName());
      String detail = current.getMessage();
      if (detail != null && !detail.isBlank()) {
        description.append(": ").append(detail);
      }
      current = current.getCause();
    }
    return description.toString();
  }
}
