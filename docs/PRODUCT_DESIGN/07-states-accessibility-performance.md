# 07. States, Accessibility And Performance

## Loading

El loading debe ser localizado. Evitar pantallas vacias completas salvo en primer arranque.

```text
Initial app load:
  Logo centrado
  Background #09090B
  Indicador sutil

Content loading:
  Skeletons con dimensiones finales
  No layout shift

Image loading:
  Placeholder color #16181D
  Fade in 160ms
```

## Empty States

Ejemplos:

```text
Biblioteca vacia:
  Title: Todavia no guardaste podcasts
  Body: Explora recomendaciones y guarda tus favoritos para volver rapido.
  Action: Explorar podcasts

Busqueda sin resultados:
  Title: No encontramos resultados
  Body: Proba con otro podcast, episodio o autor.
  Action: Limpiar busqueda

Escuchando vacio:
  Title: Escuchando esta vacio
  Body: Agrega episodios para escucharlos despues.
  Action: Ver recomendaciones
```

## Error States

```text
Network:
  No pudimos cargar el contenido.
  Reintentar

Playback:
  No pudimos reproducir este episodio.
  Probar de nuevo

Auth:
  Tu sesion expiro.
  Iniciar sesion
```

## Accessibility

### Contraste

- Texto principal sobre fondos oscuros debe cumplir contraste alto.
- Texto terciario no debe usarse para informacion critica.
- El foco debe ser visible para personas con baja vision.
- Titulos de podcast, episodios, labels de ajustes y valores numericos deben definir color explicito; no confiar en defaults del tema si la superficie es oscura.
- En rows enfocados, el texto debe permanecer blanco o gris claro. Nunca negro ni violeta oscuro sobre gris.

### Tamano

```text
Minimum readable text on TV: 13px
Recommended body: 15px
Recommended card title: 18px
Buttons: 15px minimum
Touch/click target equivalent: 48px minimum
```

### Lectura a distancia

- Evitar parrafos largos.
- Limitar descripciones a 2 o 3 lineas.
- Usar titulos claros.
- Evitar texto fino sobre imagen.

### Screen Reader

Cada card debe anunciar:

```text
Tipo de contenido
Titulo
Podcast o autor
Duracion/progreso si aplica
Accion principal
```

Ejemplo:

```text
Episodio, La historia del sonido, Radio Futuro, 42 minutos, 18 minutos restantes, presiona seleccionar para continuar.
```

## Performance

### Objetivos

```text
Initial render: menos de 2s en hardware TV medio
Focus response: menos de 80ms
Route transition: menos de 300ms
Image decode: lazy loading por filas
Audio start: feedback visual inmediato
```

### Imagenes

- Usar tamanos adaptados.
- Evitar cargar todas las filas al inicio.
- Precargar hero y primera fila.
- Lazy load para filas fuera de viewport.

### Reproduccion

- El estado de audio debe estar desacoplado de la pantalla actual.
- Cambiar de pantalla no debe cortar audio.
- El mini player debe reflejar cambios de estado en tiempo real.
- El player debe usar atributos de audio de media/speech y volumen inicial audible.
- Si la barra de progreso avanza, debe existir salida de audio salvo que el dispositivo o emulador este silenciado.
- El guardado de progreso/historial debe vivir con el reproductor global, no depender de que el usuario este en pantalla full player.

## Internacionalizacion

- Todo texto visible debe venir de recursos de strings.
- Cada clave nueva debe existir en `values`, `values-es`, `values-fr`, `values-pt`, `values-ja` y `values-zh`.
- Evitar mezclar idiomas en el fallback. `values` funciona como ingles por defecto.

## Validacion

```text
Unit tests: ./gradlew testDebugUnitTest
Functional + visual TV smoke: scripts/run-tests.sh --start-emulator --functional --visual
```

El smoke funcional debe verificar que el reloj del emulador no este atrasado respecto del host, instalar la app, abrir Home directo, fallar si aparece onboarding, navegar con D-Pad a Explore, validar que los rails de Apple top charts no esten vacios, abrir detalle de podcast, validar que el foco no quede en el sidebar, bajar al primer episodio, abrir `Episode Detail`, validar las acciones `Agregar a Escuchando` y `Descripcion del episodio`, iniciar reproduccion sin abandonar esa pantalla y capturar screenshots en `build/test-results/visual`.

Capturas esperadas del smoke:

```text
build/test-results/visual/home.png
build/test-results/visual/explore.png
build/test-results/visual/podcast-detail.png
build/test-results/visual/podcast-first-episode.png
build/test-results/visual/episode-detail.png
build/test-results/visual/episode-playing.png
```

Comprobaciones funcionales minimas:

```text
- No aparece wizard/onboarding en primer arranque.
- Home muestra shell, busqueda y contenido o empty state esperado.
- El reloj del emulador esta a menos de 5 minutos del host; si no, los requests HTTPS a Apple pueden fallar por OCSP/certificados.
- Explore muestra podcasts reales en `Populares esta semana` y no el empty state `No hay podcasts por ahora`.
- Explore queda con foco en contenido, no en sidebar.
- Podcast Detail muestra Seguir/Dejar de seguir y mantiene foco en contenido.
- La primera fila de episodios recibe foco sin clipping visible.
- El menu no duplica episodios recientes; esos episodios se consultan desde `Historial`.
- El mini player ocupa todo el ancho de la ventana y solo se arma como destino de foco desde `Configuracion`, el ultimo rail de Home o el final de un contenido desplazable.
- Seleccionar episodio abre Episode Detail antes del player fullscreen.
- La reproduccion muestra estado activo y controles reales del player.
```

## Calidad

Checklist antes de entregar:

```text
[ ] Navegable 100% con D-Pad.
[ ] Foco visible en todos los elementos interactivos.
[ ] Sin texto cortado en 720p, 1080p y 4K.
[ ] Mini player no tapa acciones principales.
[ ] Loading no produce layout shift.
[ ] Hero mantiene contraste legible.
[ ] Cards no cambian el layout al enfocarse.
[ ] Back funciona de manera predecible.
[ ] Audio sigue activo al navegar.
[ ] Historial se actualiza aunque el usuario no abra el player fullscreen.
[ ] Estados empty/error estan disenados.
[ ] No aparece onboarding en primer arranque.
[ ] No hay botones visibles sin accion implementada.
[ ] Botones, tabs y chips respetan roles: primario blanco, secundario oscuro/outline, seleccionado violeta, foco con borde violeta.
[ ] Todas las claves de strings estan cubiertas en locales soportadas.
[ ] `scripts/run-tests.sh --functional --visual` pasa en el emulador Android TV.
```
