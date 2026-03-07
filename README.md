# Bank Application - Microservices API

Este repositorio contiene la implementación de la prueba técnica para el sistema bancario, dividida en una arquitectura de microservicios usando Spring Boot.

## 🏗️ Arquitectura y Tecnologías
El proyecto está diseñado bajo los principios de **Clean Architecture** y **SOLID**, separando las responsabilidades en capas (Controllers, Services, Repositories) para garantizar escalabilidad y fácil mantenimiento.

* **Backend:** Java 11, Spring Boot
* **Persistencia:** Spring Data JPA, Hibernate
* **Base de Datos:** H2 Database (In-Memory) con estrategia `GenerationType.AUTO` para máxima compatibilidad de esquemas.

## 🚀 Microservicios Implementados

El sistema se divide en dos dominios principales que se comunican de forma asincrónica:

1. **Client Microservice (Puerto 8001):**
   * Gestiona la herencia entre `Person` y `Client`.
   * Expone endpoints RESTful para el CRUD de clientes.
   
2. **Account Microservice (Puerto 8000):**
   * Gestiona las entidades `Account` y `Transaction`.
   * Implementa validaciones de negocio (ej. "Saldo no disponible").
   * **Comunicación Asincrónica (F6):** Implementa el patrón de llamadas no bloqueantes utilizando `@Async` y `CompletableFuture` para integrar la información del cliente desde el puerto 8001 al generar el reporte de estado de cuenta, sin bloquear el hilo principal.

## 🧠 Decisiones de Diseño y Buenas Prácticas (Clean Code)

* **Patrón DTO (Data Transfer Object):** Se implementaron DTOs en todas las capas de los controladores para evitar la exposición directa de las entidades de la base de datos y prevenir vulnerabilidades de sobre-asignación (Over-posting).
* **Manejo de Excepciones Globales:** Se diseñó una estructura para capturar excepciones de negocio (como `InsufficientBalanceException` o `ResourceNotFoundException`) y retornar respuestas HTTP consistentes y limpias al cliente.
* **Patrón Repository:** Centralización del acceso a datos mediante interfaces de Spring Data JPA.
* **Inyección de Dependencias:** Uso estricto de inyección por constructor para facilitar el testing y garantizar la inmutabilidad de los servicios.

## 🛠️ Nota Técnica (Post-Submission Fix)

Durante la evaluación en la plataforma automatizada, se detectó un error en tiempo de ejecución (`MappingException`) en el microservicio de `Account` que impidió el levantamiento del contexto de Spring Boot en el puerto 8000. 

* **Causa:** Un conflicto de mapeo redundante en la entidad `Transaction.java` (coexistencia de `@Column(name = "account_id")` y `@JoinColumn(name = "account_id")` para el mismo campo).
* **Solución:** Eliminar la columna redundante.

## 👨‍💻 Autor
**David Fueltala**
*Backend Developer*
