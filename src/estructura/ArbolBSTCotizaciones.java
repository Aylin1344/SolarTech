package estructura;

import java.text.Normalizer;
import modelo.Cotizacion;

public class ArbolBSTCotizaciones {

    private class NodoBST {
        Cotizacion dato;
        NodoBST izquierdo;
        NodoBST derecho;

        NodoBST(Cotizacion dato) {
            this.dato = dato;
            this.izquierdo = null;
            this.derecho = null;
        }
    }

    private NodoBST raiz;

    public ArbolBSTCotizaciones() {
        this.raiz = null;
    }

    // Método para normalizar códigos
    private String normalizar(String codigo) {
        if (codigo == null) {
            return "";
        }

        String resultado = Normalizer.normalize(
                codigo.trim().toLowerCase(),
                Normalizer.Form.NFD
        );

        return resultado.replaceAll("\\p{M}", "");
    }

    public void cargarDesdeLista(ListaCotizaciones lista) {
        this.raiz = null;

        if (lista == null) {
            return;
        }

        for (int i = 0; i < lista.getTamanio(); i++) {
            insertar(lista.obtener(i));
        }
    }

    // Inserción ordenada por Código de Cotización
    public void insertar(Cotizacion cotizacion) {
        if (cotizacion == null
                || cotizacion.getCodigo() == null
                || cotizacion.getCodigo().trim().isEmpty()) {
            return;
        }

        raiz = insertarRec(raiz, cotizacion);
    }

    private NodoBST insertarRec(NodoBST actual, Cotizacion cotizacion) {
        if (actual == null) {
            return new NodoBST(cotizacion);
        }

        int comparacion = normalizar(cotizacion.getCodigo())
                .compareTo(normalizar(actual.dato.getCodigo()));

        if (comparacion < 0) {
            actual.izquierdo = insertarRec(actual.izquierdo, cotizacion);
        } else if (comparacion > 0) {
            actual.derecho = insertarRec(actual.derecho, cotizacion);
        }

        return actual;
    }

    // Búsqueda binaria por Código exacto
    public Cotizacion buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }

        return buscarRec(raiz, codigo);
    }

    private NodoBST buscarNodoRec(NodoBST actual, String codigo) {
        if (actual == null) {
            return null;
        }

        int cmp = normalizar(codigo)
                .compareTo(normalizar(actual.dato.getCodigo()));

        if (cmp == 0) {
            return actual;
        }

        if (cmp < 0) {
            return buscarNodoRec(actual.izquierdo, codigo);
        }

        return buscarNodoRec(actual.derecho, codigo);
    }

    private Cotizacion buscarRec(NodoBST actual, String codigo) {
        NodoBST encontrado = buscarNodoRec(actual, codigo);
        return (encontrado != null) ? encontrado.dato : null;
    }

    // Recorrido Inorden
    public ListaCotizaciones obtenerRecorridoInorden() {
        ListaCotizaciones ordenada = new ListaCotizaciones();
        inordenRec(raiz, ordenada);
        return ordenada;
    }

    private void inordenRec(NodoBST nodo, ListaCotizaciones destino) {
        if (nodo != null) {
            inordenRec(nodo.izquierdo, destino);
            destino.insertarAlFinal(nodo.dato);
            inordenRec(nodo.derecho, destino);
        }
    }
}