package art.arcane.adapt.client.server;

import art.arcane.adapt.AdaptPorts;
import art.arcane.adapt.client.link.ClientLink;
import art.arcane.adapt.client.link.ClientRefusal;
import art.arcane.adapt.client.link.LocalBuild;
import art.arcane.adapt.client.protocol.ClientFrame;
import art.arcane.adapt.client.protocol.ClientProtocol;
import art.arcane.adapt.client.protocol.ClientProtocolException;
import art.arcane.adapt.client.protocol.FrameCodec;
import art.arcane.adapt.client.protocol.ServerTier;
import art.arcane.adapt.platform.event.player.PlayerJoinEvent;
import art.arcane.adapt.platform.event.player.PlayerQuitEvent;
import art.arcane.adapt.testkit.FakePlayer;
import art.arcane.adapt.testkit.TestAdapt;
import art.arcane.adapt.testkit.TestBuilds;
import art.arcane.adapt.testkit.TestPlatform;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClientJoinTest {
  private final ClientLink link = mock(ClientLink.class);
  private TestAdapt adapt;
  private TestPlatform platform;
  private ClientUiService service;
  private FakePlayer player;

  @BeforeEach
  void start(@TempDir Path data) {
    platform = TestPlatform.builder(data).build();
    player = platform.player("Viewer", 0.5D, 64D, 0.5D);
    AdaptPorts.install(ServerTier.class, ServerTier.MODDED);
    AdaptPorts.install(ClientLink.class, link);
    when(link.open(player.uuid())).thenReturn(true);
    when(link.maxPayloadBytes()).thenCallRealMethod();
    adapt = TestAdapt.start(platform);
    service = adapt.core().getClientUi();
  }

  @AfterEach
  void stop() {
    adapt.close();
    assertThat(adapt.handlerFailures()).isEmpty();
  }

  @Test
  void integratedHostCanNegotiateEvenAfterTheRemoteDeadline() throws ClientProtocolException {
    service.on(new PlayerJoinEvent(player, true));
    platform.scheduler().advance(300 * 20);
    hello();

    assertThat(service.sessions().capability(player.uuid())).isPresent();
    verify(link, never()).disconnect(any(), any());
  }

  @Test
  void integratedHostStillHasToMatchTheServerBuild() throws ClientProtocolException {
    service.on(new PlayerJoinEvent(player, true));
    service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.Hello(ClientProtocol.VERSION, ClientProtocol.ALL, TestBuilds.CLIENT)));

    verify(link).disconnect(eq(player.uuid()), argThat(refusal -> refusal.kind() == ClientRefusal.Kind.MISMATCH));
  }

  @Test
  void remoteClientCanFinishLoadingShadersBeforeSendingHello() throws ClientProtocolException {
    service.on(new PlayerJoinEvent(player));
    platform.scheduler().advance(58 * 20);
    hello();
    platform.scheduler().advance(180 * 20);

    assertThat(service.sessions().capability(player.uuid())).isPresent();
    verify(link, never()).disconnect(any(), any());
  }

  @Test
  void reconnectGetsItsOwnFullWindow() {
    service.on(new PlayerJoinEvent(player));
    platform.scheduler().advance(20 * 20);
    service.on(new PlayerQuitEvent(player));
    service.on(new PlayerJoinEvent(player));
    platform.scheduler().advance(180 * 20 - 1);
    verify(link, never()).disconnect(any(), any());

    platform.scheduler().advance(1);
    verify(link).disconnect(eq(player.uuid()), argThat(refusal -> refusal.kind() == ClientRefusal.Kind.TIMEOUT));
  }

  private void hello() throws ClientProtocolException {
    var host = platform.host();
    var build = LocalBuild.stamp(host.adaptVersion(), host.platformName(), host.minecraftVersion());
    service.receive(player.uuid(), FrameCodec.encodeClient(new ClientFrame.Hello(ClientProtocol.VERSION, ClientProtocol.ALL, build)));
  }
}
