# Manual de Usuario

## Acceder a Swagger UI

Una vez levantada la aplicación, visita:

```
http://localhost:8080/swagger-ui.html
```

## Registrar un Pesaje

```bash
curl -X POST http://localhost:8080/api/pesajes \
  -H "Content-Type: application/json" \
  -d '{
    "scaleId": "100",
    "packageId": "PKG-001",
    "pesoKg": 5.0
  }'
```

Respuesta (201 Created):
```json
{
  "id": "667d...",
  "scaleId": "100",
  "packageId": "PKG-001",
  "pesoKg": 5.0,
  "weightInSansas": 3.74,
  "categoriaPeso": "LIVIANO",
  "estadoActual": "INGRESADO",
  "createdAt": "2026-06-26T12:00:00"
}
```

## Actualizar Estado

```bash
curl -X PUT http://localhost:8080/api/pesajes/{id}/estado \
  -H "Content-Type: application/json" \
  -d '{"nuevoEstado": "PESADO"}'
```

## Consultar Pesajes

### Obtener todos
```bash
curl http://localhost:8080/api/pesajes
```

### Obtener por ID
```bash
curl http://localhost:8080/api/pesajes/{id}
```

### Filtrar por fechas
```bash
curl "http://localhost:8080/api/pesajes/filtrar?desde=2026-01-01T00:00:00&hasta=2026-12-31T23:59:59"
```

### Filtrar por estado
```bash
curl http://localhost:8080/api/pesajes/estado/INGRESADO
```

## Códigos de Error

| Código | Descripción |
|---|---|
| 400 | Datos inválidos o transición de estado no permitida |
| 403 | Restricción horaria o regla de balanza prima |
| 500 | Error interno del servidor |
