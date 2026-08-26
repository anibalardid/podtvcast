# Podcast data sources — validated 2026-08-07

All endpoints below were tested with `curl` and return real data. The app uses a
**$0 / no-API-key** strategy: Apple's index for discovery + direct RSS parsing for
episodes + Podcast Index as a no-key fallback for search.

## Architecture at a glance

```
Search            → iTunes Search API (no key) → fallback: Podcast Index /search (no key)
Recommended       → Apple top-charts RSS (no key) → resolve each im:id via lookup
Episodes          → parse the RSS feedUrl directly (OkHttp + rssparser)
Playback          → episode <enclosure url> → Media3/ExoPlayer (mp3/m4a/opus, redirects ok)
Refresh           → WorkManager periodic re-fetch of subscribed feeds
Migration         → OPML import/export (roadmap)
```

## 1. Search — iTunes Search API (no key, works)

```
GET https://itunes.apple.com/search?media=podcast&entity=podcast&term=<query>&limit=25&country=<CC>
```

Verified (2026-08-07): returns `resultCount` + results with
`collectionId`, `collectionName`, `artistName`, **`feedUrl`** (the real RSS URL),
`artworkUrl600`, `genres`, `trackCount`, `releaseDate`, `primaryGenreName`.

- `country` is a 2-letter ISO code and changes the catalog (`US`, `AR`, `ES`…).
- No API key, no documented rate limit (be gentle: ~1 req/s).

## 2. Recommended / Top charts — Apple RSS feeds (no key)

```
GET https://itunes.apple.com/us/rss/toppodcasts/limit=25/json            # general
GET https://itunes.apple.com/us/rss/toppodcasts/limit=25/genre=1318/json # per genre
```

Verified: entries have `im:name`, `im:image`, `summary`, and `id.attributes['im:id']`
but **no `feedUrl`** → resolve each id with the lookup endpoint below.

The app should not hard-code `us` for discovery. It derives the Apple chart
country from the effective app locale via `ChartLocale`: regional locales keep
their region (for example `es-AR` → `ar`), while language-only or US-region
Spanish locales prefer Spanish charts (`es-US` → `es`) so Spanish UI starts with
Spanish-first recommendations.

## 3. Lookup — id → feedUrl (no key)

```
GET https://itunes.apple.com/lookup?id=<collectionId>
```

Verified: returns the same object as search including `feedUrl`. Used to subscribe
by Apple id (from top charts, search results, or shared Apple Podcasts links).

## 4. Feed parsing — direct RSS (no key, source of truth)

Fetch the `feedUrl` (OkHttp with a realistic User-Agent + follow redirects + gzip)
and parse RSS 2.0 + iTunes namespace + podcast namespace.

Verified on `https://lexfridman.com/feed/podcast/` (Blubrry):
- ~2 MB, up to 500 `<item>`s
- `<enclosure url="https://media.blubrry.com/.../ep.mp3" length=.. type="audio/mpeg"/>`
- `<itunes:duration>3:53:07</itunes:duration>` (also `MM:SS` or seconds — normalize)
- `<itunes:image>`, `<podcast:chapters url=...>` (JSON), `<podcast:guid>`

Note: feeds live on each podcast's own host (Blubrry, Acast, Spreaker, iVoox,
Anchor/Spotify-for-Podcasters, Buzzsprout…). Apple is only the discovery index;
playback never depends on Apple.

## 5. Fallback search — Podcast Index (no key for search/lookup)

```
GET https://api.podcastindex.org/search?term=<query>   # Apple-compatible JSON
GET https://api.podcastindex.org/lookup?id=<id>
```

Verified (2026-08-07): `https://api.podcastindex.org/search?term=lex+fridman`
returns the same shape as iTunes (`resultCount`, `results[].feedUrl`…) with no key.
Use as `try { iTunes } catch { PodcastIndex }`.

## 6. Roadmap-only (need a free API key)

```
GET https://api.podcastindex.org/api/1.0/podcasts/trending     → 401 without key
GET https://api.podcastindex.org/api/1.0/episodes/byfeedid?... → episodes fallback
GET https://api.podcastindex.org/api/1.0/categories
```

A free Podcast Index key (auth headers `X-Auth-Key` + `X-Auth-Date` + `Authorization`)
adds trending, category browsing, and an episodes API fallback for broken feeds.
Not required for MVP.

## 7. Non-viable sources (research, 2026)

- **Spotify** — API exists but does not return the RSS `feedUrl` nor audio URLs (playback locked inside Spotify).
- **Pocket Casts** — no public API.
- **Listen Notes** — free tier only 300 req/month + forbids caching content.

## Android libraries

- Parsing: `com.prof18.rssparser:rssparser` (KMP; maps iTunes fields; accepts a custom OkHttpClient for UA/timeouts/gzip).
- Persistence: Room (`Podcast`, `Episode`) with upsert by `guid` (fallback `enclosureUrl`).
- Refresh: WorkManager periodic (15 min minimum) + refresh on app open.
- Playback: Media3 (media3-exoplayer + media3-session `PlaybackService`).
