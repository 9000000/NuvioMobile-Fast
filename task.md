# Task Management: NuvioMobile Fast

## 📋 Trạng thái Hiện tại: ĐÃ HOÀN TẤT 100% (`PLAN-merge-upstream-20261221` - Merged via `403687b92`)

---

### ✅ Đợt công việc Mới: Đồng bộ Upstream `9000000/NuvioMobile` (`13/12/2026` ➔ `21/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261221.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261221.md) | Merge Base: `7607ac0b0` ➔ Upstream HEAD: `172b5c212` (209 commits / 402 files) | Merge Commit: `403687b92`*

- [x] **TASK-SYNC-261221-01** (`git-specialist`): Đã commit kế hoạch (`9348f2d1c`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261221` và chuyển sang nhánh làm việc `merge/upstream-20261221`.
- [x] **TASK-SYNC-261221-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết sạch 5 file Code/Config Hard Conflicts (`Version.xcconfig` giữ `1.3.8 / 184`, `PlayerControlActions.kt` giữ `horizontalScroll` + `tint` + nút Fast và ghép `onLongClick`/`combinedClickable`, `PlayerControls.kt`, `PlayerScreenRuntimeChapters.kt`, `PlayerScreenRuntimeUi.kt` giữ cả `TorrentFilePickerDialog` & `SubtitleSyncPanel`).
- [x] **TASK-SYNC-261221-03** (`frontend-specialist`): Hoàn tất Smart XML Merge bằng Python AST cho `values-vi/strings.xml` (nền Upstream `2.628` strings / `9` plurals + trọn `140` keys độc quyền Fast ➔ `2.768` strings / `9` plurals) và dịch bổ sung 21 chuỗi mới cho `values-vi/autosync_toast_strings.xml` (`29/29`), kiểm toán AST đạt 100% khớp (`0` dupes / `0` missing) trên toàn bộ 10 file XML `values-vi/`.
- [x] **TASK-SYNC-261221-04** (`quality-inspector`): Đã rà soát ngữ nghĩa 30 file Auto-Merged; phát hiện & vá triệt để lỗi tương tác trên `PlayerEngine.android.kt` giúp nhánh `startLibassAddonSubtitle` mới (PR #3043/#3068) vẫn cấp timeline & đọc cue cho TTS Offline; xác minh `SkipIntroButton` gọi `SubtitleTtsCoordinator.onSeek()`, giữ nguyên Trakt PKCE / Simkl OAuth V2 / `PhimMoi` & `Oswald` / Live TV / TorrServer / Search Settings / Next Episode Matching / `lib-nuvio-engine-android-0.1.9.aar`, và `git diff --cached --check` đạt `exit 0`.
- [x] **TASK-SYNC-261221-05** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` (**451 suites / 3.406 tests PASS, 0 failures, 0 errors, 1 skipped**, `BUILD SUCCESSFUL in 9m 40s`).
- [x] **TASK-SYNC-261221-06** (`test-engineer`): Hoàn tất biên dịch `:androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` (`BUILD SUCCESSFUL in 8m 28s`, `androidApp-full-debug.apk` `243.5 MB`, `1.463` entries — đủ 4 ABI cho cả 6 native libs gồm `libnuvio_engine.so` `0.1.9` & `libasskt.so`, đủ `tts_en_vi_dict.tsv` `1.156` dòng, `silero_vad_v5_16k.bin`, font `PhimMoi` & `Oswald`).
- [x] **TASK-SYNC-261221-07** (`orchestrator`): Đã commit merge chuẩn hóa `403687b92` trên `merge/upstream-20261221`, cập nhật `task.md` & `PLAN-merge-upstream-20261221.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`07/12/2026` ➔ `08/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261208.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261208.md) | Merge Base: `4d1dbf79c` ➔ Upstream HEAD: `a0b9ed9e1` (31 commits / 35 files) | Merge Commit: `3b005d8e7`*

- [x] **TASK-SYNC-261208-01** (`git-specialist`): Đã commit kế hoạch (`5fa6f6726`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261208` và chuyển sang nhánh làm việc `merge/upstream-20261208`.
- [x] **TASK-SYNC-261208-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết Hard Conflict duy nhất tại `iosApp/Configuration/Version.xcconfig` (giữ bản Fast `1.3.6` / `182`).
- [x] **TASK-SYNC-261208-03** (`quality-inspector`): Đã rà soát 5 file auto-merged (`FloatingNavigationBar.android.kt`, `FoldControls.kt`, `PlayerScreenRuntimeSourceActions.kt`, `PlayerScreenRuntimeState.kt`, `PlayerPlatformEffects.ios.kt`), xác minh `lib-extractor-release.aar`, `native/usenet/*` (`b1029921`), toàn bộ tùy chỉnh Fast (kể cả phiên âm TTS `6ff79e045`) nguyên vẹn, `git diff --cached --check` sạch, và vá lỗi thiếu tham số `labelHeight` từ PR #2911 trong `FloatingNavigationBarGestureTest.kt`.
- [x] **TASK-SYNC-261208-04** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full"` (**408 suites / 3.004 tests PASS, 0 failures, 0 errors, 1 skipped**, gồm `FloatingNavigationBarGestureTest` 2/2, `MetaDetailsRepositoryTest` 3/3, `PlayerPercentResumeTest` 4/4, `DebridFileSelectorTest` 25/25, 4 suite Usenet 95/95 và toàn bộ test Fast/TTS).
- [x] **TASK-SYNC-261208-05** (`test-engineer`): Hoàn tất biên dịch `:androidApp:assembleFullDebug "-Pnuvio.android.distribution=full"` (`BUILD SUCCESSFUL in 7m 22s`, `androidApp-full-debug.apk` `241.6 MB`, `1.379` entries — khớp 100% SHA-256 4 ABI của `libnuvio_usenet.so` bản `b1029921`, đủ `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so`, `libmpv.so`, `tts_en_vi_dict.tsv` 1.156 dòng, `silero_vad_v5_16k.bin`).
- [x] **TASK-SYNC-261208-06** (`orchestrator`): Đã commit merge chuẩn hóa `3b005d8e7` trên `merge/upstream-20261208`, cập nhật `task.md` & `PLAN-merge-upstream-20261208.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`02/12/2026` ➔ `07/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261207.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261207.md) | Merge Base: `c03674b00` (đã gồm toàn bộ `02/12`–`06/12`) ➔ Upstream HEAD: `4d1dbf79c` (40 commits / 74 files) | Merge Commit: `d6c60a67d`*

- [x] **TASK-SYNC-261207-01** (`git-specialist`): Đã commit kế hoạch (`a05884e7e`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261207` và chuyển sang nhánh làm việc `merge/upstream-20261207`.
- [x] **TASK-SYNC-261207-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`, giải quyết Hard Conflict `PlayerNextEpisodeAutoPlay.kt` (giữ `shouldTriggerNextEpisodePreload` + cửa sổ 10 phút của Fast và tích hợp điều kiện `postCreditsSkipStartMs` của PR #2928), bổ sung unit test trong `NextEpisodeAutoPlaySelectionTest.kt` (`10/10` PASS).
- [x] **TASK-SYNC-261207-03** (`frontend-specialist`): Hoàn tất Smart XML Merge bằng Python AST cho `values-vi/strings.xml` (nền Upstream `2.577` strings / `9` plurals + giữ bản dịch đầy đủ Fast cho `settings_advanced_clear_cw_cache_subtitle` + ghép trọn `140` keys độc quyền Fast ➔ `2.717` strings, `9` plurals, `0` dupes, `0` missing vs `values/strings.xml`).
- [x] **TASK-SYNC-261207-04** (`quality-inspector`): Đã rà soát 4 file auto-merged (`values/strings.xml`, `MetaDetailsModels.kt`, `HomeScreen.kt`, `SettingsScreen.kt`), xác minh chuyển `HeroTrailerPlayerSurface.android.kt` / `LetterboxSampler.kt` sang `androidMain` sạch trùng lặp, xác nhận `Version.xcconfig` (`1.3.5 / 181`) & toàn bộ tùy chỉnh Fast nguyên vẹn, `git diff --cached --check` sạch.
- [x] **TASK-SYNC-261207-05** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full"` (**406 suites / 2.969 tests PASS, 0 failures, 0 errors, 1 skipped**) và biên dịch `:androidApp:assembleFullDebug "-Pnuvio.android.distribution=full"` (`BUILD SUCCESSFUL`, `androidApp-full-debug.apk` `241.5 MB`).
- [x] **TASK-SYNC-261207-06** (`orchestrator`): Commit merge chuẩn hóa `d6c60a67d` trên `merge/upstream-20261207`, cập nhật `task.md` & `PLAN-merge-upstream-20261207.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`03/12/2026` ➔ `06/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261206.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261206.md) | Merge Base: `228e1fab9` ➔ Upstream HEAD: `c03674b00` (67 commits / 137 files) | Merge Commit: `4d5eebaed`*

- [x] **TASK-SYNC-261206-01** (`git-specialist`): Đã commit kế hoạch (`a99c86c39`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261206` và chuyển sang nhánh làm việc `merge/upstream-20261206`.
- [x] **TASK-SYNC-261206-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết 2 file Code/Config Conflict (`PlayerEngine.android.kt` 2 hunks giữ cả Fast + Upstream; `iosApp/Configuration/Version.xcconfig` giữ bản Fast `1.3.4` / `180`).
- [x] **TASK-SYNC-261206-03** (`frontend-specialist`): Đã giải quyết `values/strings.xml` và thực thi Smart XML Merge trên `values-vi/strings.xml` (**2.714 strings, 9 plurals**, giữ trọn **140 keys độc quyền Fast**, gỡ 11 keys Notification Test thừa, cập nhật `settings_advanced_clear_cw_cache_subtitle`, bổ sung 23 strings + 2 plurals tiếng Việt cho *Episode Calendar*, kiểm định AST `0` dupes / `0` missing / `0` extra).
- [x] **TASK-SYNC-261206-04** (`quality-inspector`): Đã rà soát toàn diện 13 file auto-merged trọng yếu (`StreamAutoPlaySelector.kt`, `PlayerPlaybackNetworking.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerPlatformEffects.*`, `MainActivity.kt`, `AppShellComponents.kt`, `MainAppContent.kt`, `HomeScreen.kt`, `SettingsSearch.kt`, `WatchProgressRepository.kt`, `gradle/libs.versions.toml`), chạy `git diff --cached --check` sạch và xác nhận bảo toàn 100% tùy chỉnh Fast.
- [x] **TASK-SYNC-261206-05** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full"` (**405 suites / 2.949 tests PASS, 0 failures, 0 errors, 1 skipped**) và biên dịch `:androidApp:assembleFullDebug "-Pnuvio.android.distribution=full"` (`BUILD SUCCESSFUL`, `androidApp-full-debug.apk` `241.4 MB` có đủ 4 ABI `libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so`, `libmpv.so` v0.2.2, `tts_en_vi_dict.tsv`, `silero_vad_v5_16k.bin`).
- [x] **TASK-SYNC-261206-06** (`orchestrator`): Commit merge chuẩn hóa `4d5eebaed` trên `merge/upstream-20261206`, cập nhật `task.md` & `PLAN-merge-upstream-20261206.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Tự động Phát Tập Tiếp Theo (Đúng Addon & Giống Thông Số Link Cũ) — HOÀN THÀNH
*Kế hoạch chi tiết: [`PLAN-next-episode-source-matching.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-next-episode-source-matching.md)*

- [x] **TASK-NEXTEP-01** (`backend-specialist`): Tái sử dụng `DebridStreamMetadata` + chuẩn hóa helper `internal` (`filterAutoPlayScope`, `filterAutoPlayRegex`, `isAutoPlayable`, `isPendingDebridAutoPlay`) trong `StreamAutoPlaySelector.kt`, và xây dựng `NextEpisodeSourceMatcher.kt` (`features/player/`: `StreamVariantTag`, `NextEpisodeSourceReference`, `StreamSpecFingerprint`, `NextEpisodeSourceMatcher` — chấm điểm tương đồng `bingeGroup`, `FilenameEpisodeMatcher`, `sourceName`, template tên link, độ phân giải/HDR/DV/codec/audio/nhóm release/Vietsub-Thuyết minh và fallback từ `PlayerMediaInfo`).
- [x] **TASK-NEXTEP-02** (`backend-specialist`): Nâng cấp `PlayerNextEpisodeAutoPlay.kt` (`NextEpisodeSelectionDecision`, `evaluateNextEpisodeAutoPlay`, `nextEpisodeAddonWaitTimeoutMs`, `shouldTriggerNextEpisodePreload`) chờ đủ lâu cho addon đang phát & addon chậm tải xong (`NEXT_EPISODE_MIN_ADDON_WAIT_MS = 90_000L` hoặc `NEXT_EPISODE_HARD_TIMEOUT_MS = 120_000L`), tăng tải trước nguồn tập tiếp theo lên sớm hơn **10 phút** (`NEXT_EPISODE_PRELOAD_LEAD_MS = 10 * 60 * 1_000L`, kết hợp `StreamSearchSessions` TTL 20 phút), chọn ứng viên tốt nhất trong chính addon đó (hoặc khớp tên duy nhất qua `resolveTargetGroups`), và chỉ fallback sang addon khác khớp thông số nhất khi bật Dự phòng.
- [x] **TASK-NEXTEP-03** (`backend-specialist`): Kết nối `NextEpisodeSourceReference` qua `PlayerScreenRuntimeState.kt`, `PlayerScreenRuntimeSourceActions.kt` (gọi `cancelNextEpisodePreload()` khi reset sang tập mới), `PlayerScreenRuntimeEffects.kt` (thêm key `preloadNextEpisodeSources`), `StreamDestination.kt` (TorrServer `stream`/`sourceFilename`) và `PlayerScreenRuntimeSourceFallback.kt` (`evaluateSourceFallbackStep`, nâng `SOURCE_FALLBACK_POLL_COUNT = 180` = 90s).
- [x] **TASK-NEXTEP-04** (`frontend-specialist`): Cập nhật `PlaybackUpNextSettings.kt`, mở rộng `STREAM_AUTO_PLAY_TIMEOUT_VALUES` (`45, 60`) trong `PlayerSettingsRepository.kt`, và chuỗi EN/VI (`values/strings.xml`, `values-vi/strings.xml` — `en: 2707`, `vi: 3426`, `0` trùng lặp) hiển thị nhất quán tùy chọn Dự phòng khi bật tự động phát tập tiếp theo (ở cả `MANUAL`, `FIRST_STREAM`, `REGEX_MATCH`).
- [x] **TASK-NEXTEP-05** (`test-engineer` / `quality-inspector`): Viết `NextEpisodeSourceMatcherTest.kt` (`7/7` PASS), `NextEpisodeAutoPlaySelectionTest.kt` (`9/9` PASS) và bổ sung test trong `PlayerSourceFallbackTest.kt` (`14/14` PASS); chạy `:composeApp:testAndroidHostTest` (`394 suites / 2870 tests, 0 failures, 0 errors, 1 skipped`, `BUILD SUCCESSFUL in 8m 41s`) và `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL in 4m 15s`).

---

### ✅ Đợt công việc Trước: Cài đặt Tìm kiếm (Bật/Tắt Theo Từng Addon & Từng Catalog) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-search-addon-settings.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-search-addon-settings.md)*

- [x] **TASK-SEARCHSET-01** (`backend-specialist`): Đã tạo `SearchSettingsStorage` (`commonMain`/`androidMain`/`iosMain`) và `SearchSettingsRepository` (lưu theo `ProfileScopedKey` cả `disabled_search_addon_urls` và `disabled_search_catalog_keys` với `SearchCatalogKey(manifestUrl, type, catalogId)`, mặc định BẬT, kèm `searchableAddons()` và `setCatalogSearchEnabled()`), nối vào `MainActivity.kt` và `ProfileRepository.kt`.
- [x] **TASK-SEARCHSET-02** (`backend-specialist`): Đã cập nhật `SearchRepository.search(...)` và `buildSearchRequests(...)` lọc theo cả `disabledAddonUrls` lẫn `disabledCatalogKeys` (đưa vào `requestKey`), giữ nguyên hoàn toàn `refreshDiscover(...)`, `HomeRepository`, `AddonRepository`, `MetaDetailsRepository` và `StreamsRepository`.
- [x] **TASK-SEARCHSET-03** (`frontend-specialist`): Đã thêm `SettingsPage.Search`, xây dựng `SearchSettingsPage.kt` (hỗ trợ cả công tắc toàn bộ addon và khung mở rộng bật/tắt riêng lẻ từng catalog tìm kiếm khi addon có >= 2 catalog), gắn vào `ContentDiscoverySettingsPage.kt`, `SettingsScreen.kt` (Mobile & Tablet) và `SettingsSearch.kt`.
- [x] **TASK-SEARCHSET-04** (`frontend-specialist` / `test-engineer`): Đã nối tự động reload theo `SearchSettingsUiState` và nút ⚙️ cài đặt nhanh trên `SearchScreen.kt` (`AppShellComponents.kt` / `MainAppContent.kt`), bổ sung chuỗi EN/VI (`values/strings.xml` & `values-vi/strings.xml`, 0 duplicate keys), và viết Unit/UI Tests (`SearchSettingsRepositoryTest`, `SearchSettingsPreferencesTest`, `SettingsPagesTest`).
- [x] **TASK-SEARCHSET-05** (`test-engineer` / `quality-inspector`): Hoàn tất `:composeApp:testAndroidHostTest` (**392 suites / 2.852 tests PASS, 0 failures, 0 errors, 1 skipped**; gồm `SearchSettingsRepositoryTest` `4/4`, `SearchSettingsPreferencesTest` `8/8`, `SettingsPagesTest` `9/9`, `SearchRequestStateTest` `6/6`) và biên dịch `:androidApp:assembleFullDebug` (**`BUILD SUCCESSFUL`**).

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`02/12/2026` ➔ `03/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261203.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261203.md) | Merge Base: `81e9cc60d` ➔ Upstream HEAD: `228e1fab9` (42 commits / 137 files) | Merge Commit: `ed1fa224f`*

- [x] **TASK-SYNC-261203-01** (`git-specialist`): Đã khôi phục CRLF ở `PLAN-merge-upstream-20261202.md`, commit kế hoạch (`64ff5996d`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261203`, đồng bộ sạch `origin/main` (`26a8b88ef`), và chuyển sang nhánh làm việc `merge/upstream-20261203`.
- [x] **TASK-SYNC-261203-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`; giải quyết 2 file Code Conflict (`PlayerEngine.android.kt`, `PlayerScreenRuntimeSourceActions.kt`); xử lý **Semantic Conflict** hợp nhất `val drmSessionManagerProvider` (ClearKey Add-on + Live TV DRM) và truyền `isAutoPlay` cho `TorrServer` (`countEpisodeSwitch`).
- [x] **TASK-SYNC-261203-03** (`frontend-specialist`): Đã hoàn tất Smart XML Merge cho `values-vi/strings.xml` (**2.685 strings**, **6 plurals**, **0 dupes**, **0 missing vs `values/`**, bảo toàn trọn **125 keys riêng Fast**, gỡ 3 keys thừa `addons_move_up`/`addons_move_down`/`compose_player_fetch_subtitles`, bổ sung **10 bản dịch tiếng Việt mới**).
- [x] **TASK-SYNC-261203-04** (`quality-inspector`): Đã rà soát 27 file auto-merged trọng yếu, phát hiện và sửa triệt để 2 lỗi auto-merge (trùng tham số `drmSessionManagerProvider` trong `PlayerLibassCompat.kt` & `PlayerEngine.android.kt`; khôi phục `import androidx.compose.foundation.clickable` cho `SubtitleImportRow` trong `SubtitleModal.kt`), xác nhận 0 conflict markers và bảo toàn 100% tùy chỉnh Fast.
- [x] **TASK-SYNC-261203-05** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest` (**390 suites / 2.839 tests PASS, 0 failures, 0 errors, 1 skipped** — gồm 6 suite mới ClearKey/StillWatching/AddonOrder/LanguagePref + 26 suite Usenet + 9 suite TTS) và biên dịch `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL` với Compose Multiplatform `1.13.0`, `androidApp-full-debug.apk` `240.9 MB` có đủ `libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so`, `tts_en_vi_dict.tsv`, `silero_vad_v5_16k.bin`, `ic_launcher_gold`).
- [x] **TASK-SYNC-261203-06** (`orchestrator`): Commit merge chuẩn hóa `ed1fa224f` trên `merge/upstream-20261203`, cập nhật `task.md` & `PLAN-merge-upstream-20261203.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`27/11/2026` ➔ `02/12/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261202.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261202.md) | Merge Base: `6d2fdab63` ➔ Upstream HEAD: `81e9cc60d` (112 commits / 237 files) | Merge Commit: `fddfcc967` | Version: `1.3.2 (178)` (`63f69cd65`)*

- [x] **TASK-SYNC-261202-01** (`git-specialist`): Đã commit kế hoạch (`5677ef7df`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261202` và chuyển sang nhánh làm việc `merge/upstream-20261202`.
- [x] **TASK-SYNC-261202-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết sạch 7 file Code/Config Hard Conflicts (`androidApp/build.gradle.kts`, `iosApp/Configuration/Version.xcconfig`, `AppShellComponents.kt`, `StreamDestination.kt`, `PlayerScreenRuntimeSourceActions.kt`, `ProfileRepository.kt`, `SettingsModels.kt`) — giữ trọn `RenameReleaseApksTask`, `LiveTv`, `TorrServer`, `LastSelectedStreamStore` (`isResolvedDebridCall = true` cho Usenet), không khôi phục `pendingP2pStreamOpen`, xóa 2 import thừa ở `AppShellComponents.kt`.
- [x] **TASK-SYNC-261202-03** (`frontend-specialist`): Đã hoàn tất Smart XML Merge cho `values-vi/` (`strings.xml`: **2.678 strings**, **6 plurals**, **0 dupes**, bảo toàn trọn 125 keys riêng của Fast + thêm 12 keys mới của Upstream; đồng bộ `audio_sync_strings.xml` 20 strings & `autosync_toast_strings.xml` 8 strings theo bản chính thức upstream; xác minh `strings_usenet.xml` đủ **414/414 strings**, `0` chuỗi thiếu trên toàn bộ 10 file XML `values-vi/`).
- [x] **TASK-SYNC-261202-04** (`backend-specialist` / `quality-inspector`): Đã bổ sung `UsenetPlayback.release(activeSourceUrl)` vào `switchToTorrServerStream` & `switchToTorrServerEpisodeStream`, rà soát toàn bộ 28 file auto-merged trọng yếu (`composeApp/build.gradle.kts`, `PlayerEngine.android.kt`, `PlaybackAudioSettings.kt`, `SettingsScreen.kt`, `P2pStreaming.kt`, `StreamModels.kt`, `AppGate.kt`, `MainAppContent.kt`, `MainActivity.kt`, `store.json`, `PiperModelManager.android.kt`) xác nhận 0 conflict markers và bảo toàn 100% tùy chỉnh Fast.
- [x] **TASK-SYNC-261202-05** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest` (**384 suites / 2.791 tests PASS, 0 failures, 0 errors** — gồm 26 suite Usenet, 4 suite NightMode/MatroskaChapter/ReleaseDate, 9 suite TTS) và `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL` — xác minh trực tiếp trong `androidApp-full-debug.apk` có đủ 4 ABI `libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so` v0.0.15, `tts_en_vi_dict.tsv`, `silero_vad_v5_16k.bin`, `Usenet-engine-NOTICE.md`).
- [x] **TASK-SYNC-261202-06** (`orchestrator`): Ghi nhận commit merge `fddfcc967` & bump version `1.3.2 (178)` (`63f69cd65`), cập nhật tài liệu nghiệm thu, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`21/11/2026` ➔ `27/11/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261127.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261127.md) | Merge Base: `4ec93635a` ➔ Upstream HEAD: `6d2fdab63` (32 commits) | Merge Commit: `c05311c1f`*

- [x] **TASK-SYNC-261127-01** (`git-specialist`): Commit `iosApp/Configuration/Version.xcconfig` (`1.3.0` / `176` — `f61956430`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261127` và nhánh làm việc `merge/upstream-20261127`.
- [x] **TASK-SYNC-261127-02** (`backend-specialist`): Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết 2 Hard Conflicts: `AutoSyncPlatform.android.kt` (nhận bản `PlayerPlaybackNetworking.playbackHttpClient` vượt trội) và `PlayerEngine.android.kt` (3 hunks: imports, tách `AudioSyncTaps` không gây overhead cho TTS, hợp nhất ASS styling + cờ `hideVisual` TTS trên libmpv; cập nhật `AutoSyncSyncedSubtitle.status` API mới).
- [x] **TASK-SYNC-261127-03** (`backend-specialist` / `quality-inspector`): Xử lý Critical Semantic Conflict trùng `sherpa-onnx-1.13.8.aar` trong `composeApp/build.gradle.kts` (dùng chung 1 file cục bộ SHA-256 khớp 100% cho cả Piper TTS & Audio Sync), dọn lặp `composeApp/proguard-rules.pro`, và rà soát toàn bộ file auto-merged (`SubtitleAppearance`, `SubtitleModal`, `PlayerScreenRuntimeUi`, `PlayerEngine.ios.kt`, `MainActivity.kt`, `androidApp/build.gradle.kts`).
- [x] **TASK-SYNC-261127-04** (`frontend-specialist`): Bổ sung bản dịch Tiếng Việt chuẩn cho Audio Sync Fallback (`values-vi/audio_sync_strings.xml`, `values-vi/autosync_toast_strings.xml`) và `subtitle_customize_ass` (`values-vi/strings.xml`), xác minh `0` duplicate keys XML.
- [x] **TASK-SYNC-261127-05** (`test-engineer`): Chạy toàn bộ `:composeApp:testAndroidHostTest` (**356 suites PASS, 0 failures, 0 errors**) và biên dịch `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL` — không lỗi duplicate class/native lib, tương thích Nuvio Engine `0.1.7`, có đủ `tts_en_vi_dict.tsv` & `silero_vad_v5_16k.bin`).
- [x] **TASK-SYNC-261127-06** (`orchestrator`): Commit merge chuẩn hóa `c05311c1f`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `9000000/NuvioMobile` (`22/11/2026` ➔ `24/11/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261124.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261124.md) | Merge Base: `642f6e031` ➔ Upstream HEAD: `4ec93635a` (33 commits) | Merge Commit: `830161c70`*

- [x] **TASK-SYNC-261124-01** (`git-specialist`): Đã commit `iosApp/Configuration/Version.xcconfig` (`1.2.9` / `175` — `b7b7fe0b3`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261124` (`9629b78e1`) và nhánh làm việc `merge/upstream-20261124`.
- [x] **TASK-SYNC-261124-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite` và giải quyết sạch 2 file conflict: `Version.xcconfig` (giữ `1.2.9` / `175`) và Smart XML Merge `values-vi/strings.xml` (`2.665` strings, `6` plurals, `0` dups — bảo tồn trọn 125 key riêng của Fast, thêm 2 `<plurals>` Downloads, sửa typo dấu `"` thừa, dọn 5 key Downloads cũ không còn dùng).
- [x] **TASK-SYNC-261124-03** (`quality-inspector`): Đã rà soát 4 file auto-merged (`SubtitleAudioModels.kt`, `SubtitleModal.kt`, `PlayerEngine.android.kt`, `PlayerEngine.ios.kt`), xác nhận giữ nguyên `subtitleOutlineWidthRange = 1..10`, `subtitleFontFamily`, nút `+ Thêm phụ đề`, toàn bộ hook TTS, và toàn bộ 11 file XML hợp lệ (`0` dups).
- [x] **TASK-SYNC-261124-04** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest` (**336 suites / 2.338 tests PASS, 0 fail** — gồm 3 suite mới từ upstream: `AddonHttpTextLimitTest`, `AddonSyncEligibilityTest`, `PluginMediaTypeTest` + toàn bộ 9 suite TTS) và `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL`, tương thích 100% với 2 Media3 AAR mới).
- [x] **TASK-SYNC-261124-05** (`orchestrator`): Đã commit merge `830161c70`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### ✅ Đợt công việc Trước: Đồng bộ Upstream `NuvioMedia/NuvioMobile` (`18/11/2026` ➔ `23/11/2026`) — HOÀN TẤT 100%
*Kế hoạch chi tiết: [`PLAN-merge-upstream-20261123.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-merge-upstream-20261123.md) | Merge Base: `b66f7725c` ➔ Upstream HEAD: `642f6e031` (40 commits) | Merge Commit: `e31731649`*

- [x] **TASK-SYNC-261123-01** (`git-specialist`): Đã commit sạch tính năng Phiên âm TTS (`db71cc1f7`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261123` (`d87bd1985`) và nhánh làm việc `merge/upstream-20261123`.
- [x] **TASK-SYNC-261123-02** (`backend-specialist`): Đã chạy `git merge --no-commit --no-ff upstream/cmp-rewrite` và giải quyết conflict duy nhất tại `androidApp/src/main/AndroidManifest.xml` (giữ trọn cả `<uses-feature android:name="android.hardware.wifi" android:required="false" />` và khối `<queries>` TTS).
- [x] **TASK-SYNC-261123-03** (`quality-inspector`): Đã rà soát 4 file auto-merged (`SubtitleAudioModels.kt`, `SubtitleModal.kt`, `values/strings.xml`, `store.json`), xác nhận `0` duplicate keys XML, JSON hợp lệ, và 100% tùy chỉnh độc quyền của Fast còn nguyên vẹn.
- [x] **TASK-SYNC-261123-04** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest` (**333 suites / 2.327 tests PASS, 0 fail** — gồm cả `ServerProfileDeviceIdTest` mới & toàn bộ 9 suite TTS) và `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL`), xác minh Merged Manifest chứa đủ Wi-Fi optional + `<queries>` TTS.
- [x] **TASK-SYNC-261123-05** (`orchestrator`): Đã commit merge `e31731649`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

### 🗣️ Đợt công việc Trước: Phiên âm Tên riêng & Từ tiếng Anh cho TTS Tiếng Việt (`PLAN-tts-english-proper-name-transliteration` - HOÀN TẤT, commit `db71cc1f7`)
*Kế hoạch chi tiết: [`PLAN-tts-english-proper-name-transliteration.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-tts-english-proper-name-transliteration.md) | Nguồn tham chiếu: `NuvioTV-Fast`*

- [x] **TASK-TTSTRANS-01** (`backend-specialist`): Đóng gói từ điển `tts_en_vi_dict.tsv` (1.015 mục) vào `composeApp/src/commonMain/composeResources/files/tts_en_vi_dict.tsv` và xây dựng `TtsPhoneticDictionary.kt` thuần KMP (nạp nền trên `Dispatchers.Default`, sửa lập chỉ mục cho từ ghép gạch nối/dấu chấm như `spider-man`, `obi-wan`, `wi-fi`, `middle-earth`, `k.o`) kèm `TtsPhoneticDictionaryAssetTest.kt`.
- [x] **TASK-TTSTRANS-02** (`backend-specialist`): Xây dựng `EnglishToVietnameseTransliterator.kt` thuần KMP (single-pass zero-regex scanner, hỗ trợ nháy cong `’`, bảo vệ URL/email giữa câu, stop words tiếng Việt, loại bỏ phụ âm tiếng Việt `ph`/`th`/`tr` khỏi `ENGLISH_CLUSTERS`, từ viết tắt, rule-based fallback) kèm `EnglishToVietnameseTransliteratorTest.kt` trong `commonTest` và benchmark 500 cues `< 500ms`.
- [x] **TASK-TTSTRANS-03** (`backend-specialist`): Mở rộng `SubtitleTtsModels.kt` (`transliterateEnglishNames = true`, `isVietnameseTtsTarget(...)`) và cập nhật lưu trữ `SubtitleTtsStorage` (Android `SharedPreferences` & iOS `NSUserDefaults`) kèm test trong `SubtitleTtsStorageTest.kt`.
- [x] **TASK-TTSTRANS-04** (`backend-specialist`): Tích hợp `prepareTtsSpeechText(...)` vào `SubtitleTtsCoordinator.kt` cho cả Speak, Queue/Carry-Over, Preview, và **Piper Lookahead Pre-Synthesis** (đồng bộ `PcmCacheKey`, xóa `pcmCache` khi bật/tắt tùy chọn, preload từ điển khi `ensureLoaded()`) kèm test trong `SubtitleTtsCoordinatorTimingTest.kt`.
- [x] **TASK-TTSTRANS-05** (`frontend-specialist`): Thêm công tắc `"Phiên âm tên riêng & từ tiếng Anh"` vào `PlaybackAudioTtsSettings.kt`, `SubtitleTtsModal.kt` và đăng ký từ khóa trong `SettingsSearch.kt`.
- [x] **TASK-TTSTRANS-06** (`test-engineer`): Hoàn tất `:composeApp:testAndroidHostTest` (**332 suites / 2.325 tests PASS, 0 fail**), biên dịch `:androidApp:assembleFullDebug` (`BUILD SUCCESSFUL`), xác minh `tts_en_vi_dict.tsv` (`18.389` bytes) đã đóng gói bên trong APK và rule ProGuard sẵn sàng bảo vệ.

---

### ⏱️ Đợt công việc Trước: Căn Nhịp TTS Theo Thời Gian Phụ Đề (`PLAN-subtitle-tts-timing-sync` - Đã hoàn tất triển khai)
*Kế hoạch chi tiết: [`PLAN-subtitle-tts-timing-sync.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-subtitle-tts-timing-sync.md) | Báo cáo nghiệm thu: [`walkthrough.md`](file:///f:/MyGithub/NuvioMobile-Fast/walkthrough.md)*

- [x] **TASK-TTSSYNC-01**: Mở rộng `SubtitleTtsModels.kt` & `SubtitleTtsStorage` (Android/iOS) thêm `TimedSpeechCue`, `SubtitleCuePlaybackContext`, `maxAutoSpeed` (`1.4f..3.0f`, mặc định `2.1f`) và `waitForCueCompletion` (`Boolean = false`).
- [x] **TASK-TTSSYNC-02**: Xây dựng `SubtitleTtsTimingCalculator` & cập nhật `SubtitleTtsTextCleaner.kt` (tính quỹ thời gian theo `nextCueStartMs` và `playbackSpeed`, ước lượng tốc độ theo âm tiết, hiệu chỉnh 2 pha theo độ dài PCM thực tế, và tính `adaptiveTailMs` động).
- [x] **TASK-TTSSYNC-03**: Mở rộng thu thập timeline + lookahead câu sắp tới từ 4 nguồn phụ đề (`SidecarSubtitleController`, `SubtitleCuePresenter`, ExoPlayer embedded/ASS trong `PlayerEngine.android.kt`, và `libmpv` Android/iOS).
- [x] **TASK-TTSSYNC-04**: Nâng cấp `SubtitleTtsPlayer` (`adaptiveTailMs`, callback hoàn tất), `SystemTtsEngine` (mở rộng ngưỡng tốc độ lên `3.0f` + `UtteranceProgressListener`), `PiperOnnxEngine` (`3.0f`) và `SubtitleTtsCoordinator` (tiền tổng hợp Lookahead Cache, khớp PCM 2 pha, hàng đợi tùy chọn `waitForCueCompletion`, và bổ sung `onSeek()` ở mọi thao tác tua/chuyển chương/skip).
- [x] **TASK-TTSSYNC-05**: Cập nhật UI trong `PlaybackAudioTtsSettings.kt`, `SubtitleTtsModal.kt` và `SettingsSearch.kt` (đổi nhãn `"Tự động căn nhịp theo thời gian phụ đề"`, bỏ gợi ý preset `vais1000`, tăng giới hạn tốc độ đọc cơ bản lên `2.0x`, slider `"Tốc độ tối đa khi bắt nhịp"` `1.4x..3.0x` và công tắc `"Chờ đọc hết câu trước khi chuyển"`).
- [x] **TASK-TTSSYNC-06**: Hoàn tất Unit/Robolectric Test (`68` suites / `512` tests PASS), build `assembleFullRelease` (`NuvioMobile-1.2.5-arm64-v8a.apk`) và cài sẵn qua ADB lên `SM-S938B` (`192.168.7.135:46795`) để bạn tự kiểm chứng trên phim thoại nhanh.

---

### 🎙️ Tính năng: TTS Offline Thuần Túy & Tích hợp Cài đặt Âm thanh (`PLAN-tts-offline-and-huggingface` - HOÀN TẤT 100%)
*Kế hoạch chi tiết: [`PLAN-tts-offline-and-huggingface.md`](file:///f:/MyGithub/NuvioMobile-Fast/PLAN-tts-offline-and-huggingface.md)*

- [x] **TASK-TTS2-01**: Gỡ bỏ `SubtitleTtsSynthesizer.kt` (Online TTS); cập nhật `SubtitleTtsModels.kt` & `SubtitleTtsStorage` (Android/iOS) cho Google Speech (Engine/Voice/Pitch) + Piper ONNX; nâng cấp `SubtitleTtsPlayer` phát **PCM (`FloatArray`)** trực tiếp qua Android `AudioTrack`.
- [x] **TASK-TTS2-02**: Triển khai `SystemTtsEngine` (`expect/actual`: Android `TextToSpeech` + iOS `AVSpeechSynthesizer`) hỗ trợ chọn Engine Google Speech, quét & chọn từng giọng đọc, chỉnh Cao độ (`Pitch`), Tốc độ, Âm lượng và nút mở cài đặt tải giọng Google trên máy.
- [x] **TASK-TTS2-03**: Tích hợp `sherpa-onnx` vào Gradle (`androidMain`), xây dựng `PiperConfigParser` (sinh `tokens.txt` từ `.onnx.json`), `PiperModelManager` (cài sẵn 3 preset từ `hoanglinhn0/Model`: **Ngọc Huyền 5**, **Lạc Phi**, **Ngọc Huyền** + nhập link HuggingFace tùy chỉnh + lưu tên file ASCII + gắn metadata Piper + chuẩn bị `espeak-ng-data`), và `PiperOnnxEngine` xuất PCM trực tiếp.
- [x] **TASK-TTS2-04**: Cập nhật `SubtitleTtsCoordinator` điều phối 100% Offline giữa `SystemTtsEngine` và `PiperOnnxEngine`, tự giải phóng session ONNX khi tắt hoặc đổi sang Google Speech.
- [x] **TASK-TTS2-05**: Tạo `PlaybackAudioTtsSettings.kt` và tích hợp toàn bộ cấu hình TTS (Google Speech tùy chỉnh giọng/pitch, tải & quản lý 3 giọng Piper + link HuggingFace, 2 thanh âm lượng, tốc độ, ẩn phụ đề) vào `PlaybackAudioSettings.kt` (**Cài đặt ➔ Phát lại ➔ Âm thanh**) & `SettingsSearch.kt`; đồng bộ với `SubtitleTtsModal.kt`.
- [x] **TASK-TTS2-06**: Viết Unit Test `PiperConfigParserTest`, chạy `testAndroidHostTest` (PASS 100%) và biên dịch đóng gói `./gradlew assembleFullDebug` thành công (`BUILD SUCCESSFUL`).
- [x] **TASK-TTS2-07**: Vá triệt để lỗi crash chọn ONNX & mất tiếng (`sherpa-onnx` v1.13.8 AAR tích hợp `espeak-ng`, khóa luồng JNI, chuẩn Protobuf `OnnxMetadataInjector`, làm phẳng `espeak-ng-data`, hàng đợi `SystemTtsEngine`, `ensureLoaded()` trong Settings) và thêm nút nghe thử giọng `"chào mừng bạn đến với áp nuvio 9 triệu đây là giọng của tôi"`; đã kiểm thử thực tế trên giả lập MuMu (`127.0.0.1:16416`) pass 100%.
- [x] **TASK-TTS2-08**: Sửa lỗi crash R8/ProGuard JNI (`OfflineTts.newFromFile` tìm `fid == null` khi minify bản Release) trong `composeApp/proguard-rules.pro` (`-keep com.k2fsa.sherpa.onnx.**` và `com.nuvio.app.features.player.tts.**`); đã xác minh 4 giọng Piper chạy ổn định không crash trên điện thoại thật `SM-S938B` (`arm64-v8a`, `192.168.7.135:46795`).
- [x] **TASK-TTS2-09**: Khắc phục tình trạng câu cuối bị ngắt nhanh / hụt hơi: tự động bổ sung dấu chấm cuối câu khi tổng hợp (`SubtitleTtsTextCleaner.ensureSentenceEndingPunctuation`), tăng `silenceScale` lên `0.7f` (`PiperOnnxEngine`), đưa mặc định `baseSpeed` về `1.0f` (`SubtitleTtsModels`), đệm khoảng lặng đầu/cuối (40ms đầu, fade-out 12ms, 450ms cuối) và xả sạch bộ đệm `AudioTrack` trước khi `release()` (`SubtitleTtsPlayer.android.kt`); bổ sung unit test `SubtitleTtsPlayerPcmTest` & `SubtitleTtsTextCleanerTest`, build lại `fullRelease` và kiểm thử trên `SM-S938B`.

---

### 📦 Lưu trữ: Các đợt công việc đã hoàn tất

#### 🔊 Tích hợp Thuyết minh Phụ đề AI (`PLAN-subtitle-tts`) - HOÀN TẤT (100%)
- [x] **TASK-TTS-01** .. **TASK-TTS-07**: Hoàn tất khung TTS, nút điều khiển ngoài PlayerControls, 2 thanh âm lượng độc lập, ẩn phụ đề chạy ngầm và build thành công `assembleFullDebug`.

#### 📺 Cải tiến & Tối ưu hóa Live TV (`PLAN-live-tv-improvements`) - HOÀN TẤT (100%)
- [x] **TASK-LTV-01** .. **TASK-LTV-07**: Hoàn tất lưu/phục hồi playlist, đổi tên "List Kênh", "Danh mục", "❤️ ⭐", mục "Xem gần đây" và chuỗi điều hướng thông minh.

#### 🔄 Upstream Merge (14/11/2026 - 19/11/2026) - HOÀN TẤT (100%)
- [x] **TASK-01** .. **TASK-11**: Hoàn tất merge upstream `c9898a79b` và kiểm thử toàn diện.
