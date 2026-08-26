# Multilingual Discovery And Search

Validated: 2026-08-10

## Current behavior

Search currently calls:

```text
https://itunes.apple.com/search?media=podcast&entity=podcast&term=<query>&limit=<limit>
```

`SearchRepository` does not pass `country`, `lang`, or `attribute`, so Apple uses
its default storefront behavior. Apple's Search API documentation says `country`
selects the two-letter storefront and defaults to `US`; `lang` only supports
`en_us` and `ja_jp` for returned search-result language, not arbitrary podcast
audio/content language. The podcast search attributes include `languageTerm`, but
that is a search attribute, not a robust language filter.

Discovery/top charts are already localized by Apple chart country through
`ChartLocale`, using the app's effective locale. That is good for the default
experience, but it means a Spanish UI naturally starts with Spanish-market
discovery.

Sources:

- Apple iTunes Search API: `country`, `media`, `entity`, podcast attributes,
  `limit`, `lang`, and rate-limit notes:
  https://performance-partners.apple.com/search-api
- Apple Search API archive with the same `country` and `lang` constraints:
  https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/Searching.html
- Apple RSS Builder exposes a `Storefront` selector for feed URLs:
  https://rss.marketingtools.apple.com/
- Apple podcast validation requires RSS feeds to include a supported
  `<language>` value:
  https://podcasters.apple.com/support/829-validate-your-podcast

## Product recommendation

Do not tie podcast content language to app UI language. Keep app UI localization
as it is, and add a separate **content language / market** control inside
Discover and Search.

Recommended UX:

- Add a compact selector near the search field / Discover tabs:
  `Contenido: Español`, `Inglés`, `Italiano`, `Portugués`, `Francés`, `Todos`.
- Persist this as a content preference, separate from Android/app locale.
- Default it from `ChartLocale` on first run, but let the user override it.
- Use localized labels for every supported UI locale.

Recommended data model:

```kotlin
data class ContentLocale(
    val id: String,              // "es", "en", "it", "pt", "fr", "all"
    val languageCode: String?,   // BCP-47 prefix to verify RSS language
    val storefrontCountry: String?,
    val labelRes: Int
)
```

Suggested defaults:

```text
es -> country=es, language prefix es
en -> country=us or gb, language prefix en
it -> country=it, language prefix it
pt -> country=br or pt, language prefix pt
fr -> country=fr, language prefix fr
all -> no single language filter; merge selected storefronts
```

## Implementation approach

1. **Storefront-aware Search**

   Change `SearchRepository.search(term, limit)` to accept a `country` parameter.
   For selected English, call Apple with `country=us` or `country=gb`; for
   Italian, `country=it`; for Spanish, `country=es` or the user's regional
   Spanish market.

2. **RSS language verification**

   Add `language` to `RssFeed`, parse the channel-level `<language>` tag, and
   cache it on `PodcastEntity` or in a small metadata table. After Apple returns
   search results, resolve/parse feed metadata lazily and badge/filter results
   whose RSS language matches the selected content language.

   This is more accurate than Apple storefront alone because storefront is a
   market, not a language. A US chart can include Spanish shows, and an Argentine
   search can include English shows.

3. **Discover by selected market**

   Reuse `TopChartsRepository.topPodcasts(..., country = selected.storefrontCountry)`.
   Label this as content language/market. For `Todos`, avoid pretending Apple has
   a global language filter: request a small set of storefronts, merge by Apple
   id, and rank by first-seen/order.

4. **Search result states**

   For TV, avoid hidden advanced filters. Use one visible selector and clear
   result text, for example:

   - `Resultados en inglés`
   - `Buscando en Apple Podcasts: Estados Unidos`
   - `Algunos resultados pueden estar en otro idioma`

## Why not use Apple's `lang` parameter?

Apple documents `lang` as only `en_us` or `ja_jp`. It is not suitable for
Spanish, Italian, Portuguese, French, or arbitrary podcast content language.

## Minimal MVP slice

The smallest useful version is:

1. Add `ContentLocale`.
2. Add country parameter to search.
3. Add a Search/Discover selector with localized labels.
4. Use storefront filtering first.
5. Add RSS `<language>` parsing/cache in the next slice for true language
   verification.

## Implemented global-ish search slice

The app now keeps the UI locale separate from search breadth. `SearchRepository`
starts search with the active storefront derived from the app/device locale, then
loads additional Apple Podcast storefront groups as the user scrolls down
(`us`, `gb`, `ca`, `au`, `es`, `mx`, `ar`, `it`, `fr`, `br`). Each storefront
request asks for up to 50 results, and the UI appends deduplicated results by
Apple podcast id/feed.

Search results are displayed as a TV grid instead of a single horizontal rail so
broad queries show more content at once and remain browsable with the D-pad. There are no
hardcoded search synonyms, equivalences, or query expansions: the query text the
user entered is the query sent to Apple.

Temporary in-memory caches are used for:

- Multi-storefront search results.
- Per-country Apple chart responses.
- Apple podcast lookup metadata.
- Parsed RSS feeds and RSS `<language>` metadata.

The cache is intentionally process-local. It improves navigation and repeated
queries without persisting stale discovery/search data across a clean app start.
Users can clear these network caches from **Settings > Data and storage > Clear
cache** without removing followed podcasts, playback history, or app data.
