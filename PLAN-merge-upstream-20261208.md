# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`07/12/2026` ➔ `08/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261208`  
> **Trạng thái**: HOÀN TẤT 100% (Merged into `main` via `3b005d8e7`)  
> **Người lập & thực thi**: Agent mon  
> **Ngày hoàn tất**: 08/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `4d1dbf79c` (`2026-12-07`, `fix(i18n): update Greek strings` — đã được đồng bộ đầy đủ ở đợt `PLAN-merge-upstream-20261207` qua `d6c60a67d`)  
> **Đỉnh upstream mới nhất**: `a0b9ed9e1` (`2026-12-07`, `chore(store): publish 1.1.0-beta.6`)  
> **Đỉnh local hiện tại**: `14818c4ad` (`main`, tag `v1.3.6`, đồng bộ sạch với `origin/main`, bao gồm thêm cập nhật phiên âm TTS từ `NuvioTV-Fast` ở `6ff79e045` và bump `Version.xcconfig` lên `1.3.6 / 182`)  
> **Quy mô thay đổi upstream chưa hợp nhất (`4d1dbf79c..a0b9ed9e1`)**: **31 commits** (**15** first-parent commits/merges), **35 files** (`+1.349 / -123` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`)**: **1 file Hard Conflict duy nhất** (`iosApp/Configuration/Version.xcconfig`) + **5 file Auto-Merged** (`FloatingNavigationBar.android.kt`, `FoldControls.kt`, `PlayerScreenRuntimeSourceActions.kt`, `PlayerScreenRuntimeState.kt`, `PlayerPlatformEffects.ios.kt`) + **0 Conflict trên XML EN/VI** + **0 Critical Semantic Conflict**

---

## 🎯 1. Mục tiêu Cốt lõi & Xác minh Phạm vi Thời gian (`07/12/2026` ➔ `08/12/2026`)

### Xác minh Phạm vi Lịch sử Commit
- Kiểm tra bằng `git merge-base main nuvio-src/cmp-rewrite` xác nhận điểm cơ sở là `4d1dbf79c` (đã hợp nhất vào `main` qua `d6c60a67d` ngày 07/12/2026).
- Đợt đồng bộ này cập nhật toàn bộ **31 commits mới nhất** (`4d1dbf79c..a0b9ed9e1`, từ `07/12/2026` ➔ `08/12/2026`) gồm 13 PR sửa lỗi/tối ưu quan trọng và bản phát hành beta `1.1.0-beta.6`.

### Mục tiêu Thực thi
1. Hợp nhất đầy đủ **31 commits mới nhất** (`15` first-parent merges/commits) từ `nuvio-src/cmp-rewrite` vào `main`.
2. Giải quyết **1 file Hard Conflict duy nhất** (`iosApp/Configuration/Version.xcconfig`): giữ nguyên phiên bản riêng của Fast (`CURRENT_PROJECT_VERSION=182`, `MARKETING_VERSION=1.3.6`), không hạ xuống `1.1.0-beta.6` / `164`.
3. **Bảo toàn 100%** mọi tùy chỉnh độc quyền của `NuvioMobile-Fast`, đặc biệt cả 2 cập nhật mới nhất ở `6ff79e045`..`14818c4ad`:
   - **Hệ thống Phiên âm TTS nâng cấp từ `NuvioTV-Fast` (`6ff79e045`)**: `tts_en_vi_dict.tsv` (`1.156` dòng), `TtsPhoneticDictionary.kt` (`CaseRule`, `WordEntry`), `EnglishToVietnameseTransliterator.kt` (KMP zero-regex scanner, ALL-CAPS guard, Roman numerals, dotted initialisms, Magic-E, palatalization), và 3 suite test TTS.
   - **Next Episode Source Matching** (`NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt`, `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`).
   - **Search Addon Settings** (`SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`).
   - **Live TV & DRM**, **TorrServer & P2P** (`switchToTorrServerStream`, `switchToTorrServerEpisodeStream`), **Low-End Mode** (`LocalLowEndPerformanceMode` trong `FloatingNavigationBar.android.kt`), **Nút TTS & Xoay màn hình trong `FoldControls.kt` & `PlayerPlatformEffects.ios.kt`**, **Tài liệu & GitHub Pages** (`PRIVACY.md`, `README.md`, `docs/`, `.github/workflows/pages.yml`), và **140 chuỗi tiếng Việt độc quyền**.
4. Chấp nhận các bản vá/nâng cấp vượt trội từ Upstream (Media3 `tx3g` extractor AAR mới, Usenet engine `b1029921` sửa NNTP dead connection + configuration-cache pin, Usenet TV ranking sync, MDBList/Simkl percent resume, Debrid hint-miss fix, Series meta addon episode fallback, FloatingNavBar dynamic label height, Fold play tile fill, iOS brightness/PiP/UA fixes) và báo cáo chi tiết từng hạng mục.

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Nhánh `main` đang sạch (`working tree clean`), đứng tại `14818c4ad` (tag `v1.3.6`, đồng bộ 100% với `origin/main`).
> - Trước khi merge: commit kế hoạch `PLAN-merge-upstream-20261208.md` & `task.md`, tạo nhánh sao lưu `backup/pre-upstream-merge-20261208`, và thực hiện toàn bộ merge + test + build trên nhánh riêng `merge/upstream-20261208`.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 12 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Sửa lỗi Media3 Extractor cho phụ đề out-of-band `tx3g` rỗng** | PR #2932 (`698c83800`) | `composeApp/libs/lib-extractor-release.aar` | Cập nhật binary AAR Media3 extractor để khắc phục lỗi phụ đề `tx3g` rỗng ngoài luồng, tăng độ ổn định hiển thị & TTS phụ đề. | **Thay thế 100%** |
| 2 | **Nâng cấp Usenet Engine (`b1029921`) tự thay kết nối NNTP bị ngắt & tự nhận pin mới khi tái sử dụng Configuration Cache** | PR #2880 (`a056faa81`) | `native/usenet/engine-source.json`, `native/usenet/prebuilt/manifest.json`, `native/usenet/android.gradle.kts` | Tự động thay thế kết nối NNTP bị nhà cung cấp Usenet cắt giữa chừng (giảm lỗi treo/đứt luồng Usenet); đọc `manifest.json` qua `providers.fileContents` để Gradle Configuration Cache không đóng gói nhầm bản engine cũ. | **Thay thế / Nâng cấp 100%** |
| 3 | **Đồng bộ sắp xếp kết quả Usenet & kiểm tra tên series trùng khớp với NuvioTV** | PR #2916 (`4dd519f14`) | `BuiltInUsenetService.kt`, `NewznabProtocol.kt`, `StreamRankingEngine.kt`, `UsenetPlatform.android.kt`, `StreamRankingEditing.kt`, `UsenetMetadata.kt`, +4 test suites | Đồng bộ logic xếp hạng nguồn Usenet và nhận diện phim bộ trùng tên với bản TV, cải thiện độ chính xác nguồn Usenet. | **Thay thế 100%** |
| 4 | **Sửa vị trí resume phim MDBList & Simkl theo thời lượng thực của stream** | PR #2902 (`e1cc06b5f`) | `PlayerPercentResume.kt`, `PlayerPercentResumeTest.kt`, `PlayerScreenRuntimeState.kt`, `PlayerScreenRuntimeSourceActions.kt` | Khi mốc resume chỉ có phần trăm từ MDBList/Simkl (runtime nhà cung cấp lệch độ dài file thực), quy đổi phần trăm trực tiếp theo thời lượng thực của stream đang phát. `switchToTorrServerEpisodeStream` của Fast gọi `resolveEpisodeResume` nên tự động được hưởng lợi. | **Thay thế / Nâng cấp 100%** |
| 5 | **Sửa lỗi Debrid báo nhầm "link expired" khi không khớp file hint** | PR #2915 (`62b84d7fc`) | `DebridFileSelectors.kt`, `DebridFileSelectorTest.kt` | Ngăn báo lỗi giả hết hạn link khi miss hint và hỗ trợ khớp hint không có phần mở rộng file sau bước khớp chặt. | **Thay thế 100%** |
| 6 | **Fallback sang Meta Addon ưu tiên thấp hơn khi metadata phim bộ thiếu danh sách tập** | PR #2925 (`6970ecbb9`) | `MetaDetailsRepository.kt`, `MetaDetailsRepositoryTest.kt` | Khi meta addon đứng đầu trả về series nhưng thiếu danh sách tập (`videos`), tự động thử tiếp meta addon ưu tiên thấp hơn thay vì hiển thị trống tập. | **Chấp nhận 100%** |
| 7 | **Đo chiều cao nhãn động cho thanh điều hướng nổi Android (`FloatingNavigationBar`)** | PR #2911 (`3b808dfbd`) | `FloatingNavigationBar.android.kt`, `JellyTabs.kt` | Tính `jellyTabLabelHeight` thực tế giúp nhãn tab không bị cắt xén khi cỡ chữ hệ thống lớn hoặc bản dịch dài. Hoàn toàn không ảnh hưởng nhánh `LocalLowEndPerformanceMode` của Fast. | **Thay thế 100%** |
| 8 | **Đồng bộ nền nút Play trên màn hình gập (`FoldControls`)** | PR #2892 (`5bf8356c4`) | `FoldControls.kt` | Dùng `accentFill` với alpha `0.5f` cho nút Play chế độ mở nửa gập đồng bộ với thanh âm lượng/độ sáng. Giữ nguyên hoàn toàn nút TTS và nút xoay màn hình của Fast. | **Thay thế 100%** |
| 9 | **Sửa độ sáng đúng màn hình cửa sổ player & sửa đơ video khi mở khóa nhanh trước khi PiP khởi chạy trên iOS** | PR #2890 (`4c79aa796`), PR #2895 (`11a1046d7`) | `PlayerPlatformEffects.ios.kt`, `PlayerPictureInPictureController.swift` | Chỉnh độ sáng theo `UIWindowScene` chứa cửa sổ player thay vì `UIScreen.mainScreen` cố định; khôi phục phát nội tuyến khi quay lại app trước khi PiP kịp bắt đầu. Giữ nguyên `ApplyPlayerOrientation` của Fast. | **Thay thế 100%** |
| 10 | **Gửi đúng User-Agent nhận diện Nuvio cho Addon trên iOS** | PR #2906 (`d6827d784`) | `AddonPlatform.ios.kt` | Sửa header User-Agent khi gọi addon trên iOS gửi đúng danh tính Nuvio. | **Thay thế 100%** |
| 11 | **Cập nhật bản dịch Tiếng Pháp & hoàn thiện toàn bộ bản dịch Tiếng Thổ Nhĩ Kỳ (TR)** | PR #2938 (`dbb165229`), PR #2898 (`7592ccdfa`) | `values-fr/strings.xml`, `values-tr/*` | Bổ sung chuỗi premieres/trailers cho FR và hoàn thiện toàn bộ resource cho TR (`0` thay đổi trên `values/strings.xml` & `values-vi/strings.xml`). | **Chấp nhận 100%** |
| 12 | **Phát hành beta upstream `1.1.0-beta.6` & `store-beta.json`** | `30f3990fe`, `a0b9ed9e1` | `iosApp/Configuration/Version.xcconfig`, `store-beta.json` | Upstream phát hành `1.1.0-beta.6` (`164`). | **GIỮ BẢN FAST** cho `Version.xcconfig` (`1.3.6` / `182`); chấp nhận `store-beta.json` (không ảnh hưởng `store.json` của Fast) |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi vị trí mã nguồn mới từ Upstream tốt hơn được nâng cấp/thay thế:

1. **Cập nhật Media3 Extractor AAR (`composeApp/libs/lib-extractor-release.aar`) — PR #2932**:
   - **Thay thế**: Thay thế file AAR extractor cục bộ bằng bản đã vá lỗi phụ đề `tx3g` rỗng ngoài luồng, cải thiện độ ổn định giải mã phụ đề trên ExoPlayer/Media3 (không ảnh hưởng hook TTS hay ASS/libass).
2. **Nâng cấp Usenet Native Engine (`1f641985` ➔ `b1029921`) & Sửa Configuration Cache (`native/usenet/*`) — PR #2880**:
   - **Thay thế/Nâng cấp**: Cập nhật SHA-256 prebuilt binary 4 ABI trong `manifest.json` và dùng `providers.fileContents(...)` trong `native/usenet/android.gradle.kts` để Gradle tự nhận pin Usenet mới khi build lại, giúp xử lý các kết nối NNTP bị provider cắt mà không cần đóng/mở lại luồng.
3. **Đồng bộ thuật toán tìm kiếm & xếp hạng Usenet với NuvioTV (`BuiltInUsenetService.kt`, `NewznabProtocol.kt`, `StreamRankingEngine.kt`, `UsenetMetadata.kt`) — PR #2916**:
   - **Thay thế**: Cập nhật thứ tự xếp hạng nguồn Usenet và kiểm tra trùng tên phim bộ đồng nhất với NuvioTV (kèm 4 test suites cập nhật).
4. **Cơ chế Resume theo phần trăm độ dài stream thực (`PlayerPercentResume.kt`, `PlayerScreenRuntimeState.kt`, `PlayerScreenRuntimeSourceActions.kt`) — PR #2902**:
   - **Thay thế/Nâng cấp**: Thay `epEntry?.lastPositionMs` bằng `epEntry?.playerResumePositionMs` trong `switchToDownloadedEpisode` & `resolveEpisodeResume`, và quy đổi `percentOnlyResumeFraction` trên độ dài thực của stream đang phát. Vì `switchToTorrServerEpisodeStream` của Fast gọi `resolveEpisodeResume(...)`, luồng chuyển tập TorrServer tự động thừa hưởng bản vá này.
5. **Sửa logic chọn file Debrid khi miss hint (`DebridFileSelectors.kt`) — PR #2915 & Fallback Meta Addon thiếu danh sách tập (`MetaDetailsRepository.kt`) — PR #2925**:
   - **Thay thế/Nâng cấp**: Giảm lỗi báo nhầm hết hạn link Debrid (khớp thêm tên không phần mở rộng sau bước strict) và tự động dự phòng sang meta addon ưu tiên thấp hơn khi series không có danh sách tập.
6. **Cải thiện hiển thị UI Android & iOS (`FloatingNavigationBar.android.kt`, `FoldControls.kt`, `PlayerPlatformEffects.ios.kt`, `PlayerPictureInPictureController.swift`) — PR #2911, #2892, #2890, #2895**:
   - **Thay thế/Nâng cấp**: Đo động chiều cao nhãn thanh điều hướng nổi Android, đồng bộ màu nút Play trên thiết bị gập, sửa độ sáng/PiP trên iOS; bảo toàn nguyên vẹn chế độ máy yếu (`LocalLowEndPerformanceMode`), nút TTS, và xoay dọc/ngang (`ApplyPlayerOrientation`) của Fast.

---

## 🔧 4. Chiến lược Giải quyết Chính xác 1 File Hard Conflict

Dựa trên kết quả dry-run trực tiếp từ `git merge-tree --write-tree --name-only --messages main nuvio-src/cmp-rewrite` (tree `e9afd20d`):

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | [Version.xcconfig](file:///f:/MyGithub/NuvioMobile-Fast/iosApp/Configuration/Version.xcconfig) | 1 | `CURRENT_PROJECT_VERSION=182` / `MARKETING_VERSION=1.3.6` (Fast, tag `v1.3.6`) vs `CURRENT_PROJECT_VERSION=164` / `MARKETING_VERSION=1.1.0-beta.6` (Upstream). | **Giữ bản Fast** (`CURRENT_PROJECT_VERSION=182`, `MARKETING_VERSION=1.3.6`). |

---

## 🔍 5. Rà soát 5 File Auto-Merged Trọng yếu & Tải Prebuilt Usenet Mới

> [!WARNING]
> **Điểm lưu ý — Tải tự động Usenet Prebuilt Binary mới (`b1029921`, PR #2880) khi build APK**:
> - `native/usenet/prebuilt/manifest.json` đã cập nhật SHA-256 mới cho 4 ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`). Khi chạy `:androidApp:assembleFullDebug`, Gradle sẽ tự tải bản `libnuvio_usenet.so` mới từ GitHub Releases và kiểm tra checksum SHA-256. Cần xác minh bước tải/đóng gói hoàn tất sạch trong `androidApp-full-debug.apk`.

| Nhóm tệp Auto-Merged | Tệp cần kiểm tra | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Android Navigation UI** | [FloatingNavigationBar.android.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/androidMain/kotlin/com/nuvio/app/core/ui/FloatingNavigationBar.android.kt) | Xác nhận nhánh `if (LocalLowEndPerformanceMode.current)` của Fast ở đầu hàm còn nguyên vẹn, song hành với `jellyTabLabelHeight` mới ở phần Jelly bar. |
| **Foldable Player UI** | [FoldControls.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/FoldControls.kt) | Xác nhận các tham số `onTtsClick`, `isTtsEnabled`, `isPortraitOrientation`, `onToggleOrientationClick` và `tint = action.tint` của Fast còn nguyên vẹn cùng `accentFill` mới của nút Play. |
| **Player Resume & Sources** | [PlayerScreenRuntimeSourceActions.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt), [PlayerScreenRuntimeState.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeState.kt) | Xác nhận `switchToTorrServerStream`, `switchToTorrServerEpisodeStream` (kèm `resolveEpisodeResume` dùng `playerResumePositionMs` mới), `prepareTorrServerFilePicker`, `UsenetPlayback.release(...)`, `NextEpisodeSourceReference`, TTS và Live TV state đều nguyên vẹn. |
| **iOS Player Effects** | [PlayerPlatformEffects.ios.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/iosMain/kotlin/com/nuvio/app/features/player/PlayerPlatformEffects.ios.kt) | Xác nhận `ApplyPlayerOrientation(isPortrait)` và `lockPlayerToPortraitNotification` của Fast còn nguyên vẹn cùng hàm `activePlayerScreen()` mới của Upstream. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

- [x] **Phiên âm TTS nâng cấp từ `NuvioTV-Fast` (`6ff79e045`)**: `tts_en_vi_dict.tsv` (`1.156` dòng — đã xác minh trong APK), `TtsPhoneticDictionary.kt` (`CaseRule`, `WordEntry`), `EnglishToVietnameseTransliterator.kt`, `EnglishToVietnameseTransliteratorTest.kt` (`21/21`), `TtsPhoneticDictionaryAssetTest.kt` (`2/2`), `SubtitleTtsCoordinatorTimingTest.kt` (`14/14`).
- [x] **Phiên bản & Tài liệu/Pages mới nhất (`14818c4ad`, `c1f5fed80`..`2fbc901ad`)**: `Version.xcconfig` (`1.3.6` / `182`), `PRIVACY.md`, `README.md`, `docs/privacy/index.html`, `docs/auth/trakt/index.html`, `.github/workflows/pages.yml`.
- [x] **Next Episode Source Matching (`54f70a8c6` + `d6c60a67d`)**: `NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt` (đã có cả cửa sổ preload 10 phút lẫn `postCreditsSkipStartMs`), `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`, và bộ test (`NextEpisodeSourceMatcherTest`, `NextEpisodeAutoPlaySelectionTest` 10/10, `PlayerSourceFallbackTest`).
- [x] **Search Addon Settings (`54f70a8c6`)**: `SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`, và 2 test suites.
- [x] **Live TV & DRM**: `LiveTvScreen`, `LiveTvSettingsPage`, `LiveTvRepository`, `PlayerLiveChannelsPanel`, `AndroidPlayerDrmHelper`, `ClearKeyDrmUtil`.
- [x] **TorrServer & P2P**: `TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, `prepareTorrServerFilePicker`, `UsenetPlayback.release(activeSourceUrl)`, bỏ `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [x] **TTS Offline toàn diện & UX/Build Fast**: Google Speech + Piper ONNX + Timing Sync + ẩn phụ đề ExoPlayer/libmpv, `LastSelectedStreamStore`, `LocalLowEndPerformanceMode`, nút `+ Thêm phụ đề`, Font `PhimMoi`/`Oswald`, viền `1..10`, `com.nuvio.fast`, `RenameReleaseApksTask`, `store.json`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, toàn bộ **140 chuỗi tiếng Việt độc quyền** (`2.717` strings / `9` plurals).

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Commit Plan, Backup & Nhánh merge"] --> T2["TASK-02: Merge & Giữ Version.xcconfig (1.3.6 / 182)"]
    T2 --> T3["TASK-03: Rà soát 5 file Auto-Merged, lib-extractor AAR & Usenet pin"]
    T3 --> T4["TASK-04: Chạy toàn bộ Unit Tests (:composeApp:testAndroidHostTest)"]
    T4 --> T5["TASK-05: Build :androidApp:assembleFullDebug & Kiểm định APK + Usenet 4 ABI"]
    T5 --> T6["TASK-06: Commit Merge, Update Docs, FF main & Báo cáo Nghiệm thu"]
```

### 🔹 Task 1 (`TASK-SYNC-261208-01`): Chuẩn bị An toàn, Backup & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- [x] Đã commit kế hoạch `PLAN-merge-upstream-20261208.md` & `task.md` (`5fa6f6726`), tạo nhánh sao lưu `backup/pre-upstream-merge-20261208` và chuyển sang nhánh làm việc `merge/upstream-20261208`.

### 🔹 Task 2 (`TASK-SYNC-261208-02`): Thực thi Merge & Giải quyết Conflict `Version.xcconfig`
**Phụ trách**: `backend-specialist`
- [x] Đã chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- [x] Đã giải quyết conflict duy nhất tại `iosApp/Configuration/Version.xcconfig`: giữ nguyên `CURRENT_PROJECT_VERSION=182` và `MARKETING_VERSION=1.3.6`.

### 🔹 Task 3 (`TASK-SYNC-261208-03`): Rà soát 5 File Auto-Merged, Binary AAR & Bảo toàn Tùy chỉnh Fast
**Phụ trách**: `quality-inspector`
- [x] Đã rà soát toàn diện 5 file auto-merged (`FloatingNavigationBar.android.kt`, `FoldControls.kt`, `PlayerScreenRuntimeSourceActions.kt`, `PlayerScreenRuntimeState.kt`, `PlayerPlatformEffects.ios.kt`), xác minh `lib-extractor-release.aar`, Usenet pin `b1029921`, `values/strings.xml` & `values-vi/strings.xml` và toàn bộ tùy chỉnh Fast còn nguyên vẹn.
- [x] Đã chạy `git diff --cached --check` sạch (`exit 0`) và vá lỗi biên dịch test do PR #2911 của upstream bỏ sót tham số `labelHeight` trong `FloatingNavigationBarGestureTest.kt` (`jellyTabLabelHeight(items, compactSize = false)`).

### 🔹 Task 4 (`TASK-SYNC-261208-04`): Kiểm thử Tự động Toàn diện
**Phụ trách**: `test-engineer`
- [x] Hoàn tất `:composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` ➔ **408 suites / 3.004 tests PASS (`0 failures, 0 errors, 1 skipped`)** (`BUILD SUCCESSFUL in 3m 51s`), gồm `FloatingNavigationBarGestureTest` (`2/2`), `MetaDetailsRepositoryTest` (`3/3`), `PlayerPercentResumeTest` (`4/4`), `DebridFileSelectorTest` (`25/25`), 4 suite Usenet (`95/95`), 3 suite TTS (`37/37`), `NextEpisodeAutoPlaySelectionTest` (`10/10`).

### 🔹 Task 5 (`TASK-SYNC-261208-05`): Biên dịch Android Full Debug & Kiểm định APK
**Phụ trách**: `test-engineer`
- [x] Hoàn tất `:androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` ➔ **`BUILD SUCCESSFUL in 7m 22s`**.
- [x] Đã kiểm định zip `androidApp-full-debug.apk` (`241.6 MB`, `1.379` entries): đủ 4 ABI (`libnuvio_usenet.so` khớp 100% SHA-256 bản `b1029921` cả 4 ABI, `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so`, `libmpv.so`), `tts_en_vi_dict.tsv` (`1.156` dòng), và `silero_vad_v5_16k.bin`.

### 🔹 Task 6 (`TASK-SYNC-261208-06`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- [x] Đã commit merge chuẩn hóa `3b005d8e7` trên `merge/upstream-20261208`.
- [x] Đã cập nhật trạng thái hoàn tất 100% trong `task.md` và `PLAN-merge-upstream-20261208.md`, fast-forward vào `main` và xuất báo cáo nghiệm thu chi tiết.

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Ghi đè phiên bản Fast (`1.3.6` / `182`) bằng `1.1.0-beta.6` / `164`** | **Thấp** | Khóa giữ nguyên `iosApp/Configuration/Version.xcconfig` bản Fast ngay tại Task 2 và kiểm tra lại ở Task 3. |
| **Lỗi tải hoặc lệch SHA-256 khi cập nhật Usenet prebuilt engine (`b1029921`)** | **Trung bình** | Xác minh đầy đủ bằng `:androidApp:assembleFullDebug` (có tải & kiểm tra SHA-256 tự động) và kiểm tra trực tiếp 4 file `libnuvio_usenet.so` bên trong APK. |
| **Tương thích Media3 `lib-extractor-release.aar` mới với ExoPlayer & TTS** | **Thấp** | Chạy toàn bộ `:composeApp:testAndroidHostTest` (gồm tất cả test Player & TTS) và biên dịch `:androidApp:assembleFullDebug`. |
| **Sót tùy chỉnh Fast trên 5 file auto-merged (`FloatingNavigationBar`, `FoldControls`, `PlayerScreenRuntime*`, `PlayerPlatformEffects.ios.kt`)** | **Thấp** | Rà soát trực tiếp diff từng file ở Task 3 trước khi chạy test/build. |

---

## 🧪 9. Kế hoạch Kiểm chứng (Verification Plan)

### Kiểm thử Tự động (Automated)
1. **Kiểm định Git & Định dạng**: `git diff --cached --check` đạt `exit 0`, `0` unmerged files, `0` conflict markers.
2. **Kiểm định Unit/Robolectric Tests**: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` đạt `0 failures, 0 errors` (dự kiến **~408 suites** gồm `MetaDetailsRepositoryTest` và `PlayerPercentResumeTest` mới).
3. **Kiểm định Biên dịch & Nội dung APK**: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` đạt `BUILD SUCCESSFUL` và kiểm tra zip APK hợp lệ đủ 4 ABI native libs + assets TTS.

### Kiểm thử Thủ công Đề xuất (Manual)
1. Mở một phim có tiến độ xem từ **MDBList / Simkl**: kiểm tra vị trí resume khớp theo thời lượng thực của luồng phát (kể cả khi phát qua **TorrServer**).
2. Kiểm tra thanh điều hướng nổi ở cả chế độ thường (chữ lớn không bị cắt nhãn) và **Chế độ máy yếu (Low-End Mode)** còn giữ nguyên thanh điều hướng gọn của Fast.
3. Phát phim có phụ đề + bật **TTS Offline** kiểm tra phiên âm mới từ `NuvioTV-Fast` (`tts_en_vi_dict.tsv` 1.156 dòng), nút TTS trên player, và kiểm tra nhanh **Usenet** / **Debrid** / **Live TV**.
