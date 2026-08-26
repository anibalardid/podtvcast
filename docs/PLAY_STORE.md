# Play Store — Publishing PodTV

This guide covers the full process of publishing PodTV on Google Play, from creating the developer account to the first production release. It assumes the app is already building and signed locally (see `README.md`).

Last checked against official Google documentation on 2026-08-20:

- Play preview assets: https://support.google.com/googleplay/android-developer/answer/9866151
- Play App Signing: https://support.google.com/googleplay/android-developer/answer/9842756
- App signing from Android Studio / Gradle: https://developer.android.com/studio/publish/app-signing
- Testing requirements for new personal accounts: https://support.google.com/googleplay/android-developer/answer/14151465
- Data safety: https://support.google.com/googleplay/android-developer/answer/10787469
- Closed, open, and internal testing: https://support.google.com/googleplay/android-developer/answer/9845334
- Dedicated form-factor tracks: https://support.google.com/googleplay/android-developer/answer/13295490
- App categories and tags: https://support.google.com/googleplay/android-developer/answer/9859673
- Device catalog: https://support.google.com/googleplay/android-developer/answer/7353455
- Foreground-service declarations: https://support.google.com/googleplay/android-developer/answer/13392821
- News and magazine requirements: https://support.google.com/googleplay/android-developer/answer/10523915

Project submission materials:

- Privacy policy: publish the final policy at a public HTTPS URL before submitting.
- Store assets and screenshot sets: [docs/assets/](assets/).

## Quick path — Android TV only

Use this path for the current PodTV setup. Do not create or publish a
phone/tablet release.

1. Create the app with package `com.podtvcast.app`.
2. Complete the **App content** declarations below.
3. Set the Play Store category to **Music & Audio**.
4. Add the **Android TV** form factor and its store listing.
5. Enable the dedicated Android TV release track.
6. Create a closed-testing release with `app-tvRelease.aab`.
7. Select countries/regions and configure a tester list or Google Group.
8. Publish the release and share its opt-in link.
9. Keep at least 12 testers opted in continuously for 14 days if the account
   is a new personal developer account.
10. Request production access from the dashboard, then create the production
    release in the Android TV track.

The Phone/tablet section remains visible in Play Console. It does not need an
active release for a TV-only app.

---

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Google Play Console — Developer Account](#google-play-console--developer-account)
3. [Create the App in Play Console](#create-the-app-in-play-console)
4. [App Signing — Local Keystore vs Play App Signing](#app-signing--local-keystore-vs-play-app-signing)
5. [Build the App Bundle (AAB)](#build-the-app-bundle-aab)
6. [Store Listing](#store-listing)
7. [Upload & Release](#upload--release)
8. [Internal / Closed / Open Testing](#internal--closed--open-testing)
9. [Production Release](#production-release)
10. [Updating the App](#updating-the-app)
11. [Troubleshooting](#troubleshooting)

---

## Prerequisites

Before starting, make sure you have:

- A **Google Account** (Gmail or Google Workspace).
- A **one-time registration fee** of **USD 25** (credit/debit card).
- The **signed release APK/AAB** built and tested on a real Android TV device.
- The **keystore** used to sign the release build, kept outside the repo.
- Release signing credentials provided through `PODTV_KEYSTORE`, `PODTV_STORE_PASS`, and `PODTV_KEY_PASS` for real Play uploads.
- **Graphic assets** for the store listing (see [Store Listing](#store-listing) section for sizes).

### App Identifiers

| Property | Value |
|---|---|
| Application ID | `com.podtvcast.app` |
| App name | PodTV |
| Current version | `1.0.12` (`release` versionCode `16`, `tvRelease` versionCode `17`) |
| Target platform | Android TV / Google TV |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 37 |

---

## Google Play Console — Developer Account

### 1. Sign Up

1. Go to [play.google.com/console](https://play.google.com/console).
2. Sign in with your Google Account.
3. Accept the **Developer Distribution Agreement**.
4. Pay the **USD 25** one-time registration fee.
5. Fill in your developer profile (name, email, phone).

> **Note:** Google may require identity verification (government ID) and a physical address. This can take 24–48 hours.

### 2. Complete Account Setup

Once verified, go to **Account details** and fill in:

- **Developer name**: the public name shown on the store (e.g. "PodTV" or your company name).
- **Developer email**: shown publicly on the store listing.
- **Developer website**: optional but recommended.
- **Privacy policy URL**: strongly recommended and commonly required depending on the declarations you make in Play Console.

> PodTV uses the internet for podcast discovery and RSS feeds. Even if the app does not collect personal data, prepare a privacy policy URL so the store listing, Data safety, and app access declarations are consistent.

---

## Create the App in Play Console

1. In Play Console, click **Create app**.
2. Set:
   - **App name**: `PodTV`
   - **Default language**: English (United States) — you can add more languages later.
   - **App or game**: App
   - **Free or paid**: Free
3. Accept the declarations (content guidelines, export laws).
4. Click **Create app**.

You will land on the **Dashboard** of your new app. From here, you need to complete the tasks under **Set up your app** before you can publish.

---

## App Signing — Local Keystore vs Play App Signing

### How PodTV Is Signed Today

The release build is signed with a local keystore:

```
~/.android/podtv-release.keystore
```

The Gradle signing config reads `PODTV_KEYSTORE`, `PODTV_STORE_PASS`, and `PODTV_KEY_PASS`. Release builds should provide these through environment variables, a local untracked `.env` file, or CI secrets; the repo does not contain fallback signing passwords.

### Play App Signing (Required for AAB on Google Play)

When releasing with Android App Bundles on Google Play, you sign the bundle with an **upload key** before uploading it, and **Play App Signing** signs the APKs delivered to users. For new Play apps, Play App Signing is the normal path and is configured during the first release flow. With Play App Signing:

- You keep an **upload key** to sign the AAB before uploading it.
- Google stores the **app signing key** and signs the generated APKs delivered to users.
- If you lose or compromise your upload key, you can request an upload key reset.
- Android App Bundle delivery and Play delivery enhancements work through Google-signed generated APKs.

#### Option A: New App, Let Google Generate the App Signing Key (Recommended)

For a new app with no public installs:

1. Keep using a local **upload key** to sign the AAB you upload.
2. In the first release flow, let Google generate and protect the app signing key.
3. Store the local upload keystore securely. You will use it for every future upload.
4. If the upload key is ever lost, request an upload key reset in Play Console.

This is the simplest and safest path for PodTV unless you need to use the same app signing key outside Google Play.

#### Option B: Provide an Existing App Signing Key

Since PodTV already has a release keystore, you can enroll it as the app signing key:

1. In Play Console, go to **Protected with Play → Play Store protection → Manage Play app signing**.
2. Choose the option to change/provide the app signing key.
3. Follow Google's current instructions to encrypt and upload the existing key. Play Console provides the PEPK tool and the encryption key for that specific app.

   ```bash
   # Download the PEPK tool from Play Console (they provide a JAR).
   # Use the encryption key shown in Play Console for this app.
   java -jar pepk.jar \
     --keystore=~/.android/podtv-release.keystore \
     --alias=podtv \
     --output=encrypted_app_signing_key.zip \
     --encryptionkey=<PLAY_CONSOLE_ENCRYPTION_KEY> \
     --include-cert
   ```

4. Upload the generated file to Play Console.
5. Generate and register a separate upload key for future releases if Play Console offers/recommends it.

Use this option only if you need key continuity with an existing app or another app store. If the app was already installed from a build signed with a different key, those users will not be able to update without uninstalling first.

### What Changes in the Build?

The release AAB must be signed with the upload key registered in Play Console. That can be the current `~/.android/podtv-release.keystore`, or a new upload keystore if you create one.

If you create a new upload key, update `app/build.gradle.kts` or set the `PODTV_KEYSTORE`, `PODTV_STORE_PASS`, and `PODTV_KEY_PASS` environment variables before building.

---

## Build the App Bundle (AAB)

Google Play requires Android App Bundle (`.aab`) for new apps on Google Play. AABs are optimized per device and work with Play App Signing.

### Add AAB Build Support

The current `scripts/build-apk.sh` only builds APKs. To build an AAB, run:

```bash
source scripts/android-env.sh
./gradlew :app:bundleRelease
```

The AAB will be at:

```
app/build/outputs/bundle/release/app-release.aab
```

### Create a Build Script for AAB

You can add a `scripts/build-aab.sh` script:

```bash
#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/android-env.sh"

echo "==> Building release AAB..."
(cd "$PROJECT_ROOT" && ./gradlew --console=plain :app:bundleRelease)

AAB="$PROJECT_ROOT/app/build/outputs/bundle/release/app-release.aab"
if [[ ! -f "$AAB" ]]; then
  echo "ERROR: AAB not found: $AAB" >&2
  exit 1
fi

SIZE=$(du -h "$AAB" | cut -f1)
echo "==> AAB ready: $AAB ($SIZE)"
```

> **Note:** Keep APK builds for sideloading and local testing. Use the AAB for Google Play releases.

### Artifact names and package identity

Keep Gradle's conventional artifact names: `app-release.apk` for local sideloading
and `app-release.aab` for Google Play. The filename does not identify the app;
the application ID inside the manifest does. PodTV's application ID is
`com.podtvcast.app`, and it must remain unchanged for future updates.

### Phone/tablet and Android TV artifacts

PodTV uses separate release variants for Play form factors:

| Form factor | Gradle task | Upload artifact | Leanback |
|---|---|---|---|
| Phone/tablet | `:app:bundleRelease` | `app/build/outputs/bundle/release/app-release.aab` | Optional |
| Android TV | `:app:bundleTvRelease` | `app/build/outputs/bundle/tvRelease/app-tvRelease.aab` | Required |

Both variants use the same application ID. For the current TV-only setup,
upload only the TV AAB. The regular AAB is retained for local compatibility
testing and is not uploaded to a mobile track.

---

## Store Listing

The store listing is what users see on Google Play. For Android TV, the listing appears both on the TV Play Store and on the web/mobile Play Store.

### Enable the Android TV form factor

Before uploading TV screenshots, enable the form factor in Play Console:

1. Open **Test and release → Advanced settings**.
2. Open **Form factors**.
3. Select **Add form factor → Android TV**.
4. Create the Android TV store listing and add the TV banner and screenshots.
5. In the Android TV form-factor settings, choose **Use a dedicated release
   track for Android TV**, opt in to Android TV, and accept the review policy.

Both artifacts include a `LEANBACK_LAUNCHER` activity and the TV banner. The
regular phone/tablet release keeps `android.software.leanback` optional. The TV-only release
uses `:app:bundleTvRelease` and requires Leanback because it is uploaded to the
exclusive Android TV segment. Do not upload the TV AAB to a mobile segment.

### Required Assets

| Asset | Dimensions | Format | Notes |
|---|---|---|---|
| App icon | 512×512 px | 32-bit PNG with alpha | Required for every Play listing |
| Feature graphic | 1024×500 px | JPEG or 24-bit PNG, no alpha | Required for store promotion surfaces |
| TV banner | 1280×720 px | JPEG or 24-bit PNG, no alpha | **Required for Android TV** |
| Screenshots (Android TV) | 16:9 TV screenshots; PodTV assets are 1920×1080 | PNG or JPEG, no transparent background | At least 1 required for Android TV, up to 8 can be added |
| Large-screen screenshots | 1080–7680 px | PNG or JPEG | Add 4+ tablet/Chromebook screenshots only if distributing to those device types |

Upload-ready generated assets live in `docs/assets/`:

- `docs/assets/branding/app_icon_512x512.png`
- `docs/assets/branding/feature_graphic_1024x500.png`
- `docs/assets/branding/tv_banner_1280x720.png`
- `docs/assets/screenshots/en-US/android-tv/`
- `docs/assets/screenshots/es-AR/android-tv/`

The full 11-screen capture sets are kept in each locale's `screenshots/` folder, but Play accepts only up to 8 screenshots per supported device type.

### Listing Content

#### Short Description (80 characters max)

```
A premium podcast app for Android TV. Discover, follow, and listen from your couch.
```

#### Full Description (4000 characters max)

```
PodTV is a native podcast app designed for Android TV and Google TV. Built for the living room, it works entirely with your remote control — no keyboard or mouse needed.

DISCOVER
Browse top charts by category, search for any podcast, or explore curated recommendations. PodTV uses Apple Podcasts charts and the iTunes Search API to help you find your next favorite show.

LISTEN
Stream episodes directly from RSS feeds. Playback continues in the background while you browse the app. Control speed (0.8x to 2x), jump forward or back with configurable seek steps, and navigate chapters when podcasts include them.

STAY ORGANIZED
Follow podcasts to build your library. Track your listening history, resume episodes where you left off, and manage an Up Next queue. PodTV saves everything locally — no account required.

FEATURES
• Top charts and categories for discovery
• Full-text search with voice input support
• Background audio playback with Media3/ExoPlayer
• Playback speed control (0.8x, 1.0x, 1.25x, 1.5x, 2.0x)
• Chapter navigation (when feeds include podcast:chapters)
• Configurable seek jumps
• Up Next queue with reorder and remove
• Dark and light themes
• Works without API keys or accounts
• Available in English, Spanish, French, Portuguese, Chinese, and Japanese

PodTV is free. No ads, no subscriptions, no tracking.
```

#### Categorization

| Field | Value |
|---|---|
| Application type | App |
| Category | Music & Audio |
| Content rating | Complete the questionnaire (no login, no UGC → likely "Everyone") |
| Target audience | 13+ (or as determined by the content rating questionnaire) |
| Tags | podcast, audio, music, player, rss |

#### Device Targeting Note

The manifest includes both a normal launcher and `LEANBACK_LAUNCHER`, and marks
both Leanback and the touchscreen as optional. Android TV distribution is enabled
through the Play Console form factor, not by requiring Leanback in the bundle.

Before submitting production, review **Reach and devices → Device catalog** in Play Console. For this TV-only app, keep Android TV enabled and use the dedicated track; the regular phone/tablet release keeps Leanback optional while the TV bundle requires it.

### Android TV-only distribution

Play Console does not remove the Phone/tablet form-factor section. To distribute
PodTV only on Android TV:

1. Open **Test and release → Advanced settings → Form factors**.
2. Next to **Android TV**, select **Manage**.
3. Under **Releases**, choose **Use a dedicated release track for Android TV**.
4. Opt in to Android TV and accept the review policy.
5. Upload `app-tvRelease.aab` to the Android TV track.
6. Select the countries/regions where the TV release should be available.
7. Remove redundant phone/tablet bundles and APKs from the mobile track. The
   mobile section remains visible, but it does not need an active release.

The dedicated Android TV track is optional in Play Console, but it is the
correct setup when the app is intended only for TVs. Do not delete the app to
remove the phone/tablet section.

#### Privacy Policy

You must provide a URL to a privacy policy. PodTV:
- Does not collect personal data.
- Does not require accounts or login.
- Uses the internet only to fetch podcast metadata and audio from public RSS feeds and Apple APIs.
- Does not use analytics or tracking SDKs.

Example privacy policy text (host the final policy at a public HTTPS URL):

```
PodTV does not collect, store, or share any personal information.
The app connects to the internet solely to fetch podcast metadata
and audio from public RSS feeds and the Apple Podcasts / iTunes
Search API. No user accounts, analytics, or tracking technologies
are used.
```

To change the URL after onboarding, open **App content → Privacy policy** and
select **Manage**. The URL must be a public HTTPS page that loads without a
login; host the final policy on an external HTTPS site and use that final URL.

#### News and Magazines Declaration

PodTV is a podcast and multimedia aggregator, not a news or magazine app.
Google's requirements explicitly place multimedia aggregators outside the news
and magazine policy. If Play Console still shows this declaration, open the
direct page below, select **Edit**, return to the first question, and mark the
app as not being a news or magazine app:

https://play.google.com/console/developers/app/app-content/news-and-magazines

The Play Store category belongs under **Grow users → Store presence → Store
settings → App category** and should be **Music & Audio**, not **News & Magazines**.

#### App content declarations

Open **App content** from the Play Console app dashboard and complete every
item under **Needs attention**:

| Declaration | PodTV answer/action |
|---|---|
| Privacy policy | Enter the final public HTTPS URL of the externally hosted privacy policy; use **Manage** to change it later. |
| Ads | **No**, PodTV has no ads or advertising SDK. |
| App access | No login or credentials are required; explain that all features are accessible without an account. |
| Target audience | Select the age group that matches the actual content; PodTV is not directed to children. |
| Content rating | Complete the questionnaire for each requested rating authority. |
| News and magazines | PodTV is a podcast/multimedia aggregator, not a news or magazine app. Select the non-applicable/no path. |
| Foreground services | Select **Media playback** and provide the demonstration video URL. |

For the foreground-service declaration, describe that Media3 continues podcast
audio playback while the user is no longer directly interacting with PodTV.
The video must show the user starting playback, leaving the app, and audio
continuing through the media session/system controls.

#### Data Safety Section

In Play Console, under **App content → Data safety**, review Google's definitions before submitting. Google treats "collect" as transmitting data from the app off the user's device, including transmissions by third-party code or services.

For the current PodTV build:

- There is no login, account system, analytics SDK, advertising SDK, or crash reporting SDK in the app.
- Podcast discovery/search requests are sent to Apple APIs.
- RSS/feed/audio requests are sent to podcast hosts selected by the user or shown by the app.
- Search terms entered by the user are transmitted to Apple for app functionality.

Because of those network requests, do not blindly choose "No data collected or shared." Complete the Data safety form based on the final release behavior and Google's definitions. If the final app still has no analytics, ads, accounts, or developer-owned backend, the declaration should be narrow and tied to app functionality.

---

## Upload & Release

### 1. Create a Release

1. In Play Console, go to **Testing → Internal testing** (or **Production** if you want to go straight to production — not recommended for a first release).
2. Click **Create new release**.
3. Under **App bundles**, click **Upload** and select your `.aab` file.
4. Fill in **Release name** (e.g. `0.1.1`).
5. Fill in **Release notes** (e.g. "Initial release of PodTV for Android TV.").

### 2. Review and Rollout

1. Click **Review release**.
2. Play Console will run automated checks (signing, deobfuscation, compatibility).
3. If there are errors or warnings, fix them before proceeding.
4. Click **Start rollout to Internal testing** (or the track you chose).

The app will be available to testers within a few hours (usually faster for internal testing).

---

## Internal / Closed / Open Testing

Play Console provides three main testing tracks:

| Track | Who can access | Best for |
|---|---|---|
| **Internal testing** | Up to 100 testers by email | Quick builds, developer testing |
| **Closed testing** | Testers by email list, Google Group, or other supported tester list | Pre-release QA and production-access requirements |
| **Open testing** | Anyone with the link (no limit) | Public beta |

### Closed testing — Android TV-only release

1. Open **Test and release → Closed testing**.
2. Select **Manage track** for the Android TV dedicated track. Do not use the
   phone/tablet track for this app.
3. Create a release and upload `app-tvRelease.aab`.
4. Select the countries/regions where the release should be available.
5. Open **Testers** and either create an email list or select a Google Group.
6. Add at least 12 real Google accounts and provide a feedback email or URL.
7. Review the release and start the rollout. The opt-in link appears only after
   the test is published, not while it is a draft.
8. Send the opt-in link to testers. Each tester must accept the test and stay
   opted in continuously for 14 days for the new-personal-account requirement.
9. On Google TV, testers must use the same Google account that accepted the
   test. They can open the opt-in link in a browser, then find PodTV in Play
   Store or **My apps**.

If Play shows **0 countries/regions**, **No version codes**, or **Not available
on Google Play**, the release has not been configured and published for that
track yet. Uploading an AAB alone is not enough.

### Internal Testing (Recommended First Step)

1. Go to **Testing → Internal testing**.
2. Under **Testers**, click **Create email list**.
3. Add your own email and any team members.
4. Create a release and upload your AAB.
5. Testers will receive an email with a Play Store link to install the app.

> **Android TV note:** Testers must be signed into the same Google account on their TV device. The app will appear in the "My apps" section of the Play Store on the TV.

### Closed Testing Before Production

For newly created **personal** developer accounts, Google currently requires a closed test with at least **12 testers opted in continuously for the last 14 days** before you can apply for production access. Organization accounts and older accounts may have different requirements. Check the Dashboard and **Testing → Closed testing** in Play Console for the account-specific requirement before planning launch dates.

---

## Production Release

Once testing is complete:

1. Go to **Production** in the left menu.
2. Open the Android TV dedicated production track.
3. Click **Create new release**.
4. Upload the same TV AAB (or a newer `tvRelease` version).
5. Fill in release notes.
6. Click **Review release**.
7. Click **Start rollout to Production**.

The app will be reviewed by Google (can take a few hours to a few days for a first release). Once approved, it will be available on the Play Store for Android TV devices.

---

## Updating the App

For each new version:

1. Increment `versionCode` and `versionName` in `app/build.gradle.kts`:

   ```kotlin
   defaultConfig {
       versionCode = 3   // must be higher than the previous release
       versionName = "0.2.0"
   }
   ```

2. Build the new AAB with release signing variables loaded:

   ```bash
   export PODTV_KEYSTORE=/path/to/upload-keystore.jks
   export PODTV_STORE_PASS=...
   export PODTV_KEY_PASS=...
   source scripts/android-env.sh
   ./gradlew :app:bundleRelease
   ```

3. Build the correct artifact for the target track. For TV-only, use
   `:app:bundleTvRelease` and `app-tvRelease.aab`.
4. Create a new release in Play Console (Closed testing → Production) and
   select the Android TV dedicated track.
5. Upload the new AAB and configure countries/regions.
6. Fill in release notes in both locales:

   ```text
   <es-419>
   ...
   </es-419>
   <en-US>
   ...
   </en-US>
   ```

7. Review and roll out.

> **Never reuse a versionCode.** Each upload to Play Console must have a higher versionCode than the previous one.

---

## Troubleshooting

| Problem | Solution |
|---|---|
| "Upload key was used to sign an APK that was not signed by the upload key" | Your local keystore doesn't match the upload key registered in Play Console. Re-export the certificate or reset app signing. |
| "Version code X has already been used" | Increment `versionCode` in `app/build.gradle.kts`. |
| "Your app is not using Android App Bundle" | Build with `./gradlew :app:bundleRelease` instead of `assembleRelease`. |
| "App not visible on Android TV Play Store" | Make sure you uploaded a TV banner (1280×720), declared `LEANBACK_LAUNCHER`, enabled the Android TV form factor, configured countries/regions, and published the TV track. |
| "App appears compatible with phones/tablets" | Enable the Android TV form factor and dedicated track. The regular release keeps Leanback optional; the TV-only `tvRelease` bundle requires Leanback. |
| "No deobfuscation file" | This release keeps R8 disabled to avoid changing runtime behavior; the warning is advisory. Enable and test R8 before uploading a mapping file in a future optimization pass. |
| "No native debug symbols" | PodTV has no native source code of its own; the native libraries come from dependencies. This warning is advisory unless matching dependency symbols are available. |
| "App requires touchscreen" | PodTV already declares `android.hardware.touchscreen` as `required="false"` in the manifest. This is correct. |
| "Privacy policy required" | Add or change the URL under **App content → Privacy policy → Manage**. |
| "The draft release associated with the upload was deleted" | Leave the stale release page, create a new release in the correct Android TV track, and upload the AAB again. |
| "Version code X has already been used" | Never reuse the code, even if the previous draft was deleted. Increment the variant's code and rebuild. |
| "No countries or regions" / "Not available on Google Play" | Configure countries/regions and publish the test release; uploading an AAB alone does not make it available. |
| "0 testers accepted" | Add Google accounts or a Google Group under the closed-test **Testers** tab, share the opt-in link, and have each tester accept it. |
| "Foreground service declaration" | Select media playback, provide the required video, and keep `FOREGROUND_SERVICE_MEDIA_PLAYBACK` plus `foregroundServiceType="mediaPlayback"`. |
| "Content rating required" | Complete the content rating questionnaire in Play Console under **App content → Content rating**. |
| Keystore lost | If you enrolled in Play App Signing, contact Google support to reset the upload key. If you did not enroll and lost the keystore, you cannot update the app — you must create a new app with a new application ID. |

---

## Quick Reference — Commands

```bash
# Load Android environment
source scripts/android-env.sh

# Build release APK (for sideloading)
./scripts/build-apk.sh release

# Build release AAB (for Play Store)
./gradlew :app:bundleRelease

# Build Android TV-only AAB (for the dedicated TV track)
./gradlew :app:bundleTvRelease

# Check AAB contents
bundletool build-apks \
  --bundle=app/build/outputs/bundle/release/app-release.aab \
  --output=app.apks \
  --ks="${PODTV_KEYSTORE:-$HOME/.android/podtv-release.keystore}" \
  --ks-pass=pass:"$PODTV_STORE_PASS" \
  --ks-key-alias=podtv \
  --key-pass=pass:"$PODTV_KEY_PASS"

# Increment version for next release
# Edit app/build.gradle.kts:
#   versionCode = 3
#   versionName = "0.2.0"
```

---

## Checklist — First Publication

- [ ] Google Play Developer account created and verified
- [ ] App created in Play Console with application ID `com.podtvcast.app`
- [ ] Play App Signing enrolled (or decision made to use local signing)
- [ ] Privacy policy URL ready and added to Play Console
- [ ] Content rating questionnaire completed
- [ ] Data safety section filled
- [ ] Store listing completed (descriptions, screenshots, TV banner, feature graphic, icon)
- [ ] App category set to Music & Audio; Android TV enabled separately as a form factor
- [ ] News and Magazines declaration marked not applicable
- [ ] Foreground-service declaration completed with a media-playback video
- [ ] Android TV dedicated release track enabled
- [ ] Countries/regions configured for the TV track
- [ ] TV release AAB built and tested on a real Android TV device
- [ ] Closed-testing release published and opt-in link shared
- [ ] At least 12 testers accepted and stayed opted in for 14 continuous days (new personal accounts)
- [ ] Production release created and submitted for review
