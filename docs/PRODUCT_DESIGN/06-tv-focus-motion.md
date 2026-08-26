# 06. TV Focus And Motion

## Navegacion D-Pad

La app debe poder usarse completamente con:

- Up;
- Down;
- Left;
- Right;
- Select;
- Back;
- Play/Pause si el control lo incluye.

## Reglas de foco

```text
Foco visible siempre.
Nunca depender solo de color.
El elemento enfocado debe escalar y elevarse.
El foco no debe cambiar el layout global.
El foco no debe tapar texto importante.
El foco no debe saltar al sidebar despues de ejecutar una accion dentro del contenido.
El foco inicial de cada pantalla debe estar en la accion o contenido principal de esa pantalla.
```

## Comportamiento por zonas

### Sidebar

- Up/Down cambia item.
- Right entra al contenido principal.
- Select navega a la seccion.

### Filas horizontales

- Left/Right cambia card.
- Up/Down cambia fila.
- Select abre detalle o reproduce segun contexto.
- Back vuelve al nivel anterior o sidebar.

Cuando una category pill de Home abre Explore, el foco debe caer en el listado/hero de la categoria abierta. El sidebar puede indicar la seccion activa, pero no debe robar foco.

Los headers de seccion no deben contener acciones inaccesibles por D-Pad. Si existe "Ver todo", debe ser un elemento enfocable dentro del rail.

### Hero

- Right rota el carrusel del hero cuando hay mas de un item, con wrap del ultimo al primero.
- Left no se intercepta en el hero; debe mantener la salida al sidebar.
- Down va a la primera fila de contenido.
- Select ejecuta la accion primaria de reproducir.

### Mini Player

- Puede recibir foco desde Down cuando el usuario esta en la ultima zona visible.
- Select abre Full Screen Player.
- Play/Pause controla reproduccion directamente.

## Focus Ring

```text
Color: #A78BFA
Width: 1px
Glow: 0 0 24px rgba(139,92,246,0.24)
Scale: 1.04 to 1.06 for cards
Scale: 1.0 to 1.02 for buttons, evitando clipping
Duration: 180ms
Easing: cubic-bezier(0.2, 0.8, 0.2, 1)
```

## Motion

Toda la UI debe sentirse fluida pero sobria.

```text
General transition: 160ms to 220ms
Focus transition: 180ms
Route transition: 220ms
Modal transition: 180ms
Mini player transition: 200ms
No bounce
No elastic animation
No slow fades
```

## Animaciones permitidas

- fade + slight translate para entradas;
- scale suave para foco;
- progreso animado lineal;
- skeleton shimmer;
- sidebar width transition;
- mini player slide up/down.

## Animaciones prohibidas

- rebotes;
- rotaciones decorativas;
- parallax exagerado;
- fondos con blobs;
- loading spinners gigantes;
- animaciones que duren mas de 300ms sin razon.

## Scroll

```text
Vertical scroll:
  debe seguir el foco con margen superior/inferior.

Horizontal rail:
  debe avanzar por card.
  mantener parcialmente visible la siguiente card cuando sea posible.
```

## Seleccion

Select debe tener feedback inmediato:

- scale pressed leve;
- background mas oscuro/claro;
- accion ejecutada en menos de 100ms visuales;
- si tarda, mostrar loading local.

## Back

Orden recomendado:

1. Cerrar modal si hay modal.
2. Salir de player fullscreen si esta abierto.
3. Volver a pantalla anterior.
4. Mover foco a sidebar si corresponde.
5. Salir de la app solo desde Home/sidebar con confirmacion si hay reproduccion activa.
