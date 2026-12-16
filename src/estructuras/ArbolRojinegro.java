package estructuras;
import modelo.Solicitud;
import excepciones.SoporteExcepcion;

public class ArbolRojinegro {
    private final NodoARN NIL;
    private NodoARN raiz;

    public ArbolRojinegro() {
        this.NIL = new NodoARN(null);
        this.NIL.color = ColorNodo.NEGRO;
        this.NIL.izquierdo = NIL;
        this.NIL.derecho = NIL;
        this.NIL.padre = NIL;
        this.raiz = NIL;
    }

    public Solicitud buscar(int id){
        NodoARN actual = raiz;
        while(actual != NIL) {
            int idActual = actual.solicitud.getId();
            if(idActual == id){
                return actual.solicitud;
            } else if(idActual > id){
                actual = actual.izquierdo;
            } else {
                actual = actual.derecho;
            }
        }
        return null;
    }

    private void rotarIzquierda(NodoARN x) {
        NodoARN y = x.derecho;
        x.derecho = y.izquierdo;

        if(y.izquierdo != NIL){
            y.izquierdo.padre = x;
        }

        y.padre = x.padre;

        if(x.padre == NIL){
            raiz = y;
        } else if (x == x.padre.izquierdo) {
            x.padre.izquierdo = y;
        } else {
            x.padre.derecho = y;
        }
        y.izquierdo = x;
        x.padre = y;

    }

    private void rotarDerecha(NodoARN y) {
        NodoARN x = y.izquierdo;
        y.izquierdo = x.derecho;

        if(x.derecho != NIL){
            x.derecho.padre = y;
        }
        x.padre = y.padre;

        if(y.padre == NIL){
            raiz = x;
        } else if (y == y.padre.izquierdo) {
            y.padre.izquierdo = x;
        } else {
            y.padre.derecho = x;
        }
        x.derecho = y;
        y.padre = x;
    }

    public void insertar(Solicitud solicitud) throws SoporteExcepcion {
        NodoARN z = new NodoARN(solicitud);
        NodoARN y = NIL;
        NodoARN x = raiz;

        while(x != NIL) {
            y = x;
            int idNuevo = z.solicitud.getId();
            int idActual = x.solicitud.getId();

            if (idNuevo == idActual) {
                throw new SoporteExcepcion("Ya existe una solicitud con ID: " + idNuevo);
            } else if (idActual > idNuevo) {
                x = x.izquierdo;
            } else {
                x = x.derecho;
            }
        }

        z.padre = y;

        if(y == NIL) {
            raiz = z;
        } else if(z.solicitud.getId() < y.solicitud.getId()){
            y.izquierdo = z;
        } else {
            y.derecho = z;
        }

        z.izquierdo = NIL;
        z.derecho = NIL;
        z.color = ColorNodo.ROJO;

        balancearInsercion(z);
    }

    private void balancearInsercion(NodoARN z){
        while(z.padre.color == ColorNodo.ROJO){
            if(z.padre == z.padre.padre.izquierdo){
                NodoARN tio = z.padre.padre.derecho;

                if(tio.color == ColorNodo.ROJO){
                    z.padre.color = ColorNodo.NEGRO;
                    tio.color = ColorNodo.NEGRO;
                    z.padre.padre.color = ColorNodo.ROJO;
                    z = z.padre.padre;
                } else {
                    if (z == z.padre.derecho) {
                        z = z.padre;
                        rotarIzquierda(z);
                    }

                    z.padre.color = ColorNodo.NEGRO;
                    z.padre.padre.color = ColorNodo.ROJO;
                    rotarDerecha(z.padre.padre);
                }
            }

            else {
                NodoARN tio = z.padre.padre.izquierdo;

                if(tio.color == ColorNodo.ROJO){
                    z.padre.color = ColorNodo.NEGRO;
                    tio.color = ColorNodo.NEGRO;
                    z.padre.padre.color = ColorNodo.ROJO;
                    z = z.padre.padre;
                } else {
                    if (z == z.padre.izquierdo) {
                        z = z.padre;
                        rotarDerecha(z);
                    }
                    z.padre.color = ColorNodo.NEGRO;
                    z.padre.padre.color = ColorNodo.ROJO;
                    rotarIzquierda(z.padre.padre);
                }
            }
        }
        raiz.color = ColorNodo.NEGRO;
    }

    public void mostrarInOrder(){
        recorrerInOrder(raiz);
    }

    private void recorrerInOrder(NodoARN nodo){
        if(nodo != NIL){
            recorrerInOrder(nodo.izquierdo);
            System.out.println(nodo.solicitud);
            recorrerInOrder(nodo.derecho);
        }
    }

    public void mostrarPorEstado(modelo.EstadoSolicitud estadoBuscado){
        recorrerPorEstado(raiz, estadoBuscado);
    }

    private void recorrerPorEstado(NodoARN nodo, modelo.EstadoSolicitud estadoBuscado){
        if(nodo != NIL){
            recorrerPorEstado(nodo.izquierdo, estadoBuscado);
            if(nodo.solicitud.getEstado() == estadoBuscado){
                System.out.println(nodo.solicitud);
            }
            recorrerPorEstado(nodo.derecho, estadoBuscado);
        }
    }
}
