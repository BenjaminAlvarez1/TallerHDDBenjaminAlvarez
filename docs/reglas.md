# Reglas de Negocio

## Unidad de Medida Sansa

El sistema usa la unidad propietaria **Sansa (S)**:

```
1 Sansa = 1.337 kg
```

Toda conversión se realiza automáticamente al registrar un pesaje.

## Clasificación de Paquetes

| Categoría | Rango en Sansas |
|---|---|
| LIVIANO | ≤ 10 S |
| MEDIANO | > 10 S y ≤ 50 S |
| PESADO | > 50 S |

## Restricción Horaria

Los paquetes clasificados como **PESADO** no pueden ser pesados ni procesados entre las **20:00** y las **06:00** horas del servidor.

Si se intenta, el sistema retorna HTTP 403 con `RestriccionHorariaException`.

## Regla de Balanza Prima

Si el ID numérico de una balanza es un **número primo** y el día actual del mes es **impar** (1, 3, 5, ...):

- La balanza **no puede** registrar paquetes **PESADOS**
- El sistema lanza `BalanzaPrimaException` (HTTP 403)

Ejemplo: Balanza `SCALE-7` (7 es primo) el día 3 del mes → paquetes pesados bloqueados.

## Máquina de Estados

### Transiciones Válidas

```
INGRESADO  → PESADO
PESADO     → APROBADO
PESADO     → RECHAZADO
APROBADO   → DESPACHADO
RECHAZADO  → DESPACHADO
```

### Transiciones Inválidas

Cualquier transición fuera de las listadas arriba lanza `IllegalWeighingStateException` con HTTP 400.

Ejemplos de transiciones inválidas:
- INGRESADO → APROBADO
- INGRESADO → DESPACHADO
- APROBADO → RECHAZADO
- DESPACHADO → cualquier estado

## Validación de Capacidad

El peso del paquete (en kg) no puede exceder la capacidad máxima (`maxCapacity`) de la balanza consultada desde la API externa. Si se excede, se lanza `PesoExcedeCapacidadException` (HTTP 400).

## Integración con API Externa

### Flujo normal
1. Se consulta la API externa por `scaleId`
2. La respuesta se cachea en Redis con TTL de 120 segundos

### Flujo con fallos (Resilience)
1. Se reintenta hasta 3 veces con backoff exponencial
2. Si todos los reintentos fallan, se busca en caché Redis
3. Si no está en caché, se busca la especificación por defecto (id: "-1") en Redis
4. Si tampoco existe, se retorna una especificación hardcoded por defecto
