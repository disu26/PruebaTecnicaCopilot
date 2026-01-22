# Instrucciones del Proyecto E-commerce

## Información General
Este es un proyecto de una plataforma de e-commerce simple desarrollada con las siguientes especificaciones técnicas.

## Stack Tecnológico
- **Lenguaje**: Java 21
- **Framework**: Spring Boot
- **Sistema de Build**: Gradle
- **Base de Datos**: H2 (en memoria)
- **Arquitectura**: MVC (Model-View-Controller)

## Estructura del Proyecto
- **Modelos**: Entidades JPA ubicadas en `src/main/java/com/ecommerce/backend/model`
- **Controladores**: REST Controllers en `src/main/java/com/ecommerce/backend/controller`
- **Servicios**: Lógica de negocio en `src/main/java/com/ecommerce/backend/service`
- **Repositorios**: Interfaces JPA Repository en `src/main/java/com/ecommerce/backend/repository`

## Convenciones de Código
- Usar anotaciones de Spring Boot (`@RestController`, `@Service`, `@Repository`, `@Entity`)
- Implementar validaciones con Bean Validation (`@Valid`, `@NotNull`, `@Email`, etc.)
- Usar `ResponseEntity` para las respuestas HTTP
- Manejo de excepciones centralizado con `@ControllerAdvice`

## Seguridad
- Implementar autenticación JWT
- Usar BCrypt para encriptar contraseñas
- Endpoints públicos: `/api/auth/**`
- Endpoints protegidos: requieren token JWT

## Base de Datos
- Usar H2 en memoria para desarrollo
- JPA con Hibernate como ORM
- DDL auto: update

## Funcionalidades Principal del E-commerce
- Gestión de usuarios y autenticación
- Catálogo de productos
- Carrito de compras
- Procesamiento de órdenes
