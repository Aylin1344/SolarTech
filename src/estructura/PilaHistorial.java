package estructura;

public class PilaHistorial {

    private class NodoPila {
        ListaCotizaciones estadoLista;
        NodoPila siguiente;

        NodoPila(ListaCotizaciones estadoLista) {
            this.estadoLista = estadoLista;
            this.siguiente = null;
        }
    }

    private NodoPila cima;
    private int tamanio;

    public PilaHistorial() {
        this.cima = null;
        this.tamanio = 0;
    }

    // Método para copiar la estructura de una lista
    private ListaCotizaciones copiarLista(ListaCotizaciones original) {
        ListaCotizaciones copia = new ListaCotizaciones();

        if (original == null) {
            return copia;
        }

        for (int i = 0; i < original.getTamanio(); i++) {
            if (original.obtener(i) != null) {
                copia.insertarAlFinal(original.obtener(i));
            }
        }

        return copia;
    }

    // Operación PUSH
    public void push(ListaCotizaciones lista) {
        if (lista == null) {
            return;
        }

        ListaCotizaciones copia = copiarLista(lista);
        NodoPila nuevo = new NodoPila(copia);

        nuevo.siguiente = cima;
        cima = nuevo;
        tamanio++;
    }

    // Operación POP
    public ListaCotizaciones pop() {
        if (estaVacia()) {
            return null;
        }

        ListaCotizaciones recuperada = cima.estadoLista;
        cima = cima.siguiente;
        tamanio--;

        return recuperada;
    }

    public ListaCotizaciones peek() {
        return estaVacia() ? null : copiarLista(cima.estadoLista);
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int getTamanio() {
        return tamanio;
    }

    public void limpiar() {
        cima = null;
        tamanio = 0;
    }
}