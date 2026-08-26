# 02. Visual Language

## Direccion visual

La interfaz debe sentirse como una app premium de entretenimiento. El estilo combina YouTube Music, Pocket Casts, Apple TV, Spotify TV y Material Design 3, pero sin copiar literalmente ninguna de esas marcas.

```text
La estetica final debe sentirse como una combinacion de:

45% YouTube Music
25% Pocket Casts
15% Apple TV
10% Spotify TV
5% Material Design 3
```

## Paleta

```text
Background principal: #09090B
Sidebar: #0D0E12
Surface principal: #111217
Cards: #16181D
Cards hover: #20242B
Cards active: #252A33
Separadores: rgba(255,255,255,0.06)
Separadores fuertes: rgba(255,255,255,0.12)

Texto principal: #FFFFFF
Texto secundario: #B8BCC7
Texto terciario: #7B808B
Texto deshabilitado: #555A64

Accent: #8B5CF6
Accent hover: #A78BFA
Accent pressed: #7C3AED
Accent soft: rgba(139,92,246,0.18)
Focus ring: #A78BFA

Boton primario background: #FFFFFF
Boton primario texto: #09090B
Boton primario hover background: #F4F4F5
Boton primario pressed background: #D9D9DF
Boton primario disabled background: rgba(255,255,255,0.18)
Boton primario disabled texto/icono: rgba(255,255,255,0.36)
Boton secundario background: rgba(255,255,255,0.08)
Boton secundario hover background: rgba(255,255,255,0.13)
Boton secundario pressed background: rgba(255,255,255,0.18)
Boton secundario border: rgba(255,255,255,0.14)
Boton secundario hover border: rgba(255,255,255,0.22)
Boton secundario disabled background: rgba(255,255,255,0.045)
Boton secundario disabled border: rgba(255,255,255,0.07)
Boton secundario texto: #FFFFFF
Boton secundario disabled texto/icono: #555A64

Icono primario: #FFFFFF
Icono secundario: #B8BCC7
Icono terciario: #7B808B
Icono activo: #FFFFFF
Icono accent: #8B5CF6
Icono focus: #A78BFA
Icono disabled: #555A64

Search background: #16181D
Search hover background: #1B1E24
Search focus background: #20242B
Search text: #FFFFFF
Search placeholder: #9BA0AA
Search icon default: #B8BCC7
Search icon focus: #FFFFFF
Search cursor: #A78BFA

Playback play button background: #FFFFFF
Playback play button icon: #09090B
Playback play button hover: #F4F4F5
Playback play button pressed: #D9D9DF
Playback pause active background: #A78BFA
Playback pause active icon: #09090B
Playback control icon default: #FFFFFF
Playback control icon hover: #FFFFFF
Playback control background hover: rgba(255,255,255,0.10)
Playback control background pressed: rgba(255,255,255,0.16)
Playback control disabled icon: #555A64

Error: #EF4444
Warning: #F59E0B
Success: #22C55E
```

## Reglas de color

- Usar negro profundo como base.
- Usar violeta solo como acento, foco o identidad.
- No llenar la pantalla con violeta.
- No usar degradados multicolor llamativos.
- Los degradados deben venir de la portada o del contenido destacado.
- Evitar sombras pesadas.
- Evitar bordes blancos evidentes.
- No inventar colores nuevos para botones, busqueda, iconos o controles de reproduccion.
- Todo estado interactivo debe usar los tokens definidos en esta paleta.
- En superficies oscuras, los textos principales deben definir color explicito `#FFFFFF`; no depender del color por defecto del tema.
- En elementos enfocados, el color de texto no debe cambiar a negro ni violeta oscuro salvo que el fondo sea claro y cumpla contraste.

## Matriz de estados interactivos

Esta matriz es obligatoria. Si un componente no especifica un color propio, debe heredar de esta tabla.

Roles:
- Blanco = accion primaria inmediata.
- Violeta = seleccion persistente, acento o foco.
- Oscuro con borde = accion secundaria.
- Transparente = icono utilitario.

```text
Primary Button
Default background: #FFFFFF
Default text/icon: #09090B
Focused background: #FFFFFF
Focused text/icon: #09090B
Focused ring: 1px solid #A78BFA
Focused scale: 1.0
Pressed background: #D9D9DF
Pressed text/icon: #09090B
Disabled background: rgba(255,255,255,0.18)
Disabled text/icon: rgba(255,255,255,0.36)
Disabled border: none

Secondary Button
Default background: rgba(17,22,29,0.45)
Default text/icon: #FFFFFF
Default border: 1px solid rgba(255,255,255,0.14)
Focused background: rgba(17,22,29,0.80)
Focused text/icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused scale: 1.0
Pressed background: #151A22
Pressed text/icon: #FFFFFF
Pressed border: 1px solid rgba(255,255,255,0.26)
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon: #555A64
Disabled border: 1px solid rgba(255,255,255,0.07)

Icon Button
Default background: transparent
Default icon: #B8BCC7
Hover background: rgba(255,255,255,0.10)
Hover icon: #FFFFFF
Focused background: rgba(255,255,255,0.12)
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused glow: 0 0 0 4px rgba(139,92,246,0.18)
Pressed background: rgba(255,255,255,0.16)
Pressed icon: #FFFFFF
Active background: rgba(139,92,246,0.18)
Active icon: #A78BFA
Disabled background: transparent
Disabled icon: #555A64

Tab / Filter Chip
Default background: #16181D
Default text/icon: #FFFFFF
Default border: 1px solid rgba(255,255,255,0.12)
Focused background: #20242B
Focused text/icon: #FFFFFF
Focused border: 1px solid #A78BFA
Selected background: #8B5CF6
Selected text/icon: #FFFFFF
Selected border: 1px solid #8B5CF6
Selected focused background: #A78BFA
Selected pressed background: #7C3AED
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon: #555A64

Search Field
Default background: #16181D
Default text: #FFFFFF
Default placeholder: #9BA0AA
Default icon: #B8BCC7
Hover background: #1B1E24
Hover icon: #FFFFFF
Focused background: #20242B
Focused text: #FFFFFF
Focused placeholder: #9BA0AA
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Focused cursor: #A78BFA
Disabled background: rgba(255,255,255,0.045)
Disabled text/icon/placeholder: #555A64

Playback Primary Play/Pause Button
Default background: #FFFFFF
Default icon: #09090B
Focused background: #F4F4F5
Focused ring: 1px solid #A78BFA
Pressed background: #D9D9DF
Pause uses the same background; only the icon changes.
Disabled background: rgba(255,255,255,0.18)
Disabled icon: rgba(255,255,255,0.36)

Playback Secondary Controls
Default background: transparent
Default icon: #FFFFFF
Hover background: rgba(255,255,255,0.10)
Hover icon: #FFFFFF
Focused background: rgba(255,255,255,0.12)
Focused icon: #FFFFFF
Focused border: 1px solid rgba(167,139,250,0.72)
Pressed background: rgba(255,255,255,0.16)
Pressed icon: #FFFFFF
Disabled background: transparent
Disabled icon: #555A64
```

## Logo

```text
Logo minimalista.

Compuesto por:

- isotipo con barras verticales simulando ondas de audio;
- color violeta #8B5CF6;
- nombre de la aplicacion en blanco;
- geometria simple;
- sin degradados complejos;
- sin mascota;
- sin ilustracion literal de microfono si se puede evitar.

Debe recordar ligeramente a Spotify, Pocket Casts o una app moderna de streaming.
```

## Tipografia

Usar una tipografia sans moderna. Recomendadas:

- Inter;
- Google Sans;
- Roboto;
- SF Pro si el entorno lo permite.

```text
Display / Hero Title
Size: 46px
Weight: 700
Line height: 1.05
Letter spacing: 0

Screen Title
Size: 34px
Weight: 700
Line height: 1.12
Letter spacing: 0

Section Title
Size: 22px
Weight: 650
Line height: 1.2
Letter spacing: 0

Card Title
Size: 18px
Weight: 600
Line height: 1.25
Letter spacing: 0

Body
Size: 15px
Weight: 400
Line height: 1.45
Letter spacing: 0

Caption
Size: 13px
Weight: 400
Line height: 1.35
Letter spacing: 0
```

## Bordes

```text
Cards: 16px
Botones: 14px
Banner: 22px
Search: 18px
Pills: 999px
Modals: 22px
Mini Player: 0px si esta pegado al borde inferior
```

## Espaciado

```text
Margen externo TV: 64px
Sidebar width: 96px collapsed / 280px expanded
Header padding: 32px
Section gap: 36px
Card gap: 20px
Card padding: 16px
Panel padding: 24px
Hero padding: 40px
Button horizontal padding: 22px
Pill horizontal padding: 24px
```

## Densidad visual

La interfaz debe priorizar el espacio en blanco. Nunca intentar llenar toda la pantalla con contenido. Debe existir aire entre secciones, margenes amplios y una jerarquia visual marcada. La sensacion general debe ser la de una aplicacion premium similar a Apple TV, YouTube Music o Netflix, evitando el aspecto de una grilla saturada.

## Elevacion

```text
Default:
box-shadow: none

Focused card:
box-shadow: 0 18px 42px rgba(0,0,0,0.42), 0 0 0 1px rgba(167,139,250,0.55)

Hero:
box-shadow: inset 0 -80px 120px rgba(0,0,0,0.38)

Mini player:
backdrop-filter: blur(24px)
background: rgba(13,14,18,0.78)
border-top: 1px solid rgba(255,255,255,0.08)
```

## Imagenes

- Las portadas deben verse grandes, nitidas y con buen contraste.
- No usar placeholders genericos cuando hay imagen real.
- Las portadas cuadradas deben mantener `aspect-ratio: 1 / 1`.
- Las imagenes hero pueden recortarse, pero nunca deben ocultar el objeto principal.
- El hero puede usar un degradado derivado de la portada.

## Do

- Usar superficies oscuras cercanas al negro.
- Mantener margenes amplios.
- Usar foco muy claro.
- Dar protagonismo a una recomendacion principal.
- Usar animacion breve y suave.

## Don't

- No usar cards dentro de cards.
- No usar hero tipo landing page.
- No usar fondos con orbes decorativos.
- No usar texto gigante dentro de paneles compactos.
- No usar paleta monotono-violeta.
- No saturar la pantalla con filas infinitas visibles al mismo tiempo.
