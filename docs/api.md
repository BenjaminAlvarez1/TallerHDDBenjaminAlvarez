# API Reference

La especificación completa de la API está disponible en Swagger UI:

```
http://localhost:8080/swagger-ui.html
```

Para obtener la especificación OpenAPI en formato YAML:

```
http://localhost:8080/v3/api-docs.yaml
```

## Endpoints

### POST /api/pesajes

Registra un nuevo pesaje.

**Request Body:**
```json
{
  "scaleId": "100",
  "packageId": "PKG-001",
  "pesoKg": 5.0
}
```

**Respuestas:**
- `201` - Pesaje creado
- `400` - Datos inválidos o peso excede capacidad
- `403` - Restricción horaria o balanza prima

### PUT /api/pesajes/{id}/estado

Actualiza el estado de un pesaje.

**Request Body:**
```json
{
  "nuevoEstado": "PESADO"
}
```

**Valores válidos para `nuevoEstado`:**
`INGRESADO`, `PESADO`, `APROBADO`, `RECHAZADO`, `DESPACHADO`

**Respuestas:**
- `200` - Estado actualizado
- `400` - Transición no permitida

### GET /api/pesajes/{id}

Obtiene un pesaje por ID.

**Respuestas:**
- `200` - Pesaje encontrado
- `404` - No encontrado

### GET /api/pesajes

Obtiene todos los pesajes.

### GET /api/pesajes/filtrar

Filtra pesajes por rango de fechas.

**Parámetros:**
- `desde` (required) - Fecha inicio ISO (ej: `2026-01-01T00:00:00`)
- `hasta` (required) - Fecha fin ISO (ej: `2026-12-31T23:59:59`)

### GET /api/pesajes/estado/{estado}

Obtiene pesajes filtrados por estado.

## Modelo de Error

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Transición no permitida: INGRESADO -> APROBADO",
  "timestamp": "2026-06-26T12:00:00"
}
```
