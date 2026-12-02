package org.cardanofoundation.conversions.converters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.cardanofoundation.conversions.domain.NetworkType.MAINNET;

import java.time.Duration;
import java.time.LocalDateTime;
import org.cardanofoundation.conversions.CardanoConverters;
import org.cardanofoundation.conversions.ClasspathConversionsFactory;
import org.cardanofoundation.conversions.domain.EpochOffset;
import org.cardanofoundation.conversions.domain.EraHistoryItem;
import org.cardanofoundation.conversions.domain.EraType;
import org.cardanofoundation.conversions.domain.ProtocolVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Mainnet conversions checked against real chain data, so that an accidental change to the era
 * tables or the conversion arithmetic is caught.
 *
 * <p>Data sources, cross-checked against each other (2026-11-30):
 *
 * <ul>
 *   <li>Koios ({@code epoch_params}, {@code epoch_info}, {@code blocks}): block heights, epochs,
 *       slots, block times, epoch start/end times and protocol versions.
 *   <li>Cardanoscan block pages: epoch, absolute slot, protocol version and era of every block in
 *       {@link #HARD_FORK_BOUNDARY_BLOCKS} matched Koios.
 * </ul>
 *
 * <p>All times are UTC.
 */
class MainNetConversionsTest {

  /** Last block before and first block after every hard fork (and the first block of the chain). */
  static final String HARD_FORK_BOUNDARY_BLOCKS =
      """
      # height, epoch, slotInEpoch, absoluteSlot, utcTime, era, protocolVersion
              1,   0,      0,         0, 2017-09-23T21:44:51, Byron  , VER_0_0
        3799517, 175,  21599,   3801599, 2020-02-20T21:44:31, Byron  , VER_0_0
        3799518, 176,      0,   3801600, 2020-02-20T21:44:51, Byron  , VER_1_0
        4490510, 207,  21599,   4492799, 2020-07-29T21:44:31, Byron  , VER_1_0
        4490511, 208,      0,   4492800, 2020-07-29T21:44:51, Shelley, VER_2_0
        5086523, 235, 431937,  16588737, 2020-12-16T21:43:48, Shelley, VER_2_0
        5086524, 236,      0,  16588800, 2020-12-16T21:44:51, Allegra, VER_3_0
        5406746, 250, 431993,  23068793, 2021-03-01T21:44:44, Allegra, VER_3_0
        5406747, 251,      0,  23068800, 2021-03-01T21:44:51, Mary   , VER_4_0
        6236059, 289, 431996,  39916796, 2021-09-12T21:44:47, Mary   , VER_4_0
        6236060, 290,    175,  39916975, 2021-09-12T21:47:46, Alonzo , VER_5_0
        6405205, 297, 431992,  43372792, 2021-10-22T21:44:43, Alonzo , VER_5_0
        6405206, 298,    172,  43372972, 2021-10-22T21:47:43, Alonzo , VER_6_0
        7791698, 364, 431996,  72316796, 2022-09-22T21:44:47, Alonzo , VER_6_0
        7791699, 365,     96,  72316896, 2022-09-22T21:46:27, Babbage, VER_7_0
        8400207, 393, 431999,  84844799, 2023-02-14T21:44:50, Babbage, VER_7_0
        8400208, 394,     85,  84844885, 2023-02-14T21:46:16, Babbage, VER_8_0
       10781330, 506, 431999, 133660799, 2024-09-01T21:44:50, Babbage, VER_8_0
       10781331, 507,     55, 133660855, 2024-09-01T21:45:46, Conway , VER_9_0
       11416645, 536, 431947, 146620747, 2025-01-29T21:43:58, Conway , VER_9_0
       11416646, 537,      9, 146620809, 2025-01-29T21:45:00, Conway , VER_10_0
       13695758, 643, 431927, 192844727, 2026-07-18T21:43:38, Conway , VER_10_0
       13695759, 644,    502, 192845302, 2026-07-18T21:53:13, Conway , VER_11_0
      """;

  /**
   * Epochs around every hard fork. {@code lastSlotTime} is the time of the epoch's last slot,
   * {@code nextEpochStartTime} the Koios {@code end_time}.
   */
  static final String HARD_FORK_EPOCHS =
      """
      # epoch, firstSlot, lastSlot, startTime, lastSlotTime, nextEpochStartTime
        0,         0,     21599, 2017-09-23T21:44:51, 2017-09-28T21:44:31, 2017-09-28T21:44:51
        1,     21600,     43199, 2017-09-28T21:44:51, 2017-10-03T21:44:31, 2017-10-03T21:44:51
      175,   3780000,   3801599, 2020-02-15T21:44:51, 2020-02-20T21:44:31, 2020-02-20T21:44:51
      176,   3801600,   3823199, 2020-02-20T21:44:51, 2020-02-25T21:44:31, 2020-02-25T21:44:51
      207,   4471200,   4492799, 2020-07-24T21:44:51, 2020-07-29T21:44:31, 2020-07-29T21:44:51
      208,   4492800,   4924799, 2020-07-29T21:44:51, 2020-08-03T21:44:50, 2020-08-03T21:44:51
      235,  16156800,  16588799, 2020-12-11T21:44:51, 2020-12-16T21:44:50, 2020-12-16T21:44:51
      236,  16588800,  17020799, 2020-12-16T21:44:51, 2020-12-21T21:44:50, 2020-12-21T21:44:51
      250,  22636800,  23068799, 2021-02-24T21:44:51, 2021-03-01T21:44:50, 2021-03-01T21:44:51
      251,  23068800,  23500799, 2021-03-01T21:44:51, 2021-03-06T21:44:50, 2021-03-06T21:44:51
      289,  39484800,  39916799, 2021-09-07T21:44:51, 2021-09-12T21:44:50, 2021-09-12T21:44:51
      290,  39916800,  40348799, 2021-09-12T21:44:51, 2021-09-17T21:44:50, 2021-09-17T21:44:51
      297,  42940800,  43372799, 2021-10-17T21:44:51, 2021-10-22T21:44:50, 2021-10-22T21:44:51
      298,  43372800,  43804799, 2021-10-22T21:44:51, 2021-10-27T21:44:50, 2021-10-27T21:44:51
      364,  71884800,  72316799, 2022-09-17T21:44:51, 2022-09-22T21:44:50, 2022-09-22T21:44:51
      365,  72316800,  72748799, 2022-09-22T21:44:51, 2022-09-27T21:44:50, 2022-09-27T21:44:51
      393,  84412800,  84844799, 2023-02-09T21:44:51, 2023-02-14T21:44:50, 2023-02-14T21:44:51
      394,  84844800,  85276799, 2023-02-14T21:44:51, 2023-02-19T21:44:50, 2023-02-19T21:44:51
      506, 133228800, 133660799, 2024-08-27T21:44:51, 2024-09-01T21:44:50, 2024-09-01T21:44:51
      507, 133660800, 134092799, 2024-09-01T21:44:51, 2024-09-06T21:44:50, 2024-09-06T21:44:51
      536, 146188800, 146620799, 2025-01-24T21:44:51, 2025-01-29T21:44:50, 2025-01-29T21:44:51
      537, 146620800, 147052799, 2025-01-29T21:44:51, 2025-02-03T21:44:50, 2025-02-03T21:44:51
      643, 192412800, 192844799, 2026-07-13T21:44:51, 2026-07-18T21:44:50, 2026-07-18T21:44:51
      644, 192844800, 193276799, 2026-07-18T21:44:51, 2026-07-23T21:44:50, 2026-07-23T21:44:51
      """;

  /** Finished eras: first/last theoretical slot (epoch arithmetic) and first/last real block. */
  static final String FINISHED_ERAS =
      """
      # era, firstTheoreticalSlot, firstTheoreticalTime, firstRealSlot, firstRealTime, lastTheoreticalSlot, lastTheoreticalTime, lastRealSlot, lastRealTime
      Byron,           0, 2017-09-23T21:44:51,         0, 2017-09-23T21:44:51,   4492799, 2020-07-29T21:44:31,   4492799, 2020-07-29T21:44:31
      Shelley,   4492800, 2020-07-29T21:44:51,   4492800, 2020-07-29T21:44:51,  16588799, 2020-12-16T21:44:50,  16588737, 2020-12-16T21:43:48
      Allegra,  16588800, 2020-12-16T21:44:51,  16588800, 2020-12-16T21:44:51,  23068799, 2021-03-01T21:44:50,  23068793, 2021-03-01T21:44:44
      Mary,     23068800, 2021-03-01T21:44:51,  23068800, 2021-03-01T21:44:51,  39916799, 2021-09-12T21:44:50,  39916796, 2021-09-12T21:44:47
      Alonzo,   39916800, 2021-09-12T21:44:51,  39916975, 2021-09-12T21:47:46,  72316799, 2022-09-22T21:44:50,  72316796, 2022-09-22T21:44:47
      Babbage,  72316800, 2022-09-22T21:44:51,  72316896, 2022-09-22T21:46:27, 133660799, 2024-09-01T21:44:50, 133660799, 2024-09-01T21:44:50
      """;

  private CardanoConverters converters;

  @BeforeEach
  void setup() {
    converters = ClasspathConversionsFactory.createConverters(MAINNET);
  }

  // ---------------------------------------------------------------- real blocks

  @ParameterizedTest(name = "block {0}: slot {3} -> {4}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void slotToTime(
      long height, int epoch, long slotInEpoch, long absoluteSlot, LocalDateTime utcTime) {
    assertThat(converters.slot().slotToTime(absoluteSlot)).isEqualTo(utcTime);
  }

  @ParameterizedTest(name = "block {0}: {4} -> slot {3}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void toSlot(long height, int epoch, long slotInEpoch, long absoluteSlot, LocalDateTime utcTime) {
    assertThat(converters.time().toSlot(utcTime)).isEqualTo(absoluteSlot);
  }

  @ParameterizedTest(name = "block {0}: slot {3} -> epoch {1}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void slotToEpoch(long height, int epoch, long slotInEpoch, long absoluteSlot) {
    assertThat(converters.slot().slotToEpoch(absoluteSlot)).isEqualTo(epoch);
  }

  @ParameterizedTest(name = "block {0}: {4} -> epoch {1}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void utcTimeToEpochNo(
      long height, int epoch, long slotInEpoch, long absoluteSlot, LocalDateTime utcTime) {
    assertThat(converters.time().utcTimeToEpochNo(utcTime)).isEqualTo(epoch);
  }

  @ParameterizedTest(name = "block {0}: epoch {1} start + {2} = slot {3}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void epochStartPlusSlotInEpochIsAbsoluteSlot(
      long height, int epoch, long slotInEpoch, long absoluteSlot) {
    assertThat(converters.epoch().beginningOfEpochToAbsoluteSlot(epoch) + slotInEpoch)
        .isEqualTo(absoluteSlot);
  }

  @ParameterizedTest(name = "block {0}: {5} blockTime(slot {3}) -> {4}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void blockTime(
      long height,
      int epoch,
      long slotInEpoch,
      long absoluteSlot,
      LocalDateTime utcTime,
      EraType era) {
    assertThat(converters.genesisConfig().blockTime(era, absoluteSlot)).isEqualTo(utcTime);
  }

  @ParameterizedTest(name = "block {0}: epoch {1} is {5} {6}")
  @CsvSource(textBlock = HARD_FORK_BOUNDARY_BLOCKS)
  void eraHistoryItemOfBlock(
      long height,
      int epoch,
      long slotInEpoch,
      long absoluteSlot,
      LocalDateTime utcTime,
      EraType era,
      ProtocolVersion protocolVersion) {
    var item =
        converters.genesisConfig().getEraHistory().all().stream()
            .filter(
                i -> i.startEpochNo() <= epoch && i.endEpochNo().orElse(Integer.MAX_VALUE) >= epoch)
            .findFirst()
            .orElseThrow();

    assertThat(item.era().eraType()).isEqualTo(era);
    assertThat(item.protocolVersion()).isEqualTo(protocolVersion);
    assertThat(absoluteSlot)
        .isBetween(item.firstRealSlotNo(), item.lastRealSlotNo().orElse(Long.MAX_VALUE));
  }

  // ---------------------------------------------------------------- epochs

  @ParameterizedTest(name = "epoch {0}: slots {1}..{2}")
  @CsvSource(textBlock = HARD_FORK_EPOCHS)
  void epochToAbsoluteSlot(int epoch, long firstSlot, long lastSlot) {
    var epochs = converters.epoch();

    assertThat(epochs.beginningOfEpochToAbsoluteSlot(epoch)).isEqualTo(firstSlot);
    assertThat(epochs.endingOfEpochToAbsoluteSlot(epoch)).isEqualTo(lastSlot);
    assertThat(epochs.epochToAbsoluteSlot(epoch, EpochOffset.START)).isEqualTo(firstSlot);
    assertThat(epochs.epochToAbsoluteSlot(epoch, EpochOffset.END)).isEqualTo(lastSlot);
  }

  @ParameterizedTest(name = "epoch {0}: {3}..{4}")
  @CsvSource(textBlock = HARD_FORK_EPOCHS)
  void epochToUTCTime(
      int epoch,
      long firstSlot,
      long lastSlot,
      LocalDateTime startTime,
      LocalDateTime lastSlotTime) {
    var epochs = converters.epoch();

    assertThat(epochs.beginningOfEpochToUTCTime(epoch)).isEqualTo(startTime);
    assertThat(epochs.endingOfEpochToUTCTime(epoch)).isEqualTo(lastSlotTime);
    assertThat(epochs.epochToUTCTime(epoch, EpochOffset.START)).isEqualTo(startTime);
    assertThat(epochs.epochToUTCTime(epoch, EpochOffset.END)).isEqualTo(lastSlotTime);
  }

  @ParameterizedTest(name = "epoch {0}: first and last slot belong to it")
  @CsvSource(textBlock = HARD_FORK_EPOCHS)
  void slotsAtEpochEdges(
      int epoch,
      long firstSlot,
      long lastSlot,
      LocalDateTime startTime,
      LocalDateTime lastSlotTime) {
    var slots = converters.slot();

    assertThat(slots.slotToEpoch(firstSlot)).isEqualTo(epoch);
    assertThat(slots.slotToEpoch(lastSlot)).isEqualTo(epoch);
    assertThat(slots.slotToEpoch(lastSlot + 1)).isEqualTo(epoch + 1);
    assertThat(slots.slotToTime(firstSlot)).isEqualTo(startTime);
    assertThat(slots.slotToTime(lastSlot)).isEqualTo(lastSlotTime);
  }

  @ParameterizedTest(name = "epoch {0}: first and last second belong to it")
  @CsvSource(textBlock = HARD_FORK_EPOCHS)
  void timesAtEpochEdges(
      int epoch,
      long firstSlot,
      long lastSlot,
      LocalDateTime startTime,
      LocalDateTime lastSlotTime,
      LocalDateTime nextEpochStartTime) {
    var time = converters.time();

    assertThat(time.utcTimeToEpochNo(startTime)).isEqualTo(epoch);
    assertThat(time.utcTimeToEpochNo(nextEpochStartTime.minusSeconds(1))).isEqualTo(epoch);
    assertThat(time.utcTimeToEpochNo(nextEpochStartTime)).isEqualTo(epoch + 1);
    assertThat(time.toSlot(startTime)).isEqualTo(firstSlot);
    assertThat(time.toSlot(lastSlotTime)).isEqualTo(lastSlot);
    assertThat(time.toSlot(nextEpochStartTime.minusSeconds(1))).isEqualTo(lastSlot);
    assertThat(time.toSlot(nextEpochStartTime)).isEqualTo(lastSlot + 1);
  }

  // ---------------------------------------------------------------- eras

  @ParameterizedTest(name = "{0}: {1}..{5}, real {3}..{7}")
  @CsvSource(textBlock = FINISHED_ERAS)
  void finishedEra(
      EraType era,
      long firstTheoreticalSlot,
      LocalDateTime firstTheoreticalTime,
      long firstRealSlot,
      LocalDateTime firstRealTime,
      long lastTheoreticalSlot,
      LocalDateTime lastTheoreticalTime,
      long lastRealSlot,
      LocalDateTime lastRealTime) {
    var eras = converters.era();

    assertThat(eras.firstTheoreticalSlot(era)).isEqualTo(firstTheoreticalSlot);
    assertThat(eras.firstTheoreticalEraTime(era)).isEqualTo(firstTheoreticalTime);
    assertThat(eras.firstRealSlot(era)).isEqualTo(firstRealSlot);
    assertThat(eras.firstRealEraTime(era)).isEqualTo(firstRealTime);
    assertThat(eras.lastTheoreticalSlot(era)).contains(lastTheoreticalSlot);
    assertThat(eras.lastTheoreticalEraTime(era)).contains(lastTheoreticalTime);
    assertThat(eras.lastRealSlot(era)).contains(lastRealSlot);
    assertThat(eras.lastRealEraTime(era)).contains(lastRealTime);
  }

  @ParameterizedTest(name = "Conway is running")
  @CsvSource({"133660800, 2024-09-01T21:44:51, 133660855, 2024-09-01T21:45:46"})
  void runningEraConway(
      long firstTheoreticalSlot,
      LocalDateTime firstTheoreticalTime,
      long firstRealSlot,
      LocalDateTime firstRealTime) {
    var eras = converters.era();

    assertThat(eras.firstTheoreticalSlot(EraType.Conway)).isEqualTo(firstTheoreticalSlot);
    assertThat(eras.firstTheoreticalEraTime(EraType.Conway)).isEqualTo(firstTheoreticalTime);
    assertThat(eras.firstRealSlot(EraType.Conway)).isEqualTo(firstRealSlot);
    assertThat(eras.firstRealEraTime(EraType.Conway)).isEqualTo(firstRealTime);
    assertThat(eras.lastTheoreticalSlot(EraType.Conway)).isEmpty();
    assertThat(eras.lastTheoreticalEraTime(EraType.Conway)).isEmpty();
    assertThat(eras.lastRealSlot(EraType.Conway)).isEmpty();
    assertThat(eras.lastRealEraTime(EraType.Conway)).isEmpty();
  }

  @ParameterizedTest(name = "{0}: {1}..{2} in {3} item(s)")
  @CsvSource(
      textBlock =
          """
          # era, firstItemProtocolVersion, lastItemProtocolVersion, historyItems
          Byron,   VER_0_0, VER_1_0,  2
          Shelley, VER_2_0, VER_2_0,  1
          Allegra, VER_3_0, VER_3_0,  1
          Mary,    VER_4_0, VER_4_0,  1
          Alonzo,  VER_5_0, VER_6_0,  2
          Babbage, VER_7_0, VER_8_0,  2
          Conway,  VER_9_0, VER_11_0, 3
          """)
  void eraHistoryLookupsByEra(
      EraType era, ProtocolVersion first, ProtocolVersion last, int historyItems) {
    var history = converters.genesisConfig().getEraHistory();

    assertThat(history.findFirstByEra(era).map(EraHistoryItem::protocolVersion)).contains(first);
    assertThat(history.findLastByEra(era).map(EraHistoryItem::protocolVersion)).contains(last);
    assertThat(history.all()).filteredOn(i -> i.era().eraType() == era).hasSize(historyItems);
  }

  // ---------------------------------------------------------------- genesis

  @Test
  void genesisConstants() {
    var genesis = converters.genesisConfig();

    assertThat(genesis.getStartTime()).isEqualTo(LocalDateTime.parse("2017-09-23T21:44:51"));
    assertThat(genesis.getShelleyStartTime()).isEqualTo(LocalDateTime.parse("2020-07-29T21:44:51"));
    assertThat(genesis.slotDuration(EraType.Byron)).isEqualTo(Duration.ofSeconds(20));
    assertThat(genesis.slotDuration(EraType.Shelley)).isEqualTo(Duration.ofSeconds(1));
    assertThat(genesis.slotsPerEpoch(EraType.Byron)).isEqualTo(21_600L);
    assertThat(genesis.slotsPerEpoch(EraType.Shelley)).isEqualTo(432_000L);
    assertThat(genesis.lastByronEpochNo()).isEqualTo(207);
    assertThat(genesis.firstShelleyEpochNo()).isEqualTo(208);
    assertThat(genesis.lastByronSlot()).isEqualTo(4492799L);
    assertThat(genesis.firstShelleySlot()).isEqualTo(4492800L);
  }

  // ---------------------------------------------------------------- errors

  @Test
  void negativeSlotIsRejected() {
    assertThatThrownBy(() -> converters.slot().slotToEpoch(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void timeBeforeChainStartIsRejected() {
    var beforeStart = LocalDateTime.parse("2017-09-23T21:44:50");

    assertThatThrownBy(() -> converters.time().toSlot(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> converters.time().utcTimeToEpochNo(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
