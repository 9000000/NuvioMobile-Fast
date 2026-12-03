# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`02/12/2026` ➔ `03/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261203`  
> **Trạng thái**: SẴN SÀNG THỰC THI (Chờ phê duyệt)  
> **Người lập**: Agent mon  
> **Ngày lập**: 03/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `81e9cc60d` (`2026-12-02`, `fix(i18n): update Portuguese strings` — đã đồng bộ ở đợt `PLAN-merge-upstream-20261202`)  
> **Đỉnh upstream mới nhất**: `228e1fab9` (`2026-12-02`, `fix(subtitles): show device languages in the subtitle language list`)  
> **Đỉnh local hiện tại**: `1347ff74e` (`main`, `ahead 1 / behind 1` so với `origin/main` do `1a953c3ab` PR #1 trên GitHub đã merge `63f69cd65`)  
> **Quy mô thay đổi upstream**: **42 commits** (**8** first-parent commits/merges), **137 files** (`+2.716 / -658` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`)**: **3 file Hard Conflict** (`PlayerEngine.android.kt`, `PlayerScreenRuntimeSourceActions.kt`, `values-vi/strings.xml`) + **2 Critical Semantic Conflicts** + **~27 file Auto-Merged**

---

## 🎯 1. Mục tiêu Cốt lõi & Hiện trạng Working Tree

### Mục tiêu
1. Cập nhật đầy đủ toàn bộ **42 commit mới nhất** từ `nuvio-src/cmp-rewrite` (`81e9cc60d..228e1fab9`) vào nhánh `main` của `NuvioMobile-Fast`.
2. Giải quyết triệt để **3 file Hard Conflict** và xử lý dứt điểm **2 Critical Semantic Conflicts** phát hiện qua `git merge-tree`:
   - **Trùng khai báo `val drmSessionManagerProvider` trong `PlayerEngine.android.kt`** giữa **Add-on ClearKey DRM** (`ClearKeyDrmSessionManager`, PR #2802) của Upstream và **Live TV DRM** (`AndroidPlayerDrmHelper`) của Fast.
   - **Thiếu đếm `countEpisodeSwitch(isAutoPlay)` cho luồng phát TorrServer** trong `PlayerScreenRuntimeSourceActions.kt` đối với tính năng **"Bạn vẫn đang xem chứ?"** (`Are You Still Watching?`, PR #2206).
3. **Bảo toàn 100%** mọi tùy chỉnh độc quyền của `NuvioMobile-Fast`:
   - **Live TV** (bao gồm `AndroidPlayerDrmHelper`, `ClearKeyDrmUtil`, `drmType`/`drmKey`, tab `LiveTv`, `PlayerLiveChannelsPanel`).
   - **TorrServer** (`prepareTorrServerFilePicker`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, tự tắt TorrServer khi bật P2P, tốc độ `Mbps`/`Kbps`, giải phóng `UsenetPlayback.release()`).
   - **TTS Offline** (Google Speech + Piper ONNX + `PiperModelManager.android.kt` + Timing Sync + Phiên âm `tts_en_vi_dict.tsv` + ẩn phụ đề ExoPlayer/libmpv).
   - **UX & Cấu hình Fast**: `LastSelectedStreamStore`, `lowEndModeEnabled` trong `ThemeSettingsStorage`/`SettingsScreen`, nút `+ Thêm phụ đề` trong `SubtitleModal`, Font `PhimMoi`/`Oswald`, viền `1..10`, Trakt PKCE / Simkl OAuth V2, `com.nuvio.fast`, `RenameReleaseApksTask`, `Version.xcconfig` (`1.3.2` / `178`), `store.json` riêng, và **125 chuỗi tiếng Việt độc quyền**.
4. Nâng cấp hoặc thay thế hợp lý những phần code mới tốt hơn của Upstream (nâng Compose/Material3 lên `1.13.0` bản chính thức, kéo-thả sắp xếp Addons, bảng phụ đề đặt trên cùng, tra cứu ngôn ngữ `O(1)`, ClearKey DRM không cần PSSH) và báo cáo chi tiết từng điểm thay thế.

### Hiện trạng Working Tree & Phân nhánh `origin/main`
- File `PLAN-merge-upstream-20261202.md` đang hiện `M` chỉ do lệch CRLF/LF (`git diff --ignore-cr-at-eol` trống).
- Nhánh `main` đang ở `1347ff74e` (`ahead 1, behind 1` so với `origin/main`):
  - `origin/main` có merge commit `1a953c3ab` (*Merge pull request #1 from 9000000/merge/upstream-20261202*, hợp nhất `63f69cd65`), còn local `main` có commit docs `1347ff74e` (`PLAN-merge-upstream-20261202.md`, `task.md`) nối sau `63f69cd65`.

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Khôi phục CRLF thuần túy ở `PLAN-merge-upstream-20261202.md` (`git restore PLAN-merge-upstream-20261202.md`), đồng bộ sạch với `origin/main` (`git merge --no-edit origin/main` — chỉ khép lại đồ thị lịch sử PR #1 mà không đổi mã nguồn), rồi tạo nhánh sao lưu `backup/pre-upstream-merge-20261203`.
> - Thực hiện toàn bộ quá trình merge upstream, giải quyết conflict, Việt hóa bổ sung 10 chuỗi mới, chạy Unit Test và build APK trên nhánh làm việc riêng `merge/upstream-20261203`.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 8 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **ClearKey DRM cho Add-on (`behaviorHints.clearKeys`)** | PR #2802 (`4fe61a5f6`, 4 commits) | `StreamClearKeys.kt`, `ClearKeyDrmSessionManager.kt`, `ClearKeyLavfOptions.kt`, `StreamModels.kt`, `StreamParser.kt`, `StreamDestination.kt`, `PlayerEngine.*`, `MPVPlayerBridge.swift`, `PlayerScreenRuntimePlaybackActions.kt`, +2 test suites | Giải mã ClearKey nội bộ trên cả Android (ExoPlayer + libmpv, tự giữ HLS encrypted trên ExoPlayer) và iOS (MPV lavf options), tự tiêm `COMMON_PSSH_UUID` cho MP4/DASH thiếu PSSH hoặc mang PSSH Widevine-only, chặn gửi link ClearKey ra external player. | **Chấp nhận 100%** + **Hợp nhất an toàn** với `AndroidPlayerDrmHelper` (Live TV DRM) trong `PlayerEngine.android.kt` |
| 2 | **Lời nhắc "Bạn vẫn đang xem chứ?" (`Are You Still Watching?`)** | PR #2206 (`b3649d97f`, 13 commits) | `PlayerStillWatching.kt`, `PlayerPlaybackOverlays.kt`, `PlaybackUpNextSettings.kt`, `PlayerSettingsRepository.kt`, `PlayerSettingsStorage.*`, `PlayerScreenRuntime*`, `SettingsSearch.kt`, +1 test suite | Sau `N` tập tự động chuyển liên tiếp (`2..6`, mặc định `3`), tạm dừng phát và hiện hộp đếm ngược 60s hỏi tiếp tục hay thoát (trừ chế độ Party khách hoặc Live TV). | **Chấp nhận 100%** + Bổ sung truyền `isAutoPlay` vào luồng **TorrServer** để đồng bộ hành vi đếm tập |
| 3 | **Trang chủ theo thứ tự Addons & Kéo thả sắp xếp Addons** | PR #2851 (`2cfdc03e8`, 3 commits) | `NuvioReorderableList.kt`, `AddonListRows.kt`, `HomeCatalogAddonsOrder.kt`, `SettingsReorder.kt`, `AddonsScreen.kt`, `HomescreenSettingsPage.kt`, `HomeCatalogSettingsRepository.kt`, `SettingsComponents.kt`, `SettingsScreen.kt`, +2 test suites | Thay nút mũi tên lên/xuống cũ bằng thao tác kéo thả trực quan để sắp xếp thứ tự Addons, và thêm tùy chọn *"Theo thứ tự Addons"* cho các danh mục Trang chủ. | **Chấp nhận 100%** *(tốt hơn hẳn UX mũi tên cũ; xóa an toàn 2 key `addons_move_up` / `addons_move_down` đã bỏ)* |
| 4 | **Thứ tự phụ đề Addon, Bảng phụ đề lên trên, Guard lọc ưu tiên & Ngôn ngữ thiết bị** | PR #2835 (`b23938e88`), PR #2849 (`38d623522`), `8da8f4fd9`, `228e1fab9` | `SubtitleModal.kt`, `SubtitleSelectionModel.kt`, `PlaybackSubtitleSettings.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimeUi.kt`, `SubtitleRepository.kt` | Giữ đúng thứ tự addon khi tải và tự chọn lại phụ đề addon sau khi load xong; đưa bảng phụ đề lên top-start như TV; chặn bật *"Chỉ hiện ngôn ngữ ưu tiên"* khi chưa chọn ngôn ngữ ưu tiên/phụ; bổ sung ngôn ngữ thiết bị vào danh sách ngôn ngữ phụ đề; đổi empty state từ nút *Tap to fetch subtitles* sang *Không tìm thấy phụ đề*. | **Chấp nhận 100%** *(nút `+ Thêm phụ đề` của Fast vẫn giữ nguyên ngay đầu cột)* |
| 5 | **Tối ưu hiệu năng tra cứu & chuẩn hóa ngôn ngữ** | PR #2785 (`fd690b005`, `2f1336879`) | `PlayerLanguagePreferences.kt`, `PlayerLanguagePreferencesTest.kt` | Tiền biên dịch `WhitespaceRunRegex`, sắp xếp sẵn `LanguageNameAliasesLongestFirst` và lập map `LanguageLabelResByNormalizedCode` (`by lazy`) giúp tra cứu tên ngôn ngữ `O(1)`. | **Thay thế 100%** *(tối ưu CPU/RAM khi mở modal phụ đề/âm thanh)* |
| 6 | **Nhận diện User-Agent cho Nuvio Addon/Plugin** | PR #2837 (`6aaeae4cb`, `55cdc3931`) | `AddonPlatform.android.kt`, `AddonRepository.kt`, `PluginRuntime.kt`, `FetchBridge.kt`, `PluginModels.kt` | Gửi header `User-Agent` nhận diện Nuvio cho các yêu cầu addon/plugin. | **Chấp nhận 100%** |
| 7 | **Biểu tượng Gold cho Supporters & Sửa áp dụng Theme khi chạm Profile** | `5321f0659`, `36b768c9a` | `AppIconOption.kt`, `AppIconActivities.kt`, `AndroidManifest.xml`, `AppIconRepository.kt`, `ThemeSettingsRepository.kt`, `ThemeSettingsStorage.*`, `LaunchScreen.kt`, `AppGate.kt`, iOS `AppIconGold.appiconset` | Thêm icon `Gold`, tự khôi phục icon gốc nếu mất quyền supporter, và áp dụng ngay theme riêng của từng profile ngay khi chạm chọn profile. | **Chấp nhận 100%** *(giữ nguyên `lowEndModeEnabled` trong `ThemeSettingsStorage.android.kt` & `ThemeSettingsRepository.kt`)* |
| 8 | **Nâng cấp Compose Multiplatform & Material3 lên bản chính thức `1.13.0`** | `617997e53` | `gradle/libs.versions.toml`, `iosApp/.../Package.resolved` | Chuyển `composeMultiplatform` và `material3` từ `1.13.0-beta01` sang bản ổn định `1.13.0`. | **Thay thế 100%** |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi chỗ code mới tốt hơn và thay thế/cải thiện vào mã nguồn hiện tại:

### 3.1. Hợp nhất và chuẩn hóa DRM Session Manager (`PlayerEngine.android.kt`)
- **Hiện trạng & Xung đột ẩn**:
  - Fast đang có `AndroidPlayerDrmHelper` (`drmType`, `drmKey`) phục vụ **Live TV DRM** (hỗ trợ Widevine remote URL, PlayReady remote URL, ClearKey remote URL / JSON / `?id=kid:key` kèm `User-Agent = DEFAULT_IPTV_USER_AGENT` và `setPlayClearSamplesWithoutKeys(true)`).
  - Upstream PR #2802 thêm `ClearKeyDrmSessionManager` (`clearKeys`) phục vụ **Add-on streams** (`behaviorHints.clearKeys`), có cơ chế tự đóng gói `C.COMMON_PSSH_UUID` cho mọi track video/audio kể cả khi MPD/MP4 thiếu `default_KID` hoặc chỉ báo hiệu Widevine/PlayReady.
  - Khi `git merge-tree` chạy tự động, cả hai đều tạo biến tên `val drmSessionManagerProvider` trong `ExoPlayerSurface`, dẫn tới **trùng biến (lỗi biên dịch!)**.
- **Phương án thay thế/hợp nhất**:
  - Gộp làm **1** biến duy nhất `val drmSessionManagerProvider = remember(clearKeys, drmType, drmKey, sanitizedSourceHeaders)`:
    - Nếu `clearKeys != null` (luồng Add-on có ClearKey): dùng `ClearKeyDrmSessionManager(clearKeys)`.
    - Ngược lại (`clearKeys == null`): gọi `AndroidPlayerDrmHelper.createDrmSessionManagerProvider(drmType, drmKey, sanitizedSourceHeaders)` cho Live TV.
  - Ở Hunk 1 của `PlayerEngine.android.kt` (`if (!sourceAudioUrl.isNullOrBlank())`): **giữ code của Fast** đã áp dụng `drmSessionManagerProvider?.let(::setDrmSessionManagerProvider)` cho `val mediaSourceFactory` chung ở trên (cho cả `getAssMediaSourceFactoryCompat()` lẫn `DefaultMediaSourceFactory`), loại bỏ khối khai báo `val mediaSourceFactory` lặp bên trong `if` của upstream.

### 3.2. Thay thế nút mũi tên & nâng cấp giao diện/hiệu năng từ Upstream
1. **Kéo thả Addons thay nút mũi tên (`AddonsScreen.kt` + `SettingsComponents.kt`)**:
   - Thay thế thao tác bấm lên/xuống rời rạc bằng `NuvioReorderableList` (kéo thả trực tiếp), đồng thời xóa 2 string resource không còn dùng (`addons_move_up`, `addons_move_down`).
2. **Đưa bảng phụ đề lên Top-Start & bỏ nút `Tap to fetch subtitles` (`SubtitleModal.kt`)**:
   - Thay vị trí căn dưới (`BottomStart`) bằng `TopStart` đồng bộ giao diện TV, xóa callback `onFetchAddonSubtitles` và key `compose_player_fetch_subtitles` (chuyển sang `compose_player_no_subtitles_found`).
   - **Bảo toàn**: Nút `+ Thêm phụ đề` (`SubtitleImportRow`) và các thiết lập TTS/Font/Outline của Fast được giữ nguyên hoàn toàn.
3. **Tra cứu ngôn ngữ `O(1)` (`PlayerLanguagePreferences.kt`) & Compose `1.13.0` (`libs.versions.toml`)**:
   - Thay thế việc sort `LanguageNameAliases` và quét `AvailableLanguageOptions` mỗi lần gọi hàm bằng các bảng tiền tính toán (`LanguageNameAliasesLongestFirst`, `LanguageLabelResByNormalizedCode`) và regex tĩnh `WhitespaceRunRegex`.
   - Nâng cấp `composeMultiplatform` & `material3` từ `1.13.0-beta01` lên `1.13.0` bản ổn định.

### 3.3. Cải thiện bổ sung cho code độc quyền của Fast (`PlayerScreenRuntimeSourceActions.kt`)
- **Tính năng "Bạn vẫn đang xem chứ?" trên TorrServer**:
  - Upstream đã cập nhật `switchToEpisodeStream`, `switchToP2pEpisodeStream` và `switchToDownloadedEpisode` nhận `isAutoPlay: Boolean = false` để gọi `countEpisodeSwitch(isAutoPlay)`.
  - **Đề xuất cải thiện cho Fast**: Cập nhật chữ ký `switchToTorrServerEpisodeStream(..., isAutoPlay: Boolean = false)` để gọi `countEpisodeSwitch(isAutoPlay)` ngay khi chuyển tập qua TorrServer, và truyền `isAutoPlay` từ `switchToEpisodeStream` vào `prepareTorrServerFilePicker(stream, episode, isAutoPlay)` (để khi `infoHash == null` hoặc auto-switch vẫn đếm chính xác số tập liên tiếp).

---

## 🔧 4. Chiến lược Giải quyết Chính xác 3 File Hard Conflicts

Dựa trên kiểm tra thực tế từng hunk trong `git merge-tree --write-tree`:

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | [PlayerEngine.android.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/PlayerEngine.android.kt) | 2 Hard + 1 Semantic | • **Hunk 1 (~dòng 488)**: Fast đã kéo `val mediaSourceFactory` lên trên `if (!sourceAudioUrl.isNullOrBlank())` (và áp `drmSessionManagerProvider` cho cả `getAssMediaSourceFactoryCompat()`); Upstream khai báo lại `val mediaSourceFactory` bên trong `if`.<br>• **Hunk 2 (~dòng 705)**: Khác biệt format xuống dòng tại `DefaultMediaSourceFactory(...).apply { drmSessionManagerProvider?.let(::setDrmSessionManagerProvider) }`.<br>• **Semantic (~dòng 318 vs 368)**: Trùng tên biến `val drmSessionManagerProvider` giữa `clearKeys` (Upstream) và `AndroidPlayerDrmHelper` (Fast). | • **Hunk 1**: Giữ bản Fast (xóa khối `val mediaSourceFactory` trùng bên trong `if`).<br>• **Hunk 2**: Giữ 1 khối sạch `.apply { drmSessionManagerProvider?.let(::setDrmSessionManagerProvider) }`.<br>• **Semantic**: Hợp nhất thành **1** `val drmSessionManagerProvider = remember(clearKeys, drmType, drmKey, sanitizedSourceHeaders)` ưu tiên `clearKeys` (`ClearKeyDrmSessionManager`) rồi fallback `AndroidPlayerDrmHelper.createDrmSessionManagerProvider(...)`. |
| 2 | [PlayerScreenRuntimeSourceActions.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt) | 1 | Trong `switchToEpisodeStream` (~dòng 500): Fast có nhánh `if (TorrServerConfigRepository.uiState.value.enabled) { prepareTorrServerFilePicker(stream, episode); return }` trước `switchToP2pEpisodeStream(stream, episode)`; Upstream sửa thành `switchToP2pEpisodeStream(stream, episode, isAutoPlay)`. | **Giữ CẢ HAI**: gọi `prepareTorrServerFilePicker(stream, episode, isAutoPlay)` khi bật TorrServer, và gọi `switchToP2pEpisodeStream(stream, episode, isAutoPlay)` ở dòng dưới; đồng thời cập nhật `prepareTorrServerFilePicker` & `switchToTorrServerEpisodeStream` nhận `isAutoPlay: Boolean = false` và gọi `countEpisodeSwitch(isAutoPlay)`. |
| 3 | [values-vi/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values-vi/strings.xml) | Content | • Upstream xóa **3 keys** không còn dùng (`addons_move_down`, `addons_move_up`, `compose_player_fetch_subtitles`) — đã `git grep` xác nhận không còn file `.kt` nào dùng.<br>• Upstream thêm **10 keys mới** vào `values/strings.xml` (`player_still_watching_*`, `settings_playback_still_watching*`, `settings_appearance_app_icon_gold`, `settings_homescreen_follow_addons_order*`, `settings_playback_subtitle_show_preferred_only_needs_language`). | **Smart XML Merge**:<br>1. Xóa sạch 3 keys đã gỡ bỏ.<br>2. Giữ trọn **125 keys riêng của Fast**.<br>3. Bổ sung **10 bản dịch tiếng Việt tự nhiên** khớp với `values/strings.xml` ➔ kết quả chính xác **2.685 strings, 6 plurals, 0 duplicate keys, 0 missing vs `values/`**. |

### Bảng Việt hóa đề xuất cho 10 chuỗi mới trong `values-vi/strings.xml`

| Key mới | Chuỗi gốc (`values/strings.xml`) | Bản dịch Tiếng Việt đề xuất |
| :--- | :--- | :--- |
| `player_still_watching_title` | `Are you still watching?` | `Bạn vẫn đang xem chứ?` |
| `player_still_watching_countdown` | `Stopping in %1$d` | `Tự dừng sau %1$d giây` |
| `player_still_watching_exit` | `Exit` | `Thoát` |
| `settings_playback_still_watching` | `Are You Still Watching?` | `Hỏi "Bạn vẫn đang xem chứ?"` |
| `settings_playback_still_watching_description` | `Prompt after consecutive auto-played episodes.` | `Hiển thị lời nhắc sau khi tự động phát liên tiếp nhiều tập.` |
| `settings_playback_still_watching_threshold` | `Episode Threshold` | `Ngưỡng số tập liên tiếp` |
| `settings_appearance_app_icon_gold` | `Gold` | `Vàng kim` |
| `settings_homescreen_follow_addons_order` | `Follow addons order` | `Theo thứ tự Addons` |
| `settings_homescreen_follow_addons_order_description` | `Catalogs follow the addon order and each addon's manifest. Collections can still be moved between addons.` | `Danh mục tuân theo thứ tự Addons và manifest của từng addon. Bạn vẫn có thể di chuyển các bộ sưu tập giữa các addons.` |
| `settings_playback_subtitle_show_preferred_only_needs_language` | `Choose a preferred or secondary subtitle language first.` | `Hãy chọn ngôn ngữ phụ đề chính hoặc phụ trước.` |

---

## 🔍 5. Rà soát Semantic Conflicts & 27 File Auto-Merged Trọng yếu

> [!WARNING]
> **Điểm nóng #1 — Nâng cấp Compose Multiplatform `1.13.0` (`gradle/libs.versions.toml`)**:
> - Bản nâng từ `1.13.0-beta01` lên `1.13.0` ảnh hưởng đến toàn bộ module Compose UI (`composeApp`, `androidApp`).
> - Cần kiểm chứng biên dịch sạch cho cả các màn hình tùy chỉnh của Fast (`LiveTvScreen`, `LiveTvSettingsPage`, `TorrServerSettingsPage`, `PlaybackAudioTtsSettings`, `TorrentFilePickerDialog`) thông qua `:composeApp:testAndroidHostTest` và `:androidApp:assembleFullDebug`.

> [!WARNING]
> **Điểm nóng #2 — Hợp nhất 2 cơ chế ClearKey DRM trên Android & iOS**:
> - Trên Android: Sau khi gộp `drmSessionManagerProvider` trong `PlayerEngine.android.kt`, cần xác minh cả luồng **Live TV DRM** (`drmType`/`drmKey`) lẫn luồng **Add-on ClearKey** (`clearKeys`) đều đi qua đúng `DrmSessionManagerProvider` và truyền đầy đủ vào `setPlaybackMediaItem`, `buildLibassExoPlayer`, và `DefaultMediaSourceFactory`.
> - Trên iOS: `PlatformPlayerSurface` nhận cả `clearKeys` (PR #2802) và `drmType`/`drmKey` (Fast) — `merge-tree` đã xác nhận cả 2 nhóm tham số không trùng tên và khớp với `MPVPlayerBridge.swift`.

| Nhóm tệp Auto-Merged | Tệp cần kiểm tra | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Player & DRM** | `PlayerEngine.kt`, `PlayerEngine.ios.kt`, `PlayerLibassCompat.kt`, `PlayerScreenRuntimeUi.kt`, `PlayerScreenRuntimeState.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimePlaybackActions.kt`, `PlayerScreenModalHosts.kt` | Xác nhận `drmType`/`drmKey` (Live TV) song hành với `clearKeys` (Add-on); `onFetchAddonSubtitles` đã được gỡ đồng bộ khỏi cả 3 file; `RenderPlaybackOverlays` truyền đủ `stillWatchingCountdown`; `AudioSyncTaps.wrapExtractors` & cờ `hideVisual` TTS trên libmpv còn nguyên vẹn. |
| **Subtitle & TTS** | `SubtitleModal.kt`, `PlayerSettingsRepository.kt`, `PlayerSettingsStorage.*` | Xác nhận nút `+ Thêm phụ đề` (`SubtitleImportRow`) vẫn xuất hiện ở đầu cột danh sách phụ đề; `outlineWidthRange 1..10`, `PhimMoi`/`Oswald`, và các setting TTS không bị ảnh hưởng. |
| **Settings & Theme** | `ThemeSettingsRepository.kt`, `ThemeSettingsStorage.android.kt`, `ThemeSettingsStorage.ios.kt`, `SettingsScreen.kt`, `SettingsSearch.kt`, `AndroidManifest.xml`, `StreamDestination.kt`, `AppGate.kt` | Xác nhận `lowEndModeEnabled` và `loadLowEndModeEnabled()`/`saveLowEndModeEnabled()` còn nguyên vẹn trong `ThemeSettingsStorage.android.kt` & `SettingsScreen.kt`; `SettingsScreen` vẫn đủ trang `LiveTv`, `TorrServer`, `Usenet*`; `AndroidManifest.xml` giữ nguyên `<queries>` TTS & Wi-Fi optional cùng `AppIconGold`; `StreamDestination.kt` giữ đủ `TorrServer`, `LastSelectedStreamStore` và `clearKeys`. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

- [ ] **Live TV & DRM**: `LiveTvScreen`, `LiveTvSettingsPage`, `LiveTvRepository`, `PlayerLiveChannelsPanel`, `AndroidPlayerDrmHelper` (`drmType`/`drmKey`), `ClearKeyDrmUtil` hoạt động nguyên vẹn không lỗi trùng biến `drmSessionManagerProvider`.
- [ ] **TorrServer & P2P**: `TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream` (đếm `countEpisodeSwitch(isAutoPlay)`), `prepareTorrServerFilePicker`, `UsenetPlayback.release(activeSourceUrl)`, bỏ `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [ ] **TTS Offline toàn diện**: Google Speech + Piper ONNX (`PiperModelManager.android.kt`) + Timing Sync + Phiên âm `tts_en_vi_dict.tsv` + ẩn phụ đề ExoPlayer/libmpv + 9 test suites TTS.
- [ ] **Giao diện & UX Fast**: `LastSelectedStreamStore`, `lowEndModeEnabled`, nút `+ Thêm phụ đề` trong `SubtitleModal`, Font `PhimMoi`/`Oswald`, range viền `1..10`.
- [ ] **Cấu hình, Build & Tài nguyên**: `com.nuvio.fast`, `RenameReleaseApksTask`, `Version.xcconfig` (`1.3.2` / `178`), `store.json`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, toàn bộ **125 chuỗi tiếng Việt độc quyền** trong `values-vi/strings.xml`.

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Đồng bộ origin/main, Backup & Nhánh merge"] --> T2["TASK-02: Merge & Xử lý 2 Code Conflicts + Semantic DRM/TorrServer"]
    T2 --> T3["TASK-03: Smart XML Merge values-vi/strings.xml (+10 chuỗi / -3 key thừa)"]
    T3 --> T4["TASK-04: Rà soát 27 file auto-merged & kiểm tra git diff --check"]
    T4 --> T5["TASK-05: Chạy Unit Test (~389+ suites) & Build FullDebug (Compose 1.13.0)"]
    T5 --> T6["TASK-06: Commit Merge, FF main & Báo cáo Nghiệm thu"]
```

### 🔹 Task 1 (`TASK-SYNC-261203-01`): Đồng bộ nhánh `origin/main`, Backup & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- [ ] Khôi phục lệch CRLF ảo ở `PLAN-merge-upstream-20261202.md` (`git restore PLAN-merge-upstream-20261202.md`).
- [ ] Tạo nhánh sao lưu `backup/pre-upstream-merge-20261203` tại `1347ff74e`.
- [ ] Hợp nhất sạch `origin/main` (`1a953c3ab`) bằng `git merge --no-edit origin/main` (kiểm tra `git diff 1347ff74e` không làm thay đổi bất kỳ tệp nào).
- [ ] Tạo và chuyển sang nhánh làm việc `merge/upstream-20261203`.

### 🔹 Task 2 (`TASK-SYNC-261203-02`): Thực thi Merge & Xử lý 2 File Code Conflict + 2 Semantic Conflicts
**Phụ trách**: `backend-specialist`
- [ ] Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- [ ] Sửa `composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/PlayerEngine.android.kt`:
  - Giải quyết 2 hunks `mediaSourceFactory` (giữ bản `HEAD` cho hunk 1, giữ 1 bản sạch `.apply { drmSessionManagerProvider?.let(::setDrmSessionManagerProvider) }` cho hunk 2).
  - **Sửa Semantic Conflict**: Hợp nhất 2 khai báo `val drmSessionManagerProvider` thành **1** `remember(clearKeys, drmType, drmKey, sanitizedSourceHeaders)` hỗ trợ cả `ClearKeyDrmSessionManager` lẫn `AndroidPlayerDrmHelper`.
- [ ] Sửa `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt`:
  - Giải quyết hunk `switchToEpisodeStream`: giữ nhánh `TorrServerConfigRepository` gọi `prepareTorrServerFilePicker(stream, episode, isAutoPlay)` và giữ `switchToP2pEpisodeStream(stream, episode, isAutoPlay)`.
  - Cập nhật `prepareTorrServerFilePicker` & `switchToTorrServerEpisodeStream` hỗ trợ `isAutoPlay: Boolean = false` và gọi `countEpisodeSwitch(isAutoPlay)`.

### 🔹 Task 3 (`TASK-SYNC-261203-03`): Smart XML Merge cho `values-vi/strings.xml`
**Phụ trách**: `frontend-specialist`
- [ ] Chạy Smart XML Merge trên `composeApp/src/commonMain/composeResources/values-vi/strings.xml`:
  - Giữ trọn **125 keys độc quyền của Fast**.
  - Gỡ bỏ **3 keys thừa** upstream đã xóa (`addons_move_down`, `addons_move_up`, `compose_player_fetch_subtitles`).
  - Bổ sung **10 bản dịch tiếng Việt** cho các chuỗi mới (`player_still_watching_*`, `settings_playback_still_watching*`, `settings_appearance_app_icon_gold`, `settings_homescreen_follow_addons_order*`, `settings_playback_subtitle_show_preferred_only_needs_language`).
- [ ] Kiểm định AST bằng Python trên toàn bộ `values-vi/*.xml`: xác minh **2.685 strings, 6 plurals** ở `strings.xml`, **0 duplicate keys**, **0 missing vs `values/`**, và không còn conflict markers.

### 🔹 Task 4 (`TASK-SYNC-261203-04`): Rà soát Toàn diện 27 File Auto-Merged & Kiểm tra Định dạng
**Phụ trách**: `quality-inspector`
- [ ] Rà soát các file auto-merged trọng yếu (`SubtitleModal.kt`, `PlayerScreenRuntimeUi.kt`, `PlayerScreenModalHosts.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimePlaybackActions.kt`, `PlayerEngine.kt`, `PlayerEngine.ios.kt`, `ThemeSettingsStorage.android.kt`, `ThemeSettingsRepository.kt`, `SettingsScreen.kt`, `SettingsSearch.kt`, `StreamDestination.kt`, `AndroidManifest.xml`, `gradle/libs.versions.toml`).
- [ ] Kiểm tra `git grep` đảm bảo không còn conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`) và không còn tham chiếu tới 3 key XML đã xóa.

### 🔹 Task 5 (`TASK-SYNC-261203-05`): Kiểm thử Tự động Toàn diện & Biên dịch Android Full Debug
**Phụ trách**: `test-engineer`
- [ ] Chạy toàn bộ Unit Test suite Android Host (dự kiến **~389+ suites**, bao gồm 5 suite mới của ClearKey/StillWatching/AddonReorder/LanguagePref + 26 suite Usenet + 9 suite TTS):
  ```powershell
  .\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain
  ```
  *Tiêu chí đạt*: **100% PASS (0 failures, 0 errors)**.
- [ ] Biên dịch và đóng gói Android Full Debug với Compose Multiplatform `1.13.0`:
  ```powershell
  .\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain
  ```
  *Tiêu chí đạt*: **`BUILD SUCCESSFUL`** và xác minh `androidApp-full-debug.apk` vẫn đóng gói đủ các thư viện native & tài nguyên (`libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `libasskt.so`, `tts_en_vi_dict.tsv`, `silero_vad_v5_16k.bin`).
- [ ] *(Khuyến nghị kiểm thử thủ công trên máy sau khi build)*:
  1. Phát kênh Live TV có ClearKey/Widevine DRM ➔ xác nhận `AndroidPlayerDrmHelper` hoạt động bình thường.
  2. Vào *Cài đặt ➔ Tiện ích (Addons)* kéo thả đổi vị trí Addon & vào *Màn hình chính* thử công tắc *"Theo thứ tự Addons"*.
  3. Vào *Cài đặt ➔ Phát lại ➔ Tập tiếp theo* kiểm tra mục *"Hỏi Bạn vẫn đang xem chứ?"*, và kiểm tra *Cài đặt ➔ Giao diện* xem `Chế độ máy yếu (Low-End Mode)` & biểu tượng `Vàng kim (Gold)`.
  4. Mở modal Phụ đề khi đang xem phim ➔ xác nhận bảng nằm phía trên cùng và nút `+ Thêm phụ đề` vẫn hiển thị bình thường.

### 🔹 Task 6 (`TASK-SYNC-261203-06`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- [ ] Commit merge chuẩn hóa trên `merge/upstream-20261203`:
  `Merge nuvio-src/cmp-rewrite (02/12/2026 - 03/12/2026, 42 commits -> 228e1fab9)`
- [ ] Fast-forward vào `main`, cập nhật `task.md` và `PLAN-merge-upstream-20261203.md`.
- [ ] Xuất báo cáo nghiệm thu chi tiết toàn bộ xung đột đã sửa, phần code mới đã thay thế/nâng cấp, kết quả test/build và xác nhận bảo toàn tùy chỉnh.

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Lỗi biên dịch `Conflicting declarations: val drmSessionManagerProvider` trong `PlayerEngine.android.kt`** | **Rất Cao** | Đã phát hiện trước bằng `git merge-tree`; hợp nhất 2 khối thành **1** `remember(clearKeys, drmType, drmKey, sanitizedSourceHeaders)` duy nhất cho cả Add-on ClearKey lẫn Live TV DRM. |
| **Tính năng `Are You Still Watching?` không đếm tập khi bật TorrServer** | **Trung bình** | Truyền `isAutoPlay` vào `prepareTorrServerFilePicker` & `switchToTorrServerEpisodeStream` và gọi `countEpisodeSwitch(isAutoPlay)`. |
| **Lỗi biên dịch hoặc thay đổi hành vi UI khi Compose Multiplatform lên `1.13.0`** | **Trung bình** | Chạy đầy đủ `:composeApp:testAndroidHostTest` và `:androidApp:assembleFullDebug` sau merge để kiểm chứng toàn bộ màn hình tùy chỉnh. |
| **Thiếu 10 chuỗi tiếng Việt mới hoặc giữ 3 key đã bị gỡ ở `values-vi/strings.xml`** | **Trung bình** | Dùng Smart XML Merge + kiểm định AST Python (`0` dupes, `0` missing vs `values/`, giữ trọn 125 key Fast). |
| **Lệch nhánh `origin/main` (`ahead 1, behind 1`) gây kẹt khi push cuối đợt** | Thấp | Thực hiện hợp nhất nhẹ nhàng `origin/main` (`1a953c3ab`) ngay tại Task 1 trước khi tạo nhánh merge mới. |
