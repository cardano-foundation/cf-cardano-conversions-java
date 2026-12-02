package org.cardanofoundation.conversions;

import static org.cardanofoundation.conversions.domain.Consensus.*;
import static org.cardanofoundation.conversions.domain.EraType.Byron;
import static org.cardanofoundation.conversions.domain.EraType.Shelley;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.Praos;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.TPraos;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.*;

import java.util.List;
import java.util.Optional;
import org.cardanofoundation.conversions.domain.*;

/**
 * Mainnet hard fork history.
 *
 * <p>Epochs at which protocol versions change come from Koios {@code epoch_params}. Real slots are
 * the first / last blocks minted in a given range of epochs (Koios {@code blocks}). Theoretical
 * slots: Byron epoch = 21_600 slots, post Byron epoch = 432_000 slots starting at slot 4_492_800
 * (epoch 208).
 */
public class MainNetEraHistoryFactory {

  public static List<EraHistoryItem> eraHistoryItems(GenesisPaths genesisPaths) {
    return List.of(
        new EraHistoryItem(
            Phase.Byron,
            new Era(Byron, Optional.of(genesisPaths.byronLink())),
            0L, // https://cardanoscan.io/block/1
            Optional.of(3_801_599L), // https://cardanoscan.io/block/3799517
            0L,
            Optional.of(3_801_600L - 1L),
            0,
            Optional.of(175),
            VER_0_0,
            Optional.empty(),
            Ouroboros_Classic,
            false),
        new EraHistoryItem(
            Phase.Byron,
            new Era(Byron, Optional.of(genesisPaths.byronLink())),
            3_801_600L, // https://cardanoscan.io/block/3799518
            Optional.of(4_492_799L), // https://cardanoscan.io/block/4490510
            3_801_600L,
            Optional.of(4_492_800L - 1L),
            176,
            Optional.of(207),
            VER_1_0,
            Optional.empty(),
            Ouroboros_BFT,
            false),
        new EraHistoryItem(
            Phase.Shelley,
            new Era(Shelley, Optional.of(genesisPaths.shelleyLink())),
            4_492_800L, // https://cardanoscan.io/block/4490511
            Optional.of(16_588_737L), // https://cardanoscan.io/block/5086523
            4_492_800L,
            Optional.of(16_588_800L - 1L),
            208,
            Optional.of(235),
            VER_2_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Allegra),
            16_588_800L, // https://cardanoscan.io/block/5086524
            Optional.of(23_068_793L), // https://cardanoscan.io/block/5406746
            16_588_800L,
            Optional.of(23_068_800L - 1L),
            236,
            Optional.of(250),
            VER_3_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Mary),
            23_068_800L, // https://cardanoscan.io/block/5406747
            Optional.of(39_916_796L), // https://cardanoscan.io/block/6236059
            23_068_800L,
            Optional.of(39_916_800L - 1L),
            251,
            Optional.of(289),
            VER_4_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Alonzo),
            39_916_975L, // https://cardanoscan.io/block/6236060
            Optional.of(43_372_792L), // https://cardanoscan.io/block/6405205
            39_916_800L,
            Optional.of(43_372_800L - 1L),
            290,
            Optional.of(297),
            VER_5_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Alonzo),
            43_372_972L, // https://cardanoscan.io/block/6405206
            Optional.of(72_316_796L), // https://cardanoscan.io/block/7791698
            43_372_800L,
            Optional.of(72_316_800L - 1L),
            298,
            Optional.of(364),
            VER_6_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            72_316_896L, // https://cardanoscan.io/block/7791699
            Optional.of(84_844_799L), // https://cardanoscan.io/block/8400207
            72_316_800L,
            Optional.of(84_844_800L - 1L),
            365,
            Optional.of(393),
            VER_7_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            84_844_885L, // https://cardanoscan.io/block/8400208
            Optional.of(133_660_799L), // https://cardanoscan.io/block/10781330
            84_844_800L,
            Optional.of(133_660_800L - 1L),
            394,
            Optional.of(506),
            VER_8_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            133_660_855L, // https://cardanoscan.io/block/10781331
            Optional.of(146_620_747L), // https://cardanoscan.io/block/11416645
            133_660_800L,
            Optional.of(146_620_800L - 1L),
            507,
            Optional.of(536),
            VER_9_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            146_620_809L, // https://cardanoscan.io/block/11416646
            Optional.of(192_844_727L), // https://cardanoscan.io/block/13695758
            146_620_800L,
            Optional.of(192_844_800L - 1L),
            537,
            Optional.of(643),
            VER_10_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            192_845_302L, // https://cardanoscan.io/block/13695759
            Optional.empty(), // current era, end unknown
            192_844_800L,
            Optional.empty(),
            644,
            Optional.empty(),
            VER_11_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            true));
  }
}
