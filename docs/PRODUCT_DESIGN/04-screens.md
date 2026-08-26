# 04. Screens

## Home

La Home es el centro editorial de la app.

Debe ser la primera pantalla despues de instalar o abrir la aplicacion. No debe existir un wizard inicial obligatorio para elegir categorias o podcasts.

### Contenido

1. Hero destacado.
2. Continuar escuchando.
3. Categorias rapidas.
4. Recomendados para vos.
5. Tendencias.
6. Nuevos episodios.
7. El footer del reproductor, cuando hay una reproduccion activa.

Si una seccion no tiene datos reales, no se muestra su titulo ni un rail vacio.

### Hero

Debe mostrar un carrusel de hasta 5 podcasts o episodios destacados con:

- portada;
- titulo;
- subtitulo;
- breve descripcion;
- duracion o cantidad de episodios;
- boton Reproducir;
- indicador inferior derecho con puntos y flecha cuando hay mas de un item.

En Home, el hero solo tiene la accion primaria `Reproducir`. No muestra `Seguir`, `Ver detalles` ni `Guardar`.

Navegacion:

- D-Pad derecha avanza al siguiente item.
- Al llegar al ultimo item, D-Pad derecha vuelve al primero.
- D-Pad izquierda no rota el carrusel; debe seguir llevando al menu lateral.

### Continue Listening

Cards horizontales con progreso visible.

```text
Card:
  Cover
  Episode title
  Podcast name
  Progress bar
  Remaining time
```

## Explore

Pantalla de descubrimiento por categoria y editorial.

### Categorias

- Noticias
- Comedia
- Tecnologia
- Negocios
- Cultura
- Historia
- Salud
- True Crime
- Deportes
- Cine y TV

### Layout

```text
Top: title + category pills
Body: featured category hero
Rows: podcasts by category
```

### Reglas actuales

- Debe abrir con foco en el contenido principal, no en el sidebar.
- El contenido completo debe vivir en un `LazyColumn` vertical para que el D-Pad permita llegar a los nombres de los podcasts populares y a las categorias inferiores.
- Los chips superiores deben ser enfocables y cambiar la lista real o local mostrada.
- Los controles "Ver todo" solo deben existir cuando sean enfocables y funcionales; si no, deben omitirse.
- Debe incluir al menos las secciones `Populares esta semana`, `Explorar por categoria` y `Nuevos lanzamientos`.

## Search

Debe tener una experiencia dedicada para TV.

### Estados

- Antes de buscar: categorias populares y busquedas recientes.
- Mientras escribe: resultados instantaneos.
- Sin resultados: sugerencias alternativas.

### Resultados

Separar por tipo:

- podcasts;
- episodios;
- autores;
- playlists o colecciones.

### Reglas actuales

- Tabs visibles: `Todo`, `Podcasts`, `Episodios`, `Autores`, `Categorias`.
- `Autores` se deriva de los autores devueltos por los resultados disponibles y permite relanzar una busqueda por autor.
- El campo de busqueda no debe tomar foco automaticamente al entrar para evitar abrir el teclado y tapar la pantalla en Android TV.
- El panel lateral puede mostrar busquedas recientes, temas relacionados y autores destacados si existen datos.

## Library

Biblioteca del usuario.

### Secciones

- Guardados;
- Siguiendo;
- Descargados;
- Historial;
- Escuchando;
- Episodios terminados.

### Regla

La biblioteca debe priorizar continuidad. "Seguir escuchando" siempre va primero.

Las entradas de sidebar "Suscripciones", "Biblioteca" e "Historial" pueden compartir componentes internos, pero deben navegar con estado inicial distinto y foco claro en el contenido.

El menu termina en "Configuracion"; no duplica episodios recientes porque esa informacion vive en Historial.

El mini player es una banda global de ancho completo, por debajo del sidebar y del contenido. Solo se puede alcanzar con abajo desde "Configuracion" (ultimo elemento del menu), desde el ultimo elemento navegable de Home o desde el final de un contenido desplazable; las demas pantallas deben conservar el foco dentro de su contenido.

Historial debe mostrar episodios con progreso o marcados como reproducidos. Terminados debe mostrar episodios `played`. Escuchando debe reflejar la lista real del player, no un placeholder si hay items cargados.

Las cards de continuar escuchando deben incluir portada, titulo, podcast, progreso y tiempo restante.

## Subscriptions

Pantalla dedicada para podcasts seguidos y episodios nuevos.

### Contenido

- Titulo `Suscripciones`.
- Resumen con cantidad de podcasts seguidos y episodios nuevos o recientes.
- Rail horizontal de podcasts seguidos.
- Lista de episodios recientes de esos podcasts.

### Reglas

- No debe ser simplemente el tab `Siguiendo` dentro de Biblioteca.
- Debe usar datos reales de podcasts seguidos; no completar la grilla con placeholders falsos.
- Seleccionar un episodio abre `Episode Detail`.
- El foco inicial debe quedar en el contenido de Suscripciones.

## History

Pantalla dedicada para episodios escuchados recientemente.

### Contenido

- Titulo `Historial`.
- Subtitulo descriptivo.
- Filtros `Todo`, `Hoy`, `Ayer`, `Esta semana`, `Este mes`.
- Lista de episodios con portada, titulo, podcast, fecha y progreso cuando exista.

### Reglas

- Debe leer historial/progreso real guardado por el reproductor.
- Los rows deben mantener texto claro al enfocarse.
- Seleccionar un episodio abre `Episode Detail`.

## Podcast Detail

Pantalla de detalle de un podcast.

### Header

```text
Left: cover grande
Right:
  Podcast title
  Author / network
  Description
  Rating or metadata if available
  Follow button
  Play latest button
```

Al pulsar "Seguir" o "Dejar de seguir", el foco debe permanecer en el boton actualizado. Nunca debe saltar al sidebar.

El boton `Seguir` enfocado debe verse blanco, como accion primaria. Las acciones secundarias como `Agregar a biblioteca` deben mantener fondo oscuro/negro con borde, no fondo gris solido.

### Body

- ultimos episodios;
- temporadas si existen;
- episodios populares;
- podcasts similares.

### Acciones

- Reproducir ultimo;
- Seguir;
- Descargar;
- Ver episodios;
- Compartir si aplica.

## Episode Detail

Pantalla centrada en un episodio.

### Contenido

- portada;
- titulo;
- podcast;
- fecha;
- duracion;
- descripcion;
- progreso;
- acciones.

### Acciones

- reproducir;
- continuar;
- agregar a Escuchando;
- descargar;
- guardar;
- marcar como escuchado.

### Reglas

- Seleccionar un episodio desde `Podcast Detail`, `Search`, `Subscriptions`, `History` o `Queue` debe abrir primero esta pantalla, no saltar directamente al reproductor fullscreen.
- Pulsar `Reproducir` inicia el episodio y conserva esta pantalla visible; el mini player persistente refleja la reproduccion. El fullscreen solo se abre mediante una accion explicita del reproductor.
- `Reproducir` inicia el player global y puede llevar al reproductor fullscreen.
- `Agregar a Escuchando` debe modificar la lista real del player.
- El progreso mostrado debe venir del estado guardado del episodio.

## Full Screen Player

Debe sentirse como una pantalla de reproduccion premium, no como una vista tecnica.

### Layout

```text
Left: cover artwork grande
Right:
  podcast name
  episode title
  author
  chapter or description
  playback controls
  progress
  queue preview
```

### Controles

- rewind 15s;
- play/pause;
- forward 30s;
- speed;
- captions/transcript si existe;
- queue;
- more.

## Queue

Puede ser panel lateral o pantalla completa.

Referencia visual principal: `queue-listing.png`.

### Reglas

- El episodio actual debe estar fijo arriba.
- Escuchando debe permitir reordenar si el sistema lo soporta.
- El foco debe ser claro para acciones como eliminar o mover.
- Escuchando visible en Biblioteca y la pantalla Queue deben leer el mismo estado del reproductor.

## Settings

Solo lo necesario.

### Opciones

- Cuenta;
- Calidad de audio;
- Descargas;
- Reproduccion automatica;
- Velocidad por defecto;
- Tema;
- Privacidad;
- Acerca de.

Settings debe ser funcional y sobrio. No debe tener estilo de landing ni decoracion excesiva.

Todo texto de ajustes debe usar color explicito de alto contraste sobre fondo oscuro, especialmente valores numericos y labels de controles.
