# Privacy Policy — NuvioMobile-Fast

**Last updated:** December 6, 2026

NuvioMobile-Fast is an open-source, unofficial fork of [NuvioMobile](https://github.com/NuvioMedia/NuvioMobile). This Privacy Policy explains how NuvioMobile-Fast handles your data, including data accessed through the Trakt API.

## 1. Data We Access and Store

### Trakt Integration (Optional)
If you choose to connect your Trakt account:
- **Authentication Tokens:** OAuth access and refresh tokens are stored **locally on your device** (using platform-native app storage) solely to keep your Trakt session active.
- **Synced Media Data:** The app reads and writes your Trakt watched history, playback progress (scrobbling), watchlist, custom lists, ratings, and comments directly between your device and Trakt's official API (`api.trakt.tv`).
- **No Intermediary Servers:** NuvioMobile-Fast does **not** transmit, proxy, log, or store your Trakt credentials, tokens, or viewing history on any developer-operated server.

### Local App Data
- App preferences, profile settings, and cached metadata are stored locally on your device.
- Optional crash diagnostics (if enabled in a build) only collect technical stack traces and device metadata to diagnose stability issues and never include your Trakt tokens.

## 2. How We Use Your Data

Your Trakt data is used strictly to provide in-app features you initiate, such as:
- Displaying your Trakt watchlist, lists, and watched status.
- Syncing playback progress and scrobbling video playback.
- Submitting ratings or viewing/posting comments on movies and TV shows.

We do **not** sell, rent, or share your data with third parties for advertising or analytics profiling.

## 3. Revoking Access and Deleting Data

You can disconnect your Trakt account at any time from **Settings → Trakt → Disconnect**, which revokes the token with Trakt and removes the stored credentials from your device. You may also revoke access anytime from your [Trakt Connected Apps](https://trakt.tv/oauth/authorized_applications) settings.

## 4. Third-Party Services

NuvioMobile-Fast uses Trakt but is not endorsed or certified by Trakt. Your use of Trakt is also governed by [Trakt's Privacy Policy](https://trakt.tv/privacy) and [Terms of Use](https://trakt.tv/terms).

## 5. Contact

For privacy questions or requests, please open an issue on the [NuvioMobile-Fast GitHub repository](https://github.com/9000000/NuvioMobile-Fast/issues).
