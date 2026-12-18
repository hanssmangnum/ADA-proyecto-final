package logica;

import java.util.List;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

/**
 * Contrato entre la interfaz y el motor: la interfaz solo conoce esto.
 * Lo implementa AdaptadorGestor sobre el GestorSoporte del equipo.
 * Toda regla (ids, transiciones, cerradas) la valida el motor, no la interfaz.
 */
public interface ServicioSoporte {
    Solicitud registrar(String solicitante, TipoRequerimiento tipo, String descripcion) throws SoporteExcepcion;
    /** El id que el motor asignará a la próxima solicitud (solo para mostrarlo). */
    int siguienteId();
    Solicitud consultarPorId(int id) throws SoporteExcepcion;
    /** Toma la primera pendiente según la política (FIFO) y la pasa a EN_ATENCION. */
    Solicitud atenderSiguiente() throws SoporteExcepcion;
    void resolver(int id) throws SoporteExcepcion;
    void cancelar(int id) throws SoporteExcepcion;
    /** Solicitudes de un estado. Las pendientes deben venir en orden de llegada. */
    List<Solicitud> listarPorEstado(EstadoSolicitud estado);
    /** Todas, ordenadas por id (recorrido inorden del árbol, sin sort). */
    List<Solicitud> listarOrdenadas(boolean ascendente);
    Resumen resumen();
}
