# PodTV

<p align="center">
  <img src="docs/assets/branding/app_icon_512x512.png" alt="Icono de PodTV" width="128" height="128">
</p>

PodTV es una app nativa de podcasts para Android TV y Google TV. Esta pensada para usarse desde el sillon con control remoto: textos grandes, foco visible, navegacion por D-pad, descubrimiento real de podcasts y reproduccion persistente mientras se navega.

[Read in English](README.md)

## Que Hace

- Descubre podcasts con charts, lookup y busqueda de Apple/iTunes.
- Lee feeds RSS directos para episodios, audio, artwork y capitulos.
- Reproduce audio con Media3/ExoPlayer y un mini player global.
- Guarda seguidos, progreso, historial, descargas y Escuchando localmente con Room.
- Funciona sin API keys para las fuentes de datos actuales.

## Arranque Rapido

```bash
git clone git@github.com:anibalardid/podtvcast.git
cd podtvcast
source scripts/android-env.sh
./scripts/build-apk.sh debug
```

Ejecutar en el emulador Android TV:

```bash
./scripts/tv-emulator-start.sh
source scripts/android-env.sh
adb wait-for-device
./gradlew :app:installDebug
adb shell am start -n com.podtvcast.app/.MainActivity
```

Generar un APK release firmado:

```bash
cp .env.example .env   # crealo si tu maquina todavia no tiene uno
./scripts/build-apk.sh release
```

Para compilar, esperar el emulador Android TV, instalar el APK release firmado
y abrir PodTV en una sola orden:

```bash
./scripts/release-local.sh
```

Requiere Java 21 y el SDK/AVD de Android cargados por
`scripts/android-env.sh`, el AVD `tv_1080p` y los valores de firma release en
un `.env` local (`PODTV_KEYSTORE`, `PODTV_STORE_PASS`, `PODTV_KEY_PASS`). Usa
`./scripts/release-local.sh --no-start` si el emulador ya esta iniciado. El
resultado es `app/build/outputs/apk/release/app-release.apk` y el emulador queda
encendido.

Ver [docs/GETTING_STARTED.md](docs/GETTING_STARTED.md) para la configuracion completa, incluyendo Java, Android SDK y firma release.

## Capturas de pantalla

<p>
  <img src="docs/assets/screenshots/es-AR/android-tv/01_home.png" alt="Pantalla de inicio de PodTV en Android TV" width="32%">
  <img src="docs/assets/screenshots/es-AR/android-tv/02_discover.png" alt="Pantalla de descubrimiento de PodTV en Android TV" width="32%">
  <img src="docs/assets/screenshots/es-AR/android-tv/04_episode_detail.png" alt="Detalle de episodio de PodTV en Android TV" width="32%">
</p>

Consulta el [set completo de capturas Android TV en español](docs/assets/screenshots/es-AR/android-tv/) y el [set completo en ingles](docs/assets/screenshots/en-US/android-tv/). Los graficos de tienda estan en [docs/assets/branding/](docs/assets/branding/).

## Documentacion

- [Getting started](docs/GETTING_STARTED.md): clone, entorno, firma, build, emulador y tests.
- [App overview](docs/APP_OVERVIEW.md): comportamiento, stack, estructura y fuentes de datos.
- [Environment](docs/ENVIRONMENT.md): Android SDK, Java y AVD.
- [Emulator](docs/EMULATOR.md): flujo del emulador Android TV y troubleshooting.
- [Play Store](docs/PLAY_STORE_es.md): checklist de publicacion y release.
- [Product design](docs/PRODUCT_DESIGN/README.md): UX de TV, navegacion, pantallas, foco y accesibilidad.

## Comandos Comunes

```bash
source scripts/android-env.sh
./scripts/build-apk.sh debug
./scripts/build-apk.sh release
./scripts/release-local.sh
./gradlew :app:bundleTvRelease
./scripts/run-tests.sh --unit-only
./scripts/run-tests.sh --start-emulator --functional --visual
./scripts/tv-emulator-stop.sh
```

`./gradlew :app:bundleTvRelease` es el comando requerido para generar el AAB de
Android TV que se sube a Google Play; el script local genera un APK firmado para
instalacion manual.

## Licencia

PodTV se distribuye bajo la [Licencia Apache, versión 2.0](LICENSE).
Los avisos de atribución y del proyecto están documentados en [NOTICE](NOTICE).
