package estructura;

import modelo.Cotizacion;

public class ColaAtencion {

    private class NodoCola {
        Cotizacion dato;
        NodoCola siguiente;

        NodoCola(Cotizacion dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoCola frente;
    private NodoCola fin;
    private int tamanio;

    public ColaAtencion() {
        this.frente = null;
        this.fin = null;
        this.tamanio = 0;
    }

    // Encola automáticamente todas las cotizaciones "Pendiente" de una lista
    public void cargarPendientesDesdeLista(ListaCotizaciones lista) {
        limpiar();

        if (lista == null) {
            return;
        }

        for (int i = 0; i < lista.getTamanio(); i++) {
            Cotizacion c = lista.obtener(i);

            if (c != null
                    && c.getEstado() != null
                    && c.getEstado().trim().equalsIgnoreCase("Pendiente")) {
                enqueue(c);
            }
        }
    }

    // Operación ENQUEUE: inserta al final de la cola en O(1)
    public void enqueue(Cotizacion cotizacion) {
        if (cotizacion == null) {
            return;
        }

        NodoCola nuevo = new NodoCola(cotizacion);

        if (estaVacia()) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }

        tamanio++;
    }

    // Operación DEQUEUE
    public Cotizacion dequeue() {
        if (estaVacia()) {
            return null;
        }

        Cotizacion atendida = frente.dato;
        frente = frente.siguiente;

        if (frente == null) {
            fin = null;
        }

        tamanio--;
        return atendida;
    }

    public Cotizacion verFrente() {
        return estaVacia() ? null : frente.dato;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    // Método para limpiar la cola
    public void limpiar() {
        frente = null;
        fin = null;
        tamanio = 0;
    }
}