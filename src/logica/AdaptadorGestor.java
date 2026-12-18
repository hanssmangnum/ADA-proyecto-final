package logica;

import java.util.ArrayList;
import java.util.List;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

/**
 * Puente entre la interfaz y el GestorSoporte del equipo.
 * Todo pasa directo al motor:
 * - todas por id y los estados en atención/resuelta/cancelada: recorrido inorden del árbol rojinegro;
 * - las pendientes: recorrido de la cola, en orden de atención;
 * - el resumen: contadores del gestor.
 */
public class AdaptadorGestor implements ServicioSoporte {
    private final GestorSoporte motor;

    public AdaptadorGestor(GestorSoporte motor) { this.motor = motor; }

    @Override public Solicitud registrar(String s, TipoRequerimiento t, String d) throws SoporteExcepcion { return motor.registrarSolicitud(s, t, d); }
    @Override public int siguienteId() { return motor.getSiguienteId(); }
    @Override public Solicitud consultarPorId(int id) throws SoporteExcepcion { return motor.consultarPorId(id); }
    @Override public Solicitud atenderSiguiente() throws SoporteExcepcion { return motor.atenderSiguiente(); }
    @Override public void resolver(int id) throws SoporteExcepcion { motor.resolverSolicitud(id); }
    @Override public void cancelar(int id) throws SoporteExcepcion { motor.cancelarSolicitud(id); }

    // El motor devuelve arreglos (sin librerías); aquí solo se pasan a List porque la interfaz Swing trabaja con List.
    private static List<Solicitud> comoLista(Solicitud[] arreglo) {
        List<Solicitud> r = new ArrayList<>(arreglo.length);
        for (Solicitud s : arreglo) r.add(s);
        return r;
    }

    @Override public List<Solicitud> listarPorEstado(EstadoSolicitud estado) { return comoLista(motor.obtenerPorEstado(estado)); }
    @Override public List<Solicitud> listarOrdenadas(boolean ascendente) { return comoLista(motor.obtenerOrdenadas(ascendente)); }

    @Override public Resumen resumen() {
        return new Resumen(motor.getTotalRegistradas(), motor.getPendientes(), motor.getEnAtencion(),
                motor.getResueltas(), motor.getCanceladas());
    }
}
