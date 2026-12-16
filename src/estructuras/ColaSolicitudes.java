package estructuras;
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
}
