# Play Store — Publicar PodTV

Esta guia cubre el proceso completo para publicar PodTV en Google Play, desde crear la cuenta de desarrollador hasta la primera publicacion en produccion. Asume que la app ya compila y se firma localmente (ver `README_es.md`).

Revisado por ultima vez contra la documentacion oficial de Google el 2026-08-20:

- Recursos de vista previa de Play: https://support.google.com/googleplay/android-developer/answer/9866151
- Play App Signing: https://support.google.com/googleplay/android-developer/answer/9842756
- Firma de apps desde Android Studio / Gradle: https://developer.android.com/studio/publish/app-signing
- Requisitos de prueba para cuentas personales nuevas: https://support.google.com/googleplay/android-developer/answer/14151465
- Seguridad de datos: https://support.google.com/googleplay/android-developer/answer/10787469
- Pruebas cerradas, abiertas e internas: https://support.google.com/googleplay/android-developer/answer/9845334
- Segmentos exclusivos por factor de forma: https://support.google.com/googleplay/android-developer/answer/13295490
- Categorias y etiquetas: https://support.google.com/googleplay/android-developer/answer/9859673
- Catalogo de dispositivos: https://support.google.com/googleplay/android-developer/answer/7353455
- Declaraciones de servicios en primer plano: https://support.google.com/googleplay/android-developer/answer/13392821
- Requisitos de noticias y revistas: https://support.google.com/googleplay/android-developer/answer/10523915

Materiales del proyecto para la entrega:

- Politica de privacidad: publica la version final en una URL HTTPS publica antes de enviar la app.
- Assets y sets de capturas: [docs/assets/](assets/).

## Camino rapido — Solo Android TV

Usa este camino para la configuracion actual de PodTV. No crees ni publiques
un release para telefono/tablet.

1. Crea la app con el package `com.podtvcast.app`.
2. Completa las declaraciones de **Contenido de la app** que aparecen abajo.
3. Configura la categoria de Play como **Musica y audio**.
4. Agrega el factor de forma **Android TV** y su ficha de tienda.
5. Habilita el segmento exclusivo de Android TV.
6. Crea un release de prueba cerrada con `app-tvRelease.aab`.
7. Configura paises/regiones y una lista de verificadores o Google Group.
8. Publica el release y comparte el enlace de participacion.
9. Si la cuenta personal es nueva, manten al menos 12 verificadores aceptados
   durante 14 dias continuos.
10. Solicita acceso a produccion desde el Panel y luego crea el release de
    produccion en el segmento Android TV.

La seccion Telefono/tablet seguira visible en Play Console. No necesita un
release activo para una app exclusiva de TV.

---

## Tabla de Contenidos

1. [Requisitos previos](#requisitos-previos)
2. [Google Play Console — Cuenta de desarrollador](#google-play-console--cuenta-de-desarrollador)
3. [Crear la app en Play Console](#crear-la-app-en-play-console)
4. [Firma de la app — Keystore local vs Play App Signing](#firma-de-la-app--keystore-local-vs-play-app-signing)
5. [Compilar el App Bundle (AAB)](#compilar-el-app-bundle-aab)
6. [Ficha de la tienda](#ficha-de-la-tienda)
7. [Subir y publicar](#subir-y-publicar)
8. [Pruebas internas / cerradas / abiertas](#pruebas-internas--cerradas--abiertas)
9. [Publicacion en produccion](#publicacion-en-produccion)
10. [Actualizar la app](#actualizar-la-app)
11. [Solucion de problemas](#solucion-de-problemas)

---

## Requisitos previos

Antes de empezar, asegurate de tener:

- Una **cuenta de Google** (Gmail o Google Workspace).
- El **pago unico de registro** de **USD 25** (tarjeta de credito/debito).
- El **APK/AAB release firmado** compilado y probado en un dispositivo Android TV real.
- El **keystore** usado para firmar el build release, guardado fuera del repo.
- Credenciales de firma release provistas mediante `PODTV_KEYSTORE`, `PODTV_STORE_PASS` y `PODTV_KEY_PASS` para subidas reales a Play.
- **Recursos graficos** para la ficha de la tienda (ver seccion [Ficha de la tienda](#ficha-de-la-tienda) para tamanos).

### Identificadores de la app

| Propiedad | Valor |
|---|---|
| Application ID | `com.podtvcast.app` |
| Nombre de la app | PodTV |
| Version actual | `1.0.12` (`release` versionCode `16`, `tvRelease` versionCode `17`) |
| Plataforma objetivo | Android TV / Google TV |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 37 |

---

## Google Play Console — Cuenta de desarrollador

### 1. Registrarse

1. Anda a [play.google.com/console](https://play.google.com/console).
2. Inicia sesion con tu cuenta de Google.
3. Acepta el **Acuerdo de Distribucion para Desarrolladores**.
4. Paga la tarifa unica de registro de **USD 25**.
5. Completa tu perfil de desarrollador (nombre, email, telefono).

> **Nota:** Google puede pedir verificacion de identidad (documento oficial) y una direccion fisica. Esto puede tardar 24–48 horas.

### 2. Completar la configuracion de la cuenta

Una vez verificado, anda a **Account details** y completa:

- **Developer name**: el nombre publico que se muestra en la tienda (ej. "PodTV" o el nombre de tu empresa).
- **Developer email**: se muestra publicamente en la ficha de la tienda.
- **Developer website**: opcional pero recomendado.
- **Privacy policy URL**: muy recomendado y frecuentemente obligatorio segun las declaraciones que completes en Play Console.

> PodTV usa internet para descubrir podcasts y leer feeds RSS. Aunque la app no recopile datos personales, prepara una URL de politica de privacidad para que la ficha, Seguridad de datos y las declaraciones de acceso sean consistentes.

---

## Crear la app en Play Console

1. En Play Console, hace clic en **Create app**.
2. Configura:
   - **App name**: `PodTV`
   - **Default language**: English (United States) — podes agregar mas idiomas despues.
   - **App or game**: App
   - **Free or paid**: Free
3. Acepta las declaraciones (pautas de contenido, leyes de exportacion).
4. Hace clic en **Create app**.

Vas a llegar al **Dashboard** de tu nueva app. Desde aca, tenes que completar las tareas bajo **Set up your app** antes de poder publicar.

---

## Firma de la app — Keystore local vs Play App Signing

### Como se firma PodTV hoy

El build release se firma con un keystore local:

```
~/.android/podtv-release.keystore
```

La configuracion de firma de Gradle lee `PODTV_KEYSTORE`, `PODTV_STORE_PASS` y `PODTV_KEY_PASS`. Los builds release deben recibirlas por variables de entorno, un `.env` local no versionado o secretos de CI; el repo no contiene passwords fallback de firma.

### Play App Signing (Obligatorio para AAB en Google Play)

Cuando publicas con Android App Bundles en Google Play, firmas el bundle con una **clave de subida** antes de subirlo, y **Play App Signing** firma los APKs que se entregan a los usuarios. Para apps nuevas en Play, Play App Signing es el flujo normal y se configura durante la primera publicacion. Con Play App Signing:

- Conservas una **clave de subida** para firmar el AAB antes de subirlo.
- Google almacena la **clave de firma de la app** y firma los APKs generados que reciben los usuarios.
- Si perdes o comprometiste tu clave de subida, podes pedir un restablecimiento.
- La entrega de Android App Bundle y las mejoras de distribucion de Play funcionan con APKs generados y firmados por Google.

#### Opcion A: App nueva, dejar que Google genere la clave de firma (Recomendado)

Para una app nueva sin instalaciones publicas:

1. Segui usando una **clave de subida** local para firmar el AAB que subis.
2. En el flujo del primer release, deja que Google genere y proteja la clave de firma de la app.
3. Guarda el keystore de subida local en un lugar seguro. Lo vas a usar para cada subida futura.
4. Si alguna vez perdes la clave de subida, solicita un restablecimiento en Play Console.

Este es el camino mas simple y seguro para PodTV salvo que necesites usar la misma clave de firma fuera de Google Play.

#### Opcion B: Proporcionar una clave de firma existente

Como PodTV ya tiene un keystore release, podes inscribirlo como clave de firma de la app:

1. En Play Console, anda a **Protected with Play → Play Store protection → Manage Play app signing**.
2. Elegi la opcion para cambiar/proporcionar la clave de firma de la app.
3. Segui las instrucciones actuales de Google para encriptar y subir la clave existente. Play Console proporciona la herramienta PEPK y la clave de encriptacion especifica para esa app.

   ```bash
   # Descarga la herramienta PEPK desde Play Console (proveen un JAR).
   # Usa la clave de encriptacion que muestra Play Console para esta app.
   java -jar pepk.jar \
     --keystore=~/.android/podtv-release.keystore \
     --alias=podtv \
     --output=encrypted_app_signing_key.zip \
     --encryptionkey=<PLAY_CONSOLE_ENCRYPTION_KEY> \
     --include-cert
   ```

4. Subi el archivo generado a Play Console.
5. Genera y registra una clave de subida separada para futuros releases si Play Console lo ofrece/recomienda.

Usa esta opcion solo si necesitas continuidad de clave con una app existente u otra tienda. Si la app ya estaba instalada desde un build firmado con otra clave, esos usuarios no van a poder actualizar sin desinstalar primero.

### ¿Que cambia en el build?

El AAB release debe estar firmado con la clave de subida registrada en Play Console. Puede ser el `~/.android/podtv-release.keystore` actual, o un keystore de subida nuevo si creas uno.

Si creas una clave de subida nueva, actualiza `app/build.gradle.kts` o configura las variables `PODTV_KEYSTORE`, `PODTV_STORE_PASS` y `PODTV_KEY_PASS` antes de compilar.

---

## Compilar el App Bundle (AAB)

Google Play requiere Android App Bundle (`.aab`) para apps nuevas en Google Play. Los AAB se optimizan por dispositivo y funcionan con Play App Signing.

### Agregar soporte para compilar AAB

El script actual `scripts/build-apk.sh` solo compila APKs. Para compilar un AAB, ejecuta:

```bash
source scripts/android-env.sh
./gradlew :app:bundleRelease
```

El AAB va a estar en:

```
app/build/outputs/bundle/release/app-release.aab
```

### Crear un script de build para AAB

Podes agregar un script `scripts/build-aab.sh`:

```bash
#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
source "$SCRIPT_DIR/android-env.sh"

echo "==> Compilando AAB release..."
(cd "$PROJECT_ROOT" && ./gradlew --console=plain :app:bundleRelease)

AAB="$PROJECT_ROOT/app/build/outputs/bundle/release/app-release.aab"
if [[ ! -f "$AAB" ]]; then
  echo "ERROR: AAB no encontrado: $AAB" >&2
  exit 1
fi

SIZE=$(du -h "$AAB" | cut -f1)
echo "==> AAB listo: $AAB ($SIZE)"
```

> **Nota:** Manten los APKs para sideloading y pruebas locales. Usa el AAB para releases de Google Play.

### Nombres de artefactos e identidad del paquete

Manten los nombres convencionales de Gradle: `app-release.apk` para instalar
localmente y `app-release.aab` para Google Play. El nombre del archivo no
identifica la app; la identidad esta dentro del manifest. El application ID de
PodTV es `com.podtvcast.app` y debe mantenerse sin cambios para futuras actualizaciones.

### Artefactos para telefono/tablet y Android TV

PodTV usa variantes release separadas para los factores de forma de Play:

| Factor de forma | Tarea Gradle | Artefacto para subir | Leanback |
|---|---|---|---|
| Telefono/tablet | `:app:bundleRelease` | `app/build/outputs/bundle/release/app-release.aab` | Opcional |
| Android TV | `:app:bundleTvRelease` | `app/build/outputs/bundle/tvRelease/app-tvRelease.aab` | Requerido |

Ambas variantes usan el mismo application ID. Para la configuracion actual
solo TV, subi el AAB de TV. El AAB normal se conserva para pruebas locales y
no se sube al segmento movil.

---

## Ficha de la tienda

La ficha de la tienda es lo que los usuarios ven en Google Play. Para Android TV, la ficha aparece tanto en la Play Store del TV como en la Play Store web/mobile.

### Activar el factor de forma Android TV

Antes de cargar capturas de TV, activa el factor de forma en Play Console:

1. Abre **Prueba y lanza → Configuracion avanzada**.
2. Entra en **Factores de forma**.
3. Selecciona **Agregar factor de forma → Android TV**.
4. Crea la ficha de Android TV y carga el banner y las capturas de TV.
5. En la configuracion del factor Android TV, elegi **Usar un track de release
   dedicado para Android TV**, acepta participar en Android TV y la politica de revision.

Ambos artefactos incluyen una actividad `LEANBACK_LAUNCHER` y el banner de TV.
El release normal de telefono/tablet mantiene `android.software.leanback` opcional. El release
exclusivo de TV se genera con `:app:bundleTvRelease` y requiere Leanback. No
subas el AAB de TV a un segmento movil.

### Recursos graficos requeridos

| Recurso | Dimensiones | Formato | Notas |
|---|---|---|---|
| Icono de la app | 512×512 px | PNG 32-bit con alpha | Obligatorio para toda ficha de Play |
| Grafico de presentacion | 1024×500 px | JPEG o PNG 24-bit, sin alpha | Requerido para superficies promocionales de la tienda |
| Banner de TV | 1280×720 px | JPEG o PNG 24-bit, sin alpha | **Obligatorio para Android TV** |
| Capturas de pantalla (Android TV) | Capturas TV 16:9; los assets de PodTV son 1920×1080 | PNG o JPEG, sin fondo transparente | Al menos 1 requerida para Android TV; se pueden agregar hasta 8 |
| Capturas para pantallas grandes | 1080–7680 px | PNG o JPEG | Agrega 4+ capturas de tablet/Chromebook solo si distribuis a esos tipos de dispositivo |

Los assets listos para subir estan en `docs/assets/`:

- `docs/assets/branding/app_icon_512x512.png`
- `docs/assets/branding/feature_graphic_1024x500.png`
- `docs/assets/branding/tv_banner_1280x720.png`
- `docs/assets/screenshots/en-US/android-tv/`
- `docs/assets/screenshots/es-AR/android-tv/`

Los sets completos de 11 capturas quedan en la carpeta `screenshots/` de cada idioma, pero Play acepta solo hasta 8 capturas por tipo de dispositivo compatible.

### Contenido de la ficha

#### Descripcion corta (80 caracteres maximo)

```
Una app de podcasts premium para Android TV. Descubri, segui y escucha desde el sillon.
```

#### Descripcion completa (4000 caracteres maximo)

```
PodTV es una app nativa de podcasts disenada para Android TV y Google TV. Pensada para el living, funciona completamente con el control remoto — no necesitas teclado ni mouse.

DESCUBRIR
Explora los top charts por categoria, busca cualquier podcast o navega recomendaciones curadas. PodTV usa los charts de Apple Podcasts y la iTunes Search API para ayudarte a encontrar tu proximo programa favorito.

ESCUCHAR
Reproduci episodios directamente desde feeds RSS. La reproduccion sigue en segundo plano mientras navegas por la app. Controla la velocidad (0.8x a 2x), salta hacia adelante o atras con pasos configurables y navega capitulos cuando los podcasts los incluyen.

ORGANIZATE
Segui podcasts para armar tu biblioteca. Lleva un registro de tu historial de escucha, retoma episodios donde los dejaste y administra Escuchando. PodTV guarda todo localmente — no necesita cuenta.

FUNCIONES
• Top charts y categorias para descubrir
• Busqueda por texto completo con soporte de entrada por voz
• Reproduccion de audio en segundo plano con Media3/ExoPlayer
• Control de velocidad (0.8x, 1.0x, 1.25x, 1.5x, 2.0x)
• Navegacion por capitulos (cuando los feeds incluyen podcast:chapters)
• Saltos de reproduccion configurables
• Escuchando con reordenar y quitar
• Temas oscuro y claro
• Funciona sin API keys ni cuentas
• Disponible en espanol, ingles, frances, portugues, chino y japones

PodTV es gratis. Sin anuncios, sin suscripciones, sin rastreo.
```

#### Categorizacion

| Campo | Valor |
|---|---|
| Tipo de aplicacion | Aplicacion |
| Categoria | Musica y audio |
| Clasificacion de contenido | Completa el cuestionario (sin login, sin UGC → probablemente "Todos") |
| Publico objetivo | 13+ (o segun determine el cuestionario de clasificacion) |
| Etiquetas | podcast, audio, musica, reproductor, rss |

#### Nota de segmentacion de dispositivos

El manifest incluye launcher normal y `LEANBACK_LAUNCHER`, y marca Leanback y la
pantalla tactil como opcionales. La distribucion para Android TV se activa desde
el factor de forma de Play Console, no haciendo obligatorio Leanback en el bundle.

Antes de enviar a produccion, revisa **Reach and devices → Device catalog** en Play Console. Para esta app TV-only, manten activo el factor de forma Android TV y usa el segmento exclusivo; el release normal de telefono/tablet mantiene Leanback opcional y el bundle TV requiere Leanback.

### Distribucion exclusiva para Android TV

Play Console no elimina la seccion de factor de forma Telefono/tablet. Para
distribuir PodTV solamente en Android TV:

1. Abri **Prueba y lanza → Configuracion avanzada → Factores de forma**.
2. Junto a **Android TV**, elegi **Administrar**.
3. En **Versiones**, selecciona **Usar un segmento exclusivo para Android TV**.
4. Habilita Android TV y acepta la politica de revision.
5. Sube `app-tvRelease.aab` al segmento de Android TV.
6. Configura los paises/regiones donde estara disponible la prueba de TV.
7. Quita los paquetes y APK redundantes de telefono/tablet del segmento movil.
   La seccion movil seguira visible, pero no necesita un release activo.

El segmento exclusivo de Android TV es opcional, pero es la configuracion
correcta cuando la app esta pensada solo para televisores. No borres la app
para intentar quitar la seccion Telefono/tablet.

#### Politica de privacidad

Tenes que proporcionar una URL a una politica de privacidad. PodTV:
- No recolecta datos personales.
- No requiere cuentas ni inicio de sesion.
- Usa internet solo para obtener metadata de podcasts y audio desde feeds RSS publicos y APIs de Apple.
- No usa SDKs de analitica o rastreo.

Ejemplo de texto de politica de privacidad (publica la version final en una URL HTTPS publica):

```
PodTV no recopila, almacena ni comparte ninguna informacion personal.
La app se conecta a internet unicamente para obtener metadatos de podcasts
y audio desde feeds RSS publicos y la API de Apple Podcasts / iTunes Search.
No se utilizan cuentas de usuario, analiticas ni tecnologias de rastreo.
```

Para cambiar la URL despues del onboarding, abri **Contenido de la app →
Politica de privacidad** y elegi **Administrar**. La URL debe ser una pagina
HTTPS publica que cargue sin iniciar sesion. Publica la politica en un hosting
externo y usa esa URL final.

#### Declaracion de Noticias y revistas

PodTV es un agregador de podcasts y contenido multimedia, no una app de
noticias ni revistas. Los requisitos de Google dejan fuera de esta politica a
los agregadores multimedia. Si Play Console sigue mostrando esta declaracion,
abre el enlace directo, elegi **Editar**, volve a la primera pregunta y marca
que la app no es de noticias ni revistas:

https://play.google.com/console/developers/app/app-content/news-and-magazines

La categoria de Play se cambia en **Aumenta la cantidad de usuarios →
Presencia en Play Store → Configuracion de la tienda → Categoria de app** y debe
ser **Musica y audio**, no **Noticias y revistas**.

#### Declaraciones de Contenido de la app

Abri **Contenido de la app** desde el panel de Play Console y completa todos
los elementos bajo **Requiere atencion**:

| Declaracion | Respuesta/accion para PodTV |
|---|---|
| Politica de privacidad | Ingresa la URL HTTPS publica de la politica alojada externamente; usa **Administrar** para cambiarla despues. |
| Anuncios | **No**, PodTV no tiene anuncios ni SDK de publicidad. |
| Acceso a apps | No requiere login ni credenciales; explica que todas las funciones estan disponibles sin cuenta. |
| Publico objetivo | Selecciona el grupo etario que corresponda al contenido real; PodTV no esta dirigida a niños. |
| Clasificacion de contenido | Completa el cuestionario para cada autoridad solicitada. |
| Noticias y revistas | PodTV es un agregador de podcasts/contenido multimedia, no una app de noticias. Selecciona la opcion no aplicable/no. |
| Servicios en primer plano | Selecciona **Reproduccion de contenido multimedia** y agrega el video de demostracion. |

Para la declaracion de servicios en primer plano, explica que Media3 mantiene
la reproduccion de audio de podcasts cuando el usuario deja de interactuar
directamente con PodTV. El video debe mostrar iniciar un episodio, salir de la
app y continuar el audio mediante la sesion multimedia/controles del sistema.

#### Seccion de seguridad de datos

En Play Console, bajo **App content → Data safety**, revisa las definiciones de Google antes de enviar la declaracion. Google trata "recopilar" como transmitir datos desde la app fuera del dispositivo del usuario, incluso cuando lo hace codigo o servicios de terceros.

Para el build actual de PodTV:

- No hay login, sistema de cuentas, SDK de analitica, SDK de publicidad ni SDK de crash reporting.
- Las requests de descubrimiento/busqueda de podcasts se envian a APIs de Apple.
- Las requests RSS/feed/audio se envian a hosts de podcasts seleccionados por el usuario o mostrados por la app.
- Los terminos de busqueda ingresados por el usuario se transmiten a Apple para funcionalidad de la app.

Por esas requests de red, no elijas automaticamente "No se recopilan ni comparten datos". Completa el formulario de Seguridad de datos segun el comportamiento final del release y las definiciones de Google. Si la app final sigue sin analitica, anuncios, cuentas ni backend propio, la declaracion deberia ser acotada y vinculada a funcionalidad de la app.

---

## Subir y publicar

### 1. Crear un release

1. En Play Console, anda a **Testing → Internal testing** (o **Production** si queres ir directo a produccion — no recomendado para un primer release).
2. Hace clic en **Create new release**.
3. Bajo **App bundles**, hace clic en **Upload** y selecciona tu archivo `.aab`.
4. Completa **Release name** (ej. `0.1.1`).
5. Completa **Release notes** (ej. "Lanzamiento inicial de PodTV para Android TV.").

### 2. Revisar y publicar

1. Hace clic en **Review release**.
2. Play Console va a ejecutar verificaciones automaticas (firma, desofuscacion, compatibilidad).
3. Si hay errores o advertencias, corregilos antes de continuar.
4. Hace clic en **Start rollout to Internal testing** (o el track que elegiste).

La app va a estar disponible para testers en unas pocas horas (generalmente mas rapido para pruebas internas).

---

## Pruebas internas / cerradas / abiertas

Play Console ofrece tres tracks principales de prueba:

| Track | Quien puede acceder | Ideal para |
|---|---|---|
| **Prueba interna** | Hasta 100 testers por email | Builds rapidos, pruebas de desarrollo |
| **Prueba cerrada** | Testers por lista de email, Google Group u otra lista compatible | QA pre-lanzamiento y requisitos de acceso a produccion |
| **Prueba abierta** | Cualquiera con el link (sin limite) | Beta publica |

### Prueba cerrada — release exclusivo Android TV

1. Abri **Prueba y lanza → Pruebas cerradas**.
2. Selecciona **Administrar segmento** para el segmento exclusivo Android TV.
   No uses el segmento de telefono/tablet para esta app.
3. Crea un release y subi `app-tvRelease.aab`.
4. Selecciona los paises/regiones donde estara disponible el release.
5. Abri **Verificadores** y crea una lista de emails o selecciona un Google
   Group.
6. Agrega al menos 12 cuentas Google reales y proporciona un email o URL para
   comentarios.
7. Revisa el release y publica el rollout. El enlace de participacion aparece
   solo despues de publicar la prueba, no mientras esta en borrador.
8. Envia el enlace a los verificadores. Cada uno debe aceptar la prueba y
   permanecer inscripto continuamente durante 14 dias para el requisito de
   cuentas personales nuevas.
9. En Google TV, los verificadores deben usar la misma cuenta Google que acepto
   la prueba. Pueden abrir el enlace en un navegador y luego buscar PodTV en
   Play Store o en **Mis apps**.

Si Play muestra **0 paises/regiones**, **No hay codigos de version** o **No
disponible en Google Play**, el release todavia no esta configurado y publicado
para ese segmento. Subir un AAB por si solo no alcanza.

### Prueba interna (Primer paso recomendado)

1. Anda a **Testing → Internal testing**.
2. Bajo **Testers**, hace clic en **Create email list**.
3. Agrega tu propio email y el de miembros del equipo.
4. Crea un release y subi tu AAB.
5. Los testers van a recibir un email con un link de Play Store para instalar la app.

> **Nota para Android TV:** Los testers deben tener la misma cuenta de Google en su dispositivo TV. La app va a aparecer en la seccion "Mis apps" de Play Store en el TV.

### Prueba cerrada antes de produccion

Para cuentas de desarrollador **personales** nuevas, Google actualmente requiere una prueba cerrada con al menos **12 testers participando continuamente durante los ultimos 14 dias** antes de poder solicitar acceso a produccion. Las cuentas de organizacion y cuentas antiguas pueden tener requisitos distintos. Verifica el Dashboard y **Testing → Closed testing** en Play Console para confirmar el requisito especifico de la cuenta antes de planificar fechas de lanzamiento.

---

## Publicacion en produccion

Una vez que las pruebas estan completas:

1. Anda a **Production** en el menu izquierdo.
2. Abri el segmento de produccion exclusivo de Android TV.
3. Hace clic en **Create new release**.
4. Subi el mismo AAB de TV (o una version `tvRelease` mas nueva).
5. Completa las notas de release.
6. Hace clic en **Review release**.
7. Hace clic en **Start rollout to Production**.

Google va a revisar la app (puede tardar unas horas o unos dias para un primer lanzamiento). Una vez aprobada, va a estar disponible en Play Store para dispositivos Android TV.

---

## Actualizar la app

Para cada nueva version:

1. Incrementa `versionCode` y `versionName` en `app/build.gradle.kts`:

   ```kotlin
   defaultConfig {
       versionCode = 3   // debe ser mayor que el release anterior
       versionName = "0.2.0"
   }
   ```

2. Compila el nuevo AAB con las variables de firma release cargadas:

   ```bash
   export PODTV_KEYSTORE=/ruta/upload-keystore.jks
   export PODTV_STORE_PASS=...
   export PODTV_KEY_PASS=...
   source scripts/android-env.sh
   ./gradlew :app:bundleRelease
   ```

3. Compila el artefacto correcto para el segmento. Para TV-only, usa
   `:app:bundleTvRelease` y `app-tvRelease.aab`.
4. Crea un nuevo release en Play Console (Prueba cerrada → Produccion) y
   selecciona el segmento exclusivo Android TV.
5. Sube el AAB y configura paises/regiones.
6. Completa las notas de release en ambos idiomas:

   ```text
   <es-419>
   ...
   </es-419>
   <en-US>
   ...
   </en-US>
   ```

7. Revisa y publica.

> **Nunca reutilices un versionCode.** Cada subida a Play Console debe tener un versionCode mayor que la anterior.

---

## Solucion de problemas

| Problema | Solucion |
|---|---|
| "Upload key was used to sign an APK that was not signed by the upload key" | Tu keystore local no coincide con la clave de subida registrada en Play Console. Volve a exportar el certificado o restablece la firma de la app. |
| "Version code X has already been used" | Incrementa `versionCode` en `app/build.gradle.kts`. |
| "Your app is not using Android App Bundle" | Compila con `./gradlew :app:bundleRelease` en lugar de `assembleRelease`. |
| "App not visible on Android TV Play Store" | Asegurate de haber subido un banner de TV (1280×720), declarado `LEANBACK_LAUNCHER`, habilitado el factor Android TV, configurado paises/regiones y publicado el segmento TV. |
| "La app aparece compatible con telefonos/tablets" | Habilita el factor de forma Android TV y el segmento exclusivo. El release normal mantiene Leanback opcional; el bundle TV-only `tvRelease` requiere Leanback. |
| "No hay archivo de desofuscacion" | Este release mantiene R8 desactivado para no cambiar el comportamiento en runtime; la advertencia es informativa. Activa y prueba R8 antes de subir un mapping en una futura optimizacion. |
| "No hay simbolos nativos" | PodTV no tiene codigo nativo propio; las librerias nativas vienen de dependencias. La advertencia es informativa salvo que existan simbolos coincidentes de esas dependencias. |
| "App requires touchscreen" | PodTV ya declara `android.hardware.touchscreen` como `required="false"` en el manifest. Esto es correcto. |
| "Privacy policy required" | Agrega o cambia la URL bajo **Contenido de la app → Politica de privacidad → Administrar**. |
| "The draft release associated with the upload was deleted" | Sal de la pagina vieja, crea un release nuevo en el segmento Android TV correcto y vuelve a subir el AAB. |
| "Version code X has already been used" | Nunca reutilices el codigo, aunque el borrador anterior se haya eliminado. Incrementa el codigo de la variante y recompila. |
| "No hay paises o regiones" / "No disponible en Google Play" | Configura paises/regiones y publica el release de prueba; subir el AAB por si solo no lo hace disponible. |
| "0 verificadores aceptaron" | Agrega cuentas Google o un Google Group en la pestaña **Verificadores**, comparte el enlace de participacion y hace que cada tester lo acepte. |
| "Declaracion de servicio en primer plano" | Selecciona reproduccion multimedia, agrega el video requerido y conserva `FOREGROUND_SERVICE_MEDIA_PLAYBACK` junto con `foregroundServiceType="mediaPlayback"`. |
| "Content rating required" | Completa el cuestionario de clasificacion de contenido en Play Console bajo **App content → Content rating**. |
| Keystore perdido | Si te inscribiste en Play App Signing, contacta al soporte de Google para restablecer la clave de subida. Si no te inscribiste y perdiste el keystore, no podes actualizar la app — tenes que crear una app nueva con un application ID nuevo. |

---

## Referencia rapida — Comandos

```bash
# Cargar entorno Android
source scripts/android-env.sh

# Compilar APK release (para sideload)
./scripts/build-apk.sh release

# Compilar AAB release (para Play Store)
./gradlew :app:bundleRelease

# Compilar AAB exclusivo Android TV (para el segmento TV)
./gradlew :app:bundleTvRelease

# Inspeccionar contenido del AAB
bundletool build-apks \
  --bundle=app/build/outputs/bundle/release/app-release.aab \
  --output=app.apks \
  --ks="${PODTV_KEYSTORE:-$HOME/.android/podtv-release.keystore}" \
  --ks-pass=pass:"$PODTV_STORE_PASS" \
  --ks-key-alias=podtv \
  --key-pass=pass:"$PODTV_KEY_PASS"

# Incrementar version para el proximo release
# Editar app/build.gradle.kts:
#   versionCode = 3
#   versionName = "0.2.0"
```

---

## Checklist — Primera publicacion

- [ ] Cuenta de Google Play Developer creada y verificada
- [ ] App creada en Play Console con application ID `com.podtvcast.app`
- [ ] Play App Signing inscrito (o decision tomada de usar firma local)
- [ ] URL de politica de privacidad lista y agregada a Play Console
- [ ] Cuestionario de clasificacion de contenido completado
- [ ] Seccion de seguridad de datos completada
- [ ] Ficha de la tienda completa (descripciones, capturas, banner TV, grafico de presentacion, icono)
- [ ] Categoria de la app configurada como Musica y audio; Android TV habilitado como factor separado
- [ ] Declaracion de Noticias y revistas marcada como no aplicable
- [ ] Declaracion de servicios en primer plano completada con un video de reproduccion multimedia
- [ ] Segmento exclusivo Android TV habilitado
- [ ] Paises/regiones configurados para el release de TV
- [ ] Device catalog revisado; dispositivos no TV excluidos si este release es solo Android TV
- [ ] AAB TV compilado y probado en un dispositivo Android TV real
- [ ] Release de prueba cerrada publicado y enlace de participacion compartido
- [ ] Requisito de prueba cerrada completado (actualmente 12 testers durante 14 dias continuos para cuentas personales nuevas, si aplica)
- [ ] Release de produccion creado y enviado a revision
