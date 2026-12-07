# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`02/12/2026` ➔ `07/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261207`  
> **Trạng thái**: SẴN SÀNG THỰC THI (Chờ phê duyệt)  
> **Người lập**: Agent mon  
> **Ngày lập**: 07/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `c03674b00` (`2026-12-04`, `chore(store): publish 1.1.0-beta.5` — toàn bộ commit từ `02/12/2026` đến `06/12/2026` đã được đồng bộ đầy đủ vào `main` qua 3 đợt `fddfcc967`, `ed1fa224f`, `4d5eebaed`)  
> **Đỉnh upstream mới nhất**: `4d1dbf79c` (`2026-12-07`, `fix(i18n): update Greek strings`)  
> **Đỉnh local hiện tại**: `2fbc901ad` (`main`, working tree clean, bao gồm thêm 6 commit mới sau đợt `06/12`: bump `1.3.5 (181)`, `PRIVACY.md`, `README.md`, `docs/privacy/`, `docs/auth/trakt/`, `.github/workflows/pages.yml`)  
> **Quy mô thay đổi upstream chưa hợp nhất (`c03674b00..4d1dbf79c`)**: **40 commits** (**11** first-parent commits/merges), **74 files** (`+2.670 / -589` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`)**: **2 file Hard Conflict** (`PlayerNextEpisodeAutoPlay.kt`, `values-vi/strings.xml`) + **4 file Auto-Merged** (`values/strings.xml`, `MetaDetailsModels.kt`, `HomeScreen.kt`, `SettingsScreen.kt`) + **0 Critical Semantic Conflict**

---

## 🎯 1. Mục tiêu Cốt lõi & Xác minh Phạm vi Thời gian (`02/12/2026` ➔ `07/12/2026`)

### Xác minh Phạm vi Lịch sử Commit
- Kiểm tra trực tiếp bằng `git merge-base main nuvio-src/cmp-rewrite` cho kết quả chính xác là `c03674b00` (tổ tiên trực tiếp của `main` thông qua merge commit `4d5eebaed` ngày 06/12/2026).
- Điều này khẳng định **100% commit từ 02/12/2026 đến 06/12/2026** trên `9000000/NuvioMobile` đã có mặt đầy đủ trong `main` (qua 3 đợt kế hoạch `PLAN-merge-upstream-20261202`, `PLAN-merge-upstream-20261203`, `PLAN-merge-upstream-20261206`).
- Đợt đồng bộ này hợp nhất tiếp toàn bộ **40 commits mới nhất** (`c03674b00..4d1dbf79c`, từ `06/12/2026` ➔ `07/12/2026`) để đảm bảo nhánh `main` cập nhật đủ 100% từ `02/12/2026` đến hôm nay (`07/12/2026`).

### Mục tiêu Thực thi
1. Hợp nhất đầy đủ **40 commits mới nhất** (`11` first-parent merges/commits) từ `nuvio-src/cmp-rewrite` vào `main`.
2. Giải quyết chính xác **2 file Hard Conflict** phát hiện trước qua `git merge-tree --write-tree`:
   - `PlayerNextEpisodeAutoPlay.kt`: Giữ trọn kiến trúc *Next Episode Source Matching* + cửa sổ tải trước 10 phút (`NEXT_EPISODE_PRELOAD_LEAD_MS`) của Fast, đồng thời tích hợp điều kiện preload sớm trước nút bỏ qua hậu danh đề (`postCreditsSkipStartMs`, PR #2928) trực tiếp vào hàm `shouldTriggerNextEpisodePreload(...)`.
   - `values-vi/strings.xml`: Thực hiện Smart XML Merge bằng Python AST — giữ trọn **140 keys độc quyền Fast**, giữ bản dịch đầy đủ hơn của Fast cho `settings_advanced_clear_cw_cache_subtitle`, cập nhật 26 strings + 2 plurals tiếng Việt chính thức của Upstream (gồm 3 key mới nhất và 23 key + 2 plurals Calendar) và bỏ sạch 11 key Notification Test thừa (`2.717` strings, `9` plurals, `0` duplicate, `0` missing so với `values/strings.xml`).
3. **Bảo toàn 100%** mọi tùy chỉnh độc quyền của `NuvioMobile-Fast`, bao gồm cả 6 commit mới nhất trên `main` (`PRIVACY.md`, `README.md`, `docs/privacy/`, `docs/auth/trakt/`, `.github/workflows/pages.yml`, `Version.xcconfig` `1.3.5 / 181`), cùng toàn bộ *Next Episode Source Matching*, *Search Addon Settings*, *Live TV & DRM*, *TorrServer & P2P*, *TTS Offline + Piper ONNX + Phiên âm*, *UX/Build Fast*.
4. Chấp nhận có kiểm soát các nâng cấp tốt hơn từ Upstream và lập báo cáo chi tiết mọi vị trí thay thế/nâng cấp.

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Nhánh `main` hiện sạch (`working tree clean`), đứng tại `2fbc901ad`.
> - Trước khi merge: commit kế hoạch `PLAN-merge-upstream-20261207.md` & `task.md`, tạo nhánh sao lưu `backup/pre-upstream-merge-20261207`, và thực hiện toàn bộ merge + test + build trên nhánh riêng `merge/upstream-20261207`.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 6 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Tinh chỉnh Premiere Calendar & Công tắc "Hiển thị mục Ra mắt trong Tiếp tục xem"** | PR #2926 (`2a5c64efb`) | `CalendarPremieres.kt`, `CalendarTargets.kt`, `CalendarRepository.kt`, `HomeLibraryPremieres.kt`, `HomeScreen.kt`, `ContinueWatchingPreferencesRepository.kt`, `ContinueWatchingSettingsPage.kt`, `SettingsScreen.kt`, `SettingsFullScreenPages.kt`, +3 test suites | Siết chặt logic khớp phim công chiếu (tránh hiện nhầm phim đã xem/lệch mùa) và bổ sung công tắc `showPremieresInCw` cho phép người dùng tự bật/tắt mục Ra mắt trong Tiếp tục xem. | **Chấp nhận 100%** *(không ảnh hưởng Live TV hay Search Addon Settings)* |
| 2 | **Hỗ trợ Luồng Trailer Trực tiếp (`meta.trailers` stream objects) & Đưa Hero Trailer Surface sang `androidMain`** | PR #2771 (`9f8abddb6`) | `MetaDetailsModels.kt`, `MetaDetailsParser.kt`, `MetaDetailsScreen.kt`, `HeroTrailerSelector.kt`, `DetailTrailersSection.kt`, `MetaScreenSettingsPage.kt`, `YouTubeStreamResolver.kt`, `TmdbMetadataService.kt`, `AppFeaturePolicy*.kt`, `HeroTrailerPlayerSurface.android.kt` (`androidFull` ➔ `androidMain`), `LetterboxSampler.kt` (`androidFull` ➔ `androidMain`) | Cho phép phát trực tiếp URL trailer do meta addon cung cấp, sắp xếp danh sách trailer nhất quán với Hero, tách cờ `youTubeTrailerPlaybackEnabled` (vẫn `true` trên `androidFull` & `iosFull`), thêm mô tả trường hợp chỉ có trailer trực tiếp. | **Thay thế / Nâng cấp 100%** *(bản `androidFull` của Fast vẫn giữ `youTubeTrailerPlaybackEnabled = true` + hưởng thêm direct trailer streams)* |
| 3 | **Giữ nguyên vị trí dòng đang kéo khi sắp xếp lại (`NuvioReorderableList`)** | PR #2927 (`4a20d6b5e`) | `NuvioReorderableList.kt` | Sửa lỗi nhảy/lệch vị trí hàng đang kéo khi các hàng mở rộng bị thu gọn trong lúc thao tác kéo thả sắp xếp. | **Thay thế 100%** |
| 4 | **Tải trước nguồn tập tiếp theo trước nút Bỏ qua hậu danh đề (`post-credits skip`)** | PR #2928 (`46f9db687`) | `PlayerNextEpisodeRules.kt`, `PlayerNextEpisodeAutoPlay.kt`, `PlayerNextEpisodeRulesTest.kt` | Bổ sung `PlayerNextEpisodeRules.postCreditsSkipStartMs(...)` để preload nguồn tập kế tiếp sớm trước điểm xuất hiện nút skip post-credits (tránh người dùng bấm skip tới cảnh cuối rồi mới bắt đầu tìm nguồn). | **Hợp nhất thông minh (Smart Merge)** *(tích hợp vào `shouldTriggerNextEpisodePreload` của Fast, giữ cửa sổ preload 10 phút)* |
| 5 | **Bố cục Lịch phát sóng Màn hình ngang / Tablet / Điện thoại gọn & Sửa Dynamic Island trên iOS** | `5b208e9e4` (`calendar-wide-layout`, 7 commits) | `CalendarWideLayout.kt`, `CalendarCompactLayout.kt`, `CalendarPhoneLayout.kt`, `CalendarEpisodeCard.kt`, `CalendarScreen.kt`, `CalendarMonthContent.kt`, `CalendarAgendaContent.kt`, `CalendarMonthPanel.kt`, `CalendarEpisodeRow.kt`, `CalendarDays.kt`, `VerticalBarPadding.kt`, `MainViewController.kt`, `VerticalBar.kt`, `ContentView.swift`, +4 icon assets iOS | Cải thiện lớn UI/UX Lịch phát sóng trên Tablet, điện thoại xoay ngang (bố cục compact 2 cột), đưa nút chuyển chế độ Tháng/Danh sách lên thanh điều hướng iOS bằng icon Compose và tránh che khuất bởi Dynamic Island. | **Chấp nhận 100%** |
| 6 | **Đồng bộ Bản dịch Đa ngôn ngữ (SK, VI, IT, HU, FR, EL)** | `192b406f7`, `dc9c495bd`, `badc19f63`, `1fdbcba56`, `368c11883`, `4d1dbf79c` | `values-vi/strings.xml`, `values-sk/strings.xml`, `values-it/strings.xml`, `values-hu/strings.xml`, `values-fr/*`, `values-el/*`, `values-pl/strings.xml` | Bổ sung đầy đủ chuỗi Calendar, Premieres, Direct Trailer cho 6 ngôn ngữ; riêng Tiếng Việt (`blueocean2308` & `Nayif`) bổ sung 26 strings + 2 plurals mới và dọn 11 key Notification Test cũ. | **Smart XML Merge** trên `values-vi/strings.xml` *(giữ trọn 140 key riêng Fast + giữ bản dịch đầy đủ `settings_advanced_clear_cw_cache_subtitle`)*; chấp nhận 100% các ngôn ngữ còn lại |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi vị trí mã nguồn mới từ Upstream tốt hơn được nâng cấp/thay thế:

1. **Bổ sung điều kiện tải trước nguồn tập tiếp theo trước nút bỏ qua hậu danh đề (`PlayerNextEpisodeAutoPlay.kt`, `PlayerNextEpisodeRules.kt`) — PR #2928**:
   - **Cải thiện**: Tích hợp `PlayerNextEpisodeRules.postCreditsSkipStartMs(skipIntervals, durationMs)` vào hàm `shouldTriggerNextEpisodePreload(...)` của Fast:
     ```kotlin
     val postCreditsSkipStartMs = PlayerNextEpisodeRules.postCreditsSkipStartMs(
         skipIntervals = skipIntervals,
         durationMs = durationMs,
     )
     val shouldPreloadByPostCreditsSkip = postCreditsSkipStartMs != null &&
         positionMs + NEXT_EPISODE_PRELOAD_LEAD_MS >= postCreditsSkipStartMs
     return shouldPreloadByCard || shouldPreloadByEnd || shouldPreloadByPostCreditsSkip
     ```
   - **Bảo toàn & Nâng tầm tùy chỉnh Fast**: Không lùi về logic inline 2 phút của Upstream; giữ nguyên hàm tách rời `shouldTriggerNextEpisodePreload`, giữ nguyên cửa sổ tải trước 10 phút (`NEXT_EPISODE_PRELOAD_LEAD_MS`), toàn bộ thuật toán `NextEpisodeSourceMatcher`, `NEXT_EPISODE_MIN_ADDON_WAIT_MS = 90_000L`, và bổ sung unit test mới trong `NextEpisodeAutoPlaySelectionTest.kt`.
2. **Hỗ trợ Direct Trailer Streams & Chia sẻ Hero Trailer Surface trong `androidMain` (`MetaDetailsModels.kt`, `MetaDetailsParser.kt`, `HeroTrailerSelector.kt`, `HeroTrailerPlayerSurface.android.kt`, `AppFeaturePolicy*.kt`) — PR #2771**:
   - **Thay thế/Nâng cấp**: Mở rộng `MetaTrailer` thêm `url`, `thumbnail`, `fromTmdb` (đều có giá trị mặc định, tương thích ngược hoàn toàn) để phát trailer trực tiếp từ meta addon, đồng thời di chuyển `HeroTrailerPlayerSurface.android.kt` và `LetterboxSampler.kt` sang `androidMain` cho kiến trúc gọn hơn.
   - **An toàn với bản Fast**: `androidFull` vẫn giữ `youTubeTrailerPlaybackEnabled = true` và `trailerPlaybackMode = TrailerPlaybackMode.IN_APP`, không bị mất khả năng phát YouTube trailer như bản Play Store.
3. **Bố cục Lịch phát sóng Responsive cho Tablet & Màn hình ngang (`calendar-wide-layout`) — `5b208e9e4`**:
   - **Thay thế/Nâng cấp**: Nâng cấp `CalendarScreen` từ giao diện 1 cột cố định lên 3 bố cục thích ứng (`CalendarPhoneLayout`, `CalendarCompactLayout`, `CalendarWideLayout`) + thẻ `CalendarEpisodeCard` mới và sửa vùng an toàn Dynamic Island trên iOS.
4. **Sửa lỗi lệch vị trí kéo thả (`NuvioReorderableList.kt`) — PR #2927**:
   - **Thay thế**: Cập nhật cơ chế neo vị trí hàng đang kéo khi danh sách thu gọn các hàng phụ, khắc phục giật/nhảy dòng khi sắp xếp addon/catalog.
5. **Đồng bộ thuật ngữ Tiếng Việt chính thức cho Episode Calendar trong `values-vi/strings.xml` — `dc9c495bd`**:
   - **Thay thế có chọn lọc**: Ở đợt `06/12/2026`, Fast đã tạm Việt hóa 23 chuỗi + 2 plurals Calendar khi Upstream chưa có bản dịch tiếng Việt. Nay Upstream đã có bản dịch tiếng Việt chính thức (kèm 3 chuỗi mới nhất `settings_continue_watching_show_premieres_*` và `settings_meta_hero_trailer_playback_description_direct_only`, dùng nhất quán cụm từ *"Ra mắt"* / *"Lịch"* / *"Danh sách"*).
   - **Quyết định minh bạch**: Chấp nhận bản dịch chính thức của Upstream cho 26 chuỗi + 2 plurals này và bản cập nhật `settings_continue_watching_use_episode_thumbnails_description` (*"từng tập phim"*), **NHƯNG giữ nguyên bản dịch đầy đủ hơn của Fast** cho `settings_advanced_clear_cw_cache_subtitle` (*"Xóa bộ nhớ đệm Tiếp tục xem, làm mới tiến độ xem và kiểm tra lại lịch phát sóng"* — do bản Upstream chưa dịch vế *"and check the calendar schedules again"*).

---

## 🔧 4. Chiến lược Giải quyết Chính xác 2 File Hard Conflicts

Dựa trên kết quả dry-run trực tiếp từ `git merge-tree --write-tree --messages main nuvio-src/cmp-rewrite` (tree `47ca0de3`):

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | [PlayerNextEpisodeAutoPlay.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerNextEpisodeAutoPlay.kt) | 1 | Trong `isAtNextEpisodeThreshold()`: Fast gọi hàm pure `shouldTriggerNextEpisodePreload(...)` với cửa sổ `NEXT_EPISODE_PRELOAD_LEAD_MS` (10 phút); Upstream viết inline `shouldPreloadByCard \|\| shouldPreloadByEnd \|\| shouldPreloadByPostCreditsSkip` (cửa sổ 2 phút, thêm `postCreditsSkipStartMs` từ PR #2928). | Giữ gọn lệnh gọi `shouldTriggerNextEpisodePreload(...)` trong `isAtNextEpisodeThreshold()` và **tích hợp `postCreditsSkipStartMs` / `shouldPreloadByPostCreditsSkip` vào bên trong `shouldTriggerNextEpisodePreload(...)`** dùng `NEXT_EPISODE_PRELOAD_LEAD_MS`. Bổ sung unit test xác minh trong `NextEpisodeAutoPlaySelectionTest.kt`. |
| 2 | [values-vi/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values-vi/strings.xml) | 1+ | Upstream (`83f6bcf36`, `d4985abbe`, `dc9c495bd`) thêm 26 chuỗi + 2 plurals tiếng Việt chính thức (trùng tên với 23 chuỗi + 2 plurals Calendar mà Fast đã dịch sớm hôm `06/12/2026`), xóa 11 key Notification Test (Fast cũng đã xóa), và sửa `settings_continue_watching_use_episode_thumbnails_description`. | **Smart XML Merge bằng Python AST**:<br>1. Lấy nền `values-vi/strings.xml` mới của Upstream (`2.577` strings, `9` plurals).<br>2. Giữ lại bản dịch đầy đủ hơn của Fast cho `settings_advanced_clear_cw_cache_subtitle`.<br>3. Ghép trọn **140 keys độc quyền Fast** (`set(main) - set(upstream)`).<br>4. Kiểm định AST: đúng **2.717 strings, 9 plurals**, `0` duplicate keys, `0` missing keys so với `values/strings.xml`, `0` extra keys, `0` conflict markers. |

---

## 🔍 5. Rà soát 4 File Auto-Merged Trọng yếu & Thay đổi Chuyển Source Set

> [!WARNING]
> **Điểm lưu ý — Chuyển `HeroTrailerPlayerSurface.android.kt` & `LetterboxSampler.kt` từ `androidFull` sang `androidMain` (PR #2771)**:
> - Sau khi merge, xác minh không còn bản sao trùng lớp trong `androidFull` hoặc `androidPlaystore` gây lỗi `Redeclaration` khi biên dịch `:composeApp:testAndroidHostTest` và `:androidApp:assembleFullDebug`.

| Nhóm tệp Auto-Merged | Tệp cần kiểm tra | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Resources** | [values/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values/strings.xml) | Xác nhận đủ **2.717 strings, 9 plurals** (`2.577` upstream + `140` Fast), gồm 3 key mới (`settings_continue_watching_show_premieres_title`, `settings_continue_watching_show_premieres_description`, `settings_meta_hero_trailer_playback_description_direct_only`) và `0` duplicate keys. |
| **Details / Trailers** | [MetaDetailsModels.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/details/MetaDetailsModels.kt) | Xác nhận 3 thuộc tính mới của `MetaTrailer` (`url`, `thumbnail`, `fromTmdb`) có default value, không phá vỡ caller nào của Fast. |
| **Home / Premieres** | [HomeScreen.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/home/HomeScreen.kt) | Xác nhận `continueWatchingPreferences.showPremieresInCw` & `.withoutShownPremieres()` hoạt động sạch cùng toàn bộ tùy chỉnh giao diện Home của Fast. |
| **Settings** | [SettingsScreen.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/settings/SettingsScreen.kt) | Xác nhận tham số `showPremieresInCw` được truyền đủ ở cả `MobileSettingsScreen` và `TabletSettingsScreen`, giữ nguyên `SettingsPage.Search`, `LiveTv`, `TorrServer`, `TTS`. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

- [ ] **Tài liệu & GitHub Pages mới nhất (`c1f5fed80`..`2fbc901ad`)**: `PRIVACY.md`, `README.md` (fork details & Trakt notice), `docs/privacy/index.html`, `docs/auth/trakt/index.html`, `.github/workflows/pages.yml`, `Version.xcconfig` (`1.3.5` / `181`).
- [ ] **Next Episode Source Matching (`54f70a8c6`)**: `NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt` (đã hợp nhất thêm `postCreditsSkipStartMs`), `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`, và bộ test (`NextEpisodeSourceMatcherTest`, `NextEpisodeAutoPlaySelectionTest`, `PlayerSourceFallbackTest`).
- [ ] **Search Addon Settings (`54f70a8c6`)**: `SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`, `SearchSettingsRepositoryTest`, `SearchSettingsPreferencesTest`.
- [ ] **Live TV & DRM**: `LiveTvScreen`, `LiveTvSettingsPage`, `LiveTvRepository`, `PlayerLiveChannelsPanel`, `AndroidPlayerDrmHelper` (`drmType`/`drmKey`), `ClearKeyDrmUtil`.
- [ ] **TorrServer & P2P**: `TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, `prepareTorrServerFilePicker`, `UsenetPlayback.release(activeSourceUrl)`, bỏ `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [ ] **TTS Offline toàn diện**: Google Speech + Piper ONNX (`PiperModelManager.android.kt`) + Timing Sync + Phiên âm `tts_en_vi_dict.tsv` + ẩn phụ đề ExoPlayer/libmpv + 9 test suites TTS.
- [ ] **Giao diện, Cấu hình & Tài nguyên Fast**: `LastSelectedStreamStore`, `lowEndModeEnabled`, nút `+ Thêm phụ đề` trong `SubtitleModal`, Font `PhimMoi`/`Oswald`, range viền `1..10`, `com.nuvio.fast`, `RenameReleaseApksTask`, `store.json`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, toàn bộ **140 chuỗi tiếng Việt độc quyền**.

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Commit Plan, Backup & Nhánh merge"] --> T2["TASK-02: Merge & Hợp nhất PlayerNextEpisodeAutoPlay.kt + Test"]
    T2 --> T3["TASK-03: Smart XML Merge values-vi/strings.xml & Kiểm định AST"]
    T3 --> T4["TASK-04: Rà soát 4 file auto-merged, HeroTrailer move & git diff --check"]
    T4 --> T5["TASK-05: Chạy toàn bộ Unit Tests & Build Android Full Debug"]
    T5 --> T6["TASK-06: Commit Merge, FF main & Báo cáo Nghiệm thu Chi tiết"]
```

### 🔹 Task 1 (`TASK-SYNC-261207-01`): Chuẩn bị An toàn, Backup & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- [ ] Commit kế hoạch `PLAN-merge-upstream-20261207.md` và cập nhật `task.md` trên `main`.
- [ ] Tạo nhánh sao lưu `backup/pre-upstream-merge-20261207` tại đỉnh `main` hiện tại.
- [ ] Tạo và chuyển sang nhánh làm việc `merge/upstream-20261207`.

### 🔹 Task 2 (`TASK-SYNC-261207-02`): Thực thi Merge & Giải quyết Conflict `PlayerNextEpisodeAutoPlay.kt`
**Phụ trách**: `backend-specialist`
- [ ] Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- [ ] Giải quyết conflict trong `PlayerNextEpisodeAutoPlay.kt`: giữ nguyên lệnh gọi `shouldTriggerNextEpisodePreload(...)` ở `isAtNextEpisodeThreshold()` và bổ sung điều kiện `postCreditsSkipStartMs` / `shouldPreloadByPostCreditsSkip` (PR #2928) vào bên trong `shouldTriggerNextEpisodePreload(...)` với `NEXT_EPISODE_PRELOAD_LEAD_MS`.
- [ ] Bổ sung unit test trong `NextEpisodeAutoPlaySelectionTest.kt` xác nhận `shouldTriggerNextEpisodePreload` kích hoạt sớm 10 phút trước điểm post-credits skip.

### 🔹 Task 3 (`TASK-SYNC-261207-03`): Smart XML Merge cho `values-vi/strings.xml` & Kiểm định AST
**Phụ trách**: `frontend-specialist`
- [ ] Thực thi Smart XML Merge bằng Python AST trên `values-vi/strings.xml`: lấy nền Upstream mới nhất (`2.577` strings, `9` plurals), giữ lại bản dịch đầy đủ của Fast cho `settings_advanced_clear_cw_cache_subtitle`, và ghép trọn **140 keys độc quyền Fast**.
- [ ] Kiểm định AST toàn bộ `values/strings.xml` và `values-vi/strings.xml`: đúng **2.717 strings, 9 plurals**, `0` duplicate keys, `0` missing keys giữa EN và VI, `0` extra keys, `0` conflict markers.

### 🔹 Task 4 (`TASK-SYNC-261207-04`): Rà soát 4 File Auto-Merged, Move Source Set & Kiểm tra Định dạng
**Phụ trách**: `quality-inspector`
- [ ] Rà soát 4 file auto-merged (`values/strings.xml`, `MetaDetailsModels.kt`, `HomeScreen.kt`, `SettingsScreen.kt`) và xác nhận chuyển `HeroTrailerPlayerSurface.android.kt` / `LetterboxSampler.kt` sang `androidMain` không để sót file trùng ở `androidFull`/`androidPlaystore`.
- [ ] Xác nhận `AppFeaturePolicy.android.kt` (`androidFull`) giữ `youTubeTrailerPlaybackEnabled = true` và `Version.xcconfig` giữ nguyên `1.3.5 (181)`.
- [ ] Chạy `git diff --cached --check`, xác minh `0` conflict markers và đánh dấu trọn vẹn Checklist Mục 6.

### 🔹 Task 5 (`TASK-SYNC-261207-05`): Kiểm thử Tự động Toàn diện & Biên dịch Android Full Debug
**Phụ trách**: `test-engineer`
- [ ] Chạy toàn bộ Unit/Robolectric Tests: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` (kỳ vọng `0 failures, 0 errors`, bao gồm `PlayerNextEpisodeRulesTest` mới, `NextEpisodeAutoPlaySelectionTest`, `Calendar*Test`, `HeroTrailerSelectorTest`, `MetaDetailsParserTest`, `HomeLibraryPremieresTest`, và toàn bộ test TTS/Search/Usenet).
- [ ] Chạy biên dịch APK: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` (kỳ vọng `BUILD SUCCESSFUL`).

### 🔹 Task 6 (`TASK-SYNC-261207-06`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- [ ] Commit merge chuẩn hóa trên `merge/upstream-20261207`.
- [ ] Cập nhật trạng thái hoàn tất 100% trong `task.md` và `PLAN-merge-upstream-20261207.md`.
- [ ] Fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết (kèm bảng đối chiếu đầy đủ các vị trí đã thay thế/cải thiện và kết quả kiểm chứng).

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Ghi đè hoặc làm suy giảm cửa sổ preload 10 phút / `NextEpisodeSourceMatcher` trong `PlayerNextEpisodeAutoPlay.kt`** | **Trung bình** | Tích hợp điều kiện `postCreditsSkipStartMs` vào trong hàm `shouldTriggerNextEpisodePreload(...)` dùng `NEXT_EPISODE_PRELOAD_LEAD_MS`; bổ sung test trong `NextEpisodeAutoPlaySelectionTest` và chạy đủ bộ test Next Episode. |
| **Trùng lặp hoặc thiếu key trong `values-vi/strings.xml` (mất 140 key riêng Fast hoặc mất bản dịch đầy đủ `settings_advanced_clear_cw_cache_subtitle`)** | **Trung bình** | Dùng script Smart XML Merge bằng Python AST, kiểm định 1-1 với `values/strings.xml` (`2.717` strings, `9` plurals, `0` duplicate, `0` missing). |
| **Lỗi `Redeclaration` khi chuyển `HeroTrailerPlayerSurface.android.kt` / `LetterboxSampler.kt` sang `androidMain`** | **Thấp** | Xác minh `git status` không còn file trùng ở `androidFull`/`androidPlaystore` và xác thực bằng `:composeApp:testAndroidHostTest` + `:androidApp:assembleFullDebug`. |
| **Lệch tham số `showPremieresInCw` trong `SettingsScreen.kt` hoặc `HomeScreen.kt`** | **Thấp** | Rà soát trực tiếp diff của 2 file sau merge và chạy toàn bộ suite test Compose + build APK. |

---

## 🧪 9. Kế hoạch Kiểm chứng (Verification Plan)

### Kiểm thử Tự động (Automated)
1. **Kiểm định XML AST**: `values/strings.xml` & `values-vi/strings.xml` khớp 1-1 (**2.717 strings, 9 plurals**), `0` duplicate keys, `0` missing keys, `0` conflict markers.
2. **Kiểm định Unit/Robolectric Tests**: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` đạt `0 failures, 0 errors`.
3. **Kiểm định Biên dịch APK**: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` đạt `BUILD SUCCESSFUL`.

### Kiểm thử Thủ công Đề xuất (Manual)
1. Mở **Cài đặt ➔ Tiếp tục xem**: kiểm tra công tắc mới *"Hiển thị mục Ra mắt trong Tiếp tục xem"* hoạt động đúng trên màn hình Trang chủ.
2. Mở **Thư viện ➔ Lịch phát sóng (Calendar)** ở chế độ dọc & xoay ngang (hoặc trên tablet): kiểm tra giao diện responsive mới (`CalendarCompactLayout` / `CalendarWideLayout`) và bản dịch tiếng Việt.
3. Mở 1 phim có trailer trực tiếp từ addon/TMDB: kiểm tra phần Trailer ở màn hình Chi tiết hoạt động bình thường (cả YouTube trailer vẫn hoạt động trên bản Full).
4. Phát 1 tập phim bộ có đoạn post-credits: kiểm tra tải trước nguồn tập tiếp theo + *Next Episode Source Matching* + phụ đề + TTS Offline hoạt động mượt mà; kiểm tra nhanh Live TV, TorrServer và Cài đặt Nguồn tìm kiếm.
