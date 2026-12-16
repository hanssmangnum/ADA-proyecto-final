package logica;

import java.util.List;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

/**
 * CONTRATO entre la interfaz y el motor.
 * La interfaz solo conoce esta interfaz. El motor real (GestorSoporte) debe implementarla
 * (o tener un adaptador) y devolver los datos en vez de imprimirlos.
 * Toda regla (ids, transiciones, cerradas) se valida AQUÍ DENTRO, no en la interfaz.
 */
public interface ServicioSoporte {
    Solicitud registrar(String solicitante, TipoRequerimiento tipo, String descripcion) throws SoporteExcepcion;
    Solicitud consultarPorId(int id) throws SoporteExcepcion;
    /** Toma la primera pendiente según la política (FIFO) y la pasa a EN_ATENCION. */
    Solicitud atenderSiguiente() throws SoporteExcepcion;
    void resolver(int id) throws SoporteExcepcion;
    void cancelar(int id) throws SoporteExcepcion;
    /** Solicitudes de un estado. Las pendientes deben venir en orden de llegada. */
    List<Solicitud> listarPorEstado(EstadoSolicitud estado);
    /** Todas, ordenadas por id (sin usar sort de la librería en el motor real). */
    List<Solicitud> listarOrdenadas(boolean ascendente);
    Resumen resumen();
}
