# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`27/11/2026` ➔ `02/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261202`  
> **Trạng thái**: SẴN SÀNG THỰC THI (Chờ phê duyệt)  
> **Người lập**: Agent mon  
> **Ngày lập**: 02/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `6d2fdab63` (`2026-11-26`, `Merge pull request #2732 from DavidVamaiotu/feat/audio-sync-fallback` — đã đồng bộ ở đợt `PLAN-merge-upstream-20261127`)  
> **Đỉnh upstream mới nhất**: `81e9cc60d` (`2026-12-02`, `fix(i18n): update Portuguese strings`)  
> **Đỉnh local hiện tại**: `0398f9cbe` (`2026-12-02`, `feat: add PiperModelManager implementation for Android TTS models`)  
> **Quy mô thay đổi upstream**: **112 commits** (**20** first-parent commits/merges), **237 files** (`+27.558 / -1.708` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`)**: **10 file Hard Conflict** (`7` file Code/Config + `3` file `values-vi/*.xml`), **28 file Auto-Merged** cần rà soát ngữ nghĩa

---

## 🎯 1. Mục tiêu Cốt lõi & Hiện trạng Working Tree

### Mục tiêu
1. Cập nhật đầy đủ toàn bộ **112 commit mới nhất** (20 đợt merge/commit trên `cmp-rewrite`) từ `nuvio-src/cmp-rewrite` (`6d2fdab63..81e9cc60d`, hợp nhất vào nhánh chính từ `28/11/2026` đến `02/12/2026`) vào nhánh `main` của `NuvioMobile-Fast`.
2. Giải quyết triệt để **10 file Hard Conflict** và kiểm soát toàn bộ **Semantic Conflicts** (đặc biệt là tương tác giữa **Built-in Usenet** với **TorrServer / LastSelectedStreamStore / P2P Consent đã gỡ**, giữa **Audio Night Mode** với **TTS Offline**, giữa **Shared Launch Screen** với **Live TV tab**, và cơ chế tải prebuilt **`libnuvio_usenet.so`** trong `native/usenet/android.gradle.kts`).
3. **Bảo toàn 100%** mọi tùy chỉnh độc quyền của `NuvioMobile-Fast`:
   - Hệ thống **TTS Offline** (Google Speech + Piper ONNX + Timing Sync + Phiên âm tên riêng & từ tiếng Anh + bản cập nhật `PiperModelManager.android.kt` mới nhất `0398f9cbe`).
   - **Live TV**, **TorrServer** (+ Torrent File Picker, P2P auto-switch, tốc độ `Mbps`/`Kbps`/`bps`), **LastSelectedStreamStore**, **Low-End Mode**.
   - Tùy chỉnh phụ đề (Font `PhimMoi` / `Oswald`, range viền `1..10`, nút `+ Thêm phụ đề`, ẩn phụ đề khi TTS đọc).
   - **Trakt OAuth PKCE**, **Simkl OAuth V2**, **IPv4FirstDns**, cấu hình Android (`com.nuvio.fast`, `RenameReleaseApksTask`, ký fallback debug, `sherpa-onnx-1.13.8.aar` cục bộ), phiên bản **`1.3.1` (`177`)**, `store.json` riêng, và **125 chuỗi tiếng Việt độc quyền**.
4. Báo cáo **minh bạch, chi tiết từng hạng mục** nơi code/tài nguyên mới của upstream tốt hơn và được thay thế hoặc cải thiện bổ sung vào code hiện tại.

### Hiện trạng Working Tree
- Nhánh `main` đang ở `0398f9cbe` (đồng bộ với `origin/main`), working tree **hoàn toàn sạch** (`0` file chưa commit).
- Phiên bản hiện tại trong `iosApp/Configuration/Version.xcconfig`: **`1.3.1` (`177`)** (commit `206ab6341`).

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Tạo nhánh sao lưu an toàn `backup/pre-upstream-merge-20261202` tại `0398f9cbe` trước khi thực hiện bất kỳ lệnh merge nào.
> - Thực hiện toàn bộ quá trình merge, giải quyết xung đột, rà soát ngữ nghĩa, chạy Unit Test và build APK trên nhánh làm việc riêng `merge/upstream-20261202`, chỉ fast-forward về `main` khi mọi cổng kiểm chứng đạt **100% PASS**.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 10 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit (First-parent) | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Nguồn Usenet tích hợp sẵn trên Android (`Built-in Usenet`)** | PR #2725 (`531de8718`, gồm 26 commits) | `features/usenet/*` (Android/common/iOS), `native/usenet/*` (`android.gradle.kts`, `prebuilt/manifest.json`, licenses), `SettingsModels.kt`, `Usenet*Page.kt`, `StreamDestination.kt`, `PlayerScreenRuntimeSourceActions.kt`, `StreamsRepository.kt`, `StreamCard.kt`, `StreamBadgeChip.kt`, `androidApp/build.gradle.kts`, `composeApp/build.gradle.kts` (`re2j`, `mockk`), +24 file unit test | Tích hợp hoàn chỉnh Usenet sidecar (NNTP providers, Newznab indexers, tự động fallback nguồn lỗi, sắp xếp/ranking bằng RE2J, kiểm tra & tinh chỉnh kết nối provider, thống kê nguồn, hiển thị nhãn release, tích hợp dưới mục *Tích hợp (Integrations)*). Mặc định tải sẵn binary `libnuvio_usenet.so` đã kiểm chứng SHA-256 (không đòi hỏi cài Go/NDK). | **Chấp nhận 100%** + Hợp nhất an toàn với TorrServer / Live TV / `LastSelectedStreamStore` / `RenameReleaseApksTask` |
| 2 | **Chế độ Âm thanh Ban đêm (`Audio Night Mode`) trên Android** | PR #2809 (`c157f68f6`, `5a52014c2`) | `NightModeAudioProcessor.kt`, `PeakLimiter.kt`, `NightModeAudioProcessorTest.kt`, `PlayerEngine.android.kt`, `PlayerEngine.kt`, `PlayerScreenRuntimeNightMode.kt`, `AudioTrackModal.kt`, `PlaybackAudioSettings.kt`, `SubtitleAudioModels.kt`, `PlayerSettingsRepository.kt`, `PlayerSettingsStorage.*`, `SettingsSearch.kt` | Bộ nén dải động hướng lên (upward compression + peak limiter) trên PCM của ExoPlayer giúp nâng lời thoại/âm thanh nhỏ và giữ tiếng nổ không bị gắt (`Off` / `Light` / `Medium` / `Strong`), đổi tức thì không cần dựng lại audio sink. Hoàn toàn tách biệt với `AudioTrack` của TTS Offline. | **Chấp nhận 100%** *(không xung đột với TTS Offline; rất hữu ích khi xem phim ban đêm)* |
| 3 | **Tùy chọn Bộ nhớ đệm Torrent chỉ dùng RAM (`P2P Memory-Only Cache`)** | PR #2781 (`dc4d15ec5`, `8206a6287`) | `P2pStreaming.kt`, `P2pStreamingEngine.android.kt`, `P2pStreamingEngine.ios.kt`, `PlaybackP2pSettings.kt`, `P2pStreamingEngineAndroidTest.kt` | Thêm chế độ `P2pCacheSize.MEMORY_ONLY` sử dụng `NuvioStorageMode.Memory` (`128–512 MiB` tự tính theo RAM thiết bị) giúp tránh ghi mòn bộ nhớ flash khi phát P2P trực tiếp. | **Chấp nhận 100%** + Giữ nguyên cơ chế tự tắt TorrServer khi bật P2P & hiển thị tốc độ `Mbps`/`Kbps` của Fast |
| 4 | **Tối ưu hiệu năng `nuvio-libass` lên `v0.0.14` ➔ `v0.0.15`** | PR #2764 (`fea178ba1`), PR #2798 (`fc517d12e`, `a05d5b525`, `ec9e8c69e`) | `composeApp/libs/nuvio-libass-release.aar` (`5.24 MB` ➔ `5.40 MB`) | Nâng cấp thư viện render phụ đề ASS/SSA native sang bản fork tối ưu của Laskco (`v0.0.15`), render mượt và nhẹ CPU hơn. | **Thay thế 100%** *(tốt hơn bản cũ)* |
| 5 | **Chuyển Profile mượt mà qua Màn hình Khởi động Chung (`Shared Launch Screen`)** | `de46440d0` | `AppGate.kt`, `MainAppContent.kt`, `AppShellComponents.kt`, `ProfileRepository.kt`, `WatchedRepository.kt`, `WatchProgressRepository.kt`, `PluginRepository*.kt`, `AppBrandWordmark.kt`, `iosApp/.../LaunchBackground.colorset`, `Info.plist` | Preload song song `Watched`, `WatchProgress`, `Plugins` khi chọn profile và loại bỏ lớp phủ `AppLaunchOverlay` / `AppLoadingContent` trùng lặp, tránh chớp màn hình khi chuyển profile. | **Thay thế phần overlay cũ** + Giữ trọn `LiveTv` trong `AppShellComponents.kt` và `TorrServerConfigRepository.onProfileChanged()` trong `ProfileRepository.kt` |
| 6 | **Định dạng ngày phát sóng ngắn gọn trên Continue Watching & Episode Cards** | PR #2782 (`50429a1bf`, `c0318dde5`, `de97ba2c8`) | `ReleaseDateDisplay.android.kt`, `ReleaseDateDisplay.ios.kt`, `ReleaseDateDisplayTest.kt`, `HomeRepository.kt`, `MetaDetailsModels.kt`, `MetaDetailsParserTest.kt`, `AirDateUtils.kt`, `WatchProgressRepository.kt` | Hiển thị ngày phát sóng ngắn gọn hơn trên thẻ *Tiếp tục xem* và thẻ tập phim ngang, tránh tràn chữ trên màn hình hẹp. | **Chấp nhận 100%** |
| 7 | **Tự thử lại khi đọc Chapter ExoPlayer lỗi tạm thời** | PR #2799 (`a1733a252`, `406d96e06`) | `MatroskaChapterLoader.kt`, `MatroskaChapterLoaderTest.kt`, `PlayerNextEpisodeAutoPlay.kt` | Khắc phục lỗi mất nút bỏ qua Intro/Outro hoặc thiếu chapter khi đọc header Matroska gặp sự cố mạng thoáng qua. | **Chấp nhận 100%** |
| 8 | **Sửa lỗi tùy chọn không tồn tại trên libmpv iOS** | PR #2803 (`d0cca155b`, `0f24e17f9`) | `iosApp/iosApp/Player/MPVPlayerBridge.swift` | Loại bỏ 1 option libmpv không hợp lệ trên iOS để tránh warning/lỗi khởi tạo mpv. | **Chấp nhận 100%** |
| 9 | **Cập nhật phiên bản `1.1.0-beta.4` & `store-beta.json`** | `e0907f355`, `6a4c781f4`, `322f59447` | `iosApp/Configuration/Version.xcconfig`, `store-beta.json` | Upstream tăng bản beta `1.1.0-beta.4 (162)` và phát hành metadata `store-beta.json` (không đụng `store.json`). | **Giữ `1.3.1` (`177`) của Fast** ở `Version.xcconfig`; nhận `store-beta.json` (giữ nguyên `store.json`) |
| 10 | **Đồng bộ Đa ngôn ngữ quy mô lớn (i18n)** | `1b4a8e4ad`, `f8a252f81` (VI), `1d8c75f2e` (EL), `f2fffd0fe`/`f73945e98` (HU), `b3fb01c33`/`b5a37a190` (FR), `b4a8f9e56` (IT), `84b0dc7aa` (HE), `81e9cc60d` (PT) | `values-vi/*` (gồm **`strings_usenet.xml` đủ 414/414 chuỗi!**), `values-fr/*`, `values-hu/*`, `values-el/*`, `values-it/*`, `values-he/*`, `values-pt/*` | Cộng đồng (`blueocean2308`) đã dịch hoàn chỉnh 100% tiếng Việt cho Usenet (`414` strings + `1` plural), Audio Sync (`20` strings), AutoSync Toast (`8` strings), Night Mode & P2P Memory-Only (`12` strings). | **Chấp nhận các ngôn ngữ khác 100%** + **Smart XML Merge** cho `values-vi/` (bảo tồn trọn 125 keys riêng của Fast) |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi chỗ code mới tốt hơn và thay thế/bổ sung vào mã nguồn hiện tại:

### 3.1. Thay thế cơ chế chuyển Profile cũ bằng Shared Launch Screen + Parallel Preload
- **Phạm vi**: `AppShellComponents.kt`, `AppGate.kt`, `MainAppContent.kt`, `ProfileRepository.kt`.
- **Code cũ (Fast thừa hưởng từ upstream trước 27/11)**: Dùng `AppLoadingContent` và `AppLaunchOverlay` trong `AppShellComponents.kt` cùng cờ `showLaunchOverlay` / `profileSelectionTransitionActive`, gây nhấp nháy khung hình khi đổi profile.
- **Code mới (Upstream `de46440d0`)**: Xóa bỏ `AppLoadingContent` & `AppLaunchOverlay`, thay bằng `ProfileRepository.preload(profileIndex)` (nạp song song `Watched`, `WatchProgress`, `Plugins`) và giữ màn hình khởi động chung cho đến khi `renderedContentReady`.
- **Tác động tới tùy chỉnh của Fast**: Không ảnh hưởng đến bất kỳ tính năng nào của Fast (`git grep` xác nhận không có code độc quyền nào gọi `AppLoadingContent`/`AppLaunchOverlay`). Ta vẫn giữ nguyên nhánh `AppScreenTab.LiveTv` và `TorrServerConfigRepository.onProfileChanged()`.

### 3.2. Thay thế bản dịch tạm Audio Sync bằng bản dịch chính thức của cộng đồng tiếng Việt (kèm rà soát thuật ngữ)
- **Phạm vi**:
  - `composeApp/src/commonMain/composeResources/values-vi/audio_sync_strings.xml` (20 chuỗi — **CONFLICT add/add**)
  - `composeApp/src/commonMain/composeResources/values-vi/autosync_toast_strings.xml` (8 chuỗi — **CONFLICT content**)
  - 1 chuỗi sửa gọn trong `values-vi/strings.xml`: `settings_continue_watching_click_action_description` (`"...trong danh sách Tiếp tục xem"` ➔ `"...trong Tiếp tục xem"`).
- **Lý do đề xuất thay thế**:
  - Đợt `27/11/2026`, do upstream chưa có bản dịch tiếng Việt cho Audio Sync Fallback nên ta tự tạo tạm 2 file XML này. Nay dịch giả chính của dự án (`blueocean2308`) đã đưa bản dịch tiếng Việt chính thức lên upstream (cùng với toàn bộ 414 chuỗi `strings_usenet.xml`).
  - **Đề xuất**: Nhận bản chính thức của upstream cho `autosync_toast_strings.xml` và `audio_sync_strings.xml` để đồng nhất văn phong toàn app và **loại bỏ hoàn toàn conflict lặp lại** ở các đợt đồng bộ tương lai.
  - > [!TIP]
    > **Điểm lưu ý nhỏ về thuật ngữ trong `values-vi/audio_sync_strings.xml`**: Bản dịch cộng đồng ở upstream đang dịch cả *voice detection* (Silero VAD) lẫn *speech recognition* (Sherpa-ONNX ASR) thành *"nhận diện giọng nói"* ở 3 chuỗi (`audio_sync_model_ready`, `audio_sync_model_failed`, `licenses_attributions_audio_sync_body`), trong khi bản tự dịch hôm 27/11 phân biệt rõ *"phát hiện giọng nói"* (VAD) và *"nhận diện lời thoại"* (ASR). Mặc định khi thực thi ta có thể **giữ nguyên bản upstream để sạch lịch sử git**, hoặc nếu bạn muốn độ chính xác kỹ thuật cao hơn ở 3 chuỗi này, báo lại để giữ 3 câu phân biệt VAD/ASR của bản 27/11.

### 3.3. Nâng cấp thư viện native `nuvio-libass-release.aar` lên `v0.0.15`
- **Phạm vi**: `composeApp/libs/nuvio-libass-release.aar`.
- **Thay thế**: Thay bản AAR cũ bằng bản `v0.0.15` (fork Laskco tối ưu hiệu năng render ASS/SSA). Không ảnh hưởng đến logic ẩn phụ đề TTS (`suppressMpvNativeSub`) hay tùy chỉnh font `PhimMoi`/`Oswald`.

### 3.4. Cải thiện bổ sung (Tăng cường an toàn cho code độc quyền của Fast khi chạy cùng Usenet)
1. **`PlayerScreenRuntimeSourceActions.kt` (hàm độc quyền `switchToTorrServerStream` & `switchToTorrServerEpisodeStream`)**:
   - Upstream đã bổ sung `UsenetPlayback.release(activeSourceUrl)` vào `switchToP2pSourceStream` và `switchToP2pEpisodeStream` để giải phóng phiên Usenet sidecar ngay khi đổi sang nguồn P2P trong trình phát.
   - **Đề xuất bổ sung tương tự**: Gọi thêm `UsenetPlayback.release(activeSourceUrl)` ngay sau `stopActiveP2pStream()` trong `switchToTorrServerStream` và `switchToTorrServerEpisodeStream` của Fast để tránh giữ kết nối NNTP/sidecar thừa khi người dùng chuyển từ nguồn Usenet sang nguồn TorrServer ngay trong Player.
2. **`StreamDestination.kt` (hàm `openSelectedStream`)**:
   - Khi một nguồn Usenet hoàn tất chuẩn bị (`prepared`) và gọi đệ quy `openSelectedStream(...)`, truyền thêm `isResolvedDebridCall = true` (giống luồng Debrid đã giải mã của Fast) để `LastSelectedStreamStore` chỉ ghi nhận mục release Usenet ban đầu thay vì ghi đè bằng link localhost tạm thời của Usenet engine.

---

## 🔧 4. Chiến lược Giải quyết Chính xác 10 File Hard Conflicts

Dựa trên phân tích khô bằng `git merge-tree --write-tree HEAD nuvio-src/cmp-rewrite`:

### A. Nhóm 7 File Code & Cấu hình

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | `androidApp/build.gradle.kts` | 1 | Cuối file: Fast có `RenameReleaseApksTask` + hook `finalizedBy(renameReleaseApks)`; Upstream thêm cấu hình Usenet native (`extra["usenetSdkDirectory"]`, `extra["usenetNdkVersion"]`, `apply(from = rootProject.file("native/usenet/android.gradle.kts"))`). *(Các phần `sourceSets` jniLibs/assets Usenet và `keepDebugSymbols += "**/libnuvio_usenet.so"` đã auto-merge sạch)* | **Giữ CẢ HAI**: đặt khối `apply(from = rootProject.file("native/usenet/android.gradle.kts"))` trước hoặc sau khối `RenameReleaseApksTask`; bảo toàn `com.nuvio.fast`, `hasReleaseSigning`, ABI splits, và `excludes` `libsherpa-onnx-c-api/cxx-api`. |
| 2 | `iosApp/Configuration/Version.xcconfig` | 1 | Fast: `177` / `1.3.1` vs Upstream: `162` / `1.1.0-beta.4`. | **Giữ bản Fast (`ours`)**: `CURRENT_PROJECT_VERSION=177` và `MARKETING_VERSION=1.3.1`. |
| 3 | `composeApp/src/commonMain/kotlin/com/nuvio/app/AppShellComponents.kt` | 1 | Khối `import`: Fast thêm `LiveTvChannel`, `LiveTvScreen` và giữ `NuvioProfile`, `ProfileBackgroundBackdrop`; Upstream xóa `NuvioProfile`, `ProfileBackgroundBackdrop` vì đã bỏ `AppLoadingContent`/`AppLaunchOverlay`. | **Hợp nhất sạch**: chỉ giữ `LiveTvChannel` và `LiveTvScreen`; **xóa** 2 import thừa `NuvioProfile`, `ProfileBackgroundBackdrop` để tránh warning unused import. |
| 4 | `composeApp/src/commonMain/kotlin/com/nuvio/app/StreamDestination.kt` | 3 | • **Hunk 1 (imports)**: `LastSelectedStreamStore` (Fast) vs `BUILT_IN_USENET_GROUP_ID`, `UsenetPlayback` (Upstream).<br>• **Hunk 2 (state)**: Fast đã **xóa** `PendingP2pStreamOpen` & `pendingP2pStreamOpen` (bỏ hộp thoại P2P Consent); Upstream thêm `usenetFallbackMessage` ngay trên `pendingP2pStreamOpen`.<br>• **Hunk 3 (`openSelectedStream`)**: `if (!isResolvedDebridCall) recordStreamSelectionSafely(stream)` (Fast) vs khối `if (stream.needsUsenetPreparation) { ... }` (Upstream). | • **Hunk 1**: Giữ cả 3 import.<br>• **Hunk 2**: **CHỈ** thêm `var usenetFallbackMessage by remember(route.launchId) { mutableStateOf<String?>(null) }` — **KHÔNG phục hồi `pendingP2pStreamOpen`** (nếu lấy sẽ lỗi biên dịch vì `PendingP2pStreamOpen` đã bị Fast xóa!).<br>• **Hunk 3**: Giữ `if (!isResolvedDebridCall) recordStreamSelectionSafely(stream)` ở đầu hàm, đặt khối `if (stream.needsUsenetPreparation)` ngay tiếp theo, và truyền `isResolvedDebridCall = true` trong lời gọi đệ quy `openSelectedStream(stream = prepared, ...)`. |
| 5 | `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt` | 1 | Khối `import`: `LiveTvChannel`, `LiveTvRepository` (Fast) vs `UsenetPlayback` (Upstream). | **Giữ CẢ HAI** import; đồng thời bổ sung `UsenetPlayback.release(activeSourceUrl)` vào 2 hàm `switchToTorrServerStream` & `switchToTorrServerEpisodeStream` của Fast (xem Mục 3.4). |
| 6 | `composeApp/src/commonMain/kotlin/com/nuvio/app/features/profiles/ProfileRepository.kt` | 1 | Trong `selectProfile()`: `TorrServerConfigRepository.onProfileChanged()` (Fast) vs `UsenetRepository.onProfileChanged()` (Upstream). | **Giữ CẢ HAI** lời gọi `onProfileChanged()` liên tiếp nhau (đồng thời giữ nguyên `preload()` và `UsenetRepository.removeProfile()` đã auto-merge từ upstream). |
| 7 | `composeApp/src/commonMain/kotlin/com/nuvio/app/features/settings/SettingsModels.kt` | 1 | Enum `SettingsPage`: `LiveTv`, `TorrServer` (Fast) vs `Usenet`, `UsenetSorting`, `UsenetDiagnostics`, `UsenetStats` (Upstream). *(Khối `SettingsPage.icon` đã auto-merge đủ cả 6 mục)* | **Giữ CẢ HAI**: giữ `LiveTv`, `TorrServer` và cả 4 enum `Usenet`, `UsenetSorting`, `UsenetDiagnostics`, `UsenetStats`. |

### B. Nhóm 3 File Tài nguyên Tiếng Việt (`values-vi/*.xml`)

| # | Tệp xung đột | Loại Conflict | Phân tích đối chiếu (Python XML AST) | Cách giải quyết chính xác |
| :-: | :--- | :---: | :--- | :--- |
| 8 | `values-vi/strings.xml` | Content | Local: `2.666` strings (`125` keys độc quyền Fast), `6` plurals, `0` dups.<br>Upstream: `2.553` strings (`12` keys mới cho Night Mode & P2P Memory-Only + `1` câu rút gọn wording `settings_continue_watching_click_action_description`), `6` plurals, `0` dups.<br>**0 key bị cả hai bên sửa khác nhau!** | **Smart XML Merge**: giữ trọn **125 keys riêng của Fast**, nạp đủ **12 keys mới** của Upstream và 1 câu sửa gọn từ Upstream ➔ kết quả chính xác **2.678 strings, 6 plurals, 0 duplicate keys**. |
| 9 | `values-vi/audio_sync_strings.xml` | Add/Add | Cả 2 bên đều có đủ **20 keys** giống tên nhau (bản Fast tạo tạm ngày 27/11 vs bản cộng đồng chính thức từ upstream ngày 28/11). | **Chấp nhận bản Upstream** để thống nhất văn phong & tránh conflict về sau *(ghi chú lựa chọn tinh chỉnh 3 câu VAD/ASR ở Mục 3.2)*. |
| 10 | `values-vi/autosync_toast_strings.xml` | Content | Cả 2 bên đều có đủ **8 keys** giống tên nhau (khác biệt nhỏ về cách diễn đạt tự nhiên). | **Chấp nhận bản Upstream** để đồng bộ lâu dài. |

> [!TIP]
> **Tin vui về Việt hóa Usenet**: Upstream đã kèm sẵn file mới `values-vi/strings_usenet.xml` với **414/414 strings và 1/1 plurals** (`0` chuỗi thiếu so với `values/strings_usenet.xml`), sẽ được tự động thêm sạch sẽ trong quá trình merge!

---

## 🔍 5. Rà soát Semantic Conflicts & 28 File Auto-Merged Trọng yếu

Các tệp dưới đây Git có thể tự động gộp không báo conflict text, nhưng **BẮT BUỘC** phải kiểm định ngữ nghĩa sau khi chạy `git merge --no-commit --no-ff`:

> [!WARNING]
> **Điểm nóng #1 — Tải binary Usenet Engine trong lúc build Android (`native/usenet/android.gradle.kts`)**:
> - `androidApp/build.gradle.kts` gọi `apply(from = rootProject.file("native/usenet/android.gradle.kts"))`, nối 4 task `buildUsenet*` (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`) vào `preBuild`.
> - Mặc định `buildUsenetFromSource = false`, Gradle sẽ tự tải 4 file `libnuvio_usenet-<abi>.so` từ GitHub Release `usenet-native-6c8777f42d41a67a` vào `native/usenet/prebuilt/<abi>/libnuvio_usenet.so` (đã có trong `native/usenet/.gitignore`) và kiểm chứng SHA-256.
> - **Yêu cầu môi trường**: Lần build đầu tiên sau merge **cần kết nối Internet tới GitHub** để tải prebuilt (chỉ tốn 1 lần vì lưu cache trong `native/usenet/prebuilt/`). Không cần cài Go hay NDK.
> - Cần xác minh sau khi build `assembleFullDebug` rằng `libnuvio_usenet.so` xuất hiện trong `jniLibs` và `RenameReleaseApksTask` không bị ảnh hưởng.

> [!WARNING]
> **Điểm nóng #2 — Tương tác `NightModeAudioProcessor` với TTS Offline (`PlayerEngine.android.kt` & `PlaybackAudioSettings.kt`)**:
> - `NightModeAudioProcessor` được gắn sau `GainAudioProcessor` trong `DefaultAudioSink` của ExoPlayer (và khi `NightMode.OFF` chỉ copy pass-through zero-latency).
> - TTS Offline (`SubtitleTtsPlayer.android.kt`) phát PCM qua `AudioTrack` riêng hoàn toàn độc lập với ExoPlayer audio sink ➔ **không xung đột**, không làm méo giọng Piper/Google Speech.
> - Trong `PlaybackAudioSettings.kt`, mục *Chế độ ban đêm* chèn ở nhóm cài đặt phía trên, còn `PlaybackAudioTtsSettings(isTablet = isTablet)` của Fast nằm cuối cột ➔ cần rà soát lại file sau auto-merge để đảm bảo thứ tự hiển thị & biên dịch chuẩn.

| Nhóm tệp Auto-Merged | Tệp cần kiểm tra | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Build & Dependencies** | `composeApp/build.gradle.kts`, `androidApp/build.gradle.kts` | Xác nhận vẫn dùng 1 file `implementation(files("libs/sherpa-onnx-1.13.8.aar"))` cục bộ (không tái sinh `DownloadAudioSyncRuntimeTask`), có thêm `com.google.re2j:re2j:1.8` & `io.mockk:mockk:1.13.12`, giữ `androidx.documentfile` và fallback Supabase URLs của Fast. |
| **Player Engine & Runtime** | `PlayerEngine.android.kt`, `PlayerEngine.kt`, `PlayerScreenModalHosts.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimeState.kt`, `PlayerScreenRuntimeUi.kt`, `PlayerSettingsRepository.kt`, `PlayerSettingsStorage.*`, `SubtitleAudioModels.kt` | Xác nhận: (1) `AudioSyncTaps.wrapExtractors` vẫn giữ điều kiện tối ưu tránh overhead cho TTS; (2) `suppressMpvNativeSub = styled || hideVisual` (ẩn phụ đề TTS trên libmpv) còn nguyên; (3) `NightMode` tích hợp đủ ở `ExoPlayerSurface`, `AudioTrackModal`, `PlayerScreenModalHosts`; (4) `UsenetPlayback.release()` & `markStartup()` / `onFirstFrame()` hoạt động song song với Live TV & TorrServer; (5) mọi cuộc gọi `PlayerStreamsRepository.loadSources` / `loadEpisodeStreams` truyền `parentMetaId` chuẩn (tham số có default `null`). |
| **AppShell & Profiles** | `AppGate.kt`, `MainAppContent.kt`, `MainActivity.kt` | Xác nhận `MainActivity.kt` khởi tạo cả `UsenetPlatform.initialize(applicationContext)` lẫn các Storage độc quyền của Fast (`SubtitleTtsStorage`, `LiveTvStorage`, `TorrServerSettingsStorage`, `StreamBadgeSettingsStorage`); `MainAppContent.kt` còn nguyên nhánh điều hướng `LiveTv` và không còn lời gọi mồ côi tới `AppLaunchOverlay`/`AppLoadingContent`. |
| **Settings & Search** | `SettingsScreen.kt`, `SettingsSearch.kt`, `LicensesAttributionsPage.kt`, `PlaybackAudioSettings.kt` | Xác nhận `SettingsScreen.kt` (cả Mobile lẫn Tablet) xử lý đầy đủ 6 trang (`LiveTv`, `TorrServer`, `Usenet`, `UsenetSorting`, `UsenetDiagnostics`, `UsenetStats`) không thiếu nhánh `when`; `SettingsSearch.kt` tìm thấy cả TTS/LiveTV/TorrServer lẫn Night Mode & Usenet; `LicensesAttributionsPage.kt` giữ đầy đủ bản quyền. |
| **P2P & Streams** | `P2pStreaming.kt`, `StreamModels.kt`, `StreamsScreen.kt`, `WatchProgressRepository.kt`, `HomeRepository.kt`, `MetaDetailsModels.kt` | Xác nhận `P2pStreaming.kt` có `P2pCacheSize.MEMORY_ONLY` + `p2pMemoryStorageCapacityBytes()`, đồng thời giữ trọn logic tự tắt TorrServer khi bật P2P, các field preload của `P2pStreamingState.Buffering`, và `formatP2pSpeed` (`Mbps`/`Kbps`/`bps`); `StreamModels.kt` loại trừ `!isUsenet` khỏi `isTorrentStream` để TorrServer không bắt nhầm link NZB; `StreamsScreen.kt` tự động hiển thị được `StreamLabelBadge` của Usenet. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

Trong suốt quá trình merge và nghiệm thu, toàn bộ các hạng mục sau **KHÔNG ĐƯỢC PHÉP BỊ MẤT HOẶC HỎNG**:

- [ ] **TTS Offline toàn diện**: Google Speech + Piper ONNX (`PiperModelManager.android.kt` bao gồm commit `0398f9cbe` mới nhất) + `SubtitleTtsTimingCalculator` + `EnglishToVietnameseTransliterator` + `tts_en_vi_dict.tsv` + `PlaybackAudioTtsSettings.kt` + nút điều khiển TTS ngoài Player + ẩn phụ đề khi TTS đọc (ExoPlayer & libmpv) + 9 test suites TTS.
- [ ] **Live TV**: Tab `AppScreenTab.LiveTv` trong `AppShellComponents.kt`, `LiveTvScreen`, `LiveTvSettingsPage.kt`, `LiveTvRepository`, `showLiveChannelsPanel` trong Player, `SettingsPage.LiveTv`.
- [ ] **TorrServer**: `TorrServerSettingsPage.kt`, `TorrServerService`, `TorrServerRemoteApi`, `TorrentFilePickerDialog.kt`, `openTorrServerStream`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, `prepareTorrServerFilePicker`, `TorrServerConfigRepository.onProfileChanged()`, tự tắt TorrServer khi bật P2P, bỏ hộp thoại `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [ ] **UX Streams & Giao diện**: `LastSelectedStreamStore` (ghi nhớ & tự cuộn về stream đã chọn), `lowEndModeEnabled`, font `PhimMoi`/`Oswald`, range viền phụ đề `1..10`, nút `+ Thêm phụ đề`, tùy chỉnh `StreamBadgeSettingsRepository`.
- [ ] **Mạng & Xác thực**: `IPv4FirstDns`, `TraktPkce` / Trakt OAuth PKCE, Simkl OAuth V2, fallback Supabase URLs trong `composeApp/build.gradle.kts`.
- [ ] **Đóng gói & Phát hành**: `applicationId = "com.nuvio.fast"` (`com.nuvio.fast.debug`), `hasReleaseSigning` fallback debug, `RenameReleaseApksTask`, `iosApp/Configuration/Version.xcconfig` (`1.3.1` / `177`), `store.json` riêng, `scripts/publish_release.py`, `release.bat`, 125 keys tiếng Việt riêng trong `values-vi/strings.xml`.

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Backup & Nhánh merge"] --> T2["TASK-02: Merge & Xử lý 7 Code/Config Conflicts"]
    T2 --> T3["TASK-03: Smart Merge 3 XML values-vi"]
    T3 --> T4["TASK-04: Rà soát Semantic & Cải thiện TorrServer/Usenet"]
    T4 --> T5["TASK-05: Unit Test (~380+ suites) & Build FullDebug"]
    T5 --> T6["TASK-06: Commit Merge, FF main & Báo cáo Nghiệm thu"]
```

### 🔹 Task 1 (`TASK-SYNC-261202-01`): Chuẩn bị An toàn & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- [ ] Xác minh `git status` sạch tại `0398f9cbe`.
- [ ] Tạo nhánh sao lưu `backup/pre-upstream-merge-20261202` tại `HEAD`.
- [ ] Tạo và chuyển sang nhánh làm việc `merge/upstream-20261202`.

### 🔹 Task 2 (`TASK-SYNC-261202-02`): Thực thi Merge & Giải quyết 7 File Code/Config Hard Conflicts
**Phụ trách**: `backend-specialist`
- [ ] Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- [ ] Giải quyết sạch 7 file Hard Conflict theo đúng Bảng 4.A:
  - `androidApp/build.gradle.kts` (giữ `RenameReleaseApksTask` + thêm Usenet native script).
  - `iosApp/Configuration/Version.xcconfig` (giữ `177` / `1.3.1`).
  - `AppShellComponents.kt` (giữ import `LiveTv*`, xóa import thừa `NuvioProfile`/`ProfileBackgroundBackdrop`).
  - `StreamDestination.kt` (giữ `LastSelectedStreamStore`, CHỈ lấy `usenetFallbackMessage` và KHÔNG phục hồi `pendingP2pStreamOpen`, hợp nhất `openSelectedStream` với `isResolvedDebridCall = true` cho lời gọi đệ quy Usenet).
  - `PlayerScreenRuntimeSourceActions.kt` (giữ import `LiveTv*` + `UsenetPlayback`).
  - `ProfileRepository.kt` (giữ cả `TorrServerConfigRepository.onProfileChanged()` + `UsenetRepository.onProfileChanged()`).
  - `SettingsModels.kt` (giữ `LiveTv`, `TorrServer` + 4 enum `Usenet*`).

### 🔹 Task 3 (`TASK-SYNC-261202-03`): Smart XML Merge cho 3 File Tiếng Việt (`values-vi/*.xml`)
**Phụ trách**: `frontend-specialist`
- [ ] Merge thông minh `values-vi/strings.xml`: giữ trọn 125 keys riêng của Fast + nạp đủ 12 keys mới (Night Mode, P2P Memory-Only Cache) + 1 câu rút gọn từ upstream = **2.678 strings, 6 plurals**.
- [ ] Giải quyết `values-vi/audio_sync_strings.xml` và `values-vi/autosync_toast_strings.xml` theo bản chính thức từ upstream (hoặc giữ tinh chỉnh 3 câu VAD/ASR nếu người dùng yêu cầu trước khi chạy).
- [ ] Chạy script Python kiểm định toàn bộ thư mục `values-vi/*.xml` (bao gồm `strings_usenet.xml` mới): xác nhận XML well-formed 100%, **0 duplicate keys**, không sót chuỗi thiếu so với `values/`.

### 🔹 Task 4 (`TASK-SYNC-261202-04`): Rà soát Semantic Conflicts & Cải thiện An toàn Tích hợp
**Phụ trách**: `backend-specialist` / `quality-inspector`
- [ ] Bổ sung `UsenetPlayback.release(activeSourceUrl)` vào `switchToTorrServerStream` và `switchToTorrServerEpisodeStream` trong `PlayerScreenRuntimeSourceActions.kt`.
- [ ] Rà soát toàn bộ 28 file auto-merged trọng yếu (đặc biệt: `composeApp/build.gradle.kts`, `PlayerEngine.android.kt`, `PlaybackAudioSettings.kt`, `SettingsScreen.kt`, `SettingsSearch.kt`, `P2pStreaming.kt`, `StreamModels.kt`, `AppGate.kt`, `MainAppContent.kt`, `MainActivity.kt`, `store.json`).
- [ ] Kiểm tra `git diff --check` đảm bảo không còn conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`) hay lỗi khoảng trắng.

### 🔹 Task 5 (`TASK-SYNC-261202-05`): Kiểm thử Tự động Toàn diện & Biên dịch Android Full Debug
**Phụ trách**: `test-engineer`
- [ ] Chạy toàn bộ Unit Test suite Android Host (dự kiến **~380+ suites**, gồm 24 suite mới của Usenet/NightMode/MatroskaChapter/ReleaseDate + 9 suite TTS + toàn bộ suite hiện có):
  ```powershell
  .\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain
  ```
  *Tiêu chí đạt*: **100% PASS (0 failures, 0 errors)**.
- [ ] Biên dịch và đóng gói Android Full Debug (xác minh Gradle tải & kiểm chứng SHA-256 `libnuvio_usenet.so` thành công, tương thích `nuvio-libass-release.aar` v0.0.15, không lỗi duplicate class/native lib với `sherpa-onnx-1.13.8.aar`, đóng gói đủ `tts_en_vi_dict.tsv` & `silero_vad_v5_16k.bin`):
  ```powershell
  .\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain
  ```
  *Tiêu chí đạt*: **`BUILD SUCCESSFUL`** và kiểm tra nội dung APK có đủ `libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `tts_en_vi_dict.tsv`, `silero_vad_v5_16k.bin`.
- [ ] *(Khuyến nghị kiểm thử thủ công trên thiết bị/giả lập sau khi build)*:
  1. Chuyển đổi Profile ➔ xác nhận chuyển mượt qua shared launch screen, cấu hình TorrServer & Usenet tải đúng theo profile.
  2. Vào *Cài đặt ➔ Tích hợp ➔ Usenet* & *Cài đặt ➔ Phát lại ➔ Âm thanh* (kiểm tra đồng thời mục **Chế độ ban đêm** và **Thuyết minh phụ đề AI (TTS)** còn đầy đủ).
  3. Vào *Cài đặt ➔ Live TV* và *Cài đặt ➔ TorrServer* ➔ xác nhận hoạt động bình thường.
  4. Mở phim với **Night Mode** bật + **Piper TTS** bật ➔ xác nhận âm thanh ổn định, không crash, nút Audio Night Mode hiển thị trong `AudioTrackModal`.

### 🔹 Task 6 (`TASK-SYNC-261202-06`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- [ ] Commit merge chuẩn hóa trên `merge/upstream-20261202`:
  `Merge nuvio-src/cmp-rewrite (27/11/2026 - 02/12/2026, 112 commits -> 81e9cc60d)`
- [ ] Fast-forward vào `main`, cập nhật trạng thái hoàn tất trong `task.md` và `PLAN-merge-upstream-20261202.md`.
- [ ] Xuất báo cáo nghiệm thu chi tiết toàn bộ xung đột đã giải quyết, phần code mới đã thay thế/cải thiện, kết quả test/build thực tế và danh sách xác nhận bảo toàn tùy chỉnh.

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Lỗi biên dịch `StreamDestination.kt` nếu kéo nhầm `pendingP2pStreamOpen`** | **Rất Cao** | Đã phát hiện trước bằng `git merge-tree`; chỉ nhận `usenetFallbackMessage`, tuyệt đối không khôi phục `pendingP2pStreamOpen` vì `PendingP2pStreamOpen` đã bị Fast loại bỏ. |
| **Tải prebuilt `libnuvio_usenet.so` từ GitHub lỗi mạng / timeout khi build** | **Cao** | Đảm bảo máy có kết nối Internet khi chạy `assembleFullDebug`; prebuilt chỉ tải 1 lần và cache tại `native/usenet/prebuilt/` với kiểm chứng SHA-256 chặt chẽ. |
| **Rò rỉ phiên Usenet sidecar khi đổi sang nguồn TorrServer trong Player** | Trung bình | Chủ động bổ sung `UsenetPlayback.release(activeSourceUrl)` vào `switchToTorrServerStream` và `switchToTorrServerEpisodeStream` của Fast. |
| **Ghi đè `LastSelectedStreamStore` bằng URL localhost tạm của Usenet engine** | Trung bình | Truyền `isResolvedDebridCall = true` khi gọi đệ quy `openSelectedStream` cho stream Usenet đã chuẩn bị. |
| **Xung đột duplicate keys hoặc mất 125 chuỗi tiếng Việt độc quyền của Fast** | Trung bình | Dùng Smart XML Merge có kiểm định AST bằng Python (`0` duplicates, xác minh đủ `2.678` strings / `6` plurals trong `values-vi/strings.xml` và `414` strings trong `values-vi/strings_usenet.xml`). |
| **Mất tương thích `RenameReleaseApksTask` hoặc đóng gói APK khi thêm `native/usenet/android.gradle.kts`** | Thấp | Xác minh `androidApp/build.gradle.kts` giữ nguyên cả 2 khối và kiểm chứng trực tiếp bằng `:androidApp:assembleFullDebug`. |
