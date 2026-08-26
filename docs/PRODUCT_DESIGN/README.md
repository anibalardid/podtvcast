# Podcast TV App Product Design Specification

Documentacion completa para disenar e implementar una aplicacion premium de podcasts para Google TV / Android TV.

Esta carpeta esta pensada para que un agente de IA, disenador o desarrollador pueda construir y mantener la app con la menor cantidad posible de decisiones inventadas. La prioridad es preservar una direccion visual y de interaccion consistente: dark premium, cinematografica, espaciosa, moderna y optimizada para navegacion con control remoto.

## Archivos

1. [01-product-vision.md](01-product-vision.md)
   Vision del producto, publico objetivo, principios UX y posicionamiento.

2. [02-visual-language.md](02-visual-language.md)
   Identidad visual, paleta, logo, tipografia, espaciado, elevacion y densidad visual.

3. [03-layout-navigation.md](03-layout-navigation.md)
   Estructura general, sidebar, header, busqueda, mini player y comportamiento responsive para TV.

4. [04-screens.md](04-screens.md)
   Especificacion de Home, Explore, Search, Library, Podcast Detail, Episode Detail y Player.

5. [05-components.md](05-components.md)
   Componentes reutilizables: cards, pills, botones, filas, barras, modales y placeholders.

6. [06-tv-focus-motion.md](06-tv-focus-motion.md)
   Navegacion D-Pad, focus states, animaciones, transiciones y reglas de control remoto.

7. [07-states-accessibility-performance.md](07-states-accessibility-performance.md)
   Loading, empty, error, accesibilidad, performance y calidad de reproduccion.

## Direccion visual resumida

```text
La app debe sentirse como una combinacion de:

45% YouTube Music
25% Pocket Casts
15% Apple TV
10% Spotify TV
5% Material Design 3

Palabras clave:

premium
minimal
editorial
cinematic
airy
modern
high-end
glass
subtle
elegant
```

## Regla principal

La interfaz debe priorizar el espacio, la jerarquia y la calma visual. No debe sentirse como una grilla saturada de contenido. Debe sentirse como una experiencia de entretenimiento premium para living room, no como una app movil agrandada.

## Estado de implementacion actual

- La app abre directamente en Home; no debe aparecer ningun wizard inicial de categorias o podcasts.
- La navegacion principal se valida con control remoto/D-Pad en emulador Android TV.
- El sidebar expone Inicio, Descubrir, Categorias, Suscripciones, Biblioteca, Descargas, Historial, Buscar, Escuchando y Configuracion.
- Las pantallas redisenadas priorizan acciones reales; no se muestran controles visibles que no tengan comportamiento implementado.
- Todas las cadenas visibles nuevas deben existir en `values`, `values-es`, `values-fr`, `values-pt`, `values-ja` y `values-zh`.
- Los smoke tests funcionales y visuales se ejecutan con `scripts/run-tests.sh --functional --visual`.
