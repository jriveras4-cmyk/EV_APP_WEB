# Sistema de gestion de inventario - Mercado Municipal de Quevedo

**Estudiante:** Rivera Suarez Jonathan Javier
**Cedula:** 1208537264
**Paralelo:** 5to Software y Rediseño Paralelo "A"
**Asignatura:** Aplicaciones Web  
**Docente:** Dr. Gleiston Guerrero Ulloa
**Fecha evaluacion:** 24-07-2026

## Version exacta

- Java 21 LTS (Eclipse Temurin)
- Spring Boot 3.3.2
- PostgreSQL 16
- Redis 7
- Maven 3.9

## Requisitos previos

- Docker Desktop instalado y en ejecucion.

## Arranque en un solo comando

```bash
git clone https://github.com/Michael-XFM/inventario-mercado-fajardo.git
cd inventario_mercado_rivera
cp .env.example .env
# Edita .env y coloca un JWT_SECRET propio (openssl rand -base64 32)
docker compose up -d --build
```

La API queda disponible en: `http://localhost:8080/api/v1/productos`

Flyway crea el esquema y los usuarios semilla automaticamente al primer arranque (no se requiere ningun paso manual adicional).

## Usuarios semilla y obtencion del token JWT

| username | password  | rol         |
|----------|-----------|-------------|
| admin    | admin123  | ROLE_ADMIN  |
| juan     | user123   | ROLE_USER   |

Obtener el token:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

La respuesta trae `data.token`. Usarlo como header en cada request:

```
Authorization: Bearer <token>
```

## Como probar los cinco requisitos

Ver la coleccion completa en [`docs/requests.http`](docs/requests.http) (abrir con la extension REST Client de VS Code, o importar en Postman). Cubre:

1. `GET /api/v1/productos` paginado con contrato `{success, data, message, meta}`.
2. `POST /api/v1/productos` con validacion server-side -> `400` con lista de errores por campo.
3. `DELETE /api/v1/productos/{id}` con soft delete -> `404` si no existe.
4. Cache-aside con Redis (`@Cacheable` / `@CacheEvict`): ejecutar el mismo `GET` dos veces y verificar en los logs de `docker compose logs -f app` que el segundo `SELECT` no se repite (cache hit); tras un `POST` o `DELETE`, el siguiente `GET` si vuelve a golpear la base (cache invalidada).
5. Seguridad JWT: `GET` sin token -> `401`; `POST`/`DELETE` con token `ROLE_USER` -> `403`.

## Cadena de compilacion del informe LaTeX (obligatorio, criterio P2)

Requiere una distribucion TeX (TeX Live o MiKTeX) con `pdflatex` y `bibtex` en el PATH.

```bash
cd docs/informe
pdflatex informe
bibtex informe
pdflatex informe
pdflatex informe
```

Esto genera `docs/informe/informe.pdf`. Las dos pasadas finales de `pdflatex` son necesarias para resolver las referencias cruzadas y la bibliografia.

## Arquitectura

Controlador (delgado) -> Servicio (reglas de negocio, cache-aside) -> Repositorio (unico acceso a datos, Spring Data JPA). Ver detalle de decisiones de diseno en `docs/informe/informe.tex`.

## Estructura del repositorio

```
inventario-mercado-fajardo/
├── README.md
├── LICENSE
├── .gitignore
├── .env.example
├── docker-compose.yml
├── Dockerfile
├── db/
│   ├── schema.sql
│   └── seed.sql
├── docs/
│   ├── requests.http
│   ├── capturas/
│   └── informe/
│       ├── informe.tex
│       └── referencias.bib
└── src/
```
