# Configuración del Entorno

## Requisitos Previos

- Java 17 o superior
- Maven 3.8+
- Docker y Docker Compose
- Git

## Levantar Infraestructura

```bash
docker-compose up -d
```

Esto levanta:
- **MongoDB** en `localhost:27017`
- **Redis** en `localhost:6379`

## Verificar servicios

```bash
docker ps
```

Deberías ver `sansaweigh-mongo` y `sansaweigh-redis` corriendo.

## Compilar el Proyecto

```bash
./mvnw clean install
```

## Ejecutar la Aplicación

```bash
./mvnw spring-boot:run
```

La aplicación se levanta en `http://localhost:8080`.

## Variables de Configuración

| Variable | Default | Descripción |
|---|---|---|
| `server.port` | 8080 | Puerto del servidor |
| `spring.data.mongodb.host` | localhost | Host de MongoDB |
| `spring.data.mongodb.port` | 27017 | Puerto de MongoDB |
| `spring.data.mongodb.database` | sansaweigh | Base de datos |
| `spring.data.redis.host` | localhost | Host de Redis |
| `spring.data.redis.port` | 6379 | Puerto de Redis |
| `external.scale.base-url` | http://localhost:8081/api/scales | URL API externa |

## Configuración de Resilience4j

El reintento exponencial se configura en `application.yml`:

```yaml
resilience4j:
  retry:
    instances:
      externalScale:
        max-attempts: 3
        wait-duration: 1s
        enable-exponential-backoff: true
        exponential-backoff-multiplier: 2
```
