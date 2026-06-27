# Arquitectura del Sistema

## Diagrama de Capas

```
┌─────────────────────────────────────────────┐
│              Controller Layer               │
│         WeighingController (REST)           │
├─────────────────────────────────────────────┤
│              Service Layer                  │
│     WeighingService (Lógica de Negocio)     │
├──────────────────────┬──────────────────────┤
│  Persistence Layer   │  Integration Layer   │
│  RegistroPesajeRepo  │ ExternalScaleClient  │
│     (MongoDB)        │  (RestTemplate +     │
│                      │   Redis Cache)       │
└──────────────────────┴──────────────────────┘
```

## Componentes

### Controller (`WeighingController`)
- Expone endpoints REST bajo `/api/pesajes`
- Valida requests con Jakarta Validation
- Documentado con OpenAPI/Swagger

### Service (`WeighingService`)
- Conversión kg → Sansas
- Clasificación de paquetes
- Validación de restricción horaria
- Validación de regla balanza prima
- Máquina de estados de pesaje

### Client (`ExternalScaleClient`)
- Consulta API externa de balanzas
- Reintentos exponenciales con Resilience4j (máx. 3)
- Caché Redis con TTL de 120 segundos
- Fallback a caché o especificación por defecto

### Repository (`RegistroPesajeRepository`)
- Operaciones CRUD sobre MongoDB
- Queries por fecha, estado y balanza

## Estructura de Paquetes

```
com.sansaweigh
├── client/          → Integración con APIs externas
├── config/          → Configuración (Redis, RestTemplate)
├── controller/      → Controladores REST
├── domain/          → Entidades y enums de dominio
├── dto/             → Objetos de transferencia
├── exception/       → Excepciones y handler global
├── repository/      → Repositorios MongoDB
├── service/         → Lógica de negocio
└── util/            → Utilidades (SansaConverter, PrimeChecker)
```

## Máquina de Estados

```
INGRESADO → PESADO → APROBADO → DESPACHADO
                   → RECHAZADO → DESPACHADO
```

Cualquier transición fuera de las permitidas lanza `IllegalWeighingStateException` (HTTP 400).
