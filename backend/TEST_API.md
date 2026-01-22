# Script de Prueba - API de Productos

## Instrucciones
Este archivo contiene comandos de PowerShell para probar la API de productos.
La aplicación debe estar corriendo en http://localhost:8080

## 1. Crear productos de ejemplo

```powershell
# Producto 1: Laptop
$producto1 = @{
    nombre = "Laptop HP Pavilion"
    descripcion = "Laptop HP 15.6 pulgadas, Intel Core i5, 8GB RAM, 256GB SSD"
    precio = 799.99
    stock = 25
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $producto1 -ContentType "application/json"

# Producto 2: Mouse
$producto2 = @{
    nombre = "Mouse Logitech G502"
    descripcion = "Mouse gaming con sensor HERO 25K, 11 botones programables"
    precio = 79.99
    stock = 50
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $producto2 -ContentType "application/json"

# Producto 3: Teclado
$producto3 = @{
    nombre = "Teclado Mecánico Razer"
    descripcion = "Teclado mecánico RGB con switches verdes, retroiluminación Chroma"
    precio = 129.99
    stock = 15
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $producto3 -ContentType "application/json"

# Producto 4: Monitor
$producto4 = @{
    nombre = "Monitor LG UltraWide"
    descripcion = "Monitor 34 pulgadas, resolución 2560x1080, IPS, 75Hz"
    precio = 399.99
    stock = 8
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $producto4 -ContentType "application/json"

# Producto 5: Auriculares
$producto5 = @{
    nombre = "Auriculares Sony WH-1000XM4"
    descripcion = "Auriculares inalámbricos con cancelación de ruido activa"
    precio = 349.99
    stock = 30
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $producto5 -ContentType "application/json"
```

## 2. Obtener todos los productos

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method GET | ConvertTo-Json -Depth 10
```

## 3. Obtener un producto específico (ID = 1)

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/products/1" -Method GET | ConvertTo-Json
```

## 4. Buscar productos por nombre

```powershell
# Buscar productos que contengan "mouse"
Invoke-RestMethod -Uri "http://localhost:8080/api/products/search?nombre=mouse" -Method GET | ConvertTo-Json -Depth 10

# Buscar productos que contengan "monitor"
Invoke-RestMethod -Uri "http://localhost:8080/api/products/search?nombre=monitor" -Method GET | ConvertTo-Json -Depth 10
```

## 5. Obtener productos con stock disponible

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/products/available" -Method GET | ConvertTo-Json -Depth 10
```

## 6. Obtener productos con stock bajo (umbral = 10)

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/products/low-stock?umbral=10" -Method GET | ConvertTo-Json -Depth 10
```

## 7. Actualizar un producto (ID = 1)

```powershell
$productoActualizado = @{
    nombre = "Laptop HP Pavilion Gaming"
    descripcion = "Laptop HP Gaming 15.6 pulgadas, Intel Core i7, 16GB RAM, 512GB SSD, GTX 1650"
    precio = 999.99
    stock = 20
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products/1" -Method PUT -Body $productoActualizado -ContentType "application/json" | ConvertTo-Json
```

## 8. Actualizar stock de un producto (ID = 2)

```powershell
# Decrementar stock en 5 unidades
$stockUpdate = @{
    cantidad = -5
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products/2/stock" -Method PATCH -Body $stockUpdate -ContentType "application/json" | ConvertTo-Json

# Incrementar stock en 20 unidades
$stockUpdate = @{
    cantidad = 20
} | ConvertTo-Json

Invoke-RestMethod -Uri "http://localhost:8080/api/products/2/stock" -Method PATCH -Body $stockUpdate -ContentType "application/json" | ConvertTo-Json
```

## 9. Eliminar un producto (ID = 3)

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/products/3" -Method DELETE | ConvertTo-Json
```

## 10. Probar validaciones (debe fallar)

```powershell
# Intentar crear producto sin nombre (debe dar error 400)
$productoInvalido = @{
    descripcion = "Producto sin nombre"
    precio = 50.00
    stock = 10
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $productoInvalido -ContentType "application/json"
} catch {
    Write-Host "Error esperado - Validación:" -ForegroundColor Yellow
    $_.ErrorDetails.Message | ConvertFrom-Json | ConvertTo-Json -Depth 10
}

# Intentar crear producto con precio negativo (debe dar error 400)
$productoInvalido2 = @{
    nombre = "Producto con precio negativo"
    descripcion = "Este producto tiene un precio inválido"
    precio = -10.00
    stock = 5
} | ConvertTo-Json

try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $productoInvalido2 -ContentType "application/json"
} catch {
    Write-Host "Error esperado - Precio negativo:" -ForegroundColor Yellow
    $_.ErrorDetails.Message | ConvertFrom-Json | ConvertTo-Json -Depth 10
}
```

## 11. Probar producto no encontrado (debe dar error 404)

```powershell
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/products/9999" -Method GET
} catch {
    Write-Host "Error esperado - Producto no encontrado:" -ForegroundColor Yellow
    $_.ErrorDetails.Message | ConvertFrom-Json | ConvertTo-Json
}
```

---

## Script Completo de Prueba Automatizada

Guarda este script como `test-api.ps1` y ejecútalo:

```powershell
# test-api.ps1
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Prueba de API de Productos - E-commerce" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. Crear productos
Write-Host "1. Creando productos de ejemplo..." -ForegroundColor Green

$productos = @(
    @{ nombre = "Laptop HP"; descripcion = "Laptop HP 15.6 pulgadas"; precio = 799.99; stock = 25 },
    @{ nombre = "Mouse Logitech"; descripcion = "Mouse gaming"; precio = 79.99; stock = 50 },
    @{ nombre = "Teclado Mecánico"; descripcion = "Teclado RGB"; precio = 129.99; stock = 5 },
    @{ nombre = "Monitor LG"; descripcion = "Monitor 34 pulgadas"; precio = 399.99; stock = 8 }
)

foreach ($prod in $productos) {
    $json = $prod | ConvertTo-Json
    $result = Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method POST -Body $json -ContentType "application/json"
    Write-Host "  ✓ Creado: $($result.nombre) - ID: $($result.id)" -ForegroundColor Gray
}

Write-Host ""

# 2. Listar productos
Write-Host "2. Listando todos los productos..." -ForegroundColor Green
$allProducts = Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method GET
Write-Host "  Total de productos: $($allProducts.Count)" -ForegroundColor Gray

Write-Host ""

# 3. Buscar productos
Write-Host "3. Buscando productos con 'Mouse'..." -ForegroundColor Green
$searchResults = Invoke-RestMethod -Uri "http://localhost:8080/api/products/search?nombre=mouse" -Method GET
Write-Host "  Encontrados: $($searchResults.Count)" -ForegroundColor Gray

Write-Host ""

# 4. Productos con stock bajo
Write-Host "4. Productos con stock bajo (umbral=10)..." -ForegroundColor Green
$lowStock = Invoke-RestMethod -Uri "http://localhost:8080/api/products/low-stock?umbral=10" -Method GET
Write-Host "  Productos con stock bajo: $($lowStock.Count)" -ForegroundColor Gray
foreach ($prod in $lowStock) {
    Write-Host "  - $($prod.nombre): $($prod.stock) unidades" -ForegroundColor Yellow
}

Write-Host ""

# 5. Actualizar stock
Write-Host "5. Actualizando stock del producto ID 1..." -ForegroundColor Green
$stockUpdate = @{ cantidad = -5 } | ConvertTo-Json
$updated = Invoke-RestMethod -Uri "http://localhost:8080/api/products/1/stock" -Method PATCH -Body $stockUpdate -ContentType "application/json"
Write-Host "  Nuevo stock: $($updated.stock)" -ForegroundColor Gray

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✓ Pruebas completadas exitosamente" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
```

Para ejecutar el script:
```powershell
.\test-api.ps1
```
