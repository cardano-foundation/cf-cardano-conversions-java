package org.cardanofoundation.conversions.domain;

public enum ProtocolVersion {
  VER_0_0,
  VER_1_0,
  VER_2_0,
  VER_3_0,
  VER_4_0,
  VER_5_0,
  VER_6_0,
  VER_7_0,
  VER_8_0,
  /** Conway hard fork (Chang). */
  VER_9_0,
  /**
   * @deprecated never an on-chain protocol version; Conway started at 9.0 and the next bump was
   *     10.0 (9.1 only appeared in block headers as the node's announced version). Use {@link
   *     #VER_9_0}.
   */
  @Deprecated
  VER_9_1,
  /** Conway intra-era hard fork (Plomin). */
  VER_10_0,
  /** Conway intra-era hard fork. */
  VER_11_0,
}
