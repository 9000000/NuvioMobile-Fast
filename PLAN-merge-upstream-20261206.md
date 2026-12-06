# Kế hoạch Chiến lược: Đồng bộ Commit mới nhất từ `9000000/NuvioMobile` (`03/12/2026` ➔ `06/12/2026`)

> **Mã kế hoạch**: `PLAN-merge-upstream-20261206`  
> **Trạng thái**: SẴN SÀNG THỰC THI (Chờ lệnh triển khai)  
> **Người lập**: Agent mon  
> **Ngày lập**: 06/12/2026  
> **Nguồn upstream**: `https://github.com/9000000/NuvioMobile.git` (Remote: `nuvio-src`, Nhánh: `cmp-rewrite`)  
> **Nhánh đích**: `main` (Remote: `origin`, `https://github.com/9000000/NuvioMobile-Fast.git`)  
> **Điểm cơ sở (Merge Base)**: `228e1fab9` (`2026-12-02`, `fix(subtitles): show device languages in the subtitle language list` — đã đồng bộ ở đợt `PLAN-merge-upstream-20261203` qua `ed1fa224f`)  
> **Đỉnh upstream mới nhất**: `c03674b00` (`2026-12-04`, `chore(store): publish 1.1.0-beta.5`)  
> **Đỉnh local hiện tại**: `54f70a8c6` (`main`, đồng bộ sạch với `origin/main`, chứa 2 tính năng tùy chỉnh mới nhất: *Next Episode Source Matching* & *Search Addon Settings*)  
> **Quy mô thay đổi upstream**: **67 commits** (**23** first-parent commits/merges), **137 files** (`+6.045 / -642` dòng)  
> **Dự báo xung đột (`git merge-tree --write-tree`)**: **4 file Hard Conflict** (`PlayerEngine.android.kt`, `values/strings.xml`, `values-vi/strings.xml`, `iosApp/Configuration/Version.xcconfig`) + **13 file Auto-Merged** + **0 Critical Semantic Conflict**

---

## 🎯 1. Mục tiêu Cốt lõi & Hiện trạng Working Tree

### Mục tiêu
1. Cập nhật đầy đủ toàn bộ **67 commit mới nhất** từ `nuvio-src/cmp-rewrite` (`228e1fab9..c03674b00`) vào nhánh `main` của `NuvioMobile-Fast`.
2. Giải quyết triệt để **4 file Hard Conflict** phát hiện trước qua `git merge-tree --write-tree`:
   - `PlayerEngine.android.kt` (2 hunks nhỏ: import `Locale` vs `ConcurrentHashMap`, và `startupAttemptId.incrementAndGet()` vs `cachedExternalTimelines.clear()`).
   - `values/strings.xml` (1 hunk cuối file: 15 keys *Search Addon Settings* của Fast vs 18 strings + 1 plural *Episode Calendar* & *libmpv output* của Upstream).
   - `values-vi/strings.xml` (Smart XML Merge do Upstream `c6ba28695` sắp xếp lại file: giữ trọn **140 keys độc quyền Fast**, xóa **11 keys Notification Test** đã bị gỡ, giữ 12 bản dịch mới của Upstream và Việt hóa bổ sung **23 strings + 2 plurals** Episode Calendar + cập nhật 1 string sửa đổi).
   - `iosApp/Configuration/Version.xcconfig` (giữ phiên bản riêng của Fast `1.3.4` / `180`, không hạ xuống `1.1.0-beta.5` / `163`).
3. **Bảo toàn 100%** mọi tùy chỉnh độc quyền của `NuvioMobile-Fast`, đặc biệt cả 2 tính năng mới nhất ở `54f70a8c6`:
   - **Next Episode Source Matching** (`NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt`, `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`).
   - **Search Addon Settings** (`SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`).
   - **Live TV & DRM** (`LiveTvScreen`, `AndroidPlayerDrmHelper`, `ClearKeyDrmUtil`, `drmType`/`drmKey`, `PlayerLiveChannelsPanel`).
   - **TorrServer & P2P** (`TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream`, `prepareTorrServerFilePicker`, `UsenetPlayback.release()`).
   - **TTS Offline** (Google Speech + Piper ONNX + `PiperModelManager.android.kt` + Timing Sync + Phiên âm `tts_en_vi_dict.tsv` + ẩn phụ đề ExoPlayer/libmpv).
   - **UX, Cấu hình & Build Fast**: `LastSelectedStreamStore`, `lowEndModeEnabled`, nút `+ Thêm phụ đề` trong `SubtitleModal`, Font `PhimMoi`/`Oswald`, viền `1..10`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, `com.nuvio.fast`, `RenameReleaseApksTask`, `Version.xcconfig` (`1.3.4` / `180`), `store.json` riêng, và **140 chuỗi tiếng Việt độc quyền**.
4. Nâng cấp/thay thế hợp lý những phần code mới tốt hơn của Upstream (Episode Calendar, Playback UA Fallback 428/403 + MPV Startup Watchdog, nâng `mpv-android-lib` lên `0.2.2`, tự động chọn lại phụ đề addon đến muộn, hỗ trợ phụ đề đính kèm trong stream response, auto-play `nuvio://` links, sửa khôi phục System Bars & MX Player completion...) và báo cáo chi tiết từng điểm thay thế.

### Hiện trạng Working Tree
- Nhánh `main` đang sạch (`working tree clean`), đứng tại `54f70a8c6`, đồng bộ 100% với `origin/main` (`ahead 0, behind 0`).

> [!IMPORTANT]
> **Điều kiện tiên quyết (Pre-flight Gate)**:
> - Tạo nhánh sao lưu `backup/pre-upstream-merge-20261206` ngay tại `54f70a8c6` (sau khi commit kế hoạch).
> - Thực hiện toàn bộ quá trình merge, giải quyết 4 conflict, Việt hóa bổ sung 23 strings + 2 plurals, rà soát 13 file auto-merged, chạy toàn bộ Unit Test và build Android Full Debug trên nhánh làm việc riêng `merge/upstream-20261206`.

---

## 🌟 2. Tổng hợp & Đánh giá Chi tiết 12 Nhóm Thay đổi từ `nuvio-src/cmp-rewrite`

| # | Nhóm tính năng / Bản vá | PR / Commit | Tệp tiêu biểu | Phân tích & Giá trị so với code hiện tại | Quyết định |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | **Lịch phát sóng Tập mới (`Episode Calendar`) & Premiere trên Continue Watching** | PR #2889 (`fe75f3b94`) | `CalendarScreen.kt`, `CalendarRepository.kt`, `CalendarStorage.*`, `MainActivity.kt`, `AppShellComponents.kt`, `MainAppContent.kt`, `HomeScreen.kt`, `ContinueWatching*`, `NotificationsSettingsPage.kt`, `SettingsSearch.kt` | Thêm màn hình Lịch phát sóng (dạng Tháng & Dạng Danh sách Agenda) cho các series trong Thư viện/đang xem, hiển thị thẻ Premiere trên Continue Watching, tùy chọn làm mờ/dùng ảnh tập trên Lịch, đồng thời gỡ bỏ mục *Test Notification* cũ trong Cài đặt Thông báo. | **Chấp nhận 100%** *(gỡ 11 key `notifications_test_*` thừa và bổ sung 23 chuỗi + 2 plurals tiếng Việt mới)* |
| 2 | **Tự động Retry User-Agent trên 428/403 & MPV Startup Watchdog** | PR #2813 (`e41b08c6a`) | `PlayerPlaybackNetworking.kt`, `PlayerEngine.android.kt`, `MpvStartupWatchdogPolicy.kt`, `MpvSurfaceView.android.kt`, `MatroskaChapterLoader.kt`, +2 test suites | Khi server chặn User-Agent trình duyệt (`Mozilla/`) bằng HTTP `428`/`403`, tự động thử lại bằng `NuvioPlayer/1.0` và ghi nhớ host trong RAM (tối đa 64 host) cho cả OkHttp/ExoPlayer lẫn libmpv; kèm watchdog theo dõi khởi chạy libmpv. Giữ nguyên `IPv4FirstDns` và chỉ áp dụng cho UA bắt đầu bằng `Mozilla/`. | **Thay thế / Nâng cấp 100%** *(tương thích hoàn toàn với Live TV & TTS)* |
| 3 | **Nâng cấp `mpv-android-lib` lên `0.2.2`** | PR #2883 (`d48f2e002`) | `gradle/libs.versions.toml` | Nâng thư viện native libmpv Android từ `0.2.1` lên `0.2.2` giúp ổn định giải mã và tương thích tốt hơn với renderer `gpu-next`/`gpu`. | **Thay thế 100%** |
| 4 | **Hỗ trợ Phụ đề trả về trực tiếp trong Stream Response & Tự chọn phụ đề Addon đến muộn** | PR #2863 (`cf654bb32`), PR #2676 (`2688577ef`) | `PlayerScreenRuntimeEffects.kt`, `StreamModels.kt`, `StreamParser.kt`, `SubtitleSelectionModel.kt`, `PlayerModels.kt` | Đọc và nạp phụ đề đính kèm trực tiếp trong phản hồi stream (`stream.subtitles`); tự động chạy lại `refreshTracks()` khi phụ đề từ addon tải xong muộn hơn lần chọn đầu tiên để ưu tiên đúng ngôn ngữ người dùng. | **Chấp nhận 100%** *(tăng trải nghiệm phụ đề, không ảnh hưởng nút `+ Thêm phụ đề` hay TTS)* |
| 5 | **Tự động phát liên kết nội bộ `nuvio://`** | PR #2825 (`041b7f1af`) | `StreamAutoPlaySelector.kt` | Cho phép `StreamAutoPlaySelector` coi các link `nuvio://` là hợp lệ để tự động mở thay vì bị loại như link ngoại vi. | **Chấp nhận 100%** *(tương thích sạch với `NextEpisodeSourceMatcher` của Fast)* |
| 6 | **Khôi phục System Bars khi thoát/đổi focus & Cô lập độ sáng trình phát trên iOS** | PR #2867 (`2961440d3`), PR #2775 (`ae7424a82`) | `PlayerPlatformEffects.android.kt`, `PlayerPlatformEffects.ios.kt` | Lắng nghe `OnWindowFocusChangeListener` để ẩn lại thanh điều hướng/trạng thái khi hộp thoại/cửa sổ mất rồi lấy lại focus trên Android; cô lập thay đổi độ sáng màn hình trên iOS chỉ trong phạm vi Player. | **Thay thế 100%** |
| 7 | **Đồng bộ hoàn tất MX Player không có thời lượng & Sửa ảnh nền Continue Watching** | PR #2480 (`cbd701514`), PR #2866 (`28dd8b09f`) | `WatchProgressRepository.kt`, `MainAppContent.kt`, `ContinueWatching*` | Khi MX Player báo xem xong nhưng `durationMs <= 0L`, xử lý giống *"Đánh dấu đã xem"* để đồng bộ trạng thái; dùng `item.playbackBackground()` thay vì `item.background` cho ảnh nền khi phát từ Continue Watching. | **Chấp nhận 100%** |
| 8 | **Tối ưu hiệu năng định dạng kích thước luồng (`Stream Size Badge Units`)** | PR #2786 (`30f5f630d`) | `StreamBadge*` / `StreamFormatting*` | Tối ưu tính toán và hiển thị đơn vị dung lượng luồng phát. | **Thay thế 100%** |
| 9 | **Hủy làm mới Addon khi đổi Profile & Sửa Cast TMDB IDs cho Addon** | PR #2876 (`f74b26d13`), PR #2864 (`a782b0d21`) | `AddonRepository.kt`, `MetaDetails*` | Hủy tác vụ refresh addon đang chạy khi người dùng chuyển đổi profile (tránh rò rỉ dữ liệu chéo profile); sửa ánh xạ TMDB ID cho danh sách diễn viên từ addon. | **Chấp nhận 100%** |
| 10 | **Sửa tải lại Range trên iOS Downloads & FAQ Connected Services** | PR #2854 (`0cb7712fb`), PR #2875 (`63595ed0c`) | iOS Download manager, Connected Services FAQ | Sửa lỗi retry HTTP Range khi tải xuống trên iOS; cập nhật câu hỏi thường gặp về Connected Services. | **Chấp nhận 100%** |
| 11 | **Cập nhật bản dịch đa ngôn ngữ (VI, FR, PT-BR, Library/Player labels) & Sửa lỗi nhỏ** | `c6ba28695`, `3608a6c5d`, `0415d6bc4`, `6cc677695`, PR #2769 (`e8bc17b9c`), PR #2874 (`0c28064c0`) | `values-vi/strings.xml`, `values-fr/strings.xml`, `values-pt-rBR/strings.xml`, iOS test name, PR template | Bổ sung 12 chuỗi tiếng Việt mới (trong đó 10 chuỗi Fast đã dịch sẵn từ đợt 03/12 + 2 mô tả libmpv `gpu`/`gpu-next`), sửa tên test iOS và template PR. | **Smart XML Merge** *(giữ trọn 140 key riêng Fast + 23 chuỗi mới)* |
| 12 | **Cập nhật phiên bản beta upstream (`1.1.0-beta.5` / `163`) & `store-beta.json`** | `4b8a33433`, `c03674b00` | `iosApp/Configuration/Version.xcconfig`, `store-beta.json` | Upstream phát hành bản `1.1.0-beta.5` trên nhánh beta. | **GIỮ BẢN FAST** cho `Version.xcconfig` (`1.3.4` / `180`); chấp nhận `store-beta.json` (không ảnh hưởng `store.json` của Fast) |

---

## 📋 3. Báo cáo Chi tiết: Các Vị trí Thay thế / Cải thiện bằng Code Mới

Theo yêu cầu báo cáo minh bạch mọi vị trí mã nguồn mới từ Upstream tốt hơn và được thay thế/nâng cấp vào dự án:

1. **Cơ chế Playback User-Agent Fallback & MPV Startup Watchdog (`PlayerPlaybackNetworking.kt`, `PlayerEngine.android.kt`, `MpvStartupWatchdogPolicy.kt`) — PR #2813**:
   - **Thay thế/Nâng cấp**: Bổ sung `UserAgentFallbackInterceptor` vào `playbackHttpClient` và logic retry trong `openPlaybackConnection` + `LibmpvPlayerSurface`. Khi gặp mã lỗi HTTP `428`/`403` với User-Agent trình duyệt (`Mozilla/`), tự động thử lại bằng `NuvioPlayer/1.0` và cache host trong RAM (tối đa 64 host).
   - **An toàn với tùy chỉnh Fast**: Không làm ảnh hưởng `IPv4FirstDns` hay các kênh Live TV sử dụng User-Agent IPTV tùy chỉnh (vì chỉ kích hoạt khi UA hiện tại bắt đầu bằng `Mozilla/`). Giữ nguyên toàn bộ hook TTS (`cachedExternalTimelines`, `inFlightExternalTimelines`, `hideVisual`) và DRM hợp nhất (`ClearKey` + `AndroidPlayerDrmHelper`).
2. **Nâng cấp thư viện `mpv-android-lib` (`0.2.1` ➔ `0.2.2`) (`gradle/libs.versions.toml`) — PR #2883**:
   - **Thay thế**: Nâng phiên bản `mpv-android-lib` lên `0.2.2` bản mới hơn để sửa lỗi tương thích và ổn định libmpv trên Android.
3. **Tính năng Lịch phát sóng Tập mới thay cho mục *Test Notification* cũ (`Episode Calendar`, PR #2889)**:
   - **Thay thế**: Upstream loại bỏ section *Send Test Notification* (11 string keys `notifications_test_*` / `settings_notifications_*test*`) trong `NotificationsSettingsPage.kt` & `SettingsSearch.kt`, thay bằng hệ thống `Episode Calendar` hoàn chỉnh (`CalendarScreen`, `CalendarRepository`, `CalendarStorage`, Premiere cards trên Continue Watching).
   - **Kiểm chứng**: Đã `regex search` toàn bộ `composeApp/src`, xác nhận không có code tùy chỉnh nào của Fast tham chiếu tới 11 key đã gỡ.
4. **Cải thiện tự chọn phụ đề Addon đến muộn & phụ đề trong Stream Response (`PlayerScreenRuntimeEffects.kt`, `StreamParser.kt`) — PR #2676 & PR #2863**:
   - **Nâng cấp**: Khi phụ đề từ addon tải xong sau pha chọn track đầu tiên, tự gọi `refreshTracks()` để chọn đúng phụ đề ưu tiên. Giữ nguyên hoàn toàn nút `+ Thêm phụ đề`, tùy chỉnh font `PhimMoi`/`Oswald`, viền `1..10`, và luồng TTS Offline.
5. **Khôi phục thanh hệ thống Android theo cửa sổ focus (`PlayerPlatformEffects.android.kt`) — PR #2867**:
   - **Thay thế**: Bổ sung `ViewTreeObserver.OnWindowFocusChangeListener` để tự ẩn lại system bars khi quay lại player sau hộp thoại hệ thống (chẳng hạn hộp thoại chọn file phụ đề/torrent hoặc quyền).
6. **Xử lý hoàn tất MX Player không có `durationMs` (`WatchProgressRepository.kt`) — PR #2480**:
   - **Nâng cấp**: Bổ sung nhánh ghi nhận hoàn tất như *"Đánh dấu đã xem"* khi `entry.isCompleted && entry.durationMs <= 0L` mà không cần duration từ MX Player.

---

## 🔧 4. Chiến lược Giải quyết Chính xác 4 File Hard Conflicts

Dựa trên phân tích trực tiếp từng hunk từ `git merge-tree --write-tree HEAD nuvio-src/cmp-rewrite` (tree `8f3b5d16`):

| # | Tệp xung đột | Số Hunk | Nội dung xung đột thực tế | Cách giải quyết chính xác |
| :-: | :--- | :-: | :--- | :--- |
| 1 | [PlayerEngine.android.kt](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/androidMain/kotlin/com/nuvio/app/features/player/PlayerEngine.android.kt) | 2 | • **Hunk 1 (dòng ~121)**: `import java.util.concurrent.ConcurrentHashMap` (Fast) vs `import java.util.Locale` (Upstream).<br>• **Hunk 2 (dòng ~2395)**: `cachedExternalTimelines.clear()` + `inFlightExternalTimelines.clear()` (Fast TTS) vs `startupAttemptId.incrementAndGet()` (Upstream PR #2813). | **Giữ CẢ HAI** ở cả 2 hunk: giữ đủ cả 2 `import`, và gọi cả `startupAttemptId.incrementAndGet()` cùng `cachedExternalTimelines.clear()` / `inFlightExternalTimelines.clear()`. |
| 2 | [values/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values/strings.xml) | 1 | **Hunk 1 (cuối file, dòng ~2751)**: Fast thêm 15 keys *Search Addon Settings* (`compose_settings_page_search`, `settings_content_discovery_search_sources*`, `settings_search_*`, `compose_search_settings_button`); Upstream thêm 16 strings + 1 plural *Calendar* (`calendar_*`) và 2 strings *libmpv output* (`player_android_libmpv_output_gpu*_desc`). | **Giữ CẢ HAI** (đặt khối Upstream trước, khối 15 keys *Search Addon Settings* của Fast ngay sau đó; kiểm tra `0` duplicate keys). |
| 3 | [values-vi/strings.xml](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/composeResources/values-vi/strings.xml) | 1 (toàn file) | Upstream `c6ba28695` sắp xếp lại toàn bộ file và thêm 12 keys mới (0 key cũ bị đổi nghĩa); đồng thời `values/strings.xml` upstream xóa 11 keys Notification Test, sửa 1 key (`settings_advanced_clear_cw_cache_subtitle`), và thêm 23 strings + 2 plurals *Episode Calendar* chưa có tiếng Việt. | **Smart XML Merge bằng Python AST**:<br>1. Lấy nền `values-vi/strings.xml` mới của Upstream (đã có sẵn 2 chuỗi `player_android_libmpv_output_gpu*_desc` và sắp xếp chuẩn).<br>2. Giữ trọn **140 keys độc quyền của Fast** (125 cũ + 15 *Search Addon Settings*).<br>3. Xóa sạch **11 keys Notification Test** đã bị gỡ khỏi `values/strings.xml`.<br>4. Cập nhật bản dịch `settings_advanced_clear_cw_cache_subtitle` và bổ sung **23 strings + 2 plurals** tiếng Việt cho *Episode Calendar*.<br>5. Kiểm định AST: `0` duplicate keys, `0` missing keys so với `values/strings.xml`. |
| 4 | [Version.xcconfig](file:///f:/MyGithub/NuvioMobile-Fast/iosApp/Configuration/Version.xcconfig) | 1 | `CURRENT_PROJECT_VERSION=180` / `MARKETING_VERSION=1.3.4` (Fast) vs `CURRENT_PROJECT_VERSION=163` / `MARKETING_VERSION=1.1.0-beta.5` (Upstream). | **Giữ bản Fast** (`CURRENT_PROJECT_VERSION=180`, `MARKETING_VERSION=1.3.4`). |

### Bảng Việt hóa đề xuất cho 23 chuỗi + 2 plurals mới & 1 chuỗi cập nhật trong `values-vi/strings.xml`

| Key | Chuỗi gốc (`values/strings.xml`) | Bản dịch Tiếng Việt đề xuất |
| :--- | :--- | :--- |
| `calendar_title` | `Calendar` | `Lịch phát sóng` |
| `calendar_today` | `Today` | `Hôm nay` |
| `calendar_tomorrow` | `Tomorrow` | `Ngày mai` |
| `calendar_yesterday` | `Yesterday` | `Hôm qua` |
| `calendar_updating` | `Updating…` | `Đang cập nhật…` |
| `calendar_empty_title` | `No upcoming episodes` | `Không có tập sắp phát sóng` |
| `calendar_empty_subtitle` | `New episodes of series in your library and the shows you are watching appear here` | `Các tập mới của phim bộ trong thư viện và những phim bạn đang xem sẽ hiển thị tại đây` |
| `calendar_view_month` | `Month` | `Tháng` |
| `calendar_view_agenda` | `Agenda` | `Lịch trình` |
| `calendar_previous_month` | `Previous month` | `Tháng trước` |
| `calendar_next_month` | `Next month` | `Tháng sau` |
| `calendar_day_empty` | `Nothing airing` | `Không có lịch phát sóng` |
| `calendar_aired` | `Aired` | `Đã phát sóng` |
| `calendar_upcoming` | `Upcoming` | `Sắp phát sóng` |
| `calendar_premiere` | `Premiere` | `Công chiếu` |
| `calendar_next_airing` | `Next: %1$s` | `Tiếp theo: %1$s` |
| `cw_premiere` | `Premiere` | `Công chiếu` |
| `cw_premiere_date` | `Premieres %1$s` | `Công chiếu %1$s` |
| `cw_premiere_today` | `Premieres Today` | `Công chiếu hôm nay` |
| `cw_premiere_tomorrow` | `Premieres Tomorrow` | `Công chiếu ngày mai` |
| `settings_continue_watching_blur_calendar_title` | `Blur Unwatched in Calendar` | `Làm mờ tập chưa xem trong Lịch` |
| `settings_continue_watching_calendar_only_description` | `Poster cards do not show episode thumbnails, so this applies only to the episode calendar.` | `Thẻ áp phích không hiển thị ảnh thu nhỏ của tập phim, nên tùy chọn này chỉ áp dụng cho lịch phát sóng.` |
| `settings_continue_watching_use_episode_thumbnails_calendar_title` | `Prefer Episode Thumbnails in Calendar` | `Ưu tiên ảnh thu nhỏ của tập trong Lịch` |
| `calendar_episode_count` *(plural)* | `one`: `%1$d episode` / `other`: `%1$d episodes` | `other`: `%1$d tập` |
| `cw_premiere_in_days` *(plural)* | `one`: `Premieres in %1$d Day` / `other`: `Premieres in %1$d Days` | `other`: `Công chiếu sau %1$d ngày` |
| `settings_advanced_clear_cw_cache_subtitle` *(cập nhật)* | `Remove cached Continue Watching data, refresh watch progress and check the calendar schedules again` | `Xóa bộ nhớ đệm Tiếp tục xem, làm mới tiến độ xem và kiểm tra lại lịch phát sóng` |

---

## 🔍 5. Rà soát 13 File Auto-Merged Trọng yếu

> [!WARNING]
> **Điểm nóng #1 — `StreamAutoPlaySelector.kt` (giao điểm giữa `Next Episode Source Matching` của Fast & PR #2825 `nuvio://` của Upstream)**:
> - Sau khi auto-merge, cần kiểm tra trực tiếp `isAutoPlayable(...)` để xác nhận cả 2 điều kiện (`nuvio://` link từ Upstream lẫn helper `internal` phục vụ `NextEpisodeSourceMatcher` từ `54f70a8c6`) đều hoạt động chuẩn xác và toàn bộ `NextEpisodeAutoPlaySelectionTest` + `NextEpisodeSourceMatcherTest` pass 100%.

> [!WARNING]
> **Điểm nóng #2 — Nâng `mpv-android-lib` lên `0.2.2` & `PlayerEngine.android.kt` / `PlayerPlaybackNetworking.kt`**:
> - Xác minh biên dịch sạch cho `LibmpvPlayerSurface` (kèm hook TTS `hideVisual`, `cachedExternalTimelines`, `AudioSyncTaps`) và `ExoPlayerSurface` (kèm DRM hợp nhất `ClearKeyDrmSessionManager` + `AndroidPlayerDrmHelper` cho Live TV).

| Nhóm tệp Auto-Merged | Tệp cần kiểm tra | Nội dung kiểm định ngữ nghĩa bắt buộc |
| :--- | :--- | :--- |
| **Player & Networking** | `PlayerPlaybackNetworking.kt`, `PlayerPlatformEffects.android.kt`, `PlayerPlatformEffects.ios.kt`, `PlayerModels.kt`, `PlayerScreenRuntimeEffects.kt` | Xác nhận `IPv4FirstDns` còn nguyên vẹn song hành với `userAgentFallbackInterceptor`; `preloadNextEpisodeSources` vẫn nằm trong `LaunchedEffect` keys của `PlayerScreenRuntimeEffects.kt` cùng với nhánh `refreshTracks()` cho phụ đề addon đến muộn; `HidePlayerSystemBars()` không ảnh hưởng hộp thoại Live TV / Torrent picker. |
| **Auto-Play & Progress** | `StreamAutoPlaySelector.kt`, `WatchProgressRepository.kt` | Xác nhận `filterAutoPlayScope`, `filterAutoPlayRegex`, `isAutoPlayable`, `isPendingDebridAutoPlay` vẫn là `internal` và giữ nguyên logic cho `NextEpisodeSourceMatcher`; nhánh MX Player completion (`durationMs <= 0L`) không ảnh hưởng đồng bộ Trakt/Simkl của Fast. |
| **App Shell, Home & Settings** | `MainActivity.kt`, `AppShellComponents.kt`, `MainAppContent.kt`, `HomeScreen.kt`, `SettingsSearch.kt`, `gradle/libs.versions.toml` | Xác nhận `MainActivity.kt` khởi tạo đủ cả `CalendarStorage` lẫn `SearchSettingsStorage`, `LiveTvRepository`, `TorrServerConfigRepository`, `SubtitleTtsCoordinator`; `AppShellComponents.kt` & `MainAppContent.kt` giữ đủ tab `LiveTv`, nút cài đặt nhanh `SearchSettings`, và route `CalendarRoute`; `SettingsSearch.kt` giữ nguyên mục tìm kiếm cho `Search`, `LiveTv`, `TorrServer`, `TTS`. |

---

## 🛡️ 6. Checklist Bảo toàn 100% Tùy chỉnh Độc quyền của `NuvioMobile-Fast`

- [ ] **Next Episode Source Matching (`54f70a8c6`)**: `NextEpisodeSourceMatcher.kt`, `PlayerNextEpisodeAutoPlay.kt`, `PlayerScreenRuntimeSourceFallback.kt`, `StreamAutoPlaySelector.kt`, `NextEpisodeSourceMatcherTest`, `NextEpisodeAutoPlaySelectionTest`, `PlayerSourceFallbackTest`.
- [ ] **Search Addon Settings (`54f70a8c6`)**: `SearchSettingsRepository.kt`, `SearchSettingsStorage.*`, `SearchSettingsPage.kt`, `ContentDiscoverySettingsPage.kt`, `SearchRepository.kt`, `SearchScreen.kt`, `SearchSettingsRepositoryTest`, `SearchSettingsPreferencesTest`.
- [ ] **Live TV & DRM**: `LiveTvScreen`, `LiveTvSettingsPage`, `LiveTvRepository`, `PlayerLiveChannelsPanel`, `AndroidPlayerDrmHelper` (`drmType`/`drmKey`), `ClearKeyDrmUtil`.
- [ ] **TorrServer & P2P**: `TorrServerSettingsPage`, `TorrentFilePickerDialog`, `switchToTorrServerStream`, `switchToTorrServerEpisodeStream` (kèm `countEpisodeSwitch(isAutoPlay)`), `prepareTorrServerFilePicker`, `UsenetPlayback.release(activeSourceUrl)`, bỏ `P2pConsentDialog`, đơn vị tốc độ `Mbps`/`Kbps`/`bps`.
- [ ] **TTS Offline toàn diện**: Google Speech + Piper ONNX (`PiperModelManager.android.kt`) + Timing Sync + Phiên âm `tts_en_vi_dict.tsv` + ẩn phụ đề ExoPlayer/libmpv + 9 test suites TTS.
- [ ] **Giao diện, Cấu hình & Tài nguyên Fast**: `LastSelectedStreamStore`, `lowEndModeEnabled`, nút `+ Thêm phụ đề` trong `SubtitleModal`, Font `PhimMoi`/`Oswald`, range viền `1..10`, `com.nuvio.fast`, `RenameReleaseApksTask`, `Version.xcconfig` (`1.3.4` / `180`), `store.json`, Trakt PKCE / Simkl OAuth V2, `IPv4FirstDns`, toàn bộ **140 chuỗi tiếng Việt độc quyền**.

---

## 🗺️ 7. Chuỗi Phụ thuộc & Chia Giai đoạn Tác chiến

```mermaid
flowchart LR
    T1["TASK-01: Commit Plan, Backup & Nhánh merge"] --> T2["TASK-02: Merge & Xử lý 2 Code/Config Conflicts"]
    T2 --> T3["TASK-03: Smart XML Merge values & values-vi (+23 chuỗi, +2 plurals, -11 key thừa)"]
    T3 --> T4["TASK-04: Rà soát 13 file auto-merged & kiểm tra git diff --check"]
    T4 --> T5["TASK-05: Chạy Unit Test (~396+ suites) & Build FullDebug (mpv 0.2.2)"]
    T5 --> T6["TASK-06: Commit Merge, FF main & Báo cáo Nghiệm thu"]
```

### 🔹 Task 1 (`TASK-SYNC-261206-01`): Chuẩn bị An toàn, Backup & Nhánh Tác chiến
**Phụ trách**: `git-specialist`
- [ ] Tạo nhánh sao lưu `backup/pre-upstream-merge-20261206` tại đỉnh `main` hiện tại.
- [ ] Tạo và chuyển sang nhánh làm việc `merge/upstream-20261206`.

### 🔹 Task 2 (`TASK-SYNC-261206-02`): Thực thi Merge & Xử lý 2 File Code/Config Conflict
**Phụ trách**: `backend-specialist`
- [ ] Chạy `git merge --no-commit --no-ff nuvio-src/cmp-rewrite`.
- [ ] Giải quyết `PlayerEngine.android.kt` (2 hunks: giữ cả `Locale` & `ConcurrentHashMap`; giữ cả `startupAttemptId.incrementAndGet()` & `cachedExternalTimelines.clear()` / `inFlightExternalTimelines.clear()`).
- [ ] Giải quyết `iosApp/Configuration/Version.xcconfig`: giữ nguyên `CURRENT_PROJECT_VERSION=180` và `MARKETING_VERSION=1.3.4`.

### 🔹 Task 3 (`TASK-SYNC-261206-03`): Smart XML Merge cho `values/strings.xml` & `values-vi/strings.xml`
**Phụ trách**: `frontend-specialist`
- [ ] Giải quyết `values/strings.xml`: giữ trọn 15 keys *Search Addon Settings* của Fast cùng 16 strings + 1 plural *Calendar* và 2 strings *libmpv output* của Upstream.
- [ ] Thực thi Smart XML Merge trên `values-vi/strings.xml`: giữ trọn **140 keys độc quyền Fast**, xóa **11 keys Notification Test** đã bị gỡ, giữ 12 bản dịch mới của Upstream, cập nhật `settings_advanced_clear_cw_cache_subtitle` và bổ sung **23 strings + 2 plurals** tiếng Việt cho *Episode Calendar*.
- [ ] Kiểm định AST Python toàn bộ file XML trong `values/` và `values-vi/`: `0` duplicate keys, `0` missing keys so với `values/strings.xml`, `0` conflict markers.

### 🔹 Task 4 (`TASK-SYNC-261206-04`): Rà soát Toàn diện 13 File Auto-Merged & Kiểm tra Định dạng
**Phụ trách**: `quality-inspector`
- [ ] Rà soát toàn bộ 13 file auto-merged trọng yếu (`StreamAutoPlaySelector.kt`, `PlayerPlaybackNetworking.kt`, `PlayerScreenRuntimeEffects.kt`, `PlayerPlatformEffects.*`, `PlayerModels.kt`, `MainActivity.kt`, `AppShellComponents.kt`, `MainAppContent.kt`, `HomeScreen.kt`, `SettingsSearch.kt`, `WatchProgressRepository.kt`, `gradle/libs.versions.toml`).
- [ ] Chạy `git diff --check` và xác minh `0` conflict markers, `0` tham chiếu tới 11 key Notification Test đã xóa, và toàn bộ Checklist Mục 6 được bảo toàn 100%.

### 🔹 Task 5 (`TASK-SYNC-261206-05`): Kiểm thử Tự động Toàn diện & Biên dịch Android Full Debug
**Phụ trách**: `test-engineer`
- [ ] Chạy Unit Test toàn dự án: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` (xác minh PASS 100% toàn bộ ~396+ suites, bao gồm 2 suite mới `MpvStartupWatchdogPolicyTest` & `UserAgentFallbackTest`, các suite `Calendar`, toàn bộ suite `NextEpisode*` / `SearchSettings*` / `TTS` / `Usenet` / `ClearKey`).
- [ ] Biên dịch kiểm chứng Android Full Debug: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` (xác minh `BUILD SUCCESSFUL` với `mpv-android-lib:0.2.2`, kiểm tra APK đóng gói đủ native libs + `tts_en_vi_dict.tsv` + `silero_vad_v5_16k.bin`).

### 🔹 Task 6 (`TASK-SYNC-261206-06`): Hoàn tất Merge vào `main` & Báo cáo Nghiệm thu Chi tiết
**Phụ trách**: `orchestrator`
- [ ] Commit merge chuẩn hóa trên `merge/upstream-20261206`.
- [ ] Cập nhật `task.md` và `PLAN-merge-upstream-20261206.md` sang trạng thái hoàn tất 100%, fast-forward vào `main`.
- [ ] Xuất báo cáo nghiệm thu chi tiết (liệt kê đầy đủ commit, conflict đã sửa, vị trí thay thế bằng code mới và kết quả test/build).

---

## ⚠️ 8. Ma trận Rủi ro & Biện pháp Kiểm soát

| Rủi ro | Mức độ | Biện pháp kiểm soát |
| :--- | :---: | :--- |
| **Lệch chữ ký hoặc hành vi trong `StreamAutoPlaySelector.kt` ảnh hưởng `NextEpisodeSourceMatcher`** | **Trung bình** | Rà soát trực tiếp diff sau merge và chạy `NextEpisodeSourceMatcherTest` + `NextEpisodeAutoPlaySelectionTest` + `PlayerSourceFallbackTest`. |
| **Xung đột hoặc lỗi biên dịch khi nâng `mpv-android-lib` từ `0.2.1` ➔ `0.2.2` cùng PR #2813** | **Trung bình** | Rà soát `PlayerEngine.android.kt` và chạy đầy đủ `:composeApp:testAndroidHostTest` + `:androidApp:assembleFullDebug`. |
| **Mất 140 key tiếng Việt độc quyền hoặc trùng/thiếu key trong `values-vi/strings.xml`** | **Trung bình** | Dùng Smart XML Merge bằng Python AST, đối chiếu 1-1 với `values/strings.xml` (`0` duplicate, `0` missing, giữ trọn 140 key Fast). |
| **Ghi đè phiên bản Fast (`1.3.4` / `180`) bằng phiên bản beta upstream (`1.1.0-beta.5` / `163`)** | **Thấp** | Khóa giữ nguyên `iosApp/Configuration/Version.xcconfig` bản Fast ngay tại Task 2 và xác minh lại ở Task 4. |

---

## 🧪 9. Kế hoạch Kiểm chứng (Verification Plan)

### Kiểm thử Tự động (Automated)
1. **Kiểm định XML AST**: `values/strings.xml` & `values-vi/strings.xml` có `0` duplicate keys, `0` missing keys giữa EN và VI, `0` conflict markers.
2. **Kiểm định Unit/Robolectric Tests**: `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` đạt `0 failures, 0 errors`.
3. **Kiểm định Biên dịch APK**: `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` đạt `BUILD SUCCESSFUL`.

### Kiểm thử Thủ công Đề xuất (Manual)
1. Mở tab **Thư viện ➔ Lịch phát sóng (Calendar)** kiểm tra giao diện Tháng/Lịch trình và tiếng Việt hiển thị tự nhiên.
2. Mở **Cài đặt ➔ Khám phá nội dung ➔ Nguồn tìm kiếm** & màn hình **Tìm kiếm** kiểm tra tính năng *Search Addon Settings* còn nguyên vẹn.
3. Phát 1 tập phim đến cuối để kiểm tra *Next Episode Source Matching* + *Are You Still Watching?* + phụ đề addon + TTS Offline; kiểm tra 1 kênh **Live TV** (có DRM nếu có) và 1 nguồn **TorrServer**.
