# Check-in Hotel API

Aplicación full-stack para agilizar el registro previo de huéspedes en hoteles. Permite enviar un enlace personalizado al pasajero para que complete sus datos antes de llegar y centraliza las solicitudes en un panel de recepción protegido para revisar, copiar, editar y marcar cada ingreso como cargado.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-REST%20API-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED)

---

## Funcionalidades

### Formulario público para huéspedes (`/`)
- Carga de datos personales, fecha de nacimiento (validada contra fechas futuras), contacto, domicilio y patente opcional.
- Precarga automática del número de reserva mediante parámetro de URL (`/?reserva=RES-1042`).
- Autocompletado de nacionalidades y validación de campos tanto en cliente como en servidor con feedback visual por campo.
- Aceptación obligatoria de términos y condiciones antes del envío.

### Panel de recepción protegido (`/recepcion.html`)
- Acceso restringido mediante autenticación con Spring Security y cierre de sesión.
- Organización por solapas: **Pendientes** y **Cargados**, con cambio de estado en un clic.
- Buscador en tiempo real por nombre, apellido, DNI, número de reserva o patente.
- Copia rápida de cualquier celda al portapapeles haciendo clic sobre el dato.
- Edición completa de registros desde modal (con validaciones del backend) y eliminación con confirmación.
- Generador de enlaces de check-in con número de reserva opcional para compartir al pasajero.

---

## Stack tecnológico

- **Backend:** Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, Spring Security, Jakarta Validation.
- **Base de datos:** PostgreSQL 16 (producción en Docker) y H2 (desarrollo y tests).
- **Documentación API:** Springdoc OpenAPI / Swagger UI.
- **Frontend:** HTML5, CSS3 y JavaScript modular (ES Modules, sin frameworks).
- **Infraestructura y testing:** Docker (build multi-stage), Docker Compose con healthchecks, Maven Wrapper (`mvnw`), JUnit 5 y MockMvc.

---

## Capturas de pantalla

### Formulario público para huéspedes

<p align="center">
  <img src="docs/screenshots/formulario.png" alt="Formulario de Check-in - Parte 1" width="280" />
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="docs/screenshots/formulario2.png" alt="Formulario de Check-in - Parte 2" width="280" />
</p>
 
### Inicio de sesión (Panel de recepción)

<p align="center">
  <img src="docs/screenshots/login.png" alt="Inicio de sesión del panel de recepción" width="600" />
</p>

### Panel de recepción

<p align="center">
  <img src="docs/screenshots/recepcion.png" alt="Panel de recepción - Vista general" width="700" />
</p>
<p align="center">
  <img src="docs/screenshots/vista-pendientes.png" alt="Panel de recepción - Check-ins pendientes" width="700" />
</p>

### Documentación de la API (Swagger UI)

<p align="center">
  <img src="docs/screenshots/swagger-ui.png" alt="Documentación de la API en Swagger UI" width="700" />
</p>

---

## Endpoints de la API

| Método | Ruta | Acceso | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/checkin` | Público | Registra un nuevo check-in (`201 Created` o `400 Bad Request`). |
| `GET` | `/api/checkin` | Autenticado | Lista todos los check-ins registrados. |
| `GET` | `/api/checkin/pendientes` | Autenticado | Lista únicamente los check-ins pendientes de carga. |
| `GET` | `/api/checkin/cargados` | Autenticado | Lista únicamente los check-ins marcados como cargados. |
| `PUT` | `/api/checkin/{id}` | Autenticado | Actualiza los datos de un check-in existente. |
| `PATCH` | `/api/checkin/{id}/cargado` | Autenticado | Alterna el estado entre pendiente y cargado. |
| `DELETE` | `/api/checkin/{id}` | Autenticado | Elimina un check-in por ID (`204 No Content`). |

---

## Variables de entorno

Copiá el archivo `.env.example` como `.env` en la raíz del proyecto y completá tus credenciales:

```bash
cp .env.example .env
```

| Variable | Descripción | Ejemplo |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Perfil activo al correr fuera de Docker (`dev` = H2, `prod` = PostgreSQL) | `dev` |
| `DB_NAME` | Nombre de la base de datos PostgreSQL | `checkindb` |
| `DB_USER` | Usuario de PostgreSQL | `postgres` |
| `DB_PASS` | Contraseña de PostgreSQL | `tu_password_segura` |
| `RECEPCION_USER` | Usuario para ingresar al panel de recepción | `recepcion` |
| `RECEPCION_PASS` | Contraseña para ingresar al panel de recepción | `tu_clave_recepcion` |

---

## Cómo ejecutar el proyecto

### Opción 1: Con Docker Compose (recomendado)

Levanta la aplicación compilada en un contenedor multi-stage junto con PostgreSQL 16 y persistencia de datos en volumen:

```bash
git clone https://github.com/franco-robles/api-checkin.git
cd api-checkin
cp .env.example .env
docker compose up --build -d
```

- **Formulario público:** `http://localhost:8080/`
- **Panel de recepción:** `http://localhost:8080/recepcion.html`

Para detener los contenedores sin perder la base de datos:

```bash
docker compose down
```

### Opción 2: Local en modo desarrollo (H2 + Swagger)

Requiere **Java 21**. Con `SPRING_PROFILES_ACTIVE=dev` (por defecto en `.env.example`), la aplicación arranca usando base de datos H2 sin necesidad de instalar PostgreSQL:

```bash
./mvnw spring-boot:run
```

En modo `dev`, la documentación interactiva de la API está disponible en:

- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

---

## Tests automatizados

El proyecto cuenta con una suite de pruebas de integración con **MockMvc** y base H2 en memoria (perfil `test`) que cubre:

- Creación pública de check-ins válidos (`201`) y rechazo de datos inválidos (`400`), incluyendo formato de email, campos obligatorios y fecha de nacimiento futura.
- Control de acceso con Spring Security (`401` sin sesión vs. `200` autenticado).
- Filtrado de pendientes y cargados, actualización completa (`PUT`), cambio de estado (`PATCH`), eliminación (`DELETE`) y manejo de errores `404` con respuesta JSON estructurada.

Para ejecutar toda la suite:

```bash
./mvnw test
```
