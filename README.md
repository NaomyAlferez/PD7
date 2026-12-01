# Sistema Administrativo de Stands 

Sistema en línea de comandos para la gestión de espacios (stands), editoriales, reservaciones y pagos parciales de la **Feria Internacional de la Lectura Yucatán (FILEY)**, implementado bajo la arquitectura **MVC + DAO** con persistencia **JDBC** sobre base de datos relacional **H2** y manejo de excepciones personalizadas.

##  Características Principales
- **Gestión CRUD completa por entidad:** Operaciones para **Stands**, **Editoriales**, **Reservaciones** y **Pagos** con separación estricta entre conexión (`ConexionBD`) y acceso a datos (`*DAO`).
- **Administración de Pagos (Abonos):**
  - Registro de pagos parciales asociados a la reservación de una editorial antes de la fecha límite, actualizando automáticamente el saldo acumulado.
  - Consulta de pagos realizados en un **mes y año específicos**.
  - Consulta de pagos realizados para **una reservación de una editorial en específico**.
- **Validaciones y Excepciones Personalizadas:** Control de reglas de negocio y errores de persistencia mediante `DatoInvalidoException`, `EntidadNoEncontradaException` y `AccesoDatosException`.
- **Motor de Notificaciones:** Alertas administrativas sobre vencimiento de pronto pago y saldos pendientes de reservaciones.

##  Documentación Técnica

-  **[Especificación de Requisitos](docs/Requisitos.md)**
-  **[Arquitectura MVC + DAO, Diagrama de Clases, Entidad-Relación y Excepciones](docs/Arquitectura.md)**
-  **[Explicación de la PD7](docs/ExplicacionPD7.md)**

---
## 🎥 Evidencia (Prueba de Desempeño 7)
▶️ **[Clic aquí para ver el video explicativo (máx. 5 min)]()*