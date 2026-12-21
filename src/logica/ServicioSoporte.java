package logica;

import java.util.List;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

public interface ServicioSoporte {
    Solicitud registrar(String solicitante, TipoRequerimiento tipo, String descripcion) throws SoporteExcepcion;
    int siguienteId();
    Solicitud consultarPorId(int id) throws SoporteExcepcion;
    Solicitud atenderSiguiente() throws SoporteExcepcion;
    void resolver(int id) throws SoporteExcepcion;
    void cancelar(int id) throws SoporteExcepcion;
    List<Solicitud> listarPorEstado(EstadoSolicitud estado);
    List<Solicitud> listarOrdenadas(boolean ascendente);
    Resumen resumen();
}
