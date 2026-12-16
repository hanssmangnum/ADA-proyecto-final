package logica;

import java.util.ArrayList;
import java.util.List;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

/**
 * Puente entre la interfaz y el GestorSoporte del equipo, SIN modificar el motor.
 * Las operaciones que el motor ya devuelve (registrar, consultar, atender, resolver, cancelar) pasan directo.
 * El motor solo IMPRIME sus listados, así que aquí se arman consultando id por id (1, 2, 3...).
 * ES PROVISIONAL: cuando el motor tenga listarPorEstado/listarOrdenadas/resumen que devuelvan datos,
 * se reemplazan los tres métodos marcados y se borra el recorrido por ids.
 */
public class AdaptadorGestor implements ServicioSoporte {
    private final GestorSoporte motor;

    public AdaptadorGestor(GestorSoporte motor) { this.motor = motor; }

    @Override public Solicitud registrar(String s, TipoRequerimiento t, String d) throws SoporteExcepcion { return motor.registrarSolicitud(s, t, d); }
    @Override public Solicitud consultarPorId(int id) throws SoporteExcepcion { return motor.consultarPorId(id); }
    @Override public Solicitud atenderSiguiente() throws SoporteExcepcion { return motor.atenderSiguiente(); }
    @Override public void resolver(int id) throws SoporteExcepcion { motor.resolverSolicitud(id); }
    @Override public void cancelar(int id) throws SoporteExcepcion { motor.cancelarSolicitud(id); }

    // ---- PROVISIONAL (reemplazar cuando el motor devuelva listas) ----
    private List<Solicitud> todasPorId() {
        List<Solicitud> r = new ArrayList<>();
        for (int id = 1; ; id++) {
            try { r.add(motor.consultarPorId(id)); }
            catch (SoporteExcepcion e) { break; }   // los ids del motor son consecutivos desde 1
        }
        return r;
    }

    @Override public List<Solicitud> listarPorEstado(EstadoSolicitud estado) {
        List<Solicitud> r = new ArrayList<>();
        for (Solicitud s : todasPorId()) if (s.getEstado() == estado) r.add(s);
        return r;
    }

    @Override public List<Solicitud> listarOrdenadas(boolean ascendente) {
        List<Solicitud> t = todasPorId();
        if (ascendente) return t;
        List<Solicitud> r = new ArrayList<>();
        for (int i = t.size() - 1; i >= 0; i--) r.add(t.get(i));
        return r;
    }

    @Override public Resumen resumen() {
        int p = 0, a = 0, re = 0, c = 0;
        List<Solicitud> t = todasPorId();
        for (Solicitud s : t) {
            switch (s.getEstado()) {
                case PENDIENTE: p++; break;
                case EN_ATENCION: a++; break;
                case RESUELTA: re++; break;
                default: c++;
            }
        }
        return new Resumen(t.size(), p, a, re, c);
    }
}
