# Suite de Pruebas

## Ejecutar Pruebas

```bash
./mvnw test
```

## Reporte de Cobertura

```bash
./mvnw verify
```

El reporte JaCoCo se genera en `target/site/jacoco/index.html`.

## Estructura de Tests

| Clase de Test | Capa | Tipo |
|---|---|---|
| `SansaConverterTest` | Utility | Unitario |
| `PrimeCheckerTest` | Utility | Unitario |
| `WeighingServiceTest` | Service | Unitario (Mockito) |
| `ExternalScaleClientTest` | Integration | Unitario (Mockito) |
| `WeighingControllerTest` | Controller | Integración (MockMvc) |
| `PesajeResponseTest` | DTO | Unitario |

## Casos de Prueba del Servicio

- Registro exitoso de paquetes Livianos, Medianos y Pesados
- Excepción por paquete Pesado en horario nocturno (20:00-06:00)
- Excepción por regla de Balanza Prima en días impares
- Excepción por peso que excede capacidad de balanza
- Transiciones de estado válidas (todas las combinaciones)
- Transiciones de estado inválidas (IllegalWeighingStateException)
- Clasificación en boundaries (10 S, 50 S)
- Consultas por ID, fechas y estado

## Casos de Prueba del Cliente

- Llamada exitosa con caché en Redis
- Respuesta nula sin caché
- Fallback con dato en caché
- Fallback con especificación por defecto de Redis
- Fallback con especificación hardcoded

## Cobertura Objetivo

**> 90% Line Coverage** en todas las capas.
