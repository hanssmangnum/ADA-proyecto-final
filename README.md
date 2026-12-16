# ada-ui — interfaz Swing de Soporte técnico

Solo la interfaz. El motor (árbol rojinegro, cola) lo escribe el equipo.

## Ejecutar
`powershell -File ejecutar.ps1`  (Java 17). Fuentes en `fonts/` (Oxanium).

## Estructura
- `ui/` pantallas y componentes dibujados a mano (sombras, diagonales, tickets). Ventana mínima 1100x720.
- `logica/ServicioSoporte` **contrato**: lo único que la interfaz conoce del motor.
- `logica/AdaptadorGestor` puente hacia el `GestorSoporte` del equipo (ver abajo).
- `modelo/`, `excepciones/` copia de las clases del equipo (la `Solicitud` aquí tiene getters extra).

## Motor
`ui.Main` usa el `GestorSoporte` del equipo (`src/estructuras`, `src/logica/GestorSoporte.java`, sin modificar) a través de `AdaptadorGestor`.
- Único cambio sobre las clases del equipo: `Solicitud` tiene 4 getters más (solicitante, tipo, descripción, fecha).
- **Provisional:** el motor solo imprime sus listados, así que el adaptador arma listas y resumen consultando id por id (1, 2, 3...).
  Cuando el motor tenga `listarPorEstado`, `listarOrdenadas` y `resumen` que devuelvan datos, reemplazar esos 3 métodos y borrar `todasPorId()`.

## Reglas
- La interfaz solo oculta botones; el motor debe validar las transiciones y las solicitudes cerradas (ya lo hace `Solicitud.cambiarEstado`).
- "Atender" siempre toma la primera pendiente (FIFO).
- Pendiente de diseño: cancelar una solicitud que no es la primera de su columna (hoy solo la primera tiene botones).
