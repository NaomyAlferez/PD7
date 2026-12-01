# Arquitectura del Sistema Administrativo de Stands

## 1. Visión General y Patrón Arquitectónico
El sistema está estructurado bajo el patrón **Modelo-Vista-Controlador (MVC)** combinado con el patrón **Data Access Object (DAO)** para separar la lógica de presentación y reglas de negocio del acceso a la base de datos relacional (H2).

- **`mx.uady.filey.config`**: Centraliza la configuración del sistema (`ConfiguracionSistema`) y la obtención de conexiones JDBC (`ConexionBD`).
- **`mx.uady.filey.modelo`**: Define las entidades del dominio (`Stand`, `Editorial`, `Reservacion`, `Pago` y la enumeración `EstadoStand`).
- **`mx.uady.filey.dao`**: Encapsula las consultas SQL con `PreparedStatement` y operaciones de persistencia (`StandDAO`, `EditorialDAO`, `ReservacionDAO`, `PagoDAO`).
- **`mx.uady.filey.controlador`**: Valida reglas de negocio, coordina cálculos/saldos y orquesta las llamadas entre capas (`StandControlador`, `EditorialControlador`, `ReservacionControlador`, `PagoControlador`).
- **`mx.uady.filey.vista`**: Administra la salida y visualización en consola (`ConsolaVista`).
- **`mx.uady.filey.servicio`**: Provee lógica de alertas y seguimiento (`ServicioNotificaciones`).
- **`mx.uady.filey.excepcion`**: Contiene las excepciones personalizadas del dominio (`DatoInvalidoException`, `EntidadNoEncontradaException`, `AccesoDatosException`).

---

## 2. Diagrama de Clases (Separación de Conexión, Operaciones BD y Pagos)

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class ConexionBD {
        <<config / conexión>>
        +obtenerConexion() Connection
    }

    class ConfiguracionSistema

    class ConsolaVista {
        +mostrarMensaje(String mensaje) void
        +mostrarNotificaciones(List~String~ alertas) void
    }

    class ServicioNotificaciones {
        +generarAlertas(List~Reservacion~, List~Stand~, List~Editorial~) List~String~
    }

    class Stand {
        -int id
        -double metrosCuadrados
        -double precio
        -EstadoStand estado
    }

    class EstadoStand {
        <<enumeration>>
        DISPONIBLE
        RESERVADO
        OCUPADO
        BLOQUEADO
    }

    class Editorial {
        -int id
        -String nombre
        -String correo
        -String telefono
    }

    class Reservacion {
        -int id
        -int idStand
        -int idEditorial
        -LocalDate fechaReserva
        -LocalDate fechaVencimiento
        -double montoPagado
        -boolean aplicaProntoPago
    }

    class Pago {
        -int id
        -int idReservacion
        -double monto
        -LocalDate fechaPago
        -String metodoPago
    }

    class StandDAO {
        <<operaciones BD>>
        +insertar(Stand) boolean
        +obtenerTodos() List~Stand~
        +obtenerPorId(int) Stand
        +actualizar(Stand) boolean
        +eliminar(int) boolean
    }

    class EditorialDAO {
        <<operaciones BD>>
        +insertar(Editorial) boolean
        +obtenerTodos() List~Editorial~
        +obtenerPorId(int) Editorial
        +actualizar(Editorial) boolean
        +eliminar(int) boolean
    }

    class ReservacionDAO {
        <<operaciones BD>>
        +insertar(Reservacion) boolean
        +obtenerTodos() List~Reservacion~
        +obtenerPorId(int) Reservacion
        +actualizar(Reservacion) boolean
        +eliminar(int) boolean
    }

    class PagoDAO {
        <<operaciones BD>>
        +insertar(Pago) boolean
        +obtenerTodos() List~Pago~
        +obtenerPorId(int) Pago
        +obtenerPorMes(int anio, int mes) List~Pago~
        +obtenerPorReservacionYEditorial(int idReservacion, int idEditorial) List~Pago~
        +actualizar(Pago) boolean
        +eliminar(int) boolean
    }

    class StandControlador {
        -StandDAO standDAO
        -ConsolaVista vista
        +registrarStand(Stand) boolean
        +listarStands() List~Stand~
        +buscarStandPorId(int) Stand
        +actualizarStand(Stand) boolean
        +eliminarStand(int) boolean
    }

    class EditorialControlador {
        -EditorialDAO editorialDAO
        -ConsolaVista vista
        +registrarEditorial(Editorial) boolean
        +listarEditoriales() List~Editorial~
        +buscarEditorialPorId(int) Editorial
        +actualizarEditorial(Editorial) boolean
        +eliminarEditorial(int) boolean
    }

    class ReservacionControlador {
        -ReservacionDAO reservacionDAO
        -ConsolaVista vista
        +registrarReservacion(Reservacion) boolean
        +listarReservaciones() List~Reservacion~
        +buscarReservacionPorId(int) Reservacion
        +actualizarReservacion(Reservacion) boolean
        +eliminarReservacion(int) boolean
    }

    class PagoControlador {
        -PagoDAO pagoDAO
        -ReservacionDAO reservacionDAO
        -StandDAO standDAO
        -EditorialDAO editorialDAO
        -ConsolaVista vista
        +registrarPago(Pago) boolean
        +listarPagos() List~Pago~
        +buscarPagoPorId(int) Pago
        +listarPagosPorMes(int anio, int mes) List~Pago~
        +listarPagosPorReservacionYEditorial(int idReservacion, int idEditorial) List~Pago~
        +actualizarPago(Pago) boolean
        +eliminarPago(int) boolean
    }

    class AccesoDatosException {
        -String operacion
        +getOperacion() String
    }

    class DatoInvalidoException {
        -String campo
        +getCampo() String
    }

    class EntidadNoEncontradaException {
        -String entidad
        -int id
        +getEntidad() String
        +getId() int
    }

    Main --> StandControlador
    Main --> EditorialControlador
    Main --> ReservacionControlador
    Main --> PagoControlador
    Main --> ConsolaVista
    Main --> ServicioNotificaciones

    StandControlador --> StandDAO
    StandControlador --> ConsolaVista
    StandControlador ..> DatoInvalidoException : lanza

    EditorialControlador --> EditorialDAO
    EditorialControlador --> ConsolaVista
    EditorialControlador ..> DatoInvalidoException : lanza

    ReservacionControlador --> ReservacionDAO
    ReservacionControlador --> ConsolaVista
    ReservacionControlador ..> DatoInvalidoException : lanza

    PagoControlador --> PagoDAO
    PagoControlador --> ReservacionDAO
    PagoControlador --> StandDAO
    PagoControlador --> EditorialDAO
    PagoControlador --> ConsolaVista
    PagoControlador ..> DatoInvalidoException : lanza

    StandDAO ..> ConexionBD : obtiene conexión
    EditorialDAO ..> ConexionBD : obtiene conexión
    ReservacionDAO ..> ConexionBD : obtiene conexión
    PagoDAO ..> ConexionBD : obtiene conexión

    StandDAO ..> AccesoDatosException : lanza
    StandDAO ..> EntidadNoEncontradaException : lanza
    EditorialDAO ..> AccesoDatosException : lanza
    EditorialDAO ..> EntidadNoEncontradaException : lanza
    ReservacionDAO ..> AccesoDatosException : lanza
    ReservacionDAO ..> EntidadNoEncontradaException : lanza
    PagoDAO ..> AccesoDatosException : lanza
    PagoDAO ..> EntidadNoEncontradaException : lanza

    Stand --> EstadoStand
    StandDAO --> Stand
    EditorialDAO --> Editorial
    ReservacionDAO --> Reservacion
    PagoDAO --> Pago