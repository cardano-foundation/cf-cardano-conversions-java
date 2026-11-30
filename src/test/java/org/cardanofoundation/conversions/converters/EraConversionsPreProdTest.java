package org.cardanofoundation.conversions.converters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.cardanofoundation.conversions.domain.EraType.Babbage;
import static org.cardanofoundation.conversions.domain.EraType.Conway;
import static org.cardanofoundation.conversions.domain.EraType.Shelley;
import static org.cardanofoundation.conversions.domain.NetworkType.PREPROD;

import java.time.LocalDateTime;
import org.cardanofoundation.conversions.ClasspathConversionsFactory;
import org.cardanofoundation.conversions.domain.EraType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EraConversionsPreProdTest {
  private EraConversions eraConversions;

  @BeforeEach
  public void setup() {
    var converters = ClasspathConversionsFactory.createConverters(PREPROD);
    eraConversions = converters.era();
  }

  @Test
  void firstTheoreticalSlot() {
    var shelleySlot = eraConversions.firstTheoreticalSlot(Shelley);
    assertThat(shelleySlot).isEqualTo(86400L);
  }

  @Test
  void lastTheoreticalSlot() {
    var shelleySlot = eraConversions.lastTheoreticalSlot(Shelley).orElseThrow();
    assertThat(shelleySlot).isEqualTo(518399L);
  }

  // era, firstTheoretical, firstReal, lastTheoretical, lastReal (data: Koios preprod)
  @ParameterizedTest
  @CsvSource({
    "Byron,   0,          2,          86399,     84242",
    "Shelley, 86400,      86400,      518399,    518360",
    "Allegra, 518400,     518400,     950399,    950340",
    "Mary,    950400,     950410,     1382399,   1382348",
    "Alonzo,  1382400,    1382422,    3542399,   3542390",
    "Babbage, 3542400,    3542424,    68774399,  68774372",
  })
  void finishedEraBoundaries(
      EraType era, long firstTheo, long firstReal, long lastTheo, long lastReal) {
    assertThat(eraConversions.firstTheoreticalSlot(era)).isEqualTo(firstTheo);
    assertThat(eraConversions.firstRealSlot(era)).isEqualTo(firstReal);
    assertThat(eraConversions.lastTheoreticalSlot(era)).contains(lastTheo);
    assertThat(eraConversions.lastRealSlot(era)).contains(lastReal);
  }

  @Test
  void conwayIsRunning() {
    assertThat(eraConversions.firstTheoreticalSlot(Conway)).isEqualTo(68_774_400L);
    assertThat(eraConversions.firstRealSlot(Conway)).isEqualTo(68_774_413L);
    assertThat(eraConversions.lastTheoreticalSlot(Conway)).isEmpty();
    assertThat(eraConversions.lastRealSlot(Conway)).isEmpty();
  }

  @Test
  void babbageStartsAtEpoch12() {
    assertThat(eraConversions.firstTheoreticalEraTime(Babbage))
        .isEqualTo(LocalDateTime.of(2022, 7, 31, 0, 0, 0));
    assertThat(eraConversions.firstRealEraTime(Babbage))
        .isEqualTo(LocalDateTime.of(2022, 7, 31, 0, 0, 24));
  }

  @Test
  void firstRealConwayTime() {
    assertThat(eraConversions.firstRealEraTime(Conway))
        .isEqualTo(LocalDateTime.of(2024, 8, 24, 0, 0, 13));
  }
}
