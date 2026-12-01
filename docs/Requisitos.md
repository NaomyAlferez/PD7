# Especificacion de Requisitos 

## 1. Requisitos Funcionales

| ID | Nombre | Descripcion |
| --- | --- | --- |
| RF-01 | CRUD de Stands | Registrar, consultar (todos y por ID), actualizar y eliminar stands. |
| RF-02 | CRUD de Editoriales | Registrar, consultar (todos y por ID), actualizar y eliminar editoriales. |
| RF-03 | CRUD de Reservaciones | Registrar, consultar (todos y por ID), actualizar y eliminar reservaciones vinculando stand y editorial. |
| RF-04 | CRUD de Pagos | Registrar, consultar, actualizar y eliminar pagos parciales (abonos) asociados a una reservacion. |
| RF-05 | Consulta de pagos por mes | Listar los pagos realizados en un anio y mes especificos. |
| RF-06 | Consulta por reservacion y editorial | Listar los pagos realizados para una reservacion de una editorial en especifico. |
| RF-07 | Validacion de datos y saldos | Validar IDs, precios, correo, montos positivos, fecha limite y saldo pendiente antes de guardar o actualizar. |
| RF-08 | Alertas y notificaciones | Generar notificaciones a partir del estado de stands, editoriales y reservaciones. |

## 2. Requisitos No Funcionales

| ID | Nombre | Descripcion |
| --- | --- | --- |
| RNF-01 | Arquitectura MVC + DAO | Separar vista, controladores, modelos, DAOs y conexion a base de datos. |
| RNF-02 | Manejo de excepciones | Usar DatoInvalidoException, EntidadNoEncontradaException y AccesoDatosException. |
| RNF-03 | Consultas seguras | Usar PreparedStatement y cerrar recursos con try-with-resources. |
| RNF-04 | Control de versiones | Mantener el codigo, diagramas y video explicativo actualizados en Git y GitHub. |