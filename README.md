# Embercine: an unofficial NuvioTV fork with a warm, dark look for Android TV and Fire TV

**Embercine is a free, open-source media app for Android TV and Amazon Fire TV, forked from
[NuvioTV](https://github.com/NuvioMedia/NuvioTV) and redrawn with the look of
[Emberpick](https://github.com/vinimvarjao/emberpick): a warm dark background and an amber line
of light on whatever is focused.** It is not made, endorsed or supported by the Nuvio team.
English · [Português (Brasil)](README.pt-BR.md)

<img src="https://github.com/vinimvarjao/Embercine/releases/download/v1.2.0-beta.10-emberpick.1/barra-lateral.jpg" width="800" alt="Embercine on a TV, with the glass sidebar open and the amber focus light">

## At a glance

| | |
|---|---|
| **What it is** | A visual fork of NuvioTV 1.2.0-beta.10. You bring your own sources (Stremio addons) |
| **Cost / licence** | Free, [GPL-3.0](LICENSE) |
| **Works on** | Android TV and Fire TV (32-bit and 64-bit APKs) |
| **Install** | Sideload from the [latest release](https://github.com/vinimvarjao/Embercine/releases/latest) |
| **Content** | None included |

## What is different from NuvioTV?

- **Ember theme by default**: warm background, no boxes at rest, and a line of light instead of
  an outline around the focused item. The other themes change only the accent colour.
- **Glass sidebar, dialogs and player panels.**
- **System font by default.**

## Install

| Device | File |
|---|---|
| Fire TV Stick and most 32-bit TVs | `Embercine-emberpick-2-armeabi-v7a.apk` |
| 64-bit Android TV | `Embercine-emberpick-2-arm64-v8a.apk` |

Embercine installs as its own app (`app.embercine.tv`), next to the official one. If you used the
earlier build (**Nuvio Debug**), add your addons again in Embercine, then uninstall the old one.

Release APKs are signed with this certificate (SHA-256):
`84d073317acba8b322fefd0174aab8a083e2aaff782ae23f09d1efbef8815348`

## Known limitations

- **No Nuvio account login:** the build has no server keys (Supabase, TMDB, Trakt). Stremio
  addons can still be added.
- Some screens still mention Nuvio where they mean Nuvio's own services (account, sync, support).

Please do not report problems with Embercine to the Nuvio team.

## Source and building

The changes are on the
[`visual-emberpick`](https://github.com/vinimvarjao/Embercine/tree/visual-emberpick) branch; most
of the look lives in `app/src/main/java/com/nuvio/tv/ui/theme/Light.kt`.

```bash
git clone -b visual-emberpick https://github.com/vinimvarjao/Embercine.git
cd Embercine
./gradlew :app:assembleFullDebug
```

The published APK was compiled with compileSdk 35 and the prebuilt
[Nuvio Usenet engine](https://github.com/NuvioMedia/nuvio-usenet-engine) rather than building it
from scratch.

## Credits and licence

Almost all of this app is the work of the [NuvioTV](https://github.com/NuvioMedia/NuvioTV)
authors. If you want the official app, or to support its development, go to
[nuvio.tv](https://nuvio.tv). Released under the [GNU GPL v3.0](LICENSE).
