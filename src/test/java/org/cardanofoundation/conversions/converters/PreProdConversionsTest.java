package org.cardanofoundation.conversions.converters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.cardanofoundation.conversions.domain.NetworkType.PREPROD;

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
 * Preprod conversions checked against real chain data, so that an accidental change to the era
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
 * <p>All times are UTC. Byron's protocol version (1.0) is the value from the table itself: neither
 * source shows a version for Byron blocks.
 */
class PreProdConversionsTest {

  /** Last block before and first block after every hard fork (and the first block of the chain). */
  static final String HARD_FORK_BOUNDARY_BLOCKS =
      """
      # height, epoch, slotInEpoch, absoluteSlot, utcTime, era, protocolVersion
              1,   0,      2,         2, 2022-06-01T00:00:40, Byron  , VER_1_0
             45,   3,  19442,     84242, 2022-06-20T12:00:40, Byron  , VER_1_0
             46,   4,      0,     86400, 2022-06-21T00:00:00, Shelley, VER_2_0
          21644,   4, 431960,    518360, 2022-06-25T23:59:20, Shelley, VER_2_0
          21645,   5,      0,    518400, 2022-06-26T00:00:00, Allegra, VER_3_0
          43242,   5, 431940,    950340, 2022-06-30T23:59:00, Allegra, VER_3_0
          43243,   6,     10,    950410, 2022-07-01T00:00:10, Mary   , VER_4_0
          64902,   6, 431948,   1382348, 2022-07-05T23:59:08, Mary   , VER_4_0
          64903,   7,     22,   1382422, 2022-07-06T00:00:22, Alonzo , VER_5_0
         108032,   8, 431992,   2246392, 2022-07-15T23:59:52, Alonzo , VER_5_0
         108033,   9,     40,   2246440, 2022-07-16T00:00:40, Alonzo , VER_6_0
         172497,  11, 431990,   3542390, 2022-07-30T23:59:50, Alonzo , VER_6_0
         172498,  12,     24,   3542424, 2022-07-31T00:00:24, Babbage, VER_7_0
         172630,  12, 388895,   3931295, 2022-08-04T12:01:35, Babbage, VER_7_0
         172631,  13,      9,   3974409, 2022-08-05T00:00:09, Babbage, VER_7_0
         616079,  50, 431997,  20390397, 2023-02-10T23:59:57, Babbage, VER_7_0
         616080,  51,      4,  20390404, 2023-02-11T00:00:04, Babbage, VER_8_0
        2620289, 162, 431972,  68774372, 2024-08-23T23:59:32, Babbage, VER_8_0
        2620290, 163,     13,  68774413, 2024-08-24T00:00:13, Conway , VER_9_0
        2912263, 180, 431973,  76550373, 2024-11-21T23:59:33, Conway , VER_9_0
        2912264, 181,     43,  76550443, 2024-11-22T00:00:43, Conway , VER_10_0
        4805012, 293, 431997, 125366397, 2026-06-09T23:59:57, Conway , VER_10_0
        4805013, 294,      9, 125366409, 2026-06-10T00:00:09, Conway , VER_11_0
      """;

  /**
   * Epochs around every hard fork. {@code lastSlotTime} is the time of the epoch's last slot,
   * {@code nextEpochStartTime} the Koios {@code end_time}.
   *
   * <p>Byron epochs 2 and 3 are deliberately absent: Koios {@code epoch_info} reports their start
   * as the time of their first block (slots 21,601 and 43,202), not the epoch start.
   */
  static final String HARD_FORK_EPOCHS =
      """
      # epoch, firstSlot, lastSlot, startTime, lastSlotTime, nextEpochStartTime
        0,         0,     21599, 2022-06-01T00:00:00, 2022-06-05T23:59:40, 2022-06-06T00:00:00
        1,     21600,     43199, 2022-06-06T00:00:00, 2022-06-10T23:59:40, 2022-06-11T00:00:00
        4,     86400,    518399, 2022-06-21T00:00:00, 2022-06-25T23:59:59, 2022-06-26T00:00:00
        5,    518400,    950399, 2022-06-26T00:00:00, 2022-06-30T23:59:59, 2022-07-01T00:00:00
        6,    950400,   1382399, 2022-07-01T00:00:00, 2022-07-05T23:59:59, 2022-07-06T00:00:00
        7,   1382400,   1814399, 2022-07-06T00:00:00, 2022-07-10T23:59:59, 2022-07-11T00:00:00
        8,   1814400,   2246399, 2022-07-11T00:00:00, 2022-07-15T23:59:59, 2022-07-16T00:00:00
        9,   2246400,   2678399, 2022-07-16T00:00:00, 2022-07-20T23:59:59, 2022-07-21T00:00:00
       11,   3110400,   3542399, 2022-07-26T00:00:00, 2022-07-30T23:59:59, 2022-07-31T00:00:00
       12,   3542400,   3974399, 2022-07-31T00:00:00, 2022-08-04T23:59:59, 2022-08-05T00:00:00
       13,   3974400,   4406399, 2022-08-05T00:00:00, 2022-08-09T23:59:59, 2022-08-10T00:00:00
       50,  19958400,  20390399, 2023-02-06T00:00:00, 2023-02-10T23:59:59, 2023-02-11T00:00:00
       51,  20390400,  20822399, 2023-02-11T00:00:00, 2023-02-15T23:59:59, 2023-02-16T00:00:00
      162,  68342400,  68774399, 2024-08-19T00:00:00, 2024-08-23T23:59:59, 2024-08-24T00:00:00
      163,  68774400,  69206399, 2024-08-24T00:00:00, 2024-08-28T23:59:59, 2024-08-29T00:00:00
      180,  76118400,  76550399, 2024-11-17T00:00:00, 2024-11-21T23:59:59, 2024-11-22T00:00:00
      181,  76550400,  76982399, 2024-11-22T00:00:00, 2024-11-26T23:59:59, 2024-11-27T00:00:00
      293, 124934400, 125366399, 2026-06-05T00:00:00, 2026-06-09T23:59:59, 2026-06-10T00:00:00
      294, 125366400, 125798399, 2026-06-10T00:00:00, 2026-06-14T23:59:59, 2026-06-15T00:00:00
      """;

  /** Finished eras: first/last theoretical slot (epoch arithmetic) and first/last real block. */
  static final String FINISHED_ERAS =
      """
      # era, firstTheoreticalSlot, firstTheoreticalTime, firstRealSlot, firstRealTime, lastTheoreticalSlot, lastTheoreticalTime, lastRealSlot, lastRealTime
      Byron,           0, 2022-06-01T00:00:00,         2, 2022-06-01T00:00:40,     86399, 2022-06-20T23:59:40,     84242, 2022-06-20T12:00:40
      Shelley,     86400, 2022-06-21T00:00:00,     86400, 2022-06-21T00:00:00,    518399, 2022-06-25T23:59:59,    518360, 2022-06-25T23:59:20
      Allegra,    518400, 2022-06-26T00:00:00,    518400, 2022-06-26T00:00:00,    950399, 2022-06-30T23:59:59,    950340, 2022-06-30T23:59:00
      Mary,       950400, 2022-07-01T00:00:00,    950410, 2022-07-01T00:00:10,   1382399, 2022-07-05T23:59:59,   1382348, 2022-07-05T23:59:08
      Alonzo,    1382400, 2022-07-06T00:00:00,   1382422, 2022-07-06T00:00:22,   3542399, 2022-07-30T23:59:59,   3542390, 2022-07-30T23:59:50
      Babbage,   3542400, 2022-07-31T00:00:00,   3542424, 2022-07-31T00:00:24,  68774399, 2024-08-23T23:59:59,  68774372, 2024-08-23T23:59:32
      """;

  private CardanoConverters converters;

  @BeforeEach
  void setup() {
    converters = ClasspathConversionsFactory.createConverters(PREPROD);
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
  @CsvSource({"68774400, 2024-08-24T00:00:00, 68774413, 2024-08-24T00:00:13"})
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
          Byron,   VER_1_0, VER_1_0,  1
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

    assertThat(genesis.getStartTime()).isEqualTo(LocalDateTime.parse("2022-06-01T00:00:00"));
    assertThat(genesis.getShelleyStartTime()).isEqualTo(LocalDateTime.parse("2022-06-21T00:00:00"));
    assertThat(genesis.slotDuration(EraType.Byron)).isEqualTo(Duration.ofSeconds(20));
    assertThat(genesis.slotDuration(EraType.Shelley)).isEqualTo(Duration.ofSeconds(1));
    assertThat(genesis.slotsPerEpoch(EraType.Byron)).isEqualTo(21_600L);
    assertThat(genesis.slotsPerEpoch(EraType.Shelley)).isEqualTo(432_000L);
    assertThat(genesis.lastByronEpochNo()).isEqualTo(3);
    assertThat(genesis.firstShelleyEpochNo()).isEqualTo(4);
    assertThat(genesis.lastByronSlot()).isEqualTo(86399L);
    assertThat(genesis.firstShelleySlot()).isEqualTo(86400L);
  }

  // ---------------------------------------------------------------- errors

  @Test
  void negativeSlotIsRejected() {
    assertThatThrownBy(() -> converters.slot().slotToEpoch(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void timeBeforeChainStartIsRejected() {
    var beforeStart = LocalDateTime.parse("2022-05-31T23:59:59");

    assertThatThrownBy(() -> converters.time().toSlot(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> converters.time().utcTimeToEpochNo(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
