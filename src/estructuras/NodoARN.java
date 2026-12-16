package estructuras;
import modelo.Solicitud;


public class NodoARN {
    Solicitud solicitud;
    ColorNodo color;
    NodoARN izquierdo;
    NodoARN derecho;
    NodoARN padre;

    public NodoARN(Solicitud solicitud) {
        this.solicitud = solicitud;
        this.color = ColorNodo.ROJO;
        this.izquierdo = null;
        this.derecho = null;
        this.padre = null;
    }
}
