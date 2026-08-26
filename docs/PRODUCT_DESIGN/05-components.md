# 05. Components

## Podcast Card

```text
Width: 220px
Artwork aspect ratio: 1 / 1
Background: #16181D
Radius: 16px
Padding: 14px
Gap: 12px
Title: 18px / 600
Subtitle: 13px / #7B808B
```

### Focus

```text
Scale: 1.06
Transition: 180ms
Border: 1px solid rgba(167,139,250,0.65)
Shadow: 0 18px 42px rgba(0,0,0,0.42)
Background: #20242B
```

## Episode Card

Similar a Podcast Card, pero puede usar layout horizontal.

```text
Height: 132px
Artwork: 96x96
Radius: 16px
Padding: 16px
Title max lines: 2
Description max lines: 2
Progress bar optional
```

## Hero Card

```text
Height: 340px
Radius: 22px
Padding: 40px
Image size: 240px to 300px
Title: 46px
Description: max 2 lines
Home actions: primary Play only
Carousel: optional bottom-right dots + right arrow, max 5 items
```

## Buttons

Todos los botones y tabs deben salir de una matriz unica de roles y estados. No inventar colores por pantalla.

### Roles

```text
Primary action:
  Uso: accion principal de una pantalla o bloque, por ejemplo Reproducir, Buscar, Seguir cuando es CTA principal.
  Color: blanco.
  No usar para seleccion persistente.

Secondary action:
  Uso: acciones disponibles pero no principales, por ejemplo Agregar a biblioteca, Agregar a Escuchando, Volver, Limpiar cache.
  Color: superficie negra/oscura con borde sutil.

Selection:
  Uso: tab, filtro, chip o modo activo.
  Color: violeta.
  No usar para accion primaria momentanea.

Icon utility:
  Uso: transporte, volumen, menu contextual, ordenar, limpiar, mover.
  Color: transparente con icono gris/blanco.

Playback primary:
  Uso: play/pause circular del mini player y player fullscreen.
  Color: blanco en play y pause; el estado se comunica con el icono.
```

### Estados comunes

```text
Default: estado navegable sin foco.
Focused: estado bajo D-Pad/puntero; siempre debe tener borde violeta visible.
Pressed: feedback mientras se ejecuta la accion.
Selected: estado persistente de tabs/chips/filtros; siempre violeta.
Disabled: baja opacidad, sin foco accionable.
Loading: conserva dimensiones del boton; spinner o indicador dentro del boton.
```

En Android TV Compose, los botones compactos y pills dentro de rails no deben aumentar de escala si eso provoca clipping vertical u horizontal. En esos casos se mantiene `focusedScale = 1.0` y el estado de foco se comunica con borde y fondo.

### Primary

```text
Background: #FFFFFF
Text: #09090B
Icon: #09090B
Height compact app: 32px
Height large variant: 52px
Padding compact app: 0 14px
Padding large variant: 0 22px
Radius compact app: 8px
Radius large variant: 14px
Icon size compact app: 14px
Icon size large variant: 20px
Font: label semibold
Border: none

Focused background: #FFFFFF
Focused text/icon: #09090B
Focused border: 1px solid #A78BFA
Focused scale: 1.0

Pressed background: #D9D9DF
Pressed text/icon: #09090B

Loading background: #FFFFFF
Loading text/icon: #09090B
Loading spinner: #09090B

Disabled background: rgba(255,255,255,0.18)
Disabled text/icon: rgba(255,255,255,0.36)
Disabled cursor/focus: none
```

### Secondary

```text
Background: rgba(17,22,29,0.45)
Border: 1px solid rgba(255,255,255,0.14)
Text: #FFFFFF
Icon: #FFFFFF
Height compact app: 32px
Height large variant: 52px
Padding compact app: 0 14px
Padding large variant: 0 22px
Radius compact app: 8px
Radius large variant: 14px
Icon size compact app: 14px
Icon size large variant: 20px
Font: label semibold

Focused background: rgba(17,22,29,0.80)
Focused border: 1px solid rgba(167,139,250,0.72)
Focused text/icon: #FFFFFF
Focused scale: 1.0

Pressed background: #151A22
Pressed border: 1px solid rgba(255,255,255,0.26)
Pressed text/icon: #FFFFFF

Loading background: rgba(17,22,29,0.45)
Loading border: 1px solid rgba(255,255,255,0.14)
Loading text/icon/spinner: #FFFFFF

Disabled background: rgba(255,255,255,0.045)
Disabled border: 1px solid rgba(255,255,255,0.07)
Disabled text/icon: #555A64
Disabled cursor/focus: none
```

### Tabs And Filter Chips

Tabs y filtros comunican seleccion persistente, por eso usan violeta solo cuando estan seleccionados. El foco D-Pad no convierte un item en primario: solo suma borde violeta y un fondo mas claro.

```text
Default background: #16181D
Default border: 1px solid rgba(255,255,255,0.12)
Default text/icon: #FFFFFF

Focused background: #20242B
Focused border: 1px solid #A78BFA
Focused text/icon: #FFFFFF

Selected background: #8B5CF6
Selected border: 1px solid #8B5CF6
Selected text/icon: #FFFFFF

Selected + focused background: #A78BFA
Selected + focused border: 1px solid #A78BFA
Selected + focused text/icon: #FFFFFF

Pressed background: #252A33
Selected pressed background: #7C3AED
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon: #555A64
```

### Icon Button

```text
Size: 48px
Radius: 14px
Icon: 22px
Background default: transparent
Icon default: #B8BCC7
Border default: 1px solid transparent

Hover background: rgba(255,255,255,0.10)
Hover icon: #FFFFFF

Focused background: rgba(255,255,255,0.12)
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused glow: 0 0 0 4px rgba(139,92,246,0.18)
Focused scale: 1.04

Pressed background: rgba(255,255,255,0.16)
Pressed icon: #FFFFFF
Pressed scale: 0.96

Active background: rgba(139,92,246,0.18)
Active icon: #A78BFA
Active border: 1px solid rgba(167,139,250,0.36)

Disabled background: transparent
Disabled icon: #555A64
Disabled border: 1px solid transparent
Disabled cursor/focus: none
```

### Search Button / Search Field

Usar esta especificacion para la busqueda del header, tanto si se implementa como input como si se implementa como boton que abre una pantalla de busqueda.

```text
Height: 56px
Width: min(720px, 100%)
Min width on TV: 320px
Radius: 18px
Padding: 0 20px
Gap: 12px
Icon: Search, 22px
Font: 15px / 500

Default background: #16181D
Default border: 1px solid transparent
Default text: #FFFFFF
Default placeholder: #9BA0AA
Default icon: #B8BCC7

Hover background: #1B1E24
Hover border: 1px solid transparent
Hover text: #FFFFFF
Hover placeholder: #B8BCC7
Hover icon: #FFFFFF

Focused background: #20242B
Focused border: 1px solid rgba(167,139,250,0.72)
Focused glow: 0 0 0 4px rgba(139,92,246,0.18)
Focused text: #FFFFFF
Focused placeholder: #9BA0AA
Focused icon: #FFFFFF
Focused cursor: #A78BFA

Pressed background: #252A33
Pressed text/icon: #FFFFFF

Disabled background: rgba(255,255,255,0.045)
Disabled border: 1px solid transparent
Disabled text/icon/placeholder: #555A64
```

### Play Button

Usar para el boton principal de reproducir en Hero, Podcast Detail, Episode Detail y Player. En player circular, `Play` y `Pause` comparten la misma superficie blanca; cambia el icono, no el color. Esto evita que el violeta compita con tabs/chips seleccionados.

```text
Size in player: 56px x 56px
Height outside player: 52px
Min width outside player: 132px
Radius in player: 999px
Radius outside player: 14px
Padding outside player: 0 22px
Icon: play-filled
Icon size: 22px in player, 20px outside player
Font outside player: 15px / 650
Gap outside player: 10px

Default background: #FFFFFF
Default text/icon: #09090B
Default border: none

Hover background: #F4F4F5
Hover text/icon: #09090B

Focused background: #FFFFFF
Focused text/icon: #09090B
Focused border: 1px solid #A78BFA
Focused glow: 0 0 0 4px rgba(139,92,246,0.22)
Focused scale: 1.0

Pressed background: #D9D9DF
Pressed text/icon: #09090B

Loading background: #FFFFFF
Loading spinner: #09090B
Loading text/icon: #09090B

Disabled background: rgba(255,255,255,0.18)
Disabled text/icon: rgba(255,255,255,0.36)
Disabled cursor/focus: none
```

Los textos dentro de cards o rows enfocados deben conservar contraste alto. No usar colores heredados que puedan cambiar a negro o violeta oscuro sobre superficies grises.

Los spinners de carga asociados a una portada deben renderizarse como overlay sobre esa portada, nunca como un segundo cuadrado adyacente del mismo tamano.

### Pause Button

Pause usa la misma matriz de `Play Button`. La diferencia visual es el icono `pause-filled`; no debe usar fondo violeta.

### Playback Utility Buttons

Usar para rewind 15s, forward 30s, queue, speed, device, more, volume y transcript.

```text
Size: 44px x 44px
Radius: 14px
Icon size: 22px
Border default: 1px solid transparent

Default background: transparent
Default icon: #FFFFFF

Hover background: rgba(255,255,255,0.10)
Hover icon: #FFFFFF

Focused background: rgba(255,255,255,0.12)
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused glow: 0 0 0 4px rgba(139,92,246,0.18)
Focused scale: 1.04

Pressed background: rgba(255,255,255,0.16)
Pressed icon: #FFFFFF
Pressed scale: 0.96

Active background: rgba(139,92,246,0.18)
Active icon: #A78BFA
Active border: 1px solid rgba(167,139,250,0.36)

Disabled background: transparent
Disabled icon: #555A64
Disabled border: 1px solid transparent
Disabled cursor/focus: none
```

### Button Icon Rules

```text
Use filled icons only for primary playback states:
  play-filled
  pause-filled

Use outline/line icons for utility actions:
  search
  rewind-15
  forward-30
  plus
  check
  heart
  download
  more-horizontal
  list-music
  settings
  user
  home
  library
  compass

Icon stroke width: 2px
Icon stroke linecap: round
Icon stroke linejoin: round
Do not mix multiple icon styles in the same screen.
Do not use emojis as icons.
Do not use multicolor icons except cover artwork.
```

## Category Pills

```text
Height: 46px
Padding horizontal: 24px
Radius: 999px
Active background: #FFFFFF
Active text: #09090B
Inactive background: #16181D
Inactive text: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.65)
```

## Progress Bar

```text
Height: 4px
Radius: 999px
Track: rgba(255,255,255,0.16)
Fill: #8B5CF6
Focused fill: #A78BFA
```

## Metadata Chip

Usar solo cuando aporta valor.

```text
Height: 28px
Padding: 0 10px
Radius: 999px
Background: rgba(255,255,255,0.08)
Text: #B8BCC7
Font size: 13px
```

## Modal

```text
Width: 560px
Radius: 22px
Padding: 28px
Background: #16181D
Border: 1px solid rgba(255,255,255,0.10)
Backdrop: rgba(0,0,0,0.62)
```

## Skeleton

```text
Background: linear-gradient(
  90deg,
  rgba(255,255,255,0.06),
  rgba(255,255,255,0.10),
  rgba(255,255,255,0.06)
)
Animation duration: 1200ms
```

## Empty State

Debe ser sobrio y accionable.

```text
Title: claro y corto
Body: maximo 2 lineas
Primary action: una sola
Optional icon: lineal, 40px, #7B808B
```

## Error State

```text
No usar rojo como fondo dominante.
Usar texto claro, mensaje directo y accion de reintentar.
Mostrar codigo tecnico solo en detalles expandibles.
```
