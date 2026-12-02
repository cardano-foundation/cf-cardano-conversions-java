package org.cardanofoundation.conversions;

import static org.cardanofoundation.conversions.domain.Consensus.Ouroboros_Praos;
import static org.cardanofoundation.conversions.domain.EraType.Alonzo;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.Praos;
import static org.cardanofoundation.conversions.domain.LedgerProtocol.TPraos;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_10_0;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_11_0;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_6_0;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_7_0;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_8_0;
import static org.cardanofoundation.conversions.domain.ProtocolVersion.VER_9_0;

import java.util.List;
import java.util.Optional;
import org.cardanofoundation.conversions.domain.*;

/**
 * Preview never ran Byron; it launched directly in Alonzo (ledger protocol v6, epochs 0-2),
 * hard-forked to Babbage at epoch 3 (v7, v8 from epoch 22) and to Conway at epoch 646 (v9, v10 from
 * epoch 743, v11 from epoch 1291). Verified against on-chain epoch_params / block data (Koios) and
 * preview Cardanoscan block pages.
 */
public class PreviewEraHistoryFactory {

  public static List<EraHistoryItem> eraHistoryItems(GenesisPaths genesisPaths) {
    return List.of(
        new EraHistoryItem(
            Phase.Gougen,
            new Era(Alonzo, Optional.of(genesisPaths.shelleyLink())),
            0L, // https://preview.cardanoscan.io/block/0
            Optional.of(259_180L), // https://preview.cardanoscan.io/block/13011
            0L,
            Optional.of(259_200L - 1L),
            0,
            Optional.of(3 - 1),
            VER_6_0,
            Optional.of(TPraos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            259_215L, // https://preview.cardanoscan.io/block/13012
            Optional.of(1_900_788L), // https://preview.cardanoscan.io/block/88855
            259_200L,
            Optional.of(1_900_800L - 1L),
            3,
            Optional.of(22 - 1),
            VER_7_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Gougen,
            Era.noGenesis(EraType.Babbage),
            1_900_893L, // https://preview.cardanoscan.io/block/88856
            Optional.of(55_814_394L), // https://preview.cardanoscan.io/block/2344008
            1_900_800L,
            Optional.of(55_814_400L - 1L),
            22,
            Optional.of(646 - 1),
            VER_8_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            55_814_440L, // https://preview.cardanoscan.io/block/2344009
            Optional.of(64_195_199L), // https://preview.cardanoscan.io/block/2645980
            55_814_400L,
            Optional.of(64_195_200L - 1L),
            646,
            Optional.of(743 - 1),
            VER_9_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            64_195_215L, // https://preview.cardanoscan.io/block/2645981
            Optional.of(111_542_391L), // https://preview.cardanoscan.io/block/4261692
            64_195_200L,
            Optional.of(111_542_400L - 1L),
            743,
            Optional.of(1291 - 1),
            VER_10_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            false),
        new EraHistoryItem(
            Phase.Voltaire,
            Era.noGenesis(EraType.Conway),
            111_542_403L, // https://preview.cardanoscan.io/block/4261693
            Optional.empty(), // Conway is the currently running era
            111_542_400L,
            Optional.empty(),
            1291,
            Optional.empty(),
            VER_11_0,
            Optional.of(Praos),
            Ouroboros_Praos,
            true));
  }
}
