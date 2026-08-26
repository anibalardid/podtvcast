# 03. Layout And Navigation

## Estructura global

```text
App Shell

- Sidebar izquierda
- Header superior
- Contenido principal scrollable vertical
- Mini player inferior persistente
- Overlay modal opcional para acciones secundarias
```

## Grid base

```text
Viewport base: 1920x1080
Safe area horizontal: 64px
Safe area vertical: 48px
Sidebar collapsed: 96px
Content left offset: 128px
Main content max width: none, usar ancho disponible
Mini player height: 90px
```

## Sidebar

La sidebar debe ser simple, oscura y persistente. Puede estar colapsada por defecto y expandirse al recibir foco.

### Items

- Home
- Explorar
- Categorias
- Suscripciones
- Biblioteca
- Descargas
- Historial
- Buscar
- Configuracion

### Visual

```text
Background: #0D0E12
Width collapsed: 96px
Width expanded: 280px
Padding: 24px
Icon size: 24px
Item height: 56px
Item radius: 14px
Active background: rgba(255,255,255,0.10)
Active icon/text: #FFFFFF
Inactive icon/text: #7B808B
Accent indicator: #8B5CF6
```

### Comportamiento

- Si el foco entra en la sidebar, puede expandirse con transicion de 180ms.
- El item activo debe ser visible incluso cuando no tiene foco.
- El foco sobre un item debe mostrar fondo mas claro y/o borde violeta.
- Back desde la primera columna de contenido vuelve a la sidebar.
- Cada item del sidebar debe tener ruta o estado propio. No marcar varias opciones como activas por compartir la misma ruta interna.
- Al navegar desde Home hacia una categoria, Explore, Biblioteca, Historial, Descargas o Configuracion, el foco inicial debe quedar en el contenido principal de esa seccion, no en "Inicio".

## Header

Header superior con busqueda y acciones de usuario.

```text
Height: 96px
Padding top: 24px
Padding sides: 32px
Search max width: 720px
Avatar size: 42px
```

Solo deben mostrarse controles funcionales. Flechas back/forward, perfil desplegable u otros indicadores sin accion real deben omitirse hasta que existan rutas/menus implementados y accesibles por D-Pad.

## Search

La busqueda debe sentirse premium y central.

```text
Placeholder:
Buscar podcasts, episodios, autores...

Height: 56px
Radius: 18px
Background: #16181D
Hover background: #1B1E24
Border: 1px solid transparent
Icon: Search left, 22px, #B8BCC7
Text: #FFFFFF
Placeholder: #9BA0AA
Cursor: #A78BFA
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused background: #20242B
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon/placeholder: #555A64
```

En TV, abrir busqueda debe activar teclado del sistema o una pantalla dedicada con filas de resultados.

### Search Button

Si la busqueda se implementa como boton antes de abrir el teclado, debe usar exactamente estos estados.

```text
Size: height 56px, width auto, min-width 320px, max-width 720px
Radius: 18px
Padding: 0 20px
Gap: 12px
Default background: #16181D
Default border: 1px solid transparent
Default text: #9BA0AA
Default icon: Search, 22px, #B8BCC7
Hover background: #1B1E24
Hover text: #FFFFFF
Hover icon: #FFFFFF
Focused background: #20242B
Focused text: #FFFFFF
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused glow: 0 0 0 4px rgba(139,92,246,0.18)
Pressed background: #252A33
Pressed text/icon: #FFFFFF
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon: #555A64
```

## Home Layout

```text
Main content:

1. Header
2. Hero banner
3. Continue listening
4. Category pills
5. Featured rows
6. New episodes
7. Editorial collections
```

## Hero Banner

```text
Height: 340px
Radius: 22px
Padding: 40px
Layout:
  Left: cover artwork / visual asset
  Center: metadata, title, description, primary action
  Right: optional ambient art or fade, plus bottom-right carousel indicator when multiple items exist

Background:
  gradient based on cover colors
  dark overlay for contrast

Actions:
  Primary: Play
  Secondary: none in Home hero
  Tertiary: none in Home hero

Carousel:
  Max items: 5
  D-Pad Right: advance to next item and wrap from last to first
  D-Pad Left: do not intercept; sidebar navigation keeps priority
  Indicator: bottom-right dots plus right arrow
```

El hero debe estar cerca del primer viewport pero dejar ver el inicio de la siguiente seccion para que la pantalla no parezca bloqueada.

## Rows

Las filas horizontales son el patron principal.

```text
Section title top
Horizontal card rail
Optional "Ver todo" como ultimo tile del rail solo cuando exista una pantalla de listado completo. Home Trends y Home Recomendados no muestran este tile.
Gap: 20px
Scroll behavior: snap or smooth focus-follow
```

## Mini Player

Persistente cuando hay audio activo.

```text
Position: fixed bottom
Height: 90px
Background: rgba(13,14,18,0.78)
Backdrop blur: 24px
Border top: rgba(255,255,255,0.08)

Columns:
1. Now playing info
2. Playback controls
3. Queue and speed
```

### Now Playing

- portada pequena 56x56;
- titulo episodio;
- nombre podcast;
- progreso textual opcional.

### Playback Controls

- rewind 15s;
- play/pause;
- forward 30s;
- progress bar.

No mostrar botones sin accion implementada en la barra inferior. Si un icono de ajustes, cast, dispositivo o volumen no funciona, debe omitirse hasta que exista comportamiento real.
Los controles de velocidad/Escuchando no deben robar foco al navegar horizontalmente por rails; cada rail debe tener un destino final propio, por ejemplo un tile "Ver todo".

### Playback Controls Visual Spec

```text
Container height: 64px
Controls gap: 14px
Secondary control size: 44px
Primary play/pause size: 56px
Radius secondary controls: 14px
Radius play/pause: 999px

Rewind 15s icon:
  Icon: rotate-ccw or replay-15
  Default color: #FFFFFF
  Disabled color: #555A64

Forward 30s icon:
  Icon: rotate-cw or forward-30
  Default color: #FFFFFF
  Disabled color: #555A64

Play button:
  Icon: play-filled
  Background default: #FFFFFF
  Icon default: #09090B
  Hover background: #F4F4F5
  Focus ring: 1px solid #A78BFA
  Focus glow: 0 0 0 4px rgba(139,92,246,0.22)
  Pressed background: #D9D9DF
  Disabled background: rgba(255,255,255,0.18)
  Disabled icon: rgba(255,255,255,0.36)

Pause button while audio is playing:
  Icon: pause-filled
  Background default: #A78BFA
  Icon default: #09090B
  Hover background: #BCA7FF
  Focus ring: 1px solid #FFFFFF
  Focus glow: 0 0 0 4px rgba(139,92,246,0.26)
  Pressed background: #8B5CF6
  Disabled background: rgba(255,255,255,0.18)
  Disabled icon: rgba(255,255,255,0.36)

Secondary playback buttons:
  Background default: transparent
  Icon default: #FFFFFF
  Hover background: rgba(255,255,255,0.10)
  Hover icon: #FFFFFF
  Focus background: rgba(255,255,255,0.12)
  Focus border: 1px solid rgba(167,139,250,0.72)
  Pressed background: rgba(255,255,255,0.16)
  Disabled background: transparent
  Disabled icon: #555A64
```

## Responsive TV

```text
720p:
  Reduce hero height to 280px
  Card width: 180px
  Hide secondary metadata where needed

1080p:
  Base layout
  Card width: 220px

4K:
  Scale layout spacing moderately
  Card width: 280px
  Do not scale fonts directly with viewport width
```

## Safe Areas

- Nunca colocar texto critico pegado al borde.
- Mantener controles principales dentro de safe area.
- El mini player puede tocar borde inferior, pero su contenido debe tener padding lateral amplio.
