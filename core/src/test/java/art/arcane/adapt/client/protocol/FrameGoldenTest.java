package art.arcane.adapt.client.protocol;

import art.arcane.adapt.client.view.PlayerAccess;
import art.arcane.adapt.client.view.PlayerView;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pins the wire bytes of every frame. A failure here means the protocol changed: rewrite the vectors under
 * {@code client-protocol/} on purpose and raise {@link ClientProtocol#VERSION}. The {@code -v8} vectors pin what a
 * session of {@link ClientProtocol#MIN_VERSION} reads, and must not change while that version is served.
 */
class FrameGoldenTest {
  @Test
  void onlyReviewAwareSessionsSeeTheOffer() throws Exception {
    PlayerView sample = ((ServerFrame.Player) FrameSamples.server().get("server-player")).player();
    PlayerAccess access = sample.access();
    PlayerAccess updated = new PlayerAccess(access.debug(), access.refunds(), access.preferences(), access.skills(),
        access.adaptationRows(), Map.of("auram:chef/pan_hand", new PlayerAccess.Review("Pan Hand", 5, true)),
        Map.of("auram:chef/knife_care", List.of(4, 3)));
    ServerFrame.Player offer = new ServerFrame.Player(new PlayerView(sample.header(), sample.skills(),
        sample.adaptationLevels(), sample.preferences(), updated, sample.masteries(), sample.capstones()));
    assertThat(FrameCodec.decodeServer(FrameCodec.encodeServer(offer, 17), 17)).isEqualTo(offer);
    assertThat(FrameCodec.decodeServer(FrameCodec.encodeServer(offer, 16), 16)).isEqualTo(new ServerFrame.Player(sample));
  }

  @Test
  void serverFramesMatchTheirGoldenBytes() throws Exception {
    for (Map.Entry<String, ServerFrame> sample : FrameSamples.server().entrySet()) {
      byte[] golden = golden(sample.getKey());
      assertThat(hex(FrameCodec.encodeServer(sample.getValue(), ClientProtocol.VERSION))).as(sample.getKey()).isEqualTo(hex(golden));
      assertThat(FrameCodec.decodeServer(golden, ClientProtocol.VERSION)).as(sample.getKey()).isEqualTo(sample.getValue());
    }
  }

  @Test
  void anOlderSessionGetsTheFramesOfItsOwnVersionWithoutMasterworkState() throws Exception {
    for (Map.Entry<String, ServerFrame> sample : FrameSamples.minVersion().entrySet()) {
      byte[] golden = golden(sample.getKey());
      String current = sample.getKey().replace("-v8", "");
      assertThat(hex(FrameCodec.encodeServer(FrameSamples.server().get(current), ClientProtocol.MIN_VERSION)))
          .as(sample.getKey()).isEqualTo(hex(golden));
      assertThat(FrameCodec.decodeServer(golden, ClientProtocol.MIN_VERSION)).as(sample.getKey()).isEqualTo(sample.getValue());
    }
  }

  @Test
  void clientFramesMatchTheirGoldenBytes() throws Exception {
    for (Map.Entry<String, ClientFrame> sample : FrameSamples.client().entrySet()) {
      byte[] golden = golden(sample.getKey());
      assertThat(hex(FrameCodec.encodeClient(sample.getValue()))).as(sample.getKey()).isEqualTo(hex(golden));
      assertThat(FrameCodec.decodeClient(golden)).as(sample.getKey()).isEqualTo(sample.getValue());
    }
  }

  @Test
  void serversKeepTheOriginalNoticeBytesForEveryOlderClientVersion() throws Exception {
    ServerFrame.HudPublish legacy = (ServerFrame.HudPublish) FrameSamples.server().get("server-hud-publish");
    ServerFrame.HudPublish rich = new ServerFrame.HudPublish(legacy.purpose(), legacy.priority(), legacy.ttlMillis(),
        legacy.slots(), legacy.text(), "{\"translate\":\"item.minecraft.potion.effect.swiftness\"}");
    byte[] oldBytes = golden("server-hud-publish-v15");
    for (int version = ClientProtocol.MIN_VERSION; version < ClientProtocol.HUD_COMPONENT_VERSION; version++) {
      assertThat(FrameCodec.encodeServer(rich, version)).containsExactly(oldBytes);
      assertThat(FrameCodec.decodeServer(oldBytes, version)).isEqualTo(legacy);
    }
    int current = ClientProtocol.HUD_COMPONENT_VERSION;
    assertThat(FrameCodec.decodeServer(FrameCodec.encodeServer(rich, current), current)).isEqualTo(rich);
  }

  private static byte[] golden(String name) throws IOException {
    try (InputStream in = FrameGoldenTest.class.getResourceAsStream("/client-protocol/" + name + ".hex")) {
      assertThat(in).as("golden vector " + name).isNotNull();
      String text = new String(in.readAllBytes(), StandardCharsets.US_ASCII).replaceAll("\\s+", "");
      return HexFormat.of().parseHex(text);
    }
  }

  private static String hex(byte[] bytes) {
    return HexFormat.of().formatHex(bytes);
  }
}
