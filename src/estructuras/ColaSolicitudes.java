package estructuras;
import modelo.EstadoSolicitud;
import modelo.Solicitud;

public class ColaSolicitudes {
    private NodoCola frente;
    private NodoCola fin;
    private int tamano;

    public ColaSolicitudes(){
        this.frente = null;
        this.fin = null;
        this.tamano = 0;
    }

    public boolean estaVacia(){
        return frente == null;
    }

    public void encolar(Solicitud solicitud){
        NodoCola nuevo = new NodoCola(solicitud);
        if(estaVacia()){
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        tamano++;
    }

    public Solicitud desencolar() {
        if(estaVacia()){
            return null;
        }

        Solicitud aux = frente.solicitud;
        frente = frente.siguiente;

        if(frente == null) {
            fin = null;
        }
        tamano--;
        return aux;
    }

    /**
     * Recorre la cola del frente al fin SIN sacar nada y devuelve las pendientes en orden de atención (FIFO), O(n).
     * Las canceladas siguen en la cola hasta que atenderSiguiente las descarta, por eso se filtra por estado.
     */
    public Solicitud[] pendientesEnOrden() {
        int cantidad = 0;
        for (NodoCola actual = frente; actual != null; actual = actual.siguiente) {
            if (actual.solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
                cantidad++;
            }
        }
        Solicitud[] resultado = new Solicitud[cantidad];
        int i = 0;
        for (NodoCola actual = frente; actual != null; actual = actual.siguiente) {
            if (actual.solicitud.getEstado() == EstadoSolicitud.PENDIENTE) {
                resultado[i] = actual.solicitud;
                i++;
            }
        }
        return resultado;
    }
}
