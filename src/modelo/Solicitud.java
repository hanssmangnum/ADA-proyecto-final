package modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import excepciones.SoporteExcepcion;

/**
 * Misma clase del motor del equipo, pero con los getters que la interfaz necesita.
 * Al conectar el motor real, solo hay que agregarle estos getters a SU Solicitud.
 */
public class Solicitud {
    private final int id;
    private final LocalDateTime fechaHoraRegistro;
    private final String solicitante;
    private final TipoRequerimiento tipo;
    private final String descripcion;
    private EstadoSolicitud estado;

    public Solicitud(int id, LocalDateTime fechaHoraRegistro, String solicitante, TipoRequerimiento tipo, String descripcion) {
        this.id = id;
        this.fechaHoraRegistro = fechaHoraRegistro;
        this.solicitante = solicitante;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estado = EstadoSolicitud.PENDIENTE;
    }

    public int getId() { return id; }
    public LocalDateTime getFechaHoraRegistro() { return fechaHoraRegistro; }   // NUEVO
    public String getSolicitante() { return solicitante; }                      // NUEVO
    public TipoRequerimiento getTipo() { return tipo; }                         // NUEVO
    public String getDescripcion() { return descripcion; }                      // NUEVO
    public EstadoSolicitud getEstado() { return estado; }

    public boolean estaCerrada() {
        return estado == EstadoSolicitud.RESUELTA || estado == EstadoSolicitud.CANCELADA;
    }

    public void cambiarEstado(EstadoSolicitud nuevoEstado) throws SoporteExcepcion {
        if (estaCerrada()) {
            throw new SoporteExcepcion("La solicitud #" + id + " ya está cerrada (" + estado + ").");
        }
        if (this.estado == EstadoSolicitud.PENDIENTE && nuevoEstado == EstadoSolicitud.RESUELTA) {
            throw new SoporteExcepcion("Una solicitud pendiente pasa primero a EN_ATENCION");
        }
        if (this.estado == EstadoSolicitud.EN_ATENCION && nuevoEstado == EstadoSolicitud.PENDIENTE) {
            throw new SoporteExcepcion("Una solicitud en atención no puede volver a estado PENDIENTE.");
        }
        this.estado = nuevoEstado;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return String.format("[SOL-%03d] %s | %s | %s | %s | Estado: %s",
                id, fechaHoraRegistro.format(fmt), solicitante, tipo, descripcion, estado);
    }
}
