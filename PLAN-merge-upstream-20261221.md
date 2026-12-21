# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`13/12/2026` ➔ `21/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261221`  
> **Trạng thái**: Sẵn sàng thực thi (Chờ phê duyệt)  
> **Người lập**: Agent `mon`  
> **Ngày lập**: 21/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `7607ac0b0` (`2026-12-13`, `chore(store): publish 1.1.0-beta.8` — đã hợp nhất vào `main` qua `7f2134856` ngày 13/12/2026)  
> **Đỉnh upstream mới nhất**: `172b5c212` (`2026-12-21`, `update Brazilian Portuguese profile text`)  
> **Đỉnh local hiện tại**: `8679600f0` (`main`, đồng bộ sạch với `origin/main`, cấu hình iOS `Version.xcconfig` = `1.3.8 / 184`)  
> **Quy mô thay đổi upstream chưa hợp nhất (`7607ac0b0..172b5c212`)**: **209 commits** (**27** first-parent commits/merges + 2 nhánh hợp nhất từ `NuvioMedia/NuvioMobile`), **402 files** (`+21.517 / -5.682` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`, tree `b3a24156`)**: **6 file Hard Conflicts** (`Version.xcconfig`, `PlayerControlActions.kt`, `PlayerControls.kt`, `PlayerScreenRuntimeChapters.kt`, `PlayerScreenRuntimeUi.kt`, `values-vi/strings.xml`) + **30 file Auto-Merged** + **1 file XML cần bổ sung dịch Tiếng Việt** (`values-vi/autosync_toast_strings.xml` thiếu 21 chuỗi mới từ PR #2969)

---

## 🎯 1. Mục tiêu Cốt lõi & Xác minh Phạm vi Thời gian (`13/12/2026` ➔ `21/12/2026`)

### Xác minh Phạm vi Lịch sử Commit
- Kiểm tra bằng `git merge-base main nuvio-src/cmp-rewrite` xác nhận điểm cơ sở là `7607ac0b0` (`2026-12-13`, đã được hợp nhất vào `main` qua `7f2134856`).
- Đợt đồng bộ này mang về trọn bộ **209 commits mới nhất** (`7607ac0b0..172b5c212`, từ ngày `13/12/2026` đến hôm nay `21/12/2026`), bao gồm hàng loạt tính năng và bản vá lớn từ `NuvioMedia/NuvioMobile` (Library Statuses, Trakt Sync Engine, Simkl Rewatches TV Parity, Subtitle Sync Panel, Libass External ASS không reload video, cải tiến vượt bậc Audio Sync theo giọng nói, MDBList Scrobble v2 & Rating Order, Usenet Formatter Templates, Remember Brightness, Skip Intro TV Parity, Nuvio P2P Engine `0.1.9`, và bản phát hành `1.1.0-beta.9`).

### Mục tiêu Thực thi
1. Hợp nhất đầy đủ **209 commits mới nhất** từ `nuvio-src/cmp-rewrite` (`172b5c212`) vào nhánh `main` của `NuvioMobile-Fast`.
2. Giải quyết chính xác **6 file Hard Conflicts** (không để sót bất kỳ tùy chỉnh nào của Fast, đồng thời tiếp nhận đầy đủ tính năng vượt trội của Upstream):
   - `iosApp/Configuration/Version.xcconfig`: giữ nguyên bản Fast (`1.3.8 / 184`).
   - `PlayerControlActions.kt`, `PlayerControls.kt`: giữ thanh cuộn ngang `horizontalScroll`, màu `tint`, nút TTS, nút Xoay màn hình, nút List kênh Live TV của Fast và tích hợp tính năng nhấn giữ (`onLongClick` / `combinedClickable`) bật/tắt phụ đề nhanh của PR #2969.
   - `PlayerScreenRuntimeChapters.kt`: giữ cả `SubtitleTtsCoordinator.onSeek()` (Fast) lẫn `contentEndMarkerIntervals()` (Upstream).
   - `PlayerScreenRuntimeUi.kt`: giữ cả `TorrentFilePickerDialog` (Fast) lẫn `SubtitleSyncPanel` (Upstream), kiểm định `SkipIntroButton` mới vẫn gọi `SubtitleTtsCoordinator.onSeek()`.
   - `values-vi/strings.xml`: thực thi Smart XML Merge giữ trọn **140 chuỗi tiếng Việt độc quyền của Fast** + toàn bộ **2.628 chuỗi & 9 plurals** từ Upstream ➔ **2.768 strings / 9 plurals**, `0` duplicate, `0` missing so với `values/strings.xml`.
3. Bổ sung **21 bản dịch Tiếng Việt** cho `values-vi/autosync_toast_strings.xml` (PR #2969 hợp nhất ngày 20/12 sau đợt cập nhật tiếng Việt 18/12 của upstream) để đồng bộ `29/29` chuỗi với bản tiếng Anh.
4. Rà soát ngữ nghĩa (Semantic Audit) toàn bộ **30 file Auto-Merged**, đặc biệt là tương tác giữa **Libass External ASS mới (PR #3043, #3068)** với hệ thống **TTS Offline & ẩn phụ đề hiển thị (`hideVisual`)** của Fast, và **Trakt Sync Engine / Simkl Rewatches** với luồng **Trakt PKCE / Simkl OAuth V2** của Fast.
5. **Báo cáo chi tiết & minh bạch** mọi vị trí thay thế/nâng cấp bằng mã nguồn mới từ Upstream, kết quả kiểm thử tự động và kiểm định APK.

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Nhánh `main` hiện sạch 100% (`working tree clean`), đứng tại `8679600f0`, đồng bộ với `origin/main`.
> - Quy trình an toàn bắt buộc: commit kế hoạch `PLAN-merge-upstream-20261221.md` & `task.md`, tạo nhánh sao lưu `backup/pre-upstream-merge-20261221`, và thực hiện toàn bộ merge + sửa lỗi + kiểm thử + build APK trên nhánh riêng `merge/upstream-20261221` trước khi fast-forward vào `main`.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 18 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Bảng Đồng bộ Phụ đề (`SubtitleSyncPanel`) & Nhấn giữ nút Phụ đề bật/tắt nhanh** | PR #2969 (`2a575b32f`) | `SubtitleSyncPanel.kt`, `PlayerControls.kt`, `PlayerControlActions.kt`, `FoldControls.kt`, `SubtitleModal.kt`, `PlayerScreenRuntimePlaybackActions.kt`, `PlayerScreenRuntimeUi.kt`, `values/autosync_toast_strings.xml` | Cho phép nhấn giữ nút Phụ đề trên player để bật/tắt phụ đề tức thì; nhấn giữ phụ đề addon trong `SubtitleModal` mở bảng chỉnh đồng bộ (ép sync theo audio, quay về sync theo phụ đề nhúng, tắt/bật AutoSync, xem độ lệch/tỉ lệ khớp). | **Hợp nhất & Nâng cấp** (giữ nút TTS/Xoay/LiveTV + `horizontalScroll` của Fast; bổ sung 21 chuỗi tiếng Việt) |
| 2 | **Libass External ASS không reload video & sửa lỗi race AutoSync** | PR #3043 (`b116919ff`), PR #3068 (`1c559a286`) | `composeApp/libs/nuvio-libass-release.aar`, `PlayerEngine.android.kt`, `PlayerSidecarSubtitles.kt`, `AutoSyncLibassSubtitles.kt`, `LibassExternalSubtitleTest.kt` | Nạp phụ đề `.ass/.ssa` ngoài thẳng vào external track của `libass` mà không reload video hay mất buffer; ngăn trùng phụ đề khi đổi sang sidecar; hoàn tất ghi AutoSync trước khi cancel. | **Thay thế / Nâng cấp** (cần kiểm tra ngữ nghĩa tương thích với hook TTS & `hideVisual` trên `PlayerEngine.android.kt`) |
| 3 | **Nâng cấp lớn thuật toán Audio Sync theo giọng nói (Speech Activity Alignment)** | PR #3009 (`b1bd5b1a1`) | Các tệp trong `features/autosync/` | Cải thiện vượt bậc độ ổn định khớp phụ đề theo âm thanh: xử lý đoạn mở đầu im lặng, xác minh đa cảnh (multi-scene) khi mơ hồ và tinh chỉnh giới hạn sai số. | **Thay thế 100%** |
| 4 | **Hệ thống Trạng thái Thư viện (Library Statuses)** | PR #3021 (`0c12060d6`) | `LibraryRepository*`, `MainAppContent.kt`, `HomeScreen.kt`, `TrackingListPickerDialog*`, `LibraryScreen*` | Bổ sung phân loại trạng thái thư viện (Đang xem, Muốn xem, Đã hoàn thành, Tạm dừng, Bỏ dở), tự động cập nhật từ hoạt động xem, chọn trạng thái khi thêm nhanh và mục "Quản lý danh sách" trong menu poster. | **Chấp nhận / Nâng cấp 100%** (giữ toàn bộ tùy chỉnh Fast trong `MainAppContent.kt` & `HomeScreen.kt`) |
| 5 | **Trakt Sync Engine mới (Snapshot theo Profile & Cache ánh xạ tập)** | PR #2961 (`1c9c45073`) | `TraktSyncRepository*`, `TraktAuthRepository.kt`, `TraktLibraryRepository*`, `WatchProgressRepository.kt` | Đồng bộ Trakt theo snapshot gắn từng profile, lưu cache ánh xạ tập addon giữa các lần mở app, chặn ghi tập thiếu số Trakt, bổ sung `TrackingCapability.RATINGS`. | **Thay thế / Nâng cấp** (bảo toàn 100% cấu hình OAuth PKCE riêng của Fast trong `TraktAuthRepository.kt`) |
| 6 | **Simkl Rewatches TV Parity & Ngưỡng hoàn thành (Completion Threshold)** | PR #2844 (`fb6966aea`) | `SimklAuthRepository.kt`, `SimklRewatch*`, `PlayerScreenRuntimeChapters.kt`, `HomeScreen.kt`, `WatchProgressRepository.kt` | Hỗ trợ đầy đủ tính năng xem lại (rewatch sessions/runs) đồng bộ với NuvioTV, cấu hình ngưỡng hoàn thành, đọc mốc credits từ IntroDB (`contentEndMarkerIntervals`), tự động điều chỉnh plan khi Simkl báo `pro_required`. | **Chấp nhận / Nâng cấp** (bảo toàn 100% cấu hình OAuth V2 riêng của Fast trong `SimklAuthRepository.kt`) |
| 7 | **MDBList Scrobble v2, Completion Threshold & Sửa lỗi Runtime / Watched / Calendar** | PR #3055 (`5a71a5c3b`), PR #3051 (`9b795a7a4`), PR #3073 (`118f5068c`), PR #3061 (`49d5f6ec4`) | `features/mdblist/*`, `features/calendar/*`, `values*/strings_mdblist.xml` | Chuyển scrobble MDBList sang API v2 kèm tên app, gửi ngưỡng hoàn thành, dừng dùng runtime cả bộ phim làm độ dài tập, xóa paused playback khi đánh dấu đã xem, lọc phim bỏ dở/tạm dừng khỏi Lịch phát sóng. | **Thay thế 100%** |
| 8 | **Sắp xếp thứ tự Nguồn Đánh giá ngoài & Bảo toàn Logo Plugin Provider** | PR #3007 (`95050f5e7`), `fe8a16033`, PR #3053 (`451f164b3`) | `values*/strings_ratings.xml`, các file rating/stream provider | Cho phép sắp xếp lại thứ tự nguồn đánh giá (IMDb, Rotten Tomatoes, MDBList...), chỉnh kích thước logo theo mật độ màn hình và bảo toàn đúng logo manifest của từng plugin. | **Thay thế 100%** |
| 9 | **Usenet Formatter Templates (Mẫu định dạng hiển thị nguồn Usenet)** | PR #2963 (`0876fd06b`) | `features/usenet/*`, `values*/strings_usenet.xml` | Thêm hệ thống mẫu định dạng hiển thị tên/thông tin nguồn Usenet linh hoạt. | **Chấp nhận 100%** |
| 10 | **Tùy chọn Ghi nhớ Độ sáng Trình phát (Opt-in Remember Brightness)** | `dbfbc1cb3` (`e10c7efed`) | `PlayerSettingsRepository.kt`, `PlayerSettingsStorage*.kt`, `PlayerPlatformEffects.kt`, `PlayerScreenRuntimeEffects.kt`, `SettingsSearch.kt` | Cho phép bật tùy chọn ghi nhớ mức độ sáng màn hình giữa các lần xem video trên Android & iOS. | **Hợp nhất 100%** (giữ `STREAM_AUTO_PLAY_TIMEOUT_VALUES` & toàn bộ cài đặt Fast trong `PlayerSettings*`) |
| 11 | **Đồng bộ nút Bỏ qua Intro (Skip Intro Button TV Parity)** | PR #3041 (`075076af6`) | `PlayerScreenRuntimeUi.kt`, `SkipIntroButton*` | Đồng bộ giao diện & hành vi nút Skip Intro với NuvioTV, bỏ focus ring thừa, giữ nút hiển thị khi hệ thống tắt animation. | **Thay thế / Nâng cấp** (xác minh hành động skip vẫn gọi `SubtitleTtsCoordinator.onSeek()`) |
| 12 | **ID Font Phụ đề Ổn định theo SHA-256 (Đồng bộ đa thiết bị)** | PR #3039 (`e442dcdd3`) | `SubtitleFonts.kt` | Sinh ID font nhập ngoài dạng UUIDv8 từ SHA-256 nội dung file và tự di trú `legacyIds` cũ để đồng bộ font chính xác giữa nhiều thiết bị. | **Thay thế / Nâng cấp** (giữ nguyên 2 font `PhimMoi` & `Oswald` tích hợp sẵn của Fast) |
| 13 | **Nâng cấp Nuvio P2P Engine Android lên `0.1.9`** | `23e0ea124` | `composeApp/libs/lib-nuvio-engine-android-0.1.8.aar` ➔ `0.1.9.aar` | Cập nhật binary engine P2P nội bộ bản `0.1.9` cải thiện ổn định tải/phát torrent. | **Thay thế 100%** |
| 14 | **Sửa lỗi Splash Screen & Thanh trạng thái Android** | PR #3046 (`af657398a`), PR #3049 (`3f8dfb98f`) | `MainActivity.kt`, `AppGate.kt` | Phát splash animation ổn định với mọi theme và khôi phục thanh trạng thái trong suốt sau khi thoát màn hình khởi động. | **Thay thế 100%** (giữ nguyên khởi tạo `SearchSettingsRepository`, `LiveTv`, `TorrServer`, TTS trong `MainActivity.kt`) |
| 15 | **Tôn trọng `showInHome` & Required Extras cho Home Catalogs** | PR #3069 (`f4dbb791c`) | `HomeRepository.kt`, addon catalog helpers | Sửa lỗi catalog yêu cầu extra hoặc tắt `showInHome` vẫn hiển thị sai trên Trang chủ. | **Thay thế 100%** |
| 16 | **Bảo toàn vị trí Resume khi mốc đã xem cũ hơn vị trí resume** | `aaceeca8f` | `WatchProgressRepository.kt` | Không làm mất vị trí đang xem dở khi đồng bộ dữ liệu xem xong cũ hơn. | **Thay thế 100%** |
| 17 | **Cập nhật Bản dịch Đa ngôn ngữ (`VI`, `RU`, `HU`, `FR`, `EL`, `IT`, `pt-BR`)** | `9481d5eb1`, `b12204ccd`, `172b5c212`, ... | `values-vi/*`, `values-ru/*`, `values-hu/*`, `values-fr/*`, `values-el/*`, `values-it/*`, `values-pt-rBR/*` | Tiếng Việt upstream đã cập nhật đầy đủ `100%` 42 chuỗi mới đến 18/12 (`strings.xml`, `strings_mdblist.xml`, `strings_ratings.xml`, `strings_usenet.xml`), chỉ còn thiếu 21 chuỗi `autosync_toast_strings.xml` của PR #2969 (20/12). | **Smart XML Merge** (`values-vi/strings.xml`) + **Dịch bổ sung 21 chuỗi** (`values-vi/autosync_toast_strings.xml`) + Chấp nhận các ngôn ngữ khác |
| 18 | **Phát hành beta upstream `1.1.0-beta.9` & `store-beta.json`** | `8f68717f4`, `d800aa160` | `iosApp/Configuration/Version.xcconfig`, `store-beta.json` | Upstream bump version lên `1.1.0-beta.9` (`167`). | **GIỮ BẢN FAST** cho `Version.xcconfig` (`1.3.8 / 184`); chấp nhận `store-beta.json` (không ảnh hưởng `store.json` của Fast) |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Dự kiến Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi vị trí mã nguồn mới từ Upstream tốt hơn sẽ được nâng cấp/thay thế:

1. **Cập nhật 2 Binary AAR quan trọng (`composeApp/libs/nuvio-libass-release.aar` & `lib-nuvio-engine-android-0.1.9.aar`)**:
   - **Thay thế**: Nâng cấp `nuvio-libass-release.aar` (hỗ trợ external track không reload video + sửa lỗi AutoSync) và thay `lib-nuvio-engine-android-0.1.8.aar` bằng `0.1.9.aar`.
2. **Thay thế cơ chế nạp phụ đề ASS ngoài & mở rộng `AutoSyncLibassSubtitles` (PR #3043, #3068)**:
   - **Cải thiện**: Thay vì reload toàn bộ video (mất buffer) khi chọn phụ đề `.ass/.ssa` từ addon, `PlayerEngine.android.kt` và `PlayerSidecarSubtitles.kt` nạp thẳng vào external track của `libass`, đồng thời `AutoSyncLibassSubtitles` dùng `selectLibassTrackWriteMode` (`EXTERNAL_TRACK`) để không bị mất chữ khi AutoSync xong.
3. **Thay thế lõi thuật toán Audio Sync theo giọng nói (PR #3009) & thêm `SubtitleSyncPanel` (PR #2969)**:
   - **Nâng cấp**: Cải thiện mạnh độ chính xác đồng bộ phụ đề theo giọng nói (đặc biệt phim có đoạn mở đầu im lặng hoặc đổi tốc độ), đồng thời bổ sung bảng thao tác đồng bộ trực tiếp khi nhấn giữ phụ đề addon và nhấn giữ nút Phụ đề để bật/tắt nhanh.
4. **Nâng cấp toàn diện hệ thống Tracking & Library (`Library Statuses` PR #3021, `Trakt Sync Engine` PR #2961, `Simkl Rewatches` PR #2844, `MDBList v2` PR #3055/#3051/#3073/#3061)**:
   - **Thay thế/Nâng cấp**: Thay cơ chế đồng bộ cũ bằng engine đồng bộ theo snapshot gắn profile, trạng thái thư viện đa phân loại, theo dõi xem lại (rewatch) Simkl và API scrobble v2 của MDBList — giữ nguyên 100% luồng xác thực Trakt PKCE & Simkl OAuth V2 riêng của Fast.
5. **Thay thế cơ chế sinh ID Font phụ đề (`SubtitleFonts.kt`, PR #3039) & Cải tiến UI Skip Intro / Remember Brightness / Home Catalog**:
   - **Nâng cấp**: Chuyển ID font tùy chỉnh sang UUIDv8 theo SHA-256 (có di trú tự động `legacyIds`) mà vẫn giữ nguyên `phimmoi` và `oswald` của Fast; nâng cấp nút Skip Intro theo chuẩn NuvioTV; bổ sung tùy chọn ghi nhớ độ sáng và lọc `showInHome`/required extras chính xác.

---

## 🔧 4. Chiến lược Giải quyết Chính xác 6 File Hard Conflicts

Dựa trên kết quả dry-run trực tiếp từ `git merge-tree --write-tree --name-only --messages main nuvio-src/cmp-rewrite` (tree `b3a24156`):

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | [Version.xcconfig](file:///f:/MyGithub/NuvioMobile-Fast/iosApp/Configuration/Version.xcconfig) | 1 | `CURRENT_PROJECT_VERSION=184` / `MARKETING_VERSION=1.3.8` (Fast) vs `167` / `1.1.0-beta.9` (Upstream). | **Giữ bản Fast** (`CURRENT_PROJECT_VERSION=184`, `MARKETING_VERSION=1.3.8`). |
| 2 | [PlayerControlActions.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerControlActions.kt) | 2 | **Hunk 1**: Fast bỏ `hasOverflow`/`expanded` để dùng `horizontalScroll` + truyền `tint = action.tint`; Upstream giữ `hasOverflow` + thêm `onLongClick` cho `PlayerAction`.<br>**Hunk 2**: `PlayerControlAction` có `val tint: Color = Color.White` (Fast) vs `val onLongClick: (() -> Unit)? = null` (Upstream). | **Hợp nhất cả hai**: giữ `horizontalScroll` (không khôi phục nút mũi tên `hasOverflow`/`expanded`), giữ `tint = action.tint`, giữ toàn bộ nút Fast (TTS, Xoay màn hình, Live TV), ĐỒNG THỜI nhận `onLongClick` trong `PlayerControlAction`, truyền `onLongClick` vào `PlayerAction(...)`, và cập nhật composable `PlayerAction` dùng `combinedClickable` + `PlayerActionIcon(..., tint)` giống Upstream. |
| 3 | [PlayerControls.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerControls.kt) | 1 | Import `androidx.compose.foundation.horizontalScroll` (Fast) vs `androidx.compose.foundation.combinedClickable` (Upstream). | **Giữ cả hai import** (`horizontalScroll` và `combinedClickable`); rà soát toàn bộ chữ ký `PlayerControlsShell`, `ProgressControls`, `PlayerActionPillButton` để giữ đủ cả tham số Fast lẫn `onSubtitleLongClick`. |
| 4 | [PlayerScreenRuntimeChapters.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeChapters.kt) | 1 | Import `com.nuvio.app.features.player.tts.SubtitleTtsCoordinator` (Fast) vs `com.nuvio.app.features.player.skip.SkipInterval` (Upstream). | **Giữ cả hai import**, xác nhận `selectChapter` vẫn gọi `SubtitleTtsCoordinator.onSeek()` và giữ hàm `contentEndMarkerIntervals()` mới. |
| 5 | [PlayerScreenRuntimeUi.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeUi.kt) | 1 | Vị trí cuối `RenderPlayerModals`: Fast đặt `TorrentFilePickerDialog(...)`; Upstream đặt `LaunchedEffect(showSubtitleModal)` + `SubtitleSyncPanel(...)`. | **Giữ cả hai khối** (`TorrentFilePickerDialog` của Fast và `LaunchedEffect` + `SubtitleSyncPanel` của Upstream). Rà soát thêm `SkipIntroButton` mới (PR #3041) và `RenderPlayerControls` để đảm bảo nút TTS/LiveTV/Xoay và `SubtitleTtsCoordinator.onSeek()` còn nguyên vẹn. |
| 6 | [values-vi/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values-vi/strings.xml) | Nhiều hunks | Upstream thêm 47 chuỗi tiếng Việt (`2.628` strings / `9` plurals, bao gồm 5 key overlap đã có ở Fast); Fast có **140 key độc quyền** (`2.726` strings / `9` plurals). | **Smart XML Merge bằng Python AST**: lấy nền chuẩn Upstream (`2.628` strings / `9` plurals) + nối trọn **140 key độc quyền của Fast** ➔ **`2.768` strings / `9` plurals**, kiểm định AST đạt `0` duplicate, `0` missing và `0` extra so với `values/strings.xml`. |

### Bổ sung Dịch Tiếng Việt (Post-Merge i18n Parity)
- **[values-vi/autosync_toast_strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values-vi/autosync_toast_strings.xml)**: dịch chính xác và tự nhiên **21 chuỗi mới** từ PR #2969 (`autosync_status_disabled`, `subtitle_sync_*`, `player_subtitles_turned_on`, `player_subtitles_turned_off`) để đạt **`29/29`** chuỗi khớp `100%` với `values/autosync_toast_strings.xml` (cùng `0` missing trên toàn bộ 10 file XML trong `values-vi/`).

---

## 🔍 5. Rà soát Ngữ nghĩa (Semantic Audit) cho 30 File Auto-Merged Trọng yếu

> [!WARNING]
> **Rủi ro Semantic Conflict số 1 — Tương tác giữa `startLibassAddonSubtitle` (PR #3043/#3068) với TTS Offline & `hideVisual` của Fast**:
> - Trong `PlayerEngine.android.kt` và `PlayerSidecarSubtitles.kt`, Upstream mới nạp phụ đề `.ass/.ssa` từ addon thẳng vào external track của `libass` (`assHandler.setExternalTrack(bytes)`) thay vì reload video hoặc chạy qua sidecar.
> - Cần kiểm tra kỹ 3 điểm ngay ở Task 3:
>   1. Khi bật **TTS Offline** trên phụ đề `.ass` addon (nạp qua `startLibassAddonSubtitle`), nguồn trích xuất cue cho `SubtitleTtsCoordinator` (`resolveRetimedAssBodyText` / `AutoSyncLibassSubtitles.retimedBody(...)` và `loadAddonSubtitleCues`) vẫn đọc được đúng nội dung phụ đề gốc & bản đã AutoSync.
>   2. Khi bật tùy chọn **Ẩn phụ đề hiển thị (`hideVisual`)** trong TTS, lớp vẽ `libass` (`AssSubtitleSurfaceView` / `libass_overlay_container_gl`) vẫn bị ẩn đúng theo cờ `hideVisual`.
>   3. Không bị lỗi biên dịch nếu chữ ký nội bộ trong `AutoSyncLibassSubtitles` thay đổi.

> [!WARNING]
> **Rủi ro Semantic Conflict số 2 — Biên dịch & Chữ ký gọi hàm sau PR #2969 / #2844 / #2961 / #3021**:
> - Kiểm tra tất cả các điểm gọi `PlayerControlsShell`, `PlayerControlActions`, `FoldControls`, `SubtitleModal`, `PlayerScreenModalHosts`, `PlayerScreenContent`, `SubtitleFonts` (kể cả trong `androidHostTest` và `SettingsPagesTest.kt`) để đảm bảo không thiếu tham số mới (ví dụ `onSubtitleLongClick`, `onAddonSubtitleLongPress`, `tint`, `contentEndSeconds`).
> - Xác minh `composeApp/build.gradle.kts` tự động nạp `lib-nuvio-engine-android-0.1.9.aar` (không còn tham chiếu cứng `0.1.8.aar`).

| Nhóm tệp Auto-Merged (30 files) | Tệp trọng yếu | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Player Engine & Libass/Sidecar** | `PlayerEngine.android.kt`, `PlayerSidecarSubtitles.kt`, `PlayerEngine.ios.kt`, `PlayerPlatformEffects.kt`, `ExternalPlayerLaunchCoordinator.kt`, `PlayerDestination.kt` | Kiểm tra tương thích `startLibassAddonSubtitle` với TTS Offline, `hideVisual`, `resolveRetimedAssBodyText`, ClearKey + Live TV DRM; giữ nguyên `ApplyPlayerOrientation` và `TorrServer` destination. |
| **Player Controls & Modals** | `FoldControls.kt`, `SubtitleModal.kt`, `SubtitleFonts.kt`, `PlayerScreenContent.kt`, `PlayerScreenModalHosts.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimePlaybackActions.kt`, `PlayerScreenRuntimeState.kt` | Xác nhận `FoldControls` giữ `tint = action.tint`, nút TTS & Xoay màn hình cùng `onLongClick`; `SubtitleModal` giữ `+ Thêm phụ đề`, viền `1..10`, font `PhimMoi`/`Oswald`; `SubtitleFonts.kt` giữ `phimmoi`/`oswald` cùng `subtitleFontId(bytes)`; `PlayerScreenRuntime*` giữ `NextEpisodeSourceReference`, `TorrServer`, `LiveTv`, `SubtitleTtsCoordinator.onSeek()` ở mọi thao tác tua/skip. |
| **Player Settings & Storage** | `PlayerSettingsRepository.kt`, `PlayerSettingsStorage.kt`, `PlayerSettingsStorage.android.kt`, `PlayerSettingsStorage.ios.kt`, `SettingsSearch.kt`, `SettingsPagesTest.kt` | Xác nhận `rememberBrightness` mới chung sống sạch với `STREAM_AUTO_PLAY_TIMEOUT_VALUES` (`45, 60`), cài đặt TTS, Search Addon, Live TV, TorrServer, Low-End Mode. |
| **App Shell, Home & Tracking** | `MainActivity.kt`, `AppGate.kt`, `MainAppContent.kt`, `HomeRepository.kt`, `HomeScreen.kt`, `TraktAuthRepository.kt`, `SimklAuthRepository.kt`, `WatchProgressRepository.kt` | Xác nhận `MainActivity.kt` giữ đủ `SearchSettingsRepository`, `LiveTv`, `TorrServer`, `SubtitleTtsCoordinator`; `TraktAuthRepository.kt` giữ Trakt PKCE của Fast; `SimklAuthRepository.kt` giữ Simkl OAuth V2 của Fast; `MainAppContent.kt` & `HomeScreen.kt` giữ tab/nút Live TV, nút cài đặt Tìm kiếm và chế độ máy yếu. |
| **XML Tiếng Anh** | `values/strings.xml` | Xác nhận AST có đúng `2.768` strings / `9` plurals, `0` duplicate keys, giữ trọn `140` keys độc quyền Fast + `42` keys mới của Upstream. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

- [ ] **Phiên bản & Tài liệu/Pages**: `iosApp/Configuration/Version.xcconfig` (`1.3.8 / 184`), `com.nuvio.fast`, `RenameReleaseApksTask`, `store.json`, `PRIVACY.md`, `README.md`, `docs/`, `.github/workflows/pages.yml`.
- [ ] **TTS Offline & Phiên âm Tên riêng (`NuvioTV-Fast`)**: `tts_en_vi_dict.tsv` (`1.156` dòng), `TtsPhoneticDictionary.kt`, `EnglishToVietnameseTransliterator.kt`, Google Speech + Piper ONNX (`sherpa-onnx-1.13.8.aar`), Timing Sync + Lookahead + `onSeek()`, `hideVisual` (ExoPlayer/libass/libmpv), `PlaybackAudioTtsSettings.kt`, `SubtitleTtsModal.kt`, và bộ test TTS.
- [ ] **Next Episode Source Matching**: `NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt` (preload 10 phút + `postCreditsSkipStartMs`), `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`, `LastSelectedStreamStore`.
- [ ] **Search Addon Settings**: `SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`.
- [ ] **Live TV & DRM**: `LiveTvScreen`, `LiveTvSettingsPage`, `LiveTvRepository`, `PlayerLiveChannelsPanel`, `AndroidPlayerDrmHelper`, `ClearKeyDrmUtil`.
- [ ] **TorrServer & P2P**: `TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, `prepareTorrServerFilePicker`, `UsenetPlayback.release(...)`, bỏ `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [ ] **Player UX & Cài đặt Fast**: `horizontalScroll` trên `PlayerControlActions`, nút TTS/Xoay màn hình/Live TV trong `PlayerControlActions` & `FoldControls`, `ApplyPlayerOrientation` trên iOS, `LocalLowEndPerformanceMode`, nút `+ Thêm phụ đề`, font `PhimMoi` & `Oswald`, viền chữ `1..10`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, và trọn bộ **140 chuỗi tiếng Việt độc quyền**.

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Commit Plan, Backup & Nhánh merge"] --> T2["TASK-02: Merge & Sửa 5 Code/Config Conflicts"]
    T2 --> T3["TASK-03: Smart XML Merge VI & Dịch 21 chuỗi Sync Panel"]
    T3 --> T4["TASK-04: Semantic Audit 30 file Auto-Merged, Libass-TTS & AAR 0.1.9"]
    T4 --> T5["TASK-05: Chạy toàn bộ Unit Tests (:composeApp:testAndroidHostTest)"]
    T5 --> T6["TASK-06: Build :androidApp:assembleFullDebug & Kiểm định APK"]
    T6 --> T7["TASK-07: Commit Merge, Update Docs, FF main & Báo cáo Chi tiết"]
```

### 🔹 Task 1 (`TASK-SYNC-261221-01`): Chuẩn bị An toàn, Backup & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- Commit kế hoạch `PLAN-merge-upstream-20261221.md` và `task.md`.
- Tạo nhánh sao lưu `backup/pre-upstream-merge-20261221` từ `main` (`8679600f0`).
- Tạo và chuyển sang nhánh làm việc `merge/upstream-20261221`.

### 🔹 Task 2 (`TASK-SYNC-261221-02`): Thực thi Merge & Giải quyết 5 Code/Config Hard Conflicts
**Phụ trách**: `backend-specialist`
- Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- Giải quyết chính xác 5 file Code/Config conflicts theo Bảng Mục 4:
  1. `iosApp/Configuration/Version.xcconfig` ➔ giữ `1.3.8 / 184`.
  2. `PlayerControlActions.kt` ➔ giữ `horizontalScroll` + `tint` + nút Fast và tích hợp `onLongClick` (`combinedClickable` + `PlayerActionIcon`).
  3. `PlayerControls.kt` ➔ giữ cả `horizontalScroll` & `combinedClickable`.
  4. `PlayerScreenRuntimeChapters.kt` ➔ giữ cả `SubtitleTtsCoordinator` & `SkipInterval`.
  5. `PlayerScreenRuntimeUi.kt` ➔ giữ cả `TorrentFilePickerDialog` & `SubtitleSyncPanel`.

### 🔹 Task 3 (`TASK-SYNC-261221-03`): Smart XML Merge `values-vi/strings.xml` & Bổ sung 21 chuỗi `autosync_toast_strings.xml`
**Phụ trách**: `frontend-specialist`
- Thực thi Smart XML Merge bằng Python AST cho `values-vi/strings.xml`: nền Upstream (`2.628` strings / `9` plurals) + trọn `140` keys độc quyền Fast ➔ `2.768` strings / `9` plurals.
- Dịch tiếng Việt đầy đủ 21 chuỗi mới cho `values-vi/autosync_toast_strings.xml` (`29/29` chuỗi khớp `values/autosync_toast_strings.xml`).
- Chạy script kiểm toán AST toàn bộ 10 file XML trong `values/` và `values-vi/`: xác nhận `0` duplicate, `0` missing, `0` XML syntax error.

### 🔹 Task 4 (`TASK-SYNC-261221-04`): Semantic Audit 30 File Auto-Merged, Tương thích Libass-TTS & Binary AAR
**Phụ trách**: `quality-inspector`
- Rà soát chi tiết toàn bộ 30 file Auto-Merged theo Bảng Mục 5.
- Kiểm tra sâu tương tác `startLibassAddonSubtitle` + `AutoSyncLibassSubtitles` với TTS Offline (`resolveRetimedAssBodyText`, `hideVisual`) trong `PlayerEngine.android.kt` & `PlayerSidecarSubtitles.kt`, vá ngay nếu phát hiện đứt gãy luồng đọc cue hoặc ẩn phụ đề.
- Kiểm tra `SkipIntroButton` (PR #3041) gọi đủ `SubtitleTtsCoordinator.onSeek()`, `FoldControls` giữ đủ `tint` & nút Fast, `TraktAuthRepository` giữ PKCE, `SimklAuthRepository` giữ OAuth V2, và `composeApp/libs/lib-nuvio-engine-android-0.1.9.aar` + `nuvio-libass-release.aar` được nạp đúng trong Gradle.
- Xác minh `git diff --cached --check` sạch (`0` conflict markers, `0` unmerged files).

### 🔹 Task 5 (`TASK-SYNC-261221-05`): Kiểm thử Tự động Toàn diện
**Phụ trách**: `test-engineer`
- Chạy `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain`.
- Xác nhận đạt `0 failures, 0 errors` trên toàn bộ test suite (bao gồm tất cả suite mới của Upstream như `LibassExternalSubtitleTest`, Trakt Sync, Simkl Rewatches, MDBList, Library Statuses, Audio Sync, Subtitle Sync Panel, và toàn bộ suite của Fast: TTS, Phiên âm, Next Episode Source Matching, Search Addon Settings, Live TV).
- Nếu có lỗi biên dịch test do chữ ký hàm thay đổi từ Upstream, vá sạch và chạy lại xác nhận xanh 100%.

### 🔹 Task 6 (`TASK-SYNC-261221-06`): Biên dịch Android Full Debug & Kiểm định Nội dung APK
**Phụ trách**: `test-engineer`
- Chạy `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain`.
- Xác minh `BUILD SUCCESSFUL` và kiểm định trực tiếp file `androidApp-full-debug.apk`: đủ 4 ABI native libs (`libnuvio_usenet.so`, `libsherpa-onnx-jni.so`, `libonnxruntime.so`, `libasskt.so`, `libmpv.so`), `lib-nuvio-engine` bản `0.1.9`, `tts_en_vi_dict.tsv` (`1.156` dòng), `silero_vad_v5_16k.bin`, font `phimmoi` & `oswald`.

### 🔹 Task 7 (`TASK-SYNC-261221-07`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- Tạo commit merge chuẩn hóa trên `merge/upstream-20261221`.
- Cập nhật trạng thái hoàn tất 100% trong `task.md` và `PLAN-merge-upstream-20261221.md`.
- Fast-forward nhánh `main` lên đỉnh merge mới và xuất báo cáo chi tiết từng nhóm thay thế/cải thiện, kết quả giải quyết xung đột và bằng chứng kiểm thử.

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Phụ đề `.ass` addon qua `startLibassAddonSubtitle` không truyền cue cho TTS hoặc bỏ qua cờ `hideVisual`** | **Cao** | Kiểm định trực tiếp nhánh `startLibassAddonSubtitle` & `AutoSyncLibassSubtitles` trong Task 4; bổ sung cầu nối nếu cần và kiểm thử bằng unit test + kiểm tra `PlayerEngine.android.kt`. |
| **Gãy biên dịch do 209 commits / 402 files đổi chữ ký hàm (PlayerControls, SubtitleModal, Trakt/Simkl, Library)** | **Trung bình** | Rà soát đủ 30 file auto-merged ở Task 4 và chạy trọn bộ `:composeApp:testAndroidHostTest` + `:androidApp:assembleFullDebug` ở Task 5–6. |
| **Sót nút Fast hoặc hỏng cuộn ngang trên `PlayerControlActions.kt` khi ghép `onLongClick`** | **Trung bình** | Giữ `horizontalScroll` + `tint` + toàn bộ nút Fast, ghép `combinedClickable` đúng mẫu `PlayerAction` của Upstream. |
| **Thiếu bản dịch Tiếng Việt trên `SubtitleSyncPanel` (21 chuỗi mới sau ngày 18/12)** | **Thấp** | Dịch bổ sung đầy đủ `values-vi/autosync_toast_strings.xml` ở Task 3 và kiểm toán AST toàn bộ 10 file XML `values-vi/`. |
| **Ghi đè phiên bản Fast (`1.3.8 / 184`) bằng `1.1.0-beta.9 / 167`** | **Thấp** | Khóa giữ bản Fast tại `iosApp/Configuration/Version.xcconfig` ở Task 2 và xác minh lại ở Task 4. |

---

## 🧪 9. Kế hoạch Kiểm chứng (Verification Plan)

### Kiểm thử Tự động (Automated)
1. **Kiểm định Git & XML AST**: `git diff --cached --check` đạt `exit 0`; `0` unmerged files; `0` conflict markers; Python AST xác nhận `0` duplicate & `0` missing trên tất cả 10 file XML `values-vi/` (kể cả `strings.xml` `2.768/9` và `autosync_toast_strings.xml` `29/0`).
2. **Kiểm định Unit/Robolectric Tests**: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` đạt `0 failures, 0 errors`.
3. **Kiểm định Biên dịch & APK**: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` đạt `BUILD SUCCESSFUL`, kiểm tra trực tiếp cấu trúc zip APK đủ native libs 4 ABI + assets TTS + fonts Fast.

### Kiểm thử Thủ công Đề xuất (Manual)
1. **Player Controls & Subtitle Sync Panel**: Nhấn giữ nút Phụ đề trên thanh điều khiển (kiểm tra cuộn ngang đủ nút TTS/Xoay/LiveTV) để bật/tắt phụ đề nhanh; nhấn giữ phụ đề addon trong `SubtitleModal` mở bảng *Đồng bộ phụ đề* tiếng Việt.
2. **Phụ đề `.ass` ngoài + TTS Offline**: Chọn phụ đề `.ass` từ addon (không bị reload video), bật **TTS Offline** + **Ẩn phụ đề hiển thị** để kiểm tra đọc thoại và ẩn chữ mượt mà.
3. **Library Statuses, Trakt & Simkl Rewatches**: Kiểm tra đăng nhập Trakt/Simkl còn nguyên, thử mục *Quản lý danh sách* trên menu poster, lọc trạng thái trong Thư viện và kiểm tra mục *Ghi nhớ độ sáng* trong Cài đặt Trình phát.
4. **Hồi quy tính năng Fast**: Kiểm tra nhanh Live TV, TorrServer (`TorrentFilePickerDialog`), Search Addon Settings và Next Episode Source Matching.
