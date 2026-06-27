# SansaWeigh

Sistema de gestión de estaciones de pesaje de paquetes.

## Documentación

La documentación completa del proyecto está disponible mediante **Docsify** en la carpeta `docs/`.

Para visualizarla localmente:

```bash
npx -y docsify-cli serve docs
```

Luego accede a `http://localhost:3000`.

## Inicio Rápido

```bash
# Levantar MongoDB y Redis
docker-compose up -d

# Compilar y ejecutar
./mvnw spring-boot:run

# Swagger UI
http://localhost:8080/swagger-ui.html
```

## Tecnologías

- Java 17+
- Spring Boot 4.x
- MongoDB 7
- Redis 7
- Resilience4j
- JUnit 5 + Mockito
- Docsify + Swagger
