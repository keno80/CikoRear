# Third-party notices

## Shizuku API (0.5.2)

- `dev.rikka.shizuku:api:13.1.5` and `dev.rikka.shizuku:provider:13.1.5`, https://github.com/RikkaApps/Shizuku-API
- MIT. The upstream notice is included in `Shizuku-API-MIT.txt`.

## Test-only Android lifecycle regression (0.3.9)

- Robolectric 4.17, https://github.com/robolectric/robolectric — Apache-2.0.
- Used only by JVM tests. Robolectric is absent from the module APK.
- As of 0.4.1 tests exercise the production reflection/state helper directly;
  the old test-only Xposed shim has been removed.

## DexKit (0.3.5)

- `org.luckypray:dexkit:2.3.0`, https://github.com/LuckyPray/DexKit/tree/2.3.0
- Corresponding tag: `c9cd12a14b75409bebd2f73e4dfc5ff575df3eb8`.
- Native Core: LGPL-3.0; API/build tooling: Apache-2.0, as declared in the published POM.
  Original notices in the published source files are retained.
- Unmodified complete tagged source and published JVM source JAR are delivered in
  `vendor/dexkit/`; license texts are also included in the APK under `assets/licenses/`.
- FlatBuffers Java 23.5.26: Apache-2.0. The cxx 1.2.0 build dependency supplies the
  Android LLVM libc++ prefab; DexKit's packaged library does not require a separately
  loaded `libc++_shared.so`.
- 0.3.5 removes the Machi runtime and the additional Three.js dependency introduced
  in 0.3.4; the original reference engine retains its existing dependencies.

## Folia and Tingyu Android

The 0.3.6 Sonnet readability adaptations keep two pinned original modules and their
SHA-256 values in `vendor/sonnet-reference/`; `tools/prepare_sonnet.py` regenerates
the changes from those originals. The original camera-motion module is retained.
The adaptive text/pose implementation is in `web/sonnet-reading.js`. Nebbia's
word-batch and fade adapters are in `vendor/folia-styles/`; its upstream snapshot
and associated licenses remain unchanged.

In 0.3.7 the original Sonnet typography module is restored byte-for-byte; only
the runtime adapter remains, using the original role hierarchy and camera motion
with a fixed larger lens and a reading-area-dependent minimum base size.

- Original project: https://github.com/chthollyphile/folia-major
- Android port and rear-display reference: https://github.com/huleixin/folia-rear-lyrics
- Corresponding reference source tag: `tingyu-layout-1.3.34` / `6af0a899c6578a3b1016b900ea860687c7dbcbb5`
- License: GNU Affero General Public License v3.0.

The complete browser engine is imported from the user-supplied Tingyu Android 1.3.34 APK. Upstream JavaScript, shader, stylesheet, image, font and other engine files retain their original contents. The module adds its own HTML/JavaScript host, clock transport, scoped Android settings provider and LSPosed mounting code. Source for the reference engine is included in the source delivery under `upstream/`; its own third-party notices and license files are retained.

The APK's `assets/engine/engine-manifest.json` records the source APK SHA-256, mode registry and imported asset count. `tools/prepare_engine.py` verifies that all fifteen built-in style IDs exist.

## Additional Folia styles (0.3.4)

- Source: https://github.com/chthollyphile/folia-major
- Revision: `bd5322269ce3cf3283c43f32684afe9e47cb740d` (2026-11-04), AGPL-3.0.
- Nebbia / 雾笺 and Machi / 町景 are built from the pinned source snapshot in
  `vendor/folia-styles/upstream/`, included in source delivery. Source hashes,
  the build graph, and host adaptation notes accompany it. Existing renderers
  keep the previous reference and adaptations.
- Three.js 0.185.1: MIT, license in `engine/new-styles/Three-MIT.txt`.
- SardineFish raindrop texture: MIT, copyright 2021 SardineFish, license in
  `engine/new-styles/nebbiaRaindrop.LICENSE.txt`.
- AnimCJK stroke medians: Arphic Public License. Original data commit
  `99dba566b92daf45ae20d05e6c91d3f68d8619f2`. The unmodified upstream converter
  verifies its pinned source hashes, extracts medians and flips Y coordinates.
  Its generated change notice, COPYING and Arphic license are distributed under
  `engine/licenses/nebbia-strokes/`, with the offline dataset `nebbia-strokes.json`.
- Fixed fallback icon paths reuse the packaged Lucide distribution (ISC);
  no second React runtime is embedded.

## Lyricon subscriber and lyric model

- https://github.com/tomakino/lyricon
- `io.github.proify.lyricon:subscriber:0.1.70`
- `io.github.proify.lyricon.lyric:model:0.1.70`
- Copyright 2026 Proify, Tomakino. Apache License 2.0.

The module uses the official subscriber protocol used by LyricProvider. Music-provider APKs remain separate applications; the module does not bundle a second copy of their hooks.

From 0.2.12, `ReferenceSubscriber` implements the public subscriber AIDL using the receiving behavior
verified in the user-supplied Lyricon `base(5).apk` (1.0.30-beta13-zh / 43) and its Apache-2.0
upstream Bridge source. The published 0.1.70 artifact supplies compatible public AIDL interfaces
and serializable DTOs; its factory/receiving runtime is no longer used. APK/source symbol mappings
and the reference checksum are delivered in `validation/reference/base5-reception-report.json`.

## libxposed API / service (0.4.1)

- `io.github.libxposed:api:102.0.0`, compile-only; `io.github.libxposed:service:102.0.0`, runtime.
- https://github.com/libxposed/api and https://github.com/libxposed/service — Apache-2.0.
- Published source JARs, licenses, source hashes and reference commits are in `vendor/libxposed/`.
- The application uses the official service for hot reload, not a framework private CLI.
- Folia extends the vendored SuperLyric BinderHub lifecycle to unlink its Binder death recipient on teardown; wire formats are unchanged.
- https://github.com/rovo89/XposedBridge
- Apache License 2.0.

## Kotlin, AndroidX, and kotlinx

Kotlin standard library, parcelize runtime, kotlinx.coroutines, kotlinx.serialization and AndroidX Core are transitive runtime dependencies of the official subscriber SDK, licensed under Apache License 2.0. Their packaged META-INF notices are retained.

## Noto Serif SC

Folia's referenced Noto Serif SC 400/500 fonts are bundled for offline use from `@fontsource/noto-serif-sc@5.2.9`. License: SIL Open Font License 1.1, retained in `LICENSES/Noto-Serif-SC-OFL.txt`. Font source URLs and SHA-256 checksums are in `assets/engine/fonts/manifest.json`.


## Mochi Compose and Ionicons (management UI 0.3.0)

- https://github.com/feice11/mochi-compose
- `io.github.feice11:mochi-compose:0.3.0` and `io.github.feice11:mochi-icons:0.3.0`.
- Mochi Compose: Apache License 2.0, retained in `LICENSES/Mochi-Compose-Apache-2.0.txt`.
- Ionicons: MIT, Copyright Ionic; retained in `LICENSES/Ionicons-MIT.txt` and in the library assets.

## Liftlock donation card

- https://github.com/feice11/Liftlock
- Source revision: `e7319c6830ed34dd1d8074a5bdf83fe49dafa5af`.
- Reference: `app/src/main/java/com/zhuanz/flymemotion/ui/screen/DonatePage.kt`.
- License: AGPL-3.0, retained in `LICENSES/Liftlock-AGPL-3.0.txt`.

`SponsorPayCard.kt` adapts the reference card physics, gravity response, original `CARD_SHADER`, physical lighting, flip direction and long-press interaction. It replaces the author's name, brand, payment images and payment actions; uses Mochi controls; pauses sensors with the Activity lifecycle; provides an API 30-32 shader fallback; and keeps gesture callbacks up to date across recomposition. No Liftlock payee address or payment code is included. Its original donation source is included under `upstream-ui/Liftlock/` in the source delivery.

`HomeSponsorBanner.kt` also adapts the same revision's `HomeCards.kt` donation banner: mini payment-card drawing, the initial and pressed sheen sweep, and the warm gradient call to action. It uses Mochi list-card and theme primitives, retains click/scroll cancellation, and adds whole-card press feedback. The corresponding original `HomeCards.kt` is included alongside the donation source.

## Preview hardware and launcher artwork

The preview's two camera silhouettes follow the user's local Better-Rear-Display `module/webroot/styles.css` `.rear-cameras` construction (left 1.5%, top/bottom 2.5%, lens band 27%, gap 3%, dark fill and inset rim). This illustration is restricted to the management preview and is never painted over the real rear card. No Better-Rear-Display app, secrets, device captures or payment functionality is bundled.

The new launcher artwork is a native vector reinterpretation of Xiaomi's system rear-display icon supplied in the user's local host APK. It retains the screen and dual-camera motif, with original music-note and lyric artwork. Xiaomi trademarks remain with their owners; this is an unofficial module.

Sponsor images are cropped, unresampled versions of user-provided `qrcode/alipay.jpg` and `qrcode/wechat.jpg`. `tools/crop_sponsor_codes.py` records source/output SHA-256 and exclusive crop bounds without publishing a decoded payment URL. WeChat's circular proprietary code is visually checked; a standard QR decoder does not validate it.


## Lyricon provider management reference (0.2.2)

- https://github.com/tomakino/lyricon, revision `c93da0eef8b7aee015d2670b48e9e262fcf72cd1`.
- Copyright 2026 Proify, Tomakino. Apache License 2.0.
- User-supplied APK: `io.github.proify.lyricon`, `1.0.30-beta13-zh`, versionCode 43.

Provider discovery, metadata keys, grouping, resource/string capability tags and trusted signing identities in `InstalledProviders.kt` follow `LyricProviderViewModel.kt`, `ModuleHelper.kt` and `SignatureValidator.kt`. They were cross-checked against the supplied APK's readable provider-management bytecode (`LyricProviderActivity`, obfuscated `m61` and `u13`). The full APK has obfuscated Compose methods which did not all decompile; this does not claim reconstruction of the entire APK. Its SHA-256 and inspected fields are recorded in `provider-reference-report.json`. Corresponding original provider-manager source and the Apache license are included under `upstream-ui/Lyricon/` in the source package.

`ProvidersPage.kt` is a Mochi implementation of the installed-provider management view, without copying unrelated app configuration or bundling the reference APK. Provider names/descriptions/icons and app-configuration activities come from each installed provider. The app does not treat a self-declared label or successful scan as proof of activation.

In 0.2.3, the full provider card layout and typography are adapted from `ProviderActivity.kt`.
`ProviderGemini.kt` retains the original `Gemimi.kt` vector paths and gradient fills; the
translation and verification drawables retain the original Apache-2.0 vector paths.
The syllable tag uses `GoogleGradientText.kt`'s four-color brush. These original reference
files are included under `upstream-ui/Lyricon/` in the source delivery.

The new background/theme preference layout references Liftlock `MorePage.kt`'s `WindowDropdownPreference` arrangement. Popup interaction and drawing use Mochi Compose's dropdown, preserving the application component library.

## SuperLyricApi and LyricInfo protocol (0.2.13)

SuperLyricApi 4.0, Copyright 2025–2026 HChenX, is incorporated with its original source headers,
LICENSE and tests in `vendor/superlyric-api`. Revision `eb8d91dbf7dcda6225338dbe9064149315e32e6a`.
Its headers specify LGPL-3.0-or-later while its repository LICENSE contains LGPL-2.1; both upstream
notices are preserved. See `vendor/superlyric-api/UPSTREAM.md` for the build-only adaptations.
The compile-only `ServiceManager` stub under `vendor/hidden-api` originates from the same project
and is excluded from runtime packaging. The complete incorporated source and adapted build scripts
are included in the source delivery, permitting modification and rebuilding.

LyricInfo's JSON/MediaMetadata contract was checked against revision
`5b1c6121eb5f87b64d72a1fdb7fb64c930c779c9` of https://github.com/limczhh/LyricInfo (Apache-2.0).
Folia independently implements its receiver and LRC/ELRC parsing; it does not bundle LyricInfo's
module, network APIs or per-player hooks. The supported SuperLyric service implementation was
checked against revision `b7bcf18fd780245516277459c64b81c261d349a1` (API 3.7).

## QQ Music QRC decoding (0.5.6)

`DESHelper.kt` is adapted from the Apache-2.0 LyricInfo tree at revision
`68665a44f0964417881dfc76845e28d76f6ba2ac`, whose implementation credits
[LyricProvider/qrckit](https://github.com/tomakino/LyricProvider). Folia Rear changed
its package and added the source notice. The Apache 2.0 license is included with
the application and source distribution.
