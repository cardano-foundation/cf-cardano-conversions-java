package org.cardanofoundation.conversions.converters;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.cardanofoundation.conversions.domain.NetworkType.PREVIEW;

import java.time.Duration;
import java.time.LocalDateTime;
import org.cardanofoundation.conversions.CardanoConverters;
import org.cardanofoundation.conversions.ClasspathConversionsFactory;
import org.cardanofoundation.conversions.ConversionRuntimeException;
import org.cardanofoundation.conversions.domain.EpochOffset;
import org.cardanofoundation.conversions.domain.EraHistoryItem;
import org.cardanofoundation.conversions.domain.EraType;
import org.cardanofoundation.conversions.domain.ProtocolVersion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Preview conversions checked against real chain data, so that an accidental change to the era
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
 * <p>All times are UTC. Preview never ran Byron, Shelley, Allegra or Mary: it launched directly in
 * Alonzo at epoch 0 (Koios {@code epoch_params} and Cardanoscan block 0 both show 6.0 Alonzo).
 */
class PreviewConversionsTest {

  /** Last block before and first block after every hard fork (and the first block of the chain). */
  static final String HARD_FORK_BOUNDARY_BLOCKS =
      """
      # height, epoch, slotInEpoch, absoluteSlot, utcTime, era, protocolVersion
            0,    0,     0,         0, 2022-10-25T00:00:00, Alonzo , VER_6_0
            1,    0,    20,        20, 2022-10-25T00:00:20, Alonzo , VER_6_0
        13011,    2, 86380,    259180, 2022-10-27T23:59:40, Alonzo , VER_6_0
        13012,    3,    15,    259215, 2022-10-28T00:00:15, Babbage, VER_7_0
        88855,   21, 86388,   1900788, 2022-11-15T23:59:48, Babbage, VER_7_0
        88856,   22,    93,   1900893, 2022-11-16T00:01:33, Babbage, VER_8_0
      2344008,  645, 86394,  55814394, 2024-07-31T23:59:54, Babbage, VER_8_0
      2344009,  646,    40,  55814440, 2024-08-01T00:00:40, Conway , VER_9_0
      2645980,  742, 86399,  64195199, 2024-11-05T23:59:59, Conway , VER_9_0
      2645981,  743,    15,  64195215, 2024-11-06T00:00:15, Conway , VER_10_0
      4261692, 1290, 86391, 111542391, 2026-05-07T23:59:51, Conway , VER_10_0
      4261693, 1291,     3, 111542403, 2026-05-08T00:00:03, Conway , VER_11_0
      """;

  /**
   * Epochs around every hard fork. {@code lastSlotTime} is the time of the epoch's last slot,
   * {@code nextEpochStartTime} the Koios {@code end_time}.
   */
  static final String HARD_FORK_EPOCHS =
      """
      # epoch, firstSlot, lastSlot, startTime, lastSlotTime, nextEpochStartTime
         0,         0,     86399, 2022-10-25T00:00:00, 2022-10-25T23:59:59, 2022-10-26T00:00:00
         1,     86400,    172799, 2022-10-26T00:00:00, 2022-10-26T23:59:59, 2022-10-27T00:00:00
         2,    172800,    259199, 2022-10-27T00:00:00, 2022-10-27T23:59:59, 2022-10-28T00:00:00
         3,    259200,    345599, 2022-10-28T00:00:00, 2022-10-28T23:59:59, 2022-10-29T00:00:00
        21,   1814400,   1900799, 2022-11-15T00:00:00, 2022-11-15T23:59:59, 2022-11-16T00:00:00
        22,   1900800,   1987199, 2022-11-16T00:00:00, 2022-11-16T23:59:59, 2022-11-17T00:00:00
       645,  55728000,  55814399, 2024-07-31T00:00:00, 2024-07-31T23:59:59, 2024-08-01T00:00:00
       646,  55814400,  55900799, 2024-08-01T00:00:00, 2024-08-01T23:59:59, 2024-08-02T00:00:00
       742,  64108800,  64195199, 2024-11-05T00:00:00, 2024-11-05T23:59:59, 2024-11-06T00:00:00
       743,  64195200,  64281599, 2024-11-06T00:00:00, 2024-11-06T23:59:59, 2024-11-07T00:00:00
      1290, 111456000, 111542399, 2026-05-07T00:00:00, 2026-05-07T23:59:59, 2026-05-08T00:00:00
      1291, 111542400, 111628799, 2026-05-08T00:00:00, 2026-05-08T23:59:59, 2026-05-09T00:00:00
      """;

  /** Finished eras: first/last theoretical slot (epoch arithmetic) and first/last real block. */
  static final String FINISHED_ERAS =
      """
      # era, firstTheoreticalSlot, firstTheoreticalTime, firstRealSlot, firstRealTime, lastTheoreticalSlot, lastTheoreticalTime, lastRealSlot, lastRealTime
      Alonzo,          0, 2022-10-25T00:00:00,         0, 2022-10-25T00:00:00,    259199, 2022-10-27T23:59:59,    259180, 2022-10-27T23:59:40
      Babbage,    259200, 2022-10-28T00:00:00,    259215, 2022-10-28T00:00:15,  55814399, 2024-07-31T23:59:59,  55814394, 2024-07-31T23:59:54
      """;

  private CardanoConverters converters;

  @BeforeEach
  void setup() {
    converters = ClasspathConversionsFactory.createConverters(PREVIEW);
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
  @CsvSource({"55814400, 2024-08-01T00:00:00, 55814440, 2024-08-01T00:00:40"})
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
          Alonzo,  VER_6_0, VER_6_0,  1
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

    // no Byron phase: the chain starts with the post-Byron era at slot 0, epoch 0
    assertThat(genesis.getStartTime()).isEqualTo(LocalDateTime.parse("2022-10-25T00:00:00"));
    assertThat(genesis.getShelleyStartTime()).isEqualTo(LocalDateTime.parse("2022-10-25T00:00:00"));
    assertThat(genesis.slotDuration(EraType.Shelley)).isEqualTo(Duration.ofSeconds(1));
    assertThat(genesis.slotsPerEpoch(EraType.Shelley)).isEqualTo(86_400L);
    assertThat(genesis.lastByronEpochNo()).isEqualTo(-1);
    assertThat(genesis.firstShelleyEpochNo()).isEqualTo(0);
    assertThat(genesis.lastByronSlot()).isEqualTo(-1L);
    assertThat(genesis.firstShelleySlot()).isEqualTo(0L);
  }

  @ParameterizedTest(name = "{0} never existed on preview")
  @CsvSource({"Byron", "Shelley", "Allegra", "Mary"})
  void erasPreviewNeverRan(EraType era) {
    var eras = converters.era();

    assertThatThrownBy(() -> eras.firstRealSlot(era))
        .isInstanceOf(ConversionRuntimeException.class);
    assertThatThrownBy(() -> eras.lastRealSlot(era)).isInstanceOf(ConversionRuntimeException.class);
    assertThat(converters.genesisConfig().getEraHistory().findFirstByEra(era)).isEmpty();
  }

  // ---------------------------------------------------------------- errors

  @Test
  void negativeSlotIsRejected() {
    assertThatThrownBy(() -> converters.slot().slotToEpoch(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void timeBeforeChainStartIsRejected() {
    var beforeStart = LocalDateTime.parse("2022-10-24T23:59:59");

    assertThatThrownBy(() -> converters.time().toSlot(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> converters.time().utcTimeToEpochNo(beforeStart))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
