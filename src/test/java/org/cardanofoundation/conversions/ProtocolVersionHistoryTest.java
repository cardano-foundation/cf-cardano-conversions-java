package org.cardanofoundation.conversions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.*;

import org.cardanofoundation.conversions.domain.EraHistoryItem;
import org.cardanofoundation.conversions.domain.NetworkType;
import org.junit.jupiter.api.Test;

/**
 * Protocol versions and the epochs they start at, as reported on chain (Koios {@code
 * epoch_params}).
 */
class ProtocolVersionHistoryTest {

  @Test
  void mainnet() {
    var items = items(NetworkType.MAINNET);

    assertThat(items)
        .extracting(EraHistoryItem::protocolVersion)
        .containsExactly(
            VER_0_0, VER_1_0, VER_2_0, VER_3_0, VER_4_0, VER_5_0, VER_6_0, VER_7_0, VER_8_0,
            VER_9_0, VER_10_0, VER_11_0);
    assertThat(items)
        .extracting(EraHistoryItem::startEpochNo)
        .containsExactly(0, 176, 208, 236, 251, 290, 298, 365, 394, 507, 537, 644);
  }

  @Test
  void preprod() {
    var items = items(NetworkType.PREPROD);

    assertThat(items)
        .extracting(EraHistoryItem::protocolVersion)
        .containsExactly(
            VER_1_0, VER_2_0, VER_3_0, VER_4_0, VER_5_0, VER_6_0, VER_7_0, VER_8_0, VER_9_0,
            VER_10_0, VER_11_0);
    assertThat(items)
        .extracting(EraHistoryItem::startEpochNo)
        .containsExactly(0, 4, 5, 6, 7, 9, 12, 51, 163, 181, 294);
  }

  @Test
  void preview() {
    var items = items(NetworkType.PREVIEW);

    assertThat(items)
        .extracting(EraHistoryItem::protocolVersion)
        .containsExactly(VER_6_0, VER_7_0, VER_8_0, VER_9_0, VER_10_0, VER_11_0);
    assertThat(items)
        .extracting(EraHistoryItem::startEpochNo)
        .containsExactly(0, 3, 22, 646, 743, 1291);
  }

  @Test
  void conwayStartsAtProtocolVersion9_0() {
    for (var networkType :
        new NetworkType[] {NetworkType.MAINNET, NetworkType.PREPROD, NetworkType.PREVIEW}) {
      assertThat(items(networkType))
          .filteredOn(
              item ->
                  item.era().eraType() == org.cardanofoundation.conversions.domain.EraType.Conway)
          .first()
          .extracting(EraHistoryItem::protocolVersion)
          .as(networkType.name())
          .isEqualTo(VER_9_0);
    }
  }

  private static java.util.List<EraHistoryItem> items(NetworkType networkType) {
    return ClasspathConversionsFactory.createConverters(networkType)
        .genesisConfig()
        .getEraHistory()
        .all();
  }
}
