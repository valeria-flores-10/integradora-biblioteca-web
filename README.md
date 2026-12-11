# Integradora Biblioteca Web

En este repositorio se implementó un sistema de biblioteca distribuido en tres módulos: un servicio principal (`servicio-principal`), un servicio auxiliar para el cálculo de multas (`servicio-auxiliar`) y un bot de Telegram (`bot-telegram`) que consume la API.

## Arquitectura desarrollada

- **`servicio-principal/`**: Se creó una API REST con Spring Boot, MySQL y Spring Security para gestionar autores y libros, conectada con el servicio auxiliar para obtener la multa diaria de cada libro.
- **`servicio-auxiliar/`**: Se desarrolló un microservicio en Spring Boot encargado de calcular la tarifa de multa por día según la sección del libro.
- **`bot-telegram/`**: Se configuró un cliente en Java (Maven) que se conecta a Telegram y consulta o registra información en el servicio principal mediante peticiones HTTP.

---

## Bot de Telegram

- **Username del bot:** `@prueba_4a_valeriabot` (`prueba_4a_valeriabot`)

### Comandos implementados

- `hola`, `menu` o `/start`: devuelve el menú con los comandos disponibles.
- `listar`: consulta `GET /api/libros` y muestra todos los libros con su sección, autor y multa por día.
- `buscar <id>`: consulta `GET /api/libros/{id}` para mostrar el detalle de un libro específico (ejemplo: `buscar 1`).
- `autores`: consulta `GET /api/autores` y `GET /api/autores/{id}/libros` para mostrar cada autor con sus libros.
- `agregar <Titulo>, <Seccion>, <AutorId>`: envía una petición `POST /api/libros` autenticada con Basic Auth para registrar un nuevo libro (ejemplo: `agregar El Principito, Infantil, 2`).

### Cómo se corre el bot

El proyecto del bot se configuró con Java 17 y Maven en la carpeta `bot-telegram/`. Para conectarlo sin exponer secretos en el repositorio, se utilizaron dos archivos locales (ignorados en `.gitignore`) dentro de `bot-telegram/`:

- `token.txt`: archivo donde se guardó el token de Telegram generado con `@BotFather` (leído por `ConexionBot.java`).
- `credenciales.txt`: archivo creado a partir de `credenciales.txt.example` con las credenciales de Basic Auth en formato `usuario:contrasena` (leído por `ClienteApi.java`).

La URL base a la que apunta el bot se definió en `bot-telegram/src/main/java/bot/ClienteApi.java` (`URL_BASE`), conectada actualmente al servicio principal desplegado en Railway.

Para iniciar el bot:

- **Desde el IDE (IntelliJ IDEA):** se ejecuta la clase `bot.Main` (`bot-telegram/src/main/java/bot/Main.java`), la cual registra el bot e imprime `Bot encendido. Escríbele desde Telegram.`
- **Desde terminal con Maven** (en `bot-telegram/`):
  ```bash
  mvn compile exec:java -Dexec.mainClass="bot.Main"
  ```
- **Pruebas en consola sin Telegram:** se incluyó la clase `bot.ModoConsola` (`bot-telegram/src/main/java/bot/ModoConsola.java`), la cual se ejecuta para probar los comandos directamente en la terminal (`mvn compile exec:java -Dexec.mainClass="bot.ModoConsola"`).

---

## URLs de los servicios

| Servicio | Entorno | URL |
|---|---|---|
| **Servicio Principal** (`servicio-principal`) | Producción (Railway) | `https://carefree-enthusiasm-production-d8be0b38.up.railway.app` |
| **Servicio Principal** (`servicio-principal`) | Local | `http://localhost:8080` |
| **Servicio Auxiliar** (`servicio-auxiliar`) | Producción (Railway) | `https://integradora-biblioteca-web-production.up.railway.app` |
| **Servicio Auxiliar** (`servicio-auxiliar`) | Local | `http://localhost:8081` |

### Endpoints implementados

- **Servicio Principal (`/api`):**
  - `GET /api/libros` — Lista todos los libros.
  - `GET /api/libros/{id}` — Consulta un libro por su ID.
  - `GET /api/autores` — Lista todos los autores.
  - `GET /api/autores/{id}/libros` — Lista los libros de un autor.
  - `POST /api/libros` — Registra un nuevo libro (protegido con Basic Auth).
- **Servicio Auxiliar (`/api`):**
  - `GET /api/multas?seccion=<seccion>&dias=<dias>` — Calcula la multa por día y el total según la sección.

---

## Credenciales de prueba (Basic Auth)

En `SecurityConfig.java` se configuraron las peticiones `GET /api/**` como públicas, mientras que las operaciones de escritura como `POST /api/libros` se protegieron con **HTTP Basic Auth**.

Las credenciales de prueba configuradas por defecto en `servicio-principal` (`application.properties`) y en `bot-telegram/credenciales.txt.example` son:

- **Usuario:** `admin`
- **Contraseña:** `1234`

Formato utilizado en `bot-telegram/credenciales.txt`:
```text
admin:1234
```

---

## Tarifa de multa de cada sección

La lógica de cálculo se implementó en `servicio-auxiliar` (`MultaService.java`) sin distinguir mayúsculas o minúsculas:

| Sección | Tarifa de multa por día |
|---|---|
| `Infantil` | `$3.00` |
| `Referencia` | `$10.00` |
| Cualquier otra sección (tarifa general por defecto) | `$5.00` |
