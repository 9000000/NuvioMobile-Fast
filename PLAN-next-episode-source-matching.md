# Kế hoạch Chiến lược: Kiểm tra & Nâng cấp Tự động Phát Tập Tiếp Theo (Khóa Đúng Addon + Khớp Thông Số Link Cũ)

> **Mã kế hoạch**: `PLAN-next-episode-source-matching`  
> **Trạng thái**: ĐÃ HOÀN THÀNH (Kiểm định 100% PASS)  
> **Người lập**: Agent mon  
> **Ngày lập**: 03/12/2026  
> **Phạm vi**: Chuyển tập tiếp theo bên trong trình phát (`Player`) — `composeApp` (`commonMain` trong `features/player/`, `features/streams/`, `features/debrid/`, `features/settings/` + `commonTest`, `androidHostTest`)

---

## 🔍 1. Kết quả Kiểm tra Hiện trạng (Root-Cause Audit)

Sau khi rà soát toàn bộ luồng phát tập tiếp theo (`PlayerScreenRuntimeEffects.kt`, `PlayerScreenRuntimeSourceActions.kt`, `PlayerNextEpisodeAutoPlay.kt`, `PlayerStreamsRepository.kt`, `StreamAutoPlaySelector.kt`, `PlayerScreenRuntimeSourceFallback.kt`, `DebridStreamPresentation.kt`, `PlaybackMatchText.kt`), hệ thống hiện có **6 nguyên nhân gốc rễ** khiến tập tiếp theo có thể **chọn nhầm addon khác** hoặc **chọn link khác thông số phim**:

1. **Không truyền thông tin Addon & Link đang phát vào `launchPlayerNextEpisodeAutoPlay(...)`**:
   - Trong [`PlayerScreenRuntimeSourceActions.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt#L614-L625), lời gọi `launchPlayerNextEpisodeAutoPlay(...)` chỉ truyền duy nhất `currentStreamBingeGroup`, **không truyền** `activeProviderAddonId`, `activeProviderName`, `activeStream`, `activeStreamTitle`, `activeStreamSubtitle`, `activeSourceFilename`, `currentStreamInfoHash` hay `streamMediaInfo`.
2. **Ưu tiên `bingeGroup` không ràng buộc đúng Addon đang phát**:
   - Trong [`StreamAutoPlaySelector.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/streams/StreamAutoPlaySelector.kt#L107-L137), `bingeGroup` chỉ so khớp `stream.behaviorHints.bingeGroup == targetBingeGroup`, không kiểm tra `stream.addonId` hay `stream.addonName`. Nếu nhiều addon cùng dùng chung chuỗi `bingeGroup` (hoặc một addon trả 1080p và 4K chung `bingeGroup`), hệ thống chốt đại ứng viên đầu tiên.
3. **Khi addon không trả về `bingeGroup`, chế độ `MANUAL` rơi về `FIRST_STREAM` trên toàn bộ nguồn**:
   - Trong [`PlayerNextEpisodeAutoPlay.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerNextEpisodeAutoPlay.kt#L113-L155), khi bật *"Tự động phát tập tiếp theo"* ở chế độ `MANUAL`, nó đặt `effectiveMode = FIRST_STREAM`, `effectiveSource = ALL_SOURCES`, `effectiveSelectedAddons = emptySet()`. Nếu link hiện tại không có `bingeGroup` (rất phổ biến ở nhiều addon Việt/HTTP/plugin), sang tập tiếp theo máy sẽ **lấy link đầu tiên của bất kỳ addon nào** mà không giữ addon hay chất lượng cũ.
4. **Chưa hề sử dụng bộ phân tích thông số phim & `FilenameEpisodeMatcher` trong Player**:
   - Dù codebase đã có sẵn [`DebridStreamMetadata`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/debrid/DebridStreamPresentation.kt#L160-L530) (phân tích độ phân giải, nguồn WEB-DL/BluRay/Remux, HDR/Dolby Vision/10bit, codec HEVC/AVC/AV1, audio Atmos/TrueHD/DTS/AAC, số kênh 5.1/7.1, ngôn ngữ, release group, dung lượng), [`FilenameEpisodeMatcher`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/streams/FilenameEpisodeMatcher.kt#L8-L98), và [`playbackMatchText`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlaybackMatchText.kt#L3-L13), nhưng `PlayerNextEpisodeAutoPlay.kt` **chưa tận dụng** bất kỳ bộ thông số nào trong số này.
5. **Race Condition khi các addon tải bất đồng bộ (đặc biệt khi timeout = `0s` / `Instant` hoặc nhiều addon cùng chạy)**:
   - Tại [`PlayerNextEpisodeAutoPlay.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerNextEpisodeAutoPlay.kt#L243-L321), nếu một addon khác phản hồi trước trong khi addon đang phát vẫn `isLoading = true` (hoặc khi `timeoutSeconds <= 0` đặt `timeoutElapsed = true` ngay lập tức), vòng `collectLatest` có thể chốt luôn addon trả về sớm thay vì chờ addon đang phát trả danh sách stream xong.
6. **Fallback khi giải mã hoặc lỗi khởi phát không giữ addon & thông số cũ**:
   - Trong [`PlayerNextEpisodeAutoPlay.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerNextEpisodeAutoPlay.kt#L342-L350) và [`PlayerScreenRuntimeSourceFallback.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceFallback.kt#L204-L232), `nextSourceFallbackCandidate(...)` gọi `evaluateAutoPlayStream(...)` hoàn toàn không biết addon đang phát và thông số của link cũ, dễ nhảy sang addon/chất lượng ngẫu nhiên.

---

## 🎯 2. Mục tiêu & Nguyên tắc Thiết kế (Đã thống nhất)

1. **Phạm vi áp dụng**: Chỉ áp dụng khi chuyển tập tiếp theo **bên trong trình phát (Player)** — bao gồm cả **tự động phát khi đến cuối tập** (`automatic = true`), **bấm nút Tập tiếp theo** (`playNextEpisode()`), và **fallback nguồn tiếp theo** nếu nguồn vừa chọn bị lỗi. Không làm thay đổi luồng mở từ Chi tiết / Tiếp tục xem (`StreamsRepository.kt`).
2. **Khóa đúng Addon đang phát trước (Strict Priority + Wait Target Addon)**:
   - Nhận diện addon đang phát bằng `activeProviderAddonId` (instance URL chính xác, ví dụ `"addon:id:manifestUrl"`, `"plugin:..."`, `"usenet"`, `"server:..."`), fallback theo `activeProviderName`.
   - Trong thời gian chờ timeout, **chờ riêng `AddonStreamGroup` của addon đang phát tải xong** (gồm cả hoàn tất kiểm tra Debrid cache nếu có) trước khi cân nhắc bất kỳ addon nào khác.
3. **Trong cùng Addon đang phát ➔ Chấm điểm tương đồng & chọn link giống thông số cũ nhất**:
   - So khớp đa chiều: `bingeGroup` + `FilenameEpisodeMatcher` + `infoHash` (pack) + `sourceName` (server con) + mẫu tên/mô tả bỏ số tập + thông số kỹ thuật (`resolution`, `quality`, `DV/HDR/10bit`, `codec`, `audio/channels`, `languages + Vietsub/Thuyết minh/Lồng tiếng`, `releaseGroup`, `badges`, `size` gần nhất).
   - Tự động chọn link đạt điểm cao nhất trong addon đang phát; nếu link #1 resolve thất bại, thử tiếp link #2, #3... tốt nhất tiếp theo **trong chính addon đó** trước khi ra ngoài.
4. **Hành vi khi Addon đang phát hoàn toàn KHÔNG có link (hoặc lỗi / resolve thất bại hết)**:
   - **Nếu bật Dự phòng**: Tự động chuyển sang **addon khác có link đạt điểm thông số giống link cũ nhất** (tôn trọng scope/regex nếu người dùng đang đặt chế độ đó, và vẫn ưu tiên giữ đúng chất lượng/ngôn ngữ/codec như link cũ thay vì lấy đại `FIRST_STREAM`).
   - **Nếu tắt Dự phòng**: Mở bảng chọn nguồn tập tiếp theo (`onManualSelectionRequired`) để người dùng tự chọn.

> [!IMPORTANT]
> **Ràng buộc hiển thị Cài đặt Dự phòng (`PlaybackUpNextSettings.kt`)**:
> Hiện tại công tắc *"Dự phòng khi..."* (`streamAutoPlayNextEpisodeFallbackEnabled`) chỉ hiện trong UI khi `streamAutoPlayMode == MANUAL`. Để phù hợp với cơ chế mới cho mọi chế độ (*MANUAL / FIRST_STREAM / REGEX_MATCH*), kế hoạch sẽ hiển thị công tắc Dự phòng này bất cứ khi nào *"Tự động phát tập tiếp theo"* đang bật (cùng mô tả EN/VI chính xác).

```mermaid
flowchart TD
    A["Chuyển tập tiếp theo trong Player<br/>(Tự động hết tập hoặc bấm Next Episode)"] --> B["Tạo NextEpisodeSourceReference<br/>(addonId/Name + Thông số link cũ + PlayerMediaInfo)"]
    B --> C{"Đang có nhóm của<br/>Addon đang phát và đang tải?"}
    C -- "Đúng (chưa hết timeout)" --> D["Chờ riêng Addon đang phát tải xong<br/>(bao gồm check Debrid cache)"]
    D --> C
    C -- "Addon mục tiêu đã tải xong<br/>hoặc không tồn tại / hết timeout" --> E{"Addon đang phát có<br/>link khả dụng?"}
    E -- "Có >= 1 link" --> F["Xếp hạng ứng viên trong Addon đó<br/>bằng StreamSimilarityMatcher (giống nhất -> nhì...)"]
    F --> G["Thử resolve từng link tốt nhất<br/>của đúng Addon đó"]
    G -- "Thành công" --> H["Phát tập tiếp theo (3s countdown / switchToEpisodeStream)"]
    G -- "Thất bại hết" --> I{"Có bật Dự phòng<br/>chuyển addon khác?"}
    E -- "Không có / Lỗi" --> I
    I -- "Bật Dự phòng" --> J["Chấm điểm tương đồng trên các Addon khác<br/>Chọn link giống thông số cũ nhất để resolve & phát"]
    J -- "Thành công" --> H
    J -- "Không có / Thất bại" --> K["Mở bảng chọn nguồn (Manual Picker)"]
    I -- "Tắt Dự phòng" --> K
```

---

## 📋 3. Đặc tả Kỹ thuật Từng Thành phần

### 3.1. Hồ sơ Tham chiếu & Bộ Chấm điểm Tương đồng (`NextEpisodeSourceMatcher.kt` — `features/streams/`)
Tái sử dụng trực tiếp [`DebridStreamMetadata`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/debrid/DebridStreamPresentation.kt#L160) (mở quyền `internal` cho `DebridStreamMetadata` / `DebridStreamFacts` trong `composeApp` nếu cần, tránh sao chép lại regex độ phân giải, HDR, codec, audio, release group) và [`FilenameEpisodeMatcher`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/streams/FilenameEpisodeMatcher.kt#L8).

1. **Dữ liệu đầu vào `NextEpisodeSourceReference`**:
   - Thu thập từ `PlayerScreenRuntime`:
     - `addonId: String?` (`activeProviderAddonId`), `addonName: String` (`activeProviderName`)
     - `stream: StreamItem?` (`activeStream`)
     - Fallback metadata khi `activeStream == null` (như nguồn từ Downloads): `streamTitle`, `streamSubtitle`, `sourceFilename`, `bingeGroup`, `infoHash`
     - `currentSeason: Int?`, `currentEpisode: Int`, `nextSeason: Int?`, `nextEpisode: Int`
     - `mediaInfo: PlayerMediaInfo` (`streamMediaInfo`) — chỉ dùng để lấp các thông số còn `UNKNOWN` (độ phân giải, codec video, HDR/DV, audio codec/channels) nếu link gốc có nhãn quá ngắn (VD chỉ ghi `"Server VIP"`).
2. **Dữ liệu trích xuất `StreamSpecFingerprint`** cho cả link cũ lẫn từng ứng viên tập mới:
   - `bingeGroup`, `filename`, `p2pInfoHash`, `sourceName`, `debridService`, `streamType`
   - `normalizedTitleTemplate` & `normalizedSubtitleTemplate`: loại bỏ số tập (`SxxEyy`, `1x02`, `Tập 2`, `Ep 02`, `Episode 2`...) và khoảng trắng dư để nhận diện đúng cùng một định dạng link/server.
   - `facts: DebridStreamFacts` (Resolution, Quality, VisualTags DV/HDR10+/HDR/10bit, AudioTags Atmos/TrueHD/DTS-HD MA/EAC3/AAC, AudioChannels 7.1/5.1/2.0, Encode HEVC/AVC/AV1, Languages, ReleaseGroup, Size).
   - `vietnameseTags: Set<StreamVariantTag>`: chuẩn hóa các từ khóa phổ biến ở addon Việt & anime (`VIETSUB`, `THUYET_MINH`, `LONG_TIENG`, `ENGSUB`, `DUAL_AUDIO`, `MULTISUB`, `RAW`) không dấu/có dấu để không bao giờ lẫn bản *Vietsub* sang *Thuyết minh* hay ngược lại.
   - `badgeNames: Set<String>`: tập badge names (lowercase) trên `StreamItem.badges`.
   - `expectedNextFilename: String?`: tính sẵn từ `FilenameEpisodeMatcher.buildNextFilename(...)`.
3. **Thang chấm điểm Tương đồng (Deterministic Scoring)**:
   - **Tín hiệu định danh tập/nhóm**:
     - Trùng `bingeGroup` (khác rỗng): `+1000`
     - Khớp `expectedNextFilename` (`FilenameEpisodeMatcher.matches`): `+600`
     - Trùng `p2pInfoHash` (torrent pack mùa phim): `+450`
     - Trùng `sourceName` (server nội bộ của addon/plugin): `+350`
     - Trùng `normalizedTitleTemplate`: `+300`; trùng/tương đồng cao `normalizedSubtitleTemplate`: tối đa `+180`
   - **Thông số kỹ thuật & Ngôn ngữ**:
     - **Độ phân giải (`resolution`)**: khớp exact `+260`; lệch 1 bậc `−60`, lệch nhiều bậc `−180` (chống nhảy từ 1080p xuống 360p hoặc lên 4K REMUX gây lag).
     - **Ngôn ngữ & bản dịch (`vietnameseTags` + `facts.languages`)**: trùng toàn phần `+220`, giao nhau `+120`, xung đột rõ ràng (VD `VIETSUB` vs `THUYET_MINH` hoặc `EN` vs `VI`) `−220`.
     - **Chuẩn nguồn (`quality` Remux/BluRay/WEB-DL/WEBRip...)**: khớp `+140`, xung đột khác hẳn `−80`.
     - **HDR / Dolby Vision (`visualTags`)**: khớp DV/HDR/SDR `+130`, xung đột (VD cũ SDR mà mới DV-only hoặc ngược lại) `−90`.
     - **Video Codec (`encode` HEVC/AVC/AV1)**: khớp `+110`, xung đột `−60`.
     - **Audio & Kênh (`audioTags`, `audioChannels`)**: khớp audio codec `+80`, khớp số kênh `+50`.
     - **Release Group / Badges / Debrid Service / Indexer**: trùng `releaseGroup` `+90`, trùng `debridService` `+40`, giao nhau `badgeNames` tối đa `+60`.
     - **Kích thước tương đương (`size`)**: tie-breaker `+0..30` dựa trên tỷ lệ chênh lệch kích thước giữa tập cũ và tập mới.
   - **Tiêu chí Tie-Break**: điểm tổng giảm dần ➔ thứ tự xuất hiện ban đầu trong danh sách của addon đó.
   - **Tích hợp `REGEX_MATCH` (nếu user bật chế độ Regex)**:
     - Trong addon đang phát: ưu tiên ứng viên **khớp Regex + điểm thông số cao nhất** trước; nếu addon đang phát không có link nào khớp Regex, vẫn ưu tiên link có điểm thông số cao nhất trong addon đó hoặc cho phép theo chính sách rõ ràng (ghi rõ trong implement: với yêu cầu khóa đúng addon, link trong addon đang phát được ưu tiên chọn theo điểm thông số; khi fallback sang addon khác mới siết theo `REGEX_MATCH` + `source`/`selectedAddons`/`selectedPlugins`).

### 3.2. Cập nhật Điều phối Tìm kiếm & Chờ Addon Mục tiêu (`PlayerNextEpisodeAutoPlay.kt`)
1. **Mở rộng chữ ký `launchPlayerNextEpisodeAutoPlay(...)`**:
   - Thay `currentStreamBingeGroup: String?` bằng tham số `sourceReference: NextEpisodeSourceReference` (xây dựng từ `PlayerScreenRuntime`).
2. **Tách rõ 2 pha trong `collectLatest` + Timeout**:
   - Helper `AddonStreamGroup.matchesReferenceAddon(ref)` kiểm tra `addonId == ref.addonId` (nếu non-blank) hoặc `addonName.equals(ref.addonName, ignoreCase = true)`.
   - Helper `StreamItem.isPendingDebridInGroup(debridEnabled, activeResolverProviderId)` để không kết luận addon đang phát "hết link" khi các stream torrent trong chính group đó vẫn đang `CHECKING` cache!
   - **Khi `targetGroup` tồn tại trong `state.groups`**:
     - Nếu `targetGroup.isLoading || targetGroupHasPendingDebrid`:
       - **Chưa hết timeout**: tiếp tục chờ `targetGroup` (KHÔNG cho addon khác chen ngang, kể cả khi `timeoutSeconds == 0` — với `timeoutSeconds == 0` chỉ đặt một ngưỡng chờ hợp lý tối đa cho riêng addon mục tiêu trước fallback, thay vì chốt addon khác ở emission đầu tiên!).
       - Wait — xử lý rõ case `timeoutSeconds == 0` (*"Tức thì"*): với *Tập tiếp theo*, *"Tức thì"* nghĩa là **chốt ngay khi addon mục tiêu vừa trả về xong** (không đợi các addon khác), chứ không phải chưa nhận response của addon mục tiêu mà đã nhảy sang addon khác! Nếu addon mục tiêu mất kết nối / quá chậm, dùng timeout an toàn ngắn hoặc `NEXT_EPISODE_HARD_TIMEOUT_MS` để fallback.
     - Ngay khi `targetGroup` tải xong (`!targetGroup.isLoading && !targetGroupHasPendingDebrid`):
       - Thu thập các ứng viên `isAutoPlayable` trong `targetGroup.streams`, sắp xếp bằng `NextEpisodeSourceMatcher.rankSameAddonCandidates(...)`.
       - Nếu có ứng viên: chốt danh sách ứng viên cùng addon ngay lập tức (không đợi addon khác)!
   - **Khi `targetGroup` không có / lỗi / rỗng / đã resolve thất bại hết**:
     - Kiểm tra `allowCrossAddonFallback` (cài đặt *"Dự phòng"*):
       - Nếu **Bật**: chờ tất cả nhóm hợp lệ (hoặc hết timeout), lấy ứng viên `isAutoPlayable` từ các addon khác (áp dụng `source`, `selectedAddons`, `selectedPlugins`, `regex` nếu ở mode AUTO), xếp hạng theo **điểm tương đồng với `sourceReference`** (`rankFallbackCandidates(...)`) để chọn addon khác có thông số giống link cũ nhất!
       - Nếu **Tắt**: gọi `onManualSelectionRequired(nextVideo)`.
3. **Thứ tự danh sách ứng viên cho `resolveWithSourceFallback`**:
   - Xây dựng hàng đợi ứng viên có thứ tự sẵn: `[tất cả ứng viên cùng addon xếp theo điểm giảm dần] + (nếu bật Dự phòng: [tất cả ứng viên addon khác xếp theo điểm giảm dần])`.
   - Khi ứng viên #1 của addon đang phát bị lỗi debrid (hết hạn / not cached), `resolveWithSourceFallback` tự động thử link #2, #3 tốt nhất kế tiếp **trong chính addon đó** trước khi mới nhảy sang link giống thông số nhất của addon khác!

### 3.3. Nối đầy đủ Context trong `PlayerScreenRuntime` & Fallback Lỗi Đầu phát
1. [`PlayerScreenRuntimeState.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeState.kt):
   - Lưu `var activeNextEpisodeReference: NextEpisodeSourceReference? by mutableStateOf(null)` (chụp lại từ nguồn trước khi chuyển tập để fallback đầu phát dùng nếu tập mới lỗi trước `initialLoadCompleted`).
2. [`PlayerScreenRuntimeSourceActions.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceActions.kt):
   - Trong `playNextEpisode(automatic)`: tạo `NextEpisodeSourceReference` từ trạng thái hiện tại của `PlayerScreenRuntime` (`activeProviderAddonId`, `activeProviderName`, `activeStream`, `activeStreamTitle`, `activeStreamSubtitle`, `activeSourceFilename`, `currentStreamBingeGroup`, `currentStreamInfoHash`, `activeSeasonNumber`, `activeEpisodeNumber`, `nextVideo.season`, `nextVideo.episode`, `streamMediaInfo`) và truyền vào `launchPlayerNextEpisodeAutoPlay(...)`.
   - Khi `switchToEpisodeStream(...)` được gọi cho tập mới, giữ `activeNextEpisodeReference` (cho pha startup fallback của tập mới) và chỉ reset khi người dùng tự đổi nguồn khác hoặc `initialLoadCompleted = true`.
3. [`PlayerScreenRuntimeSourceFallback.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/PlayerScreenRuntimeSourceFallback.kt):
   - Cập nhật `nextSourceFallbackCandidate(...)` nhận thêm tham số tùy chọn `reference: NextEpisodeSourceReference? = null`: khi khác `null`, xếp hạng ứng viên bằng `NextEpisodeSourceMatcher` (đúng addon & thông số giống nhất trước -> rồi mới addon khác giống thông số nhất) thay vì chỉ chọn mù theo `StreamAutoPlaySelector`.

### 3.4. Giao diện Cài đặt & Chuỗi Ngôn ngữ (`PlaybackUpNextSettings.kt`)
- Trong [`PlaybackUpNextSettings.kt`](file:///f:/MyGithub/NuvioMobile-Fast/composeApp/src/commonMain/kotlin/com/nuvio/app/features/settings/PlaybackUpNextSettings.kt#L56-L66):
  - Hiển thị công tắc *"Dự phòng khi không tìm thấy nguồn tương tự"* (`streamAutoPlayNextEpisodeFallbackEnabled`) ở **cả 3 chế độ** (`MANUAL`, `FIRST_STREAM`, `REGEX_MATCH`) khi bật `streamAutoPlayNextEpisodeEnabled` (và cả khi ở chế độ `MANUAL` + `streamAutoPlayPreferBingeGroup`).
  - Cập nhật chuỗi EN/VI trong `values/strings.xml` & `values-vi/strings.xml` để người dùng hiểu rõ: ưu tiên đúng addon đang phát & thông số tương đồng; bật Dự phòng sẽ chuyển sang addon khác giống thông số nhất nếu addon cũ không có, tắt sẽ mở trình chọn nguồn.

> [!WARNING]
> **Các rủi ro & điểm cần kiểm soát kỹ**:
> 1. **Hai bản cài đặt (instance) của cùng 1 addon** (ví dụ 2 link Torrentio hoặc 2 link AIOStreams khác cấu hình): phải đối chiếu chính xác theo `addonId` (`"addon:$manifestId:$manifestUrl"`), chỉ fallback theo `addonName` khi `addonId` bị rỗng.
> 2. **Plugin gộp theo Repository (`groupStreamsByRepository = true`)**: nhiều scraper dùng chung `addonId = "plugin-repo:..."` và `group.isLoading` chỉ thành `false` khi tất cả scraper trong repo xong (`pluginRemainingByAddonId == 0`). Việc phân biệt bằng `sourceName` + `normalizedTitleTemplate` giúp chọn đúng scraper/server bên trong repo đó.
> 3. **Addon trả stream P2P / TorrServer / Usenet / Media Server**: không được để `DirectDebridPlaybackResolver.resolveToPlayableStream` đánh dấu nhầm là `Failed`; cần giữ nguyên hành vi passthrough của `resolveToPlayableStream` và để `switchToEpisodeStream` chuẩn bị phát P2P/Usenet/Server như hiện tại.
> 4. **Độ trễ khi người dùng đặt Timeout `0s` (Tức thì)**: cần tránh chờ treo vô hạn nếu addon đang phát chết kết nối; chỉ đợi `targetGroup` đến khi `targetGroup.isLoading == false` hoặc quá giới hạn chờ hợp lý cho mục tiêu trước khi fallback.

---

## 🗺️ 4. Chia Giai đoạn & Phân công Tác vụ

```mermaid
flowchart LR
    T1["TASK-01: StreamSimilarityMatcher &<br/>NextEpisodeSourceReference"] --> T2["TASK-02: PlayerNextEpisodeAutoPlay<br/>(Chờ đúng Addon + 2 pha + Fallback)"]
    T2 --> T3["TASK-03: Kết nối PlayerScreenRuntime<br/>& SourceFallback"]
    T3 --> T4["TASK-04: Cập nhật UI Cài đặt Up Next<br/>& Chuỗi EN/VI"]
    T4 --> T5["TASK-05: Unit Test & Kiểm định Build"]
```

### 🔹 Task 1 (`TASK-NEXTEP-01`): Bộ Trích xuất Thông số & Chấm điểm Tương đồng (ĐÃ XONG)
**Phụ trách**: `backend-specialist`
- `DebridStreamMetadata` đã là `internal`, nên giữ nguyên trong `DebridStreamPresentation.kt` và chuẩn hóa các helper `internal` (`filterAutoPlayScope`, `filterAutoPlayRegex`, `isAutoPlayable`, `isPendingDebridAutoPlay`) trong `StreamAutoPlaySelector.kt` để tái sử dụng, không nhân đôi logic.
- Tạo `NextEpisodeSourceMatcher.kt` (`features/player/`): `StreamVariantTag`, `NextEpisodeSourceReference`, `StreamSpecFingerprint`, `NextEpisodeSourceMatcher` (`matchesReferenceAddon`, `rankSameAddonCandidates`, `rankFallbackCandidates`, `scoreSimilarity`, `referenceFingerprint`, `fingerprintOf`), tái sử dụng `DebridStreamMetadata.facts`, `FilenameEpisodeMatcher`, `playbackMatchText` (`PlayerMediaInfo` fallback), server `sourceName`, template tên link, badge, dung lượng và tag tiếng Việt (`VIETSUB`, `THUYET_MINH`, `LONG_TIENG`, `ENGSUB`, `DUAL_AUDIO`, `MULTI_SUB`, `RAW`).

### 🔹 Task 2 (`TASK-NEXTEP-02`): Nâng cấp Bộ chọn Nguồn trong `PlayerNextEpisodeAutoPlay.kt` (ĐÃ XONG)
**Phụ trách**: `backend-specialist`
- Sửa `launchPlayerNextEpisodeAutoPlay(...)` nhận `sourceReference: NextEpisodeSourceReference`; tách logic thuần sang `NextEpisodeSelectionDecision` (`Waiting`, `Selected`, `Unavailable`) và `evaluateNextEpisodeAutoPlay(...)`.
- Dùng `combine(PlayerStreamsRepository.episodeStreamsState, timeoutState)` chờ riêng `AddonStreamGroup` của addon đang phát (`!targetStillLoading && !targetHasPendingDebrid`, kể cả ở `timeoutSeconds <= 0` với `INSTANT_TARGET_ADDON_WAIT_MS = 4_000L`) trước khi cho phép fallback sang addon khác.
- Tạo hàng đợi ứng viên ưu tiên hết các link giống nhất trong đúng addon đang phát ➔ chỉ chuyển sang danh sách link giống nhất của addon khác khi bật Dự phòng (`allowCrossAddonFallback`); nếu tắt Dự phòng thì mở trình chọn nguồn (`onManualSelectionRequired`).

### 🔹 Task 3 (`TASK-NEXTEP-03`): Nối `PlayerScreenRuntime` & `SourceFallback` (ĐÃ XONG)
**Phụ trách**: `backend-specialist`
- Cập nhật `PlayerScreenRuntimeState.kt` (`activeNextEpisodeReference`), `PlayerScreenRuntimeSourceActions.kt` (`playNextEpisode`, xóa reference khi người dùng chọn tay / chọn tập / file tải về / TorrServer), và `PlayerScreenRuntimeSourceFallback.kt` (`tryFallbackToNextSourceAfterError`, `nextSourceFallbackCandidate`) để giữ trọn `NextEpisodeSourceReference` xuyên suốt quá trình chuyển tập và fallback khi lỗi đầu phát.

### 🔹 Task 4 (`TASK-NEXTEP-04`): Cài đặt UI & Chuỗi Ngôn ngữ EN/VI (ĐÃ XONG)
**Phụ trách**: `frontend-specialist`
- Cập nhật `PlaybackUpNextSettings.kt` hiển thị công tắc Dự phòng (`streamAutoPlayNextEpisodeFallbackEnabled`) nhất quán bất cứ khi nào bật `streamAutoPlayNextEpisodeEnabled` (ở cả `MANUAL`, `FIRST_STREAM`, `REGEX_MATCH`).
- Cập nhật `values/strings.xml` (`2707` keys) & `values-vi/strings.xml` (`3426` keys) — `0` duplicate keys.

### 🔹 Task 5 (`TASK-NEXTEP-05`): Viết Unit Test Toàn diện & Kiểm định Build (ĐÃ XONG)
**Phụ trách**: `test-engineer` / `quality-inspector`
- Tạo `NextEpisodeSourceMatcherTest.kt` (`7/7` PASS) và `NextEpisodeAutoPlaySelectionTest.kt` (`5/5` PASS), bổ sung test cho `PlayerSourceFallbackTest.kt` (`13/13` PASS).
- Chạy `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain` ➔ `BUILD SUCCESSFUL in 3m 40s` (`394 suites`, `2865 tests`, `0 failures`, `0 errors`, `1 skipped`).
- Chạy `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain` ➔ `BUILD SUCCESSFUL in 6m 45s` (`66 actionable tasks: 10 executed, 56 up-to-date`).

---

## 🧪 5. Kế hoạch Kiểm chứng Sau Triển khai

1. **Tự động (Unit & Integration Tests)**:
   - `.\gradlew.bat :composeApp:testAndroidHostTest "-Pnuvio.android.distribution=full" --console=plain`
   - `.\gradlew.bat :androidApp:assembleFullDebug "-Pnuvio.android.distribution=full" --console=plain`
2. **Thủ công trên thiết bị**:
   1. Xem tập 1 từ **Addon A** (ví dụ link `1080p HEVC Vietsub` hoặc `Server VIP`) trong khi **Addon B** có sẵn link `4K` hoặc `720p Thuyết minh`. Bấm **Tập tiếp theo** hoặc để tự chuyển cuối tập ➔ xác minh tập 2 mở đúng **Addon A** và đúng bản `1080p HEVC Vietsub` / `Server VIP`.
   2. Kiểm tra trường hợp **Addon A** không có tập 2:
      - Khi **bật Dự phòng**: tập 2 chuyển sang addon khác nhưng vẫn giữ đúng bản `1080p Vietsub` giống tập 1 nhất.
      - Khi **tắt Dự phòng**: tự động bật bảng chọn nguồn để chọn thủ công.
