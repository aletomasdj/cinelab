# CineLab Rental - EFT DSY1102

Gestion de arriendo de equipamiento audiovisual (camaras, microfonos, paneles) con Java 17, JavaFX 21 (FXML + CSS), Maven y MySQL via JDBC.

## Puesta en marcha
1. Ejecutar `sql/cinelab_schema.sql` en MySQL 8.0.16+ (crea la base `cinelab_rental` con datos de prueba).
2. Copiar `src/main/resources/db.properties.example` como `db.properties` y poner su usuario/clave.
3. Abrir como proyecto Maven en IntelliJ y ejecutar `cl.cinelab.Launcher` (o `mvn javafx:run`).

## Arquitectura
`FXML -> Controller -> InventarioRepository -> IEquipoDAO / IClienteDAO -> ConexionBD -> MySQL`

- model: `EquipoAudiovisual` (abstracta) + `CamaraCine`, `MicrofonoProfesional`, `PanelIluminacion`; interfaz `VerificableTecnico`; `ClienteProductora`.
- Polimorfismo: `calcularCostoArriendo()` y `generarFichaVerificacion()`.
- Sobrecarga: `InventarioRepository.buscar(String)` y `buscar(String, EstadoEquipo)`.
- Reglas en el Repository: codigo unico, maximo 4 equipos por cliente, estado inicial Disponible, transiciones de estado en orden.
- Excepciones propias en `cl.cinelab.exception`.
- Modelo de datos: `docs/MER_CineLab.png` (3FN).
