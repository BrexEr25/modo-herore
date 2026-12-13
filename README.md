# Modo Héroe

Tu vida real es el juego. Modo Héroe es una app de hábitos con XP, niveles, rachas, cofres, misiones y un jefe final contra el scroll. Se instala en el móvil como una app más, con su icono, y te avisa a la hora de tus actividades.

Es una app web instalable (PWA): no necesita App Store ni Google Play. Se publica gratis con GitHub Pages.

## Qué hay en esta carpeta

| Archivo | Para qué sirve |
|---|---|
| `index.html` | La app entera |
| `manifest.webmanifest` | Nombre, colores e iconos para instalarla |
| `sw.js` | Hace que funcione sin conexión y gestiona los avisos |
| `icons/` | Icono del héroe en todos los tamaños |
| `.nojekyll` | Le dice a GitHub Pages que publique los archivos tal cual |

## 1. Subirla a GitHub (desde el navegador, sin programas)

1. Entra en [github.com](https://github.com) con tu cuenta.
2. Arriba a la derecha pulsa **+** y luego **New repository**.
3. Ponle de nombre `modo-heroe`, márcalo como **Public** y pulsa **Create repository**.
   GitHub Pages gratis necesita que el repositorio sea público.
4. En la página del repositorio vacío pulsa **uploading an existing file**.
5. Arrastra **todo el contenido de esta carpeta** (no la carpeta en sí): `index.html`, `manifest.webmanifest`, `sw.js`, `README.md`, `.nojekyll` y la carpeta `icons`.
   Si tu ordenador oculta `.nojekyll`, no pasa nada: la app funciona igual sin él.
6. Pulsa **Commit changes**.

## 2. Activar GitHub Pages

1. En el repositorio, ve a **Settings** y luego a **Pages** (menú de la izquierda).
2. En **Source** elige **Deploy from a branch**.
3. En **Branch** elige `main` y la carpeta `/ (root)`. Pulsa **Save**.
4. Espera uno o dos minutos y recarga. Arriba aparecerá tu dirección, del estilo:
   `https://TU-USUARIO.github.io/modo-heroe/`

Esa es la dirección de tu app. Ábrela en el móvil.

## 3. Instalarla en el móvil

**Android (Chrome)**
1. Abre la dirección en Chrome.
2. Pulsa el menú de los tres puntos y luego **Instalar aplicación** (o **Añadir a pantalla de inicio**).
3. Aparecerá el icono del héroe en tu pantalla de inicio.
4. Si mantienes pulsado el icono, tienes un acceso directo a "Tengo ganas de hacer scroll".

**iPhone (Safari, iOS 16.4 o posterior)**
1. Abre la dirección en **Safari** (no en Chrome).
2. Pulsa el botón **Compartir** y luego **Añadir a pantalla de inicio**.
3. Abre la app **desde ese icono**. En iPhone, las notificaciones solo funcionan así.

## 4. Activar los recordatorios

1. En la app, ve a la pestaña **Plan** y luego a **Recordatorios**.
2. Pulsa **Activar recordatorios** y acepta el permiso.
3. Elige la hora del aviso de "racha en peligro" (por defecto, las 21:00).
4. Pulsa **Probar un aviso** para comprobar que te llegan.

Te avisa:
- **A la hora de cada actividad** que tenga hora puesta (en Plan, pulsa ✎ en la actividad).
- **Si tu racha está en peligro**: a la hora que elijas, si ese día aún no has hecho nada.

## 5. Llevarte tu progreso de la versión de Claude

La versión que usabas en Claude guarda los datos en tu cuenta de Claude. Esta app los guarda en el móvil. Para pasarlos:

1. En la versión de Claude, ve a **Plan**, luego a **Datos** y pulsa **Exportar progreso**. Pulsa **Copiar código**.
2. Envíate ese código (por ejemplo, en una nota o un mensaje a ti mismo).
3. En la app instalada, ve a **Plan**, luego a **Datos** y pulsa **Importar progreso**. Pega el código e importa.

Haz lo mismo de vez en cuando como copia de seguridad: si borras los datos del navegador, se borra el progreso.

## 6. Activar el entrenador IA (gratis)

En la versión de Claude el entrenador ya funciona solo. En la app instalada necesita una clave de IA gratuita que pones tú:

1. Entra en https://aistudio.google.com/apikey con tu cuenta de Google y pulsa **Create API key**. Es gratis y no pide tarjeta.
2. En la app, ve a **Entrenador** → *Conectar IA*, deja el proveedor en **Google Gemini**, pega la clave y pulsa **Guardar**. La app elige sola un modelo gratuito.
3. Alternativas también gratuitas: Groq (console.groq.com/keys) u OpenRouter con modelos `:free`.

Ten en cuenta:
- La clave se guarda solo en tu móvil (no va en el código ni en la exportación).
- En la capa gratuita, Google puede usar lo que escribes para mejorar sus productos. No le cuentes datos sensibles.
- Si llegas al límite gratuito del día, el entrenador te avisa y vuelve a funcionar más tarde.

## App Android con widgets (gratis)

Además de la versión web, hay una app Android que **GitHub compila sola** cada vez que cambia la app. Incluye:

- **3 widgets**: *Racha* (2×2), *Próxima misión* (4×2, con nivel y botones "¡Vamos!" y "Anti-scroll") y *Accesos rápidos* (4×1: racha, próxima, anti-scroll y entrenador).
- **Avisos de verdad**: llegan a su hora aunque la app esté cerrada, y vuelven a programarse si reinicias el móvil.
- **Accesos directos**: mantén pulsado el icono para ir directo al anti-scroll, a la próxima misión o al entrenador.

**Instalarla:**
1. En el móvil abre https://github.com/BrexEr25/modo-herore/releases/latest/download/ModoHeroe.apk
2. Android te pedirá permitir "instalar apps desconocidas" para el navegador: acéptalo.
3. Abre la app, ve a Plan → Datos → **Importar progreso** y pega el código que exportes desde la versión que usabas.
4. Activa los recordatorios en Plan. Para los widgets: mantén pulsado un hueco de la pantalla de inicio → Widgets → Modo Héroe.

**Actualizaciones:** descarga de nuevo el APK desde el mismo enlace e instálalo encima; no se pierde nada, siempre que la firma sea fija (ver abajo).

**Firma fija (recomendado, una sola vez):** en GitHub, Settings → Secrets and variables → Actions → *New repository secret*, crea `KS_B64` y `KS_PASS` con el contenido que te he dejado en los archivos del proyecto. Sin ellos, cada versión se firma con una clave distinta y para actualizar tendrías que desinstalar (exporta antes tu progreso).

## Limitaciones de los avisos (importante)

Una app web no puede programar alarmas exactas como una app nativa. Esto es lo que pasa de verdad:

| Situación | ¿Te llega el aviso? |
|---|---|
| App abierta o en segundo plano reciente | Sí, a su hora |
| Android, app instalada y cerrada | A veces. Chrome despierta la app unas pocas veces al día (sincronización periódica). El aviso puede llegar con retraso, sobre todo si usas poco la app o el móvil ahorra batería |
| iPhone, app cerrada | No. iOS no deja a las apps web despertarse solas sin un servidor de notificaciones |

Si quieres avisos exactos aunque la app esté cerrada, hay dos caminos:
- **App nativa con Capacitor**: se envuelve esta misma app y se usan notificaciones locales del sistema. Son exactas y funcionan sin internet. Para iPhone hace falta un Mac y la cuenta de desarrollador de Apple (99 $ al año). En Android basta con instalar el archivo APK.
- **Servidor de notificaciones push**: un pequeño servidor que manda los avisos a su hora. Funciona en Android e iPhone, pero hay que mantenerlo.

## Actualizar la app

Sube el `index.html` nuevo al repositorio sustituyendo el anterior. La próxima vez que abras la app con conexión, se actualizará sola. Tu progreso se mantiene.
