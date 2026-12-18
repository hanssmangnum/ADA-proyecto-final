package estructuras;
import modelo.Solicitud;
import excepciones.SoporteExcepcion;
import modelo.EstadoSolicitud;

public class ArbolRojinegro {
    private final NodoARN NIL;
    private NodoARN raiz;
    private int tamano;
    private int posicion; // siguiente casilla libre mientras se llena un arreglo en un recorrido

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
        tamano++;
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

    /**
     * Recorrido inorden: devuelve todas las solicitudes ordenadas por id, O(n).
     * Ascendente: izquierdo, nodo, derecho. Descendente: derecho, nodo, izquierdo.
     */
    public Solicitud[] recorrerInOrden(boolean ascendente) {
        Solicitud[] resultado = new Solicitud[tamano];
        posicion = 0;
        llenarInOrden(raiz, ascendente, null, resultado);
        return resultado;
    }

    /** Recorrido inorden que solo guarda las solicitudes del estado dado (ordenadas por id), O(n). */
    public Solicitud[] recorrerPorEstado(EstadoSolicitud estado) {
        Solicitud[] resultado = new Solicitud[contarPorEstado(raiz, estado)];
        posicion = 0;
        llenarInOrden(raiz, true, estado, resultado);
        return resultado;
    }

    /** Si filtro es null se guardan todas; si no, solo las de ese estado. */
    private void llenarInOrden(NodoARN nodo, boolean ascendente, EstadoSolicitud filtro, Solicitud[] destino) {
        if (nodo == NIL) {
            return;
        }
        if (ascendente) {
            // izquierdo -> nodo -> derecho: de menor a mayor id
            llenarInOrden(nodo.izquierdo, ascendente, filtro, destino);
            guardar(nodo, filtro, destino);
            llenarInOrden(nodo.derecho, ascendente, filtro, destino);
        } else {
            // derecho -> nodo -> izquierdo: de mayor a menor id
            llenarInOrden(nodo.derecho, ascendente, filtro, destino);
            guardar(nodo, filtro, destino);
            llenarInOrden(nodo.izquierdo, ascendente, filtro, destino);
        }
    }

    /** Guarda la solicitud del nodo en la siguiente casilla libre, si pasa el filtro. */
    private void guardar(NodoARN nodo, EstadoSolicitud filtro, Solicitud[] destino) {
        if (filtro == null || nodo.solicitud.getEstado() == filtro) {
            destino[posicion] = nodo.solicitud;
            posicion++;
        }
    }

    private int contarPorEstado(NodoARN nodo, EstadoSolicitud estado) {
        if (nodo == NIL) {
            return 0;
        }
        int propio = nodo.solicitud.getEstado() == estado ? 1 : 0;
        return contarPorEstado(nodo.izquierdo, estado) + propio + contarPorEstado(nodo.derecho, estado);
    }
}
