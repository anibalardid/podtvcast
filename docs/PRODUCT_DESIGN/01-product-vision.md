# 01. Product Vision

## Producto

Aplicacion de podcasts para Google TV / Android TV, disenada para escuchar, descubrir y continuar episodios desde una pantalla grande usando un control remoto.

La experiencia debe ser relajada, visual, cinematografica y facil de controlar desde varios metros de distancia.

## Objetivo principal

Crear una app de podcasts que se sienta premium en television:

- descubrir podcasts recomendados;
- continuar episodios empezados;
- navegar por categorias;
- entrar directamente a la Home al abrir la app;
- reproducir audio con una interfaz clara;
- ver detalles de podcasts, autores y episodios;
- manejar Escuchando, progreso y biblioteca sin friccion.

## Publico objetivo

Usuarios que consumen podcasts en casa, desde el sillon, mientras hacen otras actividades o descansan. No estan usando mouse ni teclado. Estan lejos de la pantalla. Necesitan claridad, contraste, foco visible y recorridos simples.

## Principios UX

### 1. Living Room First

La app no debe parecer una app movil escalada. Todo debe estar pensado para TV:

- elementos grandes;
- foco visible;
- pocas decisiones por pantalla;
- recorridos horizontales;
- lectura a distancia;
- acciones principales claras.

### 2. Menos Densidad, Mas Jerarquia

La pantalla no debe estar llena de cards. La experiencia debe respirar. Cada seccion tiene que tener una razon clara para existir.

```text
No llenar espacios vacios solo porque hay lugar.
No crear grillas densas.
No usar cards pequenas.
No depender de texto largo para explicar contenido.
```

### 3. Descubrimiento Editorial

El Home debe sentirse curado. El usuario debe ver una recomendacion principal fuerte, secciones editoriales y accesos rapidos.

Ejemplos:

- "Segui escuchando"
- "Tendencias de hoy"
- "Para pensar"
- "Historias inmersivas"
- "Nuevos episodios"
- "Podcasts para la noche"

### 4. Reproduccion Siempre Disponible

El mini player debe estar siempre disponible cuando hay contenido activo. La reproduccion no debe sentirse enterrada en una pantalla secundaria.

### 5. Control Remoto Sin Sorpresas

La navegacion con D-Pad debe ser predecible:

- izquierda/derecha navega dentro de filas horizontales;
- arriba/abajo cambia de seccion;
- Back vuelve un nivel;
- Select ejecuta la accion principal;
- mantener Select abre acciones secundarias solo si el sistema lo soporta bien.

## Experiencia emocional

La app debe sentirse:

- premium;
- moderna;
- oscura;
- calma;
- audiovisual;
- editorial;
- confiable;
- rapida;
- refinada.

No debe sentirse:

- infantil;
- saturada;
- generica;
- corporativa;
- como dashboard;
- como ecommerce;
- como landing page;
- como app web adaptada a TV.

## Metas de producto

```text
M1. Reducir friccion para continuar escuchando.
M2. Mejorar descubrimiento con secciones curadas.
M3. Hacer que el estado de reproduccion sea siempre visible.
M4. Asegurar navegacion completa solo con control remoto.
M5. Mantener una estetica premium consistente en todas las pantallas.
M6. Evitar onboarding obligatorio: el primer arranque entra directo a la aplicacion.
```

## No objetivos

- No construir una red social.
- No priorizar comentarios.
- No mostrar demasiadas metricas.
- No convertir la Home en una grilla infinita.
- No crear una experiencia de administracion o dashboard.
- No depender de imagenes pequenas o textos finos.

## Plataforma

```text
Primary: Google TV / Android TV
Input: TV remote D-Pad
Viewport base: 1920x1080
Safe area: 64px minimum horizontal, 48px minimum vertical
Interaction distance: 2m to 4m from screen
Theme: dark only
```
