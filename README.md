# CoC Viewer

Kotlin + Jetpack Compose app: village export import, TH17 progress, upgrade reminders,
player/clan info and clan war tracking (via the RoyaleAPI proxy).

Build: push to GitHub -> Actions tab -> "Build APK" -> download artifact `coc-viewer-debug-apk`.
Your API token is entered inside the app and is never part of the code.

## Built-in token (optional, for you and trusted friends only)
Repo must be **private**. Settings -> Secrets and variables -> Actions -> New secret:
name `COC_API_TOKEN`, value = your token. Builds then contain the token and the app hides the token box.
Without the secret the app asks for the token. Anyone with the APK can extract the token - share only with people you trust.

## UI (v3)
Bottom-navigation app: Home (ring + stats + priorities), Progress (category chips + animated bars),
Upgrades (live countdowns), Clan (members / war tabs), Settings. Light/dark theme, edge-to-edge,
last imported village is remembered, ViewModel keeps state on rotation.

## Icons & animation (v4)
Material icons (material-icons-extended) replace emojis; rings/bars/counters count up from 0, list items
fade+slide in (staggered), tabs slide, nav icons bounce, live pulse dots, spinning refresh while loading.

## Import (v5)
Two ways: paste (clipboard) or open a saved .json file with the system file picker.
