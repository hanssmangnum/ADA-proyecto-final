package estructuras;
import modelo.Solicitud;

public class NodoCola {
    Solicitud solicitud;
    NodoCola siguiente;

    public NodoCola(Solicitud solicitud) {
        this.solicitud = solicitud;
        this.siguiente = null;
    }
}
