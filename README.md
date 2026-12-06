# Sistema Educativo

Evidencia de la actividad complementaria de Java: aplicación de arquitectura por capas con Spring Boot, PostgreSQL y un cliente web en HTML, CSS y JavaScript.

## Requisitos

- Java 17 o superior
- Docker Desktop (Windows) o Docker Engine (Linux)
- Git, opcional

## Configurar PostgreSQL con Docker

1. Copia `.env.example` a `.env` y cambia `DB_PASSWORD` y `POSTGRES_PASSWORD` por una clave propia. Ambos valores deben coincidir.

   Windows PowerShell:

   ```powershell
   Copy-Item .env.example .env
   ```

   Linux:

   ```bash
   cp .env.example .env
   ```

2. Desde la raíz del proyecto, inicia PostgreSQL. El archivo `.env` contiene tanto las variables para Spring como las variables iniciales del contenedor:

   ```bash
   docker run --name sistema-educativo-db --env-file .env -p 5433:5432 -d postgres:16
   ```

   Si el contenedor ya existe, arráncalo con `docker start sistema-educativo-db`. Para revisar su estado usa `docker ps`.

## Ejecutar el backend

En Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

La API estará disponible en `http://localhost:8080`. Al iniciar, si las tablas correspondientes están vacías, el backend inserta los programas ADSO y DSI y tres aprendices de ejemplo.

### Endpoints principales

- `GET /health`
- CRUD de aprendices: `/api/aprendices`
- Búsqueda de aprendices: `GET /api/aprendices/buscar?texto=juan`
- CRUD de programas: `/api/programas`
- CRUD existente de productos: `/api/productos`

## Abrir el front-end

Con el backend en ejecución, abre `front-end/index.html` en un navegador. La interfaz usa `http://localhost:8080` para consultar la salud del servicio y administrar aprendices.

## Compilar y probar

Windows:

```powershell
.\mvnw.cmd test
```

Linux o macOS:

```bash
./mvnw test
```
