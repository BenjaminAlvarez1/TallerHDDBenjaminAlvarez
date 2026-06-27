# SansaWeigh

Sistema de gestión de estaciones de pesaje de paquetes para la empresa de logística SansaWeigh.

## Descripción

Microservicio desarrollado con **Spring Boot 4.x** que permite:

- Registrar pesajes de paquetes con conversión a unidad propietaria **Sansa** (1 Sansa = 1.337 kg)
- Clasificar paquetes por peso (Liviano, Mediano, Pesado)
- Gestionar el ciclo de vida de pesajes mediante máquina de estados
- Integración con API externa de especificaciones de balanzas con caché Redis
- Persistencia en MongoDB

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17+ | Lenguaje principal |
| Spring Boot | 4.x | Framework backend |
| MongoDB | 7 | Persistencia de datos |
| Redis | 7 | Caché de especificaciones |
| Resilience4j | 2.2.0 | Reintentos exponenciales |
| JUnit 5 + Mockito | - | Suite de pruebas |
| Swagger/OpenAPI | 3.0 | Documentación API |

## Inicio Rápido

```bash
# Levantar infraestructura
docker-compose up -d

# Compilar y ejecutar
./mvnw spring-boot:run

# Acceder a Swagger UI
http://localhost:8080/swagger-ui.html
```
