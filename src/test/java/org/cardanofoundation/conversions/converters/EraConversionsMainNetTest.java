package org.cardanofoundation.conversions.converters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.cardanofoundation.conversions.domain.EraType.Babbage;
import static org.cardanofoundation.conversions.domain.EraType.Byron;
import static org.cardanofoundation.conversions.domain.EraType.Conway;
import static org.cardanofoundation.conversions.domain.EraType.Shelley;
import static org.cardanofoundation.conversions.domain.NetworkType.MAINNET;

import java.time.LocalDateTime;
import org.cardanofoundation.conversions.ClasspathConversionsFactory;
import org.cardanofoundation.conversions.domain.EraType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EraConversionsMainNetTest {
  private EraConversions eraConversions;

  @BeforeEach
  public void setup() {
    var converters = ClasspathConversionsFactory.createConverters(MAINNET);
    eraConversions = converters.era();
  }

  @Test
  void firstRealSlotShelley() {
    var absoluteSlot = eraConversions.firstRealSlot(Shelley);
    assertThat(absoluteSlot).isEqualTo(4492800L);
  }

  @Test
  void firstRealSlotBabbage() {
    var absoluteSlot = eraConversions.firstRealSlot(Babbage);
    assertThat(absoluteSlot).isEqualTo(72316896L);
  }

  @Test
  void firstTheoreticalSlotShelley() {
    var absoluteSlot = eraConversions.firstTheoreticalSlot(Shelley);
    assertThat(absoluteSlot).isEqualTo(4492800L);
  }

  @Test
  void firstTheoreticalSlotBabbage() {
    var absoluteSlot = eraConversions.firstTheoreticalSlot(Babbage);
    assertThat(absoluteSlot).isEqualTo(72316800L);
  }

  @Test
  void lastRealSlotBabbage() {
    // https://cardanoscan.io/block/10781330 - the last Babbage block on mainnet
    assertThat(eraConversions.lastRealSlot(Babbage)).contains(133660799L);
  }

  @Test
  void lastTheoreticalSlotBabbage() {
    assertThat(eraConversions.lastTheoreticalSlot(Babbage)).contains(133660799L);
  }

  @Test
  void lastRealSlotByron() {
    assertThat(eraConversions.lastRealSlot(Byron)).contains(4492799L);
  }

  @Test
  void lastTheoreticalSlotByron() {
    assertThat(eraConversions.lastTheoreticalSlot(Byron)).contains(4492799L);
  }

  @Test
  void lastTheoreticalSlotShelley() {
    var absoluteSlot = eraConversions.lastTheoreticalSlot(Shelley).orElseThrow();
    assertThat(absoluteSlot).isEqualTo(16588799L);
  }

  @Test
  void firstRealEraTimeShelley() {
    var time = eraConversions.firstRealEraTime(Shelley);
    assertThat(time).isEqualTo(LocalDateTime.of(2020, 7, 29, 21, 44, 51));
  }

  @Test
  void lastRealEraTimeShelley() {
    var time = eraConversions.lastRealEraTime(Shelley).orElseThrow();
    assertThat(time).isEqualTo(LocalDateTime.of(2020, 12, 16, 21, 43, 48));
  }

  @Test
  void firstRealEraTimeBabbage() {
    var time = eraConversions.firstRealEraTime(Babbage);
    assertThat(time).isEqualTo(LocalDateTime.of(2022, 9, 22, 21, 46, 27));
  }

  @Test
  void lastRealEraTimeBabbage() {
    assertThat(eraConversions.lastRealEraTime(Babbage))
        .contains(LocalDateTime.of(2024, 9, 1, 21, 44, 50));
  }

  // era, firstTheoretical, firstReal, lastTheoretical, lastReal (data: Koios mainnet)
  @ParameterizedTest
  @CsvSource({
    "Byron,   0,          0,          4492799,    4492799",
    "Shelley, 4492800,    4492800,    16588799,   16588737",
    "Allegra, 16588800,   16588800,   23068799,   23068793",
    "Mary,    23068800,   23068800,   39916799,   39916796",
    "Alonzo,  39916800,   39916975,   72316799,   72316796",
    "Babbage, 72316800,   72316896,   133660799,  133660799",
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
    assertThat(eraConversions.firstTheoreticalSlot(Conway)).isEqualTo(133_660_800L);
    assertThat(eraConversions.firstRealSlot(Conway)).isEqualTo(133_660_855L);
    assertThat(eraConversions.lastTheoreticalSlot(Conway)).isEmpty();
    assertThat(eraConversions.lastRealSlot(Conway)).isEmpty();
  }
}
