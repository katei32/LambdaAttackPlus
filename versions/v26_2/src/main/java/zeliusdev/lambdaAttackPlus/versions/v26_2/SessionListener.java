package zeliusdev.lambdaAttackPlus.versions.v26_2;

import zeliusdev.lambdaAttackPlus.SessionLogSupport;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.logging.Logger;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.ConnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundResourcePackPushPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundResourcePackPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundCustomClickActionPacket;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundShowDialogConfigurationPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundShowDialogGamePacket;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.cloudburstmc.nbt.NbtMap;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;

import org.geysermc.mcprotocollib.protocol.data.game.ResourcePackStatus;

public class SessionListener extends SessionAdapter {

  private final Logger logger;
  private final Runnable joinCallback;
  private final Consumer<String> clickCommandCallback;
  private final Runnable offlineModeSelectionCallback;
  private final Consumer<String> chatMessageCallback;
  private final java.util.function.Supplier<String> authDialogPasswordSupplier;
  private final boolean clickNoPremiumPrompt;
  private final AtomicBoolean offlineSelectionHandled = new AtomicBoolean();
  private final Set<String> submittedAuthDialogActions = ConcurrentHashMap.newKeySet();

  private volatile boolean loggedIn = false;

  public SessionListener(Logger logger, Runnable joinCallback, Consumer<String> clickCommandCallback,
      Runnable offlineModeSelectionCallback, Consumer<String> chatMessageCallback,
      java.util.function.Supplier<String> authDialogPasswordSupplier, boolean clickNoPremiumPrompt) {
    this.logger = logger;
    this.joinCallback = joinCallback;
    this.clickCommandCallback = clickCommandCallback;
    this.offlineModeSelectionCallback = offlineModeSelectionCallback;
    this.chatMessageCallback = chatMessageCallback;
    this.authDialogPasswordSupplier = authDialogPasswordSupplier;
    this.clickNoPremiumPrompt = clickNoPremiumPrompt;
  }

  @Override
  public void connected(ConnectedEvent event) {
    loggedIn = false;
    logger.info("Socket connected, authenticating / waiting for login...");
  }

  @Override
  public void packetReceived(Session session, Packet packet) {

    if (packet instanceof ClientboundShowDialogGamePacket dialogPacket) {
      handleAuthDialog(session, dialogPacket.getDialog());
    } else if (packet instanceof ClientboundShowDialogConfigurationPacket dialogPacket) {
      handleAuthDialog(session, dialogPacket.getDialog());
    } else if (packet instanceof ClientboundLoginPacket) {
      loggedIn = true;
      logger.info("Login successful: now in the server.");

      if (joinCallback != null) {
        joinCallback.run();
      }

    } else if (packet instanceof ClientboundResourcePackPushPacket resourcePack) {
      UUID packId = resourcePack.getId();

      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.ACCEPTED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.DOWNLOADED));
      session.send(new ServerboundResourcePackPacket(packId, ResourcePackStatus.SUCCESSFULLY_LOADED));

    } else if (packet instanceof ClientboundSystemChatPacket chatPacket) {
      Component message = chatPacket.getContent();
      String plainText = PlainTextComponentSerializer.plainText().serialize(message);
      selectOfflineMode(message);
      if (chatMessageCallback != null) {
        chatMessageCallback.accept(plainText);
      }
      if (SessionLogSupport.shouldLogChatMessage(plainText)) {
        logger.info("Received message: " + plainText);
      }
    }
  }

  private void handleAuthDialog(Session session, Holder<NbtMap> dialogHolder) {
    String password = authDialogPasswordSupplier == null ? null : authDialogPasswordSupplier.get();
    if (password == null || password.isBlank()) {
      logger.info("Received a server dialog, but automatic authentication is disabled; enable --register to respond");
      return;
    }
    if (dialogHolder == null || !dialogHolder.isCustom()) {
      logger.info("Received a registry-backed dialog; automatic test login needs an inline AuthMe dialog");
      return;
    }

    handleAuthDialog(session, dialogHolder.custom(), password);
  }

  private void handleAuthDialog(Session session, NbtMap dialog) {
    String password = authDialogPasswordSupplier == null ? null : authDialogPasswordSupplier.get();
    if (password == null || password.isBlank()) {
      logger.info("Received a server dialog, but automatic authentication is disabled; enable --register to respond");
      return;
    }
    handleAuthDialog(session, dialog, password);
  }

  private void handleAuthDialog(Session session, NbtMap dialog, String password) {
    List<String> textFields = new ArrayList<>();
    collectTextFields(dialog.get("inputs"), textFields);
    if (textFields.size() != 1 && textFields.size() != 2) {
      logger.info("Received an authentication dialog with an unsupported number of text fields: "
          + textFields.size());
      return;
    }
    String actionId = findAuthActionId(dialog.get("actions"), textFields.size());
    if (actionId == null) {
      logger.info("Received an authentication dialog, but could not identify its submit action");
      return;
    }

    org.cloudburstmc.nbt.NbtMapBuilder payload = NbtMap.builder();
    for (String field : textFields) {
      payload.putString(field, password);
    }
    if (submittedAuthDialogActions.add(actionId)) {
      logger.info("Submitting the authentication dialog with configured test credentials");
      session.send(new ServerboundCustomClickActionPacket(Key.key(actionId), payload.build()));
    }
  }

  private String findAuthActionId(Object value, int fieldCount) {
    List<String> candidates = new ArrayList<>();
    collectAuthActionIds(value, candidates);
    String best = null;
    int bestScore = Integer.MIN_VALUE;
    for (String candidate : candidates) {
      String id = candidate.toLowerCase(java.util.Locale.ROOT);
      int score = 0;
      if (fieldCount == 2 && (id.contains("register") || id.contains("confirm"))) score += 10;
      if (fieldCount == 1 && (id.contains("login") || id.contains("authenticate"))) score += 10;
      if (id.contains("submit") || id.contains("confirm")) score += 3;
      if (score > bestScore) {
        best = candidate;
        bestScore = score;
      }
    }
    return best;
  }

  private void collectAuthActionIds(Object value, List<String> ids) {
    if (value instanceof NbtMap map) {
      Object id = map.get("id");
      if (id instanceof String actionId) {
        String normalized = actionId.toLowerCase(java.util.Locale.ROOT);
        if ((normalized.contains("authme:") || normalized.contains("nlogin:"))
            && !normalized.contains("cancel") && !normalized.contains("exit")
            && !normalized.contains("back")) {
          ids.add(actionId);
        }
      }
      for (Object child : map.values()) {
        collectAuthActionIds(child, ids);
      }
    } else if (value instanceof Iterable<?> values) {
      for (Object child : values) {
        collectAuthActionIds(child, ids);
      }
    }
  }

  private void collectTextFields(Object value, List<String> fields) {
    if (value instanceof NbtMap map) {
      Object keyValue = map.get("key");
      Object type = map.get("type");
      if (keyValue instanceof String key && type instanceof String typeName
          && (typeName.equals("text") || typeName.endsWith(":text"))) {
        if (!fields.contains(key)) {
          fields.add(key);
        }
      }
      for (Object child : map.values()) {
        collectTextFields(child, fields);
      }
    } else if (value instanceof Iterable<?> values) {
      for (Object child : values) {
        collectTextFields(child, fields);
      }
    }
  }

  private void selectOfflineMode(Component component) {
    if (!clickNoPremiumPrompt || offlineSelectionHandled.get()) {
      return;
    }
    ClickEvent clickEvent = findNoClickEvent(component);
    if (clickEvent != null && offlineSelectionHandled.compareAndSet(false, true)) {
      logger.info("Selecting No for the premium account prompt");
      clickCommandCallback.accept(((ClickEvent.Payload.Text) clickEvent.payload()).value());
      if (offlineModeSelectionCallback != null) {
        offlineModeSelectionCallback.run();
      }
    }
  }

  private ClickEvent findNoClickEvent(Component component) {
    String label = PlainTextComponentSerializer.plainText().serialize(component).trim();
    ClickEvent clickEvent = component.style().clickEvent();
    if (label.equalsIgnoreCase("No") && clickEvent != null
        && clickEvent.action() == ClickEvent.Action.RUN_COMMAND
        && clickEvent.payload() instanceof ClickEvent.Payload.Text text
        && text.value() != null && !text.value().isBlank()) {
      return clickEvent;
    }
    for (Component child : component.children()) {
      ClickEvent childEvent = findNoClickEvent(child);
      if (childEvent != null) {
        return childEvent;
      }
    }
    return null;
  }

  @Override
  public void disconnected(DisconnectedEvent event) {
    String reason = event.getReason() == null
        ? ""
        : PlainTextComponentSerializer.plainText().serialize(event.getReason().asComponent());
    Throwable cause = event.getCause();
    SessionLogSupport.logDisconnect(logger, loggedIn, reason, cause);
    loggedIn = false;
  }
}
