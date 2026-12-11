# Changelog

## [2.1.0](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v2.0.0...v2.1.0) (2026-12-11)

Stable release of 2.1.0-rc1, with no code changes since it. The list below is everything that changed since 2.0.0; see the README section *Upgrading from 2.0.x*.


### Features

* add ProtocolVersion VER_9_0, VER_10_0 and VER_11_0 ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* split the Conway era history by protocol version (9.0, 10.0, 11.0) on mainnet, preprod and preview ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))


### Bug Fixes

* complete and correct the era history of preprod and preview (start epochs, real first/last slots, protocol versions) ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* Conway started at protocol version 9.0 on every network, not 9.1; ProtocolVersion.VER_9_1 is deprecated ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* preprod Babbage starts at epoch 12, not 13 ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))


### Dependencies

* upgrade Jackson 2.16.0 to 2.22.4 (now imported through jackson-bom) ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Build System

* compile on JDK 17, 21 and 25; the bytecode target stays Java 17 ([e757e68](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/e757e68ca396990c7619cda942b80822a63e8ee5))
* upgrade Lombok, SLF4J, JUnit 6, AssertJ and the Maven plugins; Maven Wrapper 3.3.4 with Maven 3.10.0 ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Continuous Integration

* release-please v5; publish to Maven Central only when release-please creates a release ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))
* run tests on JDK 17 and 25 ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Tests

* parameterized tests for every conversion on mainnet, preprod and preview, built from hard-fork boundary blocks checked against Koios and Cardanoscan ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))


### Documentation

* add upgrade notes from 2.0.x to 2.1.0 to the README ([#44](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/44)) ([1dd690a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/1dd690a6ec8a1ef454b16cee84e844d0e83f83da))

## [2.1.0-rc1](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v2.0.0...v2.1.0-rc1) (2026-12-02)


### Features

* add ProtocolVersion VER_9_0, VER_10_0 and VER_11_0 ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* split the Conway era history by protocol version (9.0, 10.0, 11.0) on mainnet, preprod and preview ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))


### Bug Fixes

* complete and correct the era history of preprod and preview (start epochs, real first/last slots, protocol versions) ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* Conway started at protocol version 9.0 on every network, not 9.1; ProtocolVersion.VER_9_1 is deprecated ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))
* preprod Babbage starts at epoch 12, not 13 ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))


### Dependencies

* upgrade Jackson 2.16.0 to 2.22.4 (now imported through jackson-bom) ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Build System

* compile on JDK 17, 21 and 25; the bytecode target stays Java 17 ([e757e68](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/e757e68ca396990c7619cda942b80822a63e8ee5))
* upgrade Lombok, SLF4J, JUnit 6, AssertJ and the Maven plugins; Maven Wrapper 3.3.4 with Maven 3.10.0 ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Continuous Integration

* release-please v5; publish to Maven Central only when release-please creates a release ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))
* run tests on JDK 17 and 25 ([6b37f6a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/6b37f6a2ab6c706dbabcb56dc4e6268434fbc71f))


### Tests

* parameterized tests for every conversion on mainnet, preprod and preview, built from hard-fork boundary blocks checked against Koios and Cardanoscan ([f1aa02f](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f1aa02f26cac945a971e6f3ec09e396f7aef331f))

## [2.0.0](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.2.1...v2.0.0) (2026-07-27)


### ⚠ BREAKING CHANGES

* SlotConversions.slotToEpoch returns int (was Long) and TimeConversions.toSlot returns long (was Long). Call sites using the values arithmetically are source compatible; call sites storing the boxed Long need a recompile/adjustment.

### Bug Fixes

* epoch off-by-one at every epoch boundary in utcTimeToEpochNo ([#31](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/31)) ([d85083b](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/d85083b691228d67afcc21f0139b5b212b5f8390))

## [1.2.1](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.2.0...v1.2.1) (2025-10-02)


### Bug Fixes

* fixed formula to ensure last 20 seconds of an epoch belong to current epoch ([#25](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/25)) ([01f5b43](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/01f5b43cd6d81b9121410bd8607952bbe8bb5370))

## [1.2.0](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.1.3...v1.2.0) (2024-09-02)


### Features

* Conway era support for pre-prod and initial one for mainnet (needs some update after Chang HFC first block is minted. ([#18](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/18)) ([0e49a20](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/0e49a204b2f8d4cdbab64dd862606b41bc6e8371))
* conway real slots on main-net. ([#20](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/20)) ([84f5322](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/84f532260627bd35b714029481c38eeed92db76a))

## [1.1.3](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.1.2...v1.1.3) (2024-07-16)


### Miscellaneous Chores

* release 1.1.3 ([89a4bc3](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/89a4bc359462ba6ecb3ff7b8105f78920d181f9b))

## [1.1.2](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.1.1...v1.1.2) (2024-07-12)


### Miscellaneous Chores

* release 1.1.2 ([56d5d45](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/56d5d4523d1f6c292fa008c5a8831c211a71bf3d))

## [1.1.1](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.1.0...v1.1.1) (2024-07-08)


### Bug Fixes

* attempting to trigger a release ([7d7f41a](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/7d7f41af05d5a18fcb83f712337d9e0ab59fc987))

## [1.1.0](https://github.com/cardano-foundation/cf-cardano-conversions-java/compare/v1.0.0...v1.1.0) (2024-02-19)


### Features

* EraConversions support ([#6](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/6)) ([84a26a3](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/84a26a3fc573e5dd10ac38252dc4786e23053b07))


### Documentation

* better documentation. ([27b347c](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/27b347c72c788f3c416feff20b614600e251d3ce))
* gradle / maven: updated version information ([d3e18f7](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/d3e18f78f4b6c12c9c05e5b42ccc99ab0f7c72c3))

## 1.0.0 (2023-11-27)


### Features

* initial ([b42b92b](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/b42b92b69823d01098851ecf91d0419a65130e83))
* refactoring towards EraHistory. ([f2e4db9](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f2e4db9cbf7ec6e6da852411a87ce89c266aa25e))
* sourcing genesis data also from era history ([#3](https://github.com/cardano-foundation/cf-cardano-conversions-java/issues/3)) ([f0c14b7](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f0c14b75842fc11442508f1ed572f67360a2f638))


### Bug Fixes

* added extra pre-prod unit test. ([55f9626](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/55f96269e8ac758b144a9e2c237c82f80d6720f7))
* code improvements. ([62faacb](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/62faacb5766f692a9223258b06029f95a76085fb))
* code improvements. ([310e7ff](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/310e7ff95aa27415989d36c3d47370441bf072ef))
* improved API. ([ab22a0c](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/ab22a0c6bea13e7eb97079935f008168e0de1d38))
* improved API. ([8628244](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/8628244d170c65b536da9c064c6637a8be4fcc8e))
* made it shorter. ([c2c925b](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/c2c925b25458cd0438ca1c5b564085d19bdbbf4c))
* off by 1 fixes. ([819ebf0](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/819ebf0a8d9aa77ec4c8a17666489fae1ab8df81))


### Documentation

* added data sources. ([f64aac5](https://github.com/cardano-foundation/cf-cardano-conversions-java/commit/f64aac5caee3f99bde3ac3c93198be6bc0a586d3))
