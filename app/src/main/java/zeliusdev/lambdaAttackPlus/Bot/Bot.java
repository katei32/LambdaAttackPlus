package zeliusdev.lambdaAttackPlus.Bot;

import java.net.InetSocketAddress;
import java.time.Instant;
import java.util.BitSet;

import org.geysermc.mcprotocollib.auth.SessionService;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftConstants;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.geysermc.mcprotocollib.protocol.data.game.ClientCommand;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerCombatKillPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundSetHealthPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundChatPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundClientCommandPacket;

public class Bot {
  private String name;
  private String hostname;
  private int port;
  private MinecraftProtocol protocol;
  private ClientNetworkSession client;
  private Boolean wantsToBeConnected = false;
  private Thread chatThread;

  public Bot(String name, String hostname, String port) {
    this.name = name;
    this.hostname = hostname;
    this.port = Integer.parseInt(port);
    protocol = new MinecraftProtocol(name);
    client = buildClient();
    setup();
  }

  private ClientNetworkSession buildClient() {
    return ClientNetworkSessionFactory.factory()
        .setRemoteSocketAddress(new InetSocketAddress(hostname, port)).setProtocol(protocol).create();
  }

  private void sendMessage(Session session, String message) {
    session.send(new ServerboundChatPacket(message, Instant.now().toEpochMilli(), 0L, null, 0, new BitSet(), 0));
  }

  private void respawn(Session session) {
    session.send(new ServerboundClientCommandPacket(ClientCommand.RESPAWN));
  }

  private void startChatLoop(Session session) {
    if (chatThread != null && chatThread.isAlive()) {
      return;
    }
    chatThread = new Thread(() -> {
      try {
        while (session.isConnected()) {
          Thread.sleep(3000);
          if (session.isConnected()) {
            sendMessage(session, "hi");
          }
        }
      } catch (Exception e) {
        Thread.currentThread().interrupt();
      }
    });
    chatThread.setDaemon(true);
    chatThread.start();
  }

  private void setup() {
    client.setFlag(MinecraftConstants.SESSION_SERVICE_KEY, new SessionService());

    client.addListener(new SessionAdapter() {
      @Override
      public void packetReceived(Session session, Packet packet) {

        if (packet instanceof ClientboundLoginPacket) {
          sendMessage(session, "I joined!");
          startChatLoop(session);
          respawn(session);
        } else if (packet instanceof ClientboundPlayerCombatKillPacket) {
          respawn(session);
        } else if (packet instanceof ClientboundSetHealthPacket) {
          ClientboundSetHealthPacket healthPacket = (ClientboundSetHealthPacket) packet;

          if (healthPacket.getHealth() <= 0.0f) {
            respawn(session);
          }

        }
      }

      @Override
      public void disconnected(DisconnectedEvent event) {
        System.out.println("[LOG] Disconnect. Reason: " + event.getReason());

        event.getCause().printStackTrace();
        chatThread.interrupt();
        chatThread = null;

        if (wantsToBeConnected) {
          System.out.println("[LOG] Retry connect 5s");

          Thread thread = new Thread(() -> {
            try {
              Thread.sleep(5_000);
              reconnect();
            } catch (InterruptedException e) {
              Thread.currentThread().interrupt();
            }
          });

          thread.setDaemon(true);
          thread.start();
        }
      }
    });

  }

  private void reconnect() {
    try {
      protocol = new MinecraftProtocol(name);
      client = buildClient();
      setup();
      System.out.println("[LOG] Trying connection...");
      client.connect();
    } catch (Exception e) {
      System.out.println("[LOG] Reconnect Error: " + e.getMessage());
      Thread thread = new Thread(() -> {
        try {
          Thread.sleep(5_000);
          reconnect();
        } catch (InterruptedException e_thread) {
          Thread.currentThread().interrupt();
        }
      });

      thread.setDaemon(true);
      thread.start();
    }
  }

  public void connect() {
    System.out.println("[LOG] Client Connected!");
    wantsToBeConnected = true;
    try {
      client.connect();

    } catch (Exception e) {
      System.out.println("[LOG] Connect Error: " + e.getMessage());
      e.printStackTrace();
    }
  }

  public void disconnect() {
    System.out.println("[LOG] Disconnect!");
    wantsToBeConnected = false;
    chatThread.interrupt();
    client.disconnect("Disconnected from the user");

  }

}
