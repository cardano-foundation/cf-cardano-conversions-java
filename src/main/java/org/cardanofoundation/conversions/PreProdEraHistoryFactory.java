package org.cardanofoundation.conversions;

import static org.cardanofoundation.conversions.domain.Consensus.Ouroboros_BFT;
import static org.cardanofoundation.conversions.domain.Consensus.Ouroboros_Praos;
import static org.cardanofoundation.conversions.domain.EraType.Byron;
import static org.cardanofoundation.conversions.domain.EraType.Shelley;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.Praos;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.TPraos;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.*;

import java.util.List;
import java.util.Optional;
import org.cardanofoundation.conversions.domain.*;

/**
 * Pre-prod hard fork history.
 *
 * <p>Epochs at which protocol versions change come from Koios {@code epoch_params}. Real slots are
 * the first / last blocks minted in a given range of epochs (Koios {@code blocks}). Theoretical
 * slots: Byron epoch = 21_600 slots, post Byron epoch = 432_000 slots starting at slot 86_400
 * (epoch 4).
 */
public class PreProdEraHistoryFactory {

  public static List<EraHistoryItem> eraHistoryItems(GenesisPaths genesisPaths) {
    return List.of(
        new EraHistoryItem(
            Phase.Byron,
            new Era(Byron, Optional.of(genesisPaths.byronLink())),
            2L, // https://preprod.cardanoscan.io/block/1 (epoch boundary block sits at slot 0)
            Optional.of(84_242L), // https://preprod.cardanoscan.io/block/45
            0L,
            Optional.of(86_400L - 1L),
            0,
            Optional.of(3),
            VER_1_0,
            Optional.empty(),
            Ouroboros_BFT,
            false),
        new EraHistoryItem(
            Phase.Shelley,
            new Era(Shelley, Optional.of(genesisPaths.shelleyLink())),
            86_400L, // https://preprod.cardanoscan.io/block/46
            Optional.of(518_360L), // https://preprod.cardanoscan.io/block/21644
            86_400L,
            Optional.of(518_400L - 1L),
            4,
            Optional.of(4),
            VER_2_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Allegra),
            518_400L, // https://preprod.cardanoscan.io/block/21645
            Optional.of(950_340L), // https://preprod.cardanoscan.io/block/43242
            518_400L,
            Optional.of(950_400L - 1L),
            5,
            Optional.of(5),
            VER_3_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Mary),
            950_410L, // https://preprod.cardanoscan.io/block/43243
            Optional.of(1_382_348L), // https://preprod.cardanoscan.io/block/64902
            950_400L,
            Optional.of(1_382_400L - 1L),
            6,
            Optional.of(6),
            VER_4_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Alonzo),
            1_382_422L, // https://preprod.cardanoscan.io/block/64903
            Optional.of(2_246_392L), // https://preprod.cardanoscan.io/block/108032
            1_382_400L,
            Optional.of(2_246_400L - 1L),
            7,
            Optional.of(8),
            VER_5_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Alonzo),
            2_246_440L, // https://preprod.cardanoscan.io/block/108033
            Optional.of(3_542_390L), // https://preprod.cardanoscan.io/block/172497
            2_246_400L,
            Optional.of(3_542_400L - 1L),
            9,
            Optional.of(11),
            VER_6_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            3_542_424L, // https://preprod.cardanoscan.io/block/172498
            Optional.of(20_390_397L), // https://preprod.cardanoscan.io/block/616079
            3_542_400L,
            Optional.of(20_390_400L - 1L),
            12,
            Optional.of(50),
            VER_7_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            20_390_404L, // https://preprod.cardanoscan.io/block/616080
            Optional.of(68_774_372L), // https://preprod.cardanoscan.io/block/2620289
            20_390_400L,
            Optional.of(68_774_400L - 1L),
            51,
            Optional.of(162),
            VER_8_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            68_774_413L, // https://preprod.cardanoscan.io/block/2620290
            Optional.of(76_550_373L), // https://preprod.cardanoscan.io/block/2912263
            68_774_400L,
            Optional.of(76_550_400L - 1L),
            163,
            Optional.of(180),
            VER_9_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            76_550_443L, // https://preprod.cardanoscan.io/block/2912264
            Optional.of(125_366_397L), // https://preprod.cardanoscan.io/block/4805012
            76_550_400L,
            Optional.of(125_366_400L - 1L),
            181,
            Optional.of(293),
            VER_10_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            125_366_409L, // https://preprod.cardanoscan.io/block/4805013
            Optional.empty(), // current era, end unknown
            125_366_400L,
            Optional.empty(),
            294,
            Optional.empty(),
            VER_11_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            true));
  }
}
