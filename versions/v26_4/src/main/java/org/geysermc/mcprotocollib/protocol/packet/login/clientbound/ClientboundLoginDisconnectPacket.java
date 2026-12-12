package org.geysermc.mcprotocollib.protocol.packet.login.clientbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftPacket;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.DefaultComponentSerializer;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Compatibility override for login disconnect packets that may contain
 * trailing bytes after the JSON component on some 26.4 server implementations.
 */
public class ClientboundLoginDisconnectPacket implements MinecraftPacket {

  private final Component reason;
  private final GameProfile legacyLoginProfile;

  public ClientboundLoginDisconnectPacket(ByteBuf in) {
    byte[] payload = new byte[in.readableBytes()];
    in.getBytes(in.readerIndex(), payload);
    this.legacyLoginProfile = readLegacyLoginProfile(payload);
    if (legacyLoginProfile != null) {
      this.reason = Component.empty();
      in.skipBytes(in.readableBytes());
      return;
    }

    Component decodedReason = null;
    boolean invalidPayload = false;
    try {
      decodedReason = DefaultComponentSerializer.get().deserialize(MinecraftTypes.readString(in));
      invalidPayload = in.isReadable() || containsReplacementCharacter(decodedReason);
    } catch (RuntimeException ignored) {
      invalidPayload = true;
    } finally {
      in.skipBytes(in.readableBytes());
    }
    this.reason = invalidPayload
        ? Component.text("Invalid login disconnect payload (hex): " + HexFormat.of().formatHex(payload))
        : decodedReason;
  }

  public ClientboundLoginDisconnectPacket(Component reason) {
    this.reason = reason;
    this.legacyLoginProfile = null;
  }

  public ClientboundLoginDisconnectPacket(String reason) {
    this(DefaultComponentSerializer.get().deserialize(reason));
  }

  @Override
  public void serialize(ByteBuf out) {
    MinecraftTypes.writeString(out, DefaultComponentSerializer.get().serialize(reason));
  }

  public Component getReason() {
    return reason;
  }

  public GameProfile getLegacyLoginProfile() {
    return legacyLoginProfile;
  }

  public ClientboundLoginDisconnectPacket withReason(Component reason) {
    return this.reason == reason ? this : new ClientboundLoginDisconnectPacket(reason);
  }

  private static boolean containsReplacementCharacter(Component component) {
    return net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText()
        .serialize(component)
        .indexOf('\uFFFD') >= 0;
  }

  private static GameProfile readLegacyLoginProfile(byte[] payload) {
    if (payload.length < 20 || payload[0] != 2) {
      return null;
    }

    try {
      ByteBuf profileData = Unpooled.wrappedBuffer(payload, 1, payload.length - 1);
      GameProfile profile = MinecraftTypes.readStaticGameProfile(profileData);
      if (profileData.isReadable()) {
        return null;
      }

      UUID expectedOfflineId = UUID.nameUUIDFromBytes(
          ("OfflinePlayer:" + profile.getName()).getBytes(StandardCharsets.UTF_8));
      return expectedOfflineId.equals(profile.getId()) ? profile : null;
    } catch (RuntimeException ignored) {
      return null;
    }
  }
}
