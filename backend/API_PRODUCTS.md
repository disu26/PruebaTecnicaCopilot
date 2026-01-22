# API de Gestión de Productos

## Descripción
Sistema CRUD completo para la gestión de productos en la plataforma e-commerce.

## Modelo de Producto

```json
{
  "id": 1,
  "nombre": "Producto Ejemplo",
  "descripcion": "Descripción del producto",
  "precio": 99.99,
  "stock": 50,
  "fechaCreacion": "2026-01-22T10:30:00",
  "fechaActualizacion": "2026-01-22T10:30:00"
}
```

## Endpoints Disponibles

### 1. Obtener todos los productos
**GET** `/api/products`

**Respuesta exitosa (200):**
```json
[
  {
    "id": 1,
    "nombre": "Laptop HP",
    "descripcion": "Laptop HP 15.6 pulgadas, 8GB RAM",
    "precio": 799.99,
    "stock": 25,
    "fechaCreacion": "2026-01-22T10:00:00",
    "fechaActualizacion": "2026-01-22T10:00:00"
  }
]
```

---

### 2. Obtener producto por ID
**GET** `/api/products/{id}`

**Parámetros:**
- `id` (path): ID del producto

**Respuesta exitosa (200):**
```json
{
  "id": 1,
  "nombre": "Laptop HP",
  "descripcion": "Laptop HP 15.6 pulgadas, 8GB RAM",
  "precio": 799.99,
  "stock": 25,
  "fechaCreacion": "2026-01-22T10:00:00",
  "fechaActualizacion": "2026-01-22T10:00:00"
}
```

**Respuesta de error (404):**
```json
{
  "timestamp": "2026-01-22T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Producto con ID 999 no encontrado",
  "path": "/api/products/999"
}
```

---

### 3. Crear nuevo producto
**POST** `/api/products`

**Body (JSON):**
```json
{
  "nombre": "Mouse Inalámbrico",
  "descripcion": "Mouse inalámbrico ergonómico con 6 botones",
  "precio": 29.99,
  "stock": 100
}
```

**Validaciones:**
- `nombre`: Obligatorio, entre 3 y 100 caracteres
- `descripcion`: Obligatoria, máximo 500 caracteres
- `precio`: Obligatorio, mayor a 0
- `stock`: Obligatorio, no puede ser negativo

**Respuesta exitosa (201):**
```json
{
  "id": 2,
  "nombre": "Mouse Inalámbrico",
  "descripcion": "Mouse inalámbrico ergonómico con 6 botones",
  "precio": 29.99,
  "stock": 100,
  "fechaCreacion": "2026-01-22T10:35:00",
  "fechaActualizacion": "2026-01-22T10:35:00"
}
```

**Respuesta de error (400) - Validación:**
```json
{
  "timestamp": "2026-01-22T10:35:00",
  "status": 400,
  "error": "Validation Failed",
  "errors": {
    "nombre": "El nombre del producto es obligatorio",
    "precio": "El precio debe ser mayor a 0"
  },
  "path": "/api/products"
}
```

**Respuesta de error (400) - Nombre duplicado:**
```json
{
  "timestamp": "2026-01-22T10:35:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Ya existe un producto con el nombre: Mouse Inalámbrico",
  "path": "/api/products"
}
```

---

### 4. Actualizar producto
**PUT** `/api/products/{id}`

**Parámetros:**
- `id` (path): ID del producto a actualizar

**Body (JSON):**
```json
{
  "nombre": "Mouse Inalámbrico Pro",
  "descripcion": "Mouse inalámbrico profesional con 8 botones programables",
  "precio": 39.99,
  "stock": 80
}
```

**Respuesta exitosa (200):**
```json
{
  "id": 2,
  "nombre": "Mouse Inalámbrico Pro",
  "descripcion": "Mouse inalámbrico profesional con 8 botones programables",
  "precio": 39.99,
  "stock": 80,
  "fechaCreacion": "2026-01-22T10:35:00",
  "fechaActualizacion": "2026-01-22T11:00:00"
}
```

---

### 5. Eliminar producto
**DELETE** `/api/products/{id}`

**Parámetros:**
- `id` (path): ID del producto a eliminar

**Respuesta exitosa (200):**
```json
{
  "message": "Producto eliminado exitosamente",
  "id": "2"
}
```

---

### 6. Buscar productos por nombre
**GET** `/api/products/search?nombre={nombre}`

**Parámetros:**
- `nombre` (query): Término de búsqueda (búsqueda parcial, insensible a mayúsculas)

**Ejemplo:** `/api/products/search?nombre=mouse`

**Respuesta exitosa (200):**
```json
[
  {
    "id": 2,
    "nombre": "Mouse Inalámbrico",
    "descripcion": "Mouse inalámbrico ergonómico",
    "precio": 29.99,
    "stock": 100,
    "fechaCreacion": "2026-01-22T10:35:00",
    "fechaActualizacion": "2026-01-22T10:35:00"
  },
  {
    "id": 3,
    "nombre": "Mouse Gaming",
    "descripcion": "Mouse gaming RGB",
    "precio": 59.99,
    "stock": 45,
    "fechaCreacion": "2026-01-22T10:40:00",
    "fechaActualizacion": "2026-01-22T10:40:00"
  }
]
```

---

### 7. Obtener productos con stock disponible
**GET** `/api/products/available`

**Respuesta exitosa (200):**
Retorna todos los productos con stock mayor a 0.

---

### 8. Obtener productos con stock bajo
**GET** `/api/products/low-stock?umbral={umbral}`

**Parámetros:**
- `umbral` (query, opcional): Umbral de stock bajo (default: 10)

**Ejemplo:** `/api/products/low-stock?umbral=20`

**Respuesta exitosa (200):**
Retorna todos los productos con stock menor o igual al umbral especificado.

---

### 9. Actualizar stock de un producto
**PATCH** `/api/products/{id}/stock`

**Parámetros:**
- `id` (path): ID del producto

**Body (JSON):**
```json
{
  "cantidad": -5
}
```

**Nota:** 
- Valores positivos incrementan el stock
- Valores negativos decrementan el stock

**Respuesta exitosa (200):**
```json
{
  "id": 2,
  "nombre": "Mouse Inalámbrico",
  "descripcion": "Mouse inalámbrico ergonómico",
  "precio": 29.99,
  "stock": 95,
  "fechaCreacion": "2026-01-22T10:35:00",
  "fechaActualizacion": "2026-01-22T11:15:00"
}
```

**Respuesta de error (400) - Stock insuficiente:**
```json
{
  "timestamp": "2026-01-22T11:15:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Stock insuficiente. Stock actual: 5",
  "path": "/api/products/2/stock"
}
```

---

## Características Implementadas

### ✅ CRUD Completo
- Crear productos
- Leer productos (individual y listado completo)
- Actualizar productos
- Eliminar productos

### ✅ Validaciones
- Bean Validation en todos los campos
- Validación de nombres duplicados
- Validación de stock negativo
- Mensajes de error descriptivos

### ✅ Búsqueda y Filtrado
- Búsqueda por nombre (parcial, case-insensitive)
- Filtro de productos con stock disponible
- Filtro de productos con stock bajo

### ✅ Gestión de Stock
- Actualización incremental/decremental de stock
- Validación de stock insuficiente

### ✅ Manejo de Excepciones
- Excepciones personalizadas
- Manejador global con @ControllerAdvice
- Respuestas HTTP estructuradas

### ✅ Auditoría
- Fechas de creación y actualización automáticas
- @PrePersist y @PreUpdate para timestamps

---

## Ejemplos de Uso con cURL

### Crear un producto
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Teclado Mecánico",
    "descripcion": "Teclado mecánico RGB con switches azules",
    "precio": 89.99,
    "stock": 30
  }'
```

### Obtener todos los productos
```bash
curl http://localhost:8080/api/products
```

### Obtener un producto específico
```bash
curl http://localhost:8080/api/products/1
```

### Actualizar un producto
```bash
curl -X PUT http://localhost:8080/api/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Teclado Mecánico Pro",
    "descripcion": "Teclado mecánico profesional RGB",
    "precio": 99.99,
    "stock": 25
  }'
```

### Eliminar un producto
```bash
curl -X DELETE http://localhost:8080/api/products/1
```

### Buscar productos
```bash
curl "http://localhost:8080/api/products/search?nombre=teclado"
```

### Actualizar stock
```bash
curl -X PATCH http://localhost:8080/api/products/1/stock \
  -H "Content-Type: application/json" \
  -d '{"cantidad": -5}'
```

---

## Arquitectura del Código

### Capas del Sistema

1. **Model (Entidad)**
   - `Product.java`: Entidad JPA con validaciones y auditoría automática

2. **Repository (Capa de Datos)**
   - `ProductRepository.java`: Interface JPA con consultas personalizadas

3. **Service (Lógica de Negocio)**
   - `ProductService.java`: Lógica de negocio, validaciones y conversiones DTO

4. **Controller (API REST)**
   - `ProductController.java`: Endpoints REST con validaciones

5. **DTO (Transferencia de Datos)**
   - `ProductDTO.java`: Objeto de transferencia de datos con validaciones

6. **Exception Handling**
   - `ProductNotFoundException.java`: Excepción personalizada
   - `GlobalExceptionHandler.java`: Manejador global de excepciones

---

## Tecnologías Utilizadas

- **Java 21**
- **Spring Boot 3.4.1**
- **Spring Data JPA**
- **Spring Validation**
- **H2 Database** (en memoria)
- **Lombok** (reducción de código boilerplate)
- **Gradle** (gestión de dependencias)

---

## Próximos Pasos Sugeridos

1. Implementar paginación y ordenamiento
2. Agregar categorías de productos
3. Implementar imágenes de productos
4. Agregar descuentos y promociones
5. Implementar búsqueda avanzada con filtros múltiples
6. Agregar sistema de reviews y ratings
