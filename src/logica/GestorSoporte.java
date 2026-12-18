package logica;
import java.time.LocalDateTime;
import estructuras.ArbolRojinegro;
import estructuras.ColaSolicitudes;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;
import modelo.Solicitud;
import modelo.TipoRequerimiento;

public class GestorSoporte {
    private final ArbolRojinegro arbol;
    private final ColaSolicitudes cola;
    private int siguienteId;
    private int totalRegistradas;
    private int pendientes;
    private int enAtencion;
    private int resueltas;
    private int canceladas;

    public GestorSoporte() {
        this.arbol = new ArbolRojinegro();
        this.cola = new ColaSolicitudes();
        this.siguienteId = 1;
    }

    public Solicitud registrarSolicitud(String solicitante, TipoRequerimiento tipo, String descripcion) throws SoporteExcepcion {
        if( solicitante == null || solicitante.trim().isEmpty() || descripcion == null || descripcion.trim().isEmpty()){
            throw new SoporteExcepcion("El solicitante y la descripción son obligatorios.");
        }

        Solicitud nueva = new Solicitud(siguienteId, LocalDateTime.now(), solicitante.trim(), tipo, descripcion.trim());
        arbol.insertar(nueva);
        cola.encolar(nueva);
        siguienteId++;
        totalRegistradas++;
        pendientes++;
        return nueva;
    }

    public Solicitud consultarPorId(int id) throws SoporteExcepcion {
        Solicitud s = arbol.buscar(id);

        if(s == null){
            throw new SoporteExcepcion("No existe ninguna solicitud con ID: " + id);
        }

        return s;
    }

    public Solicitud atenderSiguiente() throws SoporteExcepcion {
        while(!cola.estaVacia()){
            Solicitud s = cola.desencolar();
            if(s.getEstado() == EstadoSolicitud.PENDIENTE) {
                s.cambiarEstado(EstadoSolicitud.EN_ATENCION);
                pendientes--;
                enAtencion++;
                return s;
            }
        }
        throw new SoporteExcepcion("No hay solicitudes pendientes por atender");
    }

    public void  resolverSolicitud(int id) throws SoporteExcepcion {
        Solicitud s = consultarPorId(id);
        s.cambiarEstado(EstadoSolicitud.RESUELTA);
        enAtencion -= 1;
        resueltas += 1;
    }

    public void cancelarSolicitud(int id) throws SoporteExcepcion {
        Solicitud s = consultarPorId(id);
        EstadoSolicitud estadoAnterior = s.getEstado();
        s.cambiarEstado(EstadoSolicitud.CANCELADA);

        if(estadoAnterior == EstadoSolicitud.PENDIENTE){
            pendientes--;
        } else if(estadoAnterior == EstadoSolicitud.EN_ATENCION){
            enAtencion--;
        }
        canceladas += 1;
    }

    public void registrarConId(int id, String solicitante, TipoRequerimiento tipo, String descripcion) throws SoporteExcepcion {
        if(solicitante == null || solicitante.trim().isEmpty() || descripcion == null || descripcion.trim().isEmpty()){
            throw new SoporteExcepcion("El solicitante y la descripción son obligatorios.");
        }
        Solicitud nueva =  new Solicitud(id, LocalDateTime.now(), solicitante.trim(), tipo, descripcion.trim());
        arbol.insertar(nueva);
        cola.encolar(nueva);
        if(id >= siguienteId){
            siguienteId = id + 1;
        }
        totalRegistradas++;
        pendientes++;
    }

    /** Ver todas las solicitudes ordenadas por id: recorrido inorden del árbol. */
    public Solicitud[] obtenerOrdenadas(boolean ascendente) {
        return arbol.recorrerInOrden(ascendente);
    }

    /**
     * Solicitudes de un estado.
     * Pendientes: en orden de atención, recorriendo la cola (la misma que usa atenderSiguiente).
     * Los demás estados ya salieron de la cola, así que se filtran del árbol (ordenadas por id).
     */
    public Solicitud[] obtenerPorEstado(EstadoSolicitud estado) {
        if (estado == EstadoSolicitud.PENDIENTE) {
            return cola.pendientesEnOrden();
        }
        return arbol.recorrerPorEstado(estado);
    }

    /** El id que se asignará a la próxima solicitud. */
    public int getSiguienteId() { return siguienteId; }

    public int getTotalRegistradas() { return totalRegistradas; }
    public int getPendientes() { return pendientes; }
    public int getEnAtencion() { return enAtencion; }
    public int getResueltas() { return resueltas; }
    public int getCanceladas() { return canceladas; }

    // ---- Versiones de consola (MenuConsola): imprimen lo mismo que devuelven los métodos de arriba ----

    public void listarTodas(){
        imprimir(obtenerOrdenadas(true));
    }

    public void listarPorEstado(EstadoSolicitud estado){
        imprimir(obtenerPorEstado(estado));
    }

    private void imprimir(Solicitud[] solicitudes) {
        if (totalRegistradas == 0) {
            System.out.println("No existen solicitudes registradas en el sistema");
            return;
        }
        for (int i = 0; i < solicitudes.length; i++) {
            System.out.println(solicitudes[i]);
        }
    }

    public void mostrarResumen(){
        System.out.println("===RESUMEN DE SOLICITUDES===:");
        System.out.println("Total registradas: " + totalRegistradas);
        System.out.println("Pendientes: " + pendientes);
        System.out.println("En Atencion: " + enAtencion);
        System.out.println("Resueltas: " + resueltas);
        System.out.println("Canceladas: " + canceladas);
    }
}
