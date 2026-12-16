package estructura;

import modelo.Cotizacion;
import java.text.Normalizer;

public class ListaCotizaciones {

    private NodoCotizacion cabeza;
    private int tamanio;

    public ListaCotizaciones() {
        this.cabeza = null;
        this.tamanio = 0;
    }

    public void insertarAlFinal(Cotizacion c) {
        if (c == null) {
            return;
        }

        NodoCotizacion nuevo = new NodoCotizacion(c);

        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            NodoCotizacion actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevo);
        }

        tamanio++;
    }

    public int getTamanio() {
        return tamanio;
    }

    public NodoCotizacion getCabeza() {
        return cabeza;
    }

    public Cotizacion obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            return null;
        }

        NodoCotizacion actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }

        return actual.getDato();
    }

    // MÉTODO PARA NORMALIZAR TEXTOS Y ELIMINAR TILDES
    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        String resultado = Normalizer.normalize(
                texto.trim().toLowerCase(),
                Normalizer.Form.NFD
        );

        return resultado.replaceAll("\\p{M}", "");
    }

    // MÉTODO PARA COMPARAR TEXTOS
    private boolean contiene(String texto, String busqueda) {
        return normalizar(texto).contains(normalizar(busqueda));
    }

    // MÉTODO PARA IDENTIFICAR FILTROS GENERALES
    private boolean esTodos(String valor, String palabra) {
        return valor == null
                || valor.trim().isEmpty()
                || normalizar(valor).contains(normalizar(palabra));
    }

    // ALGORITMO 1: BÚSQUEDA SECUENCIAL POR CRITERIO CLAVE
    public ListaCotizaciones buscarPorCriterio(String criterio, String valor) {
        ListaCotizaciones coincidencias = new ListaCotizaciones();

        if (valor == null || valor.trim().isEmpty()) {
            return coincidencias;
        }

        String busqueda = valor.trim();
        NodoCotizacion actual = cabeza;

        while (actual != null) {
            Cotizacion c = actual.getDato();

            if (c != null) {
                boolean coincide = false;

                if ("Cliente".equalsIgnoreCase(criterio)) {
                    coincide = contiene(c.getCliente(), busqueda);
                } else if ("Código de Cotización".equalsIgnoreCase(criterio)) {
                    coincide = contiene(c.getCodigo(), busqueda);
                } else if ("Asesor".equalsIgnoreCase(criterio)) {
                    coincide = contiene(c.getAsesor(), busqueda);
                } else if ("Fecha".equalsIgnoreCase(criterio)) {
                    coincide = contiene(c.getFecha(), busqueda);
                } else {
                    coincide = contiene(c.getCliente(), busqueda)
                            || contiene(c.getCodigo(), busqueda)
                            || contiene(c.getAsesor(), busqueda)
                            || contiene(c.getTipoSistema(), busqueda)
                            || contiene(c.getSede(), busqueda);
                }

                if (coincide) {
                    coincidencias.insertarAlFinal(c);
                }
            }

            actual = actual.getSiguiente();
        }

        return coincidencias;
    }

    // ALGORITMO 2: FILTRADO MULTICRITERIO COMBINADO
    public ListaCotizaciones filtrarMulticriterio(
            String sede,
            String tipoCliente,
            String tipoSistema,
            String estado,
            String fechaInicio,
            String fechaFin) {

        ListaCotizaciones filtrada = new ListaCotizaciones();
        NodoCotizacion actual = cabeza;

        while (actual != null) {
            Cotizacion c = actual.getDato();

            if (c != null) {
                boolean cumpleSede = esTodos(sede, "Todas")
                        || normalizar(c.getSede()).equals(normalizar(sede));

                boolean cumpleTipoCli = esTodos(tipoCliente, "Tipo Cliente")
                        || normalizar(c.getTipoCliente()).equals(normalizar(tipoCliente));

                boolean cumpleSistema = esTodos(tipoSistema, "Tipo Sistema")
                        || normalizar(c.getTipoSistema()).equals(normalizar(tipoSistema));

                boolean cumpleEstado = esTodos(estado, "Estado")
                        || normalizar(c.getEstado()).equals(normalizar(estado));

                boolean cumpleFecha = true;

                if (fechaInicio != null && !fechaInicio.trim().isEmpty()) {
                    cumpleFecha = c.getFecha() != null
                            && c.getFecha().compareTo(fechaInicio.trim()) >= 0;
                }

                if (cumpleFecha && fechaFin != null && !fechaFin.trim().isEmpty()) {
                    cumpleFecha = c.getFecha() != null
                            && c.getFecha().compareTo(fechaFin.trim()) <= 0;
                }

                if (cumpleSede && cumpleTipoCli
                        && cumpleSistema && cumpleEstado && cumpleFecha) {
                    filtrada.insertarAlFinal(c);
                }
            }

            actual = actual.getSiguiente();
        }

        return filtrada;
    }

    // ALGORITMO 3: ORDENAMIENTO BURBUJA SOBRE NODOS
    public void ordenarPorImporte(boolean ascendente) {
        if (cabeza == null || cabeza.getSiguiente() == null) {
            return;
        }

        boolean huboIntercambio;

        do {
            huboIntercambio = false;
            NodoCotizacion actual = cabeza;

            while (actual.getSiguiente() != null) {
                NodoCotizacion siguiente = actual.getSiguiente();

                boolean condicion = ascendente
                        ? actual.getDato().getImporte() > siguiente.getDato().getImporte()
                        : actual.getDato().getImporte() < siguiente.getDato().getImporte();

                if (condicion) {
                    Cotizacion temporal = actual.getDato();
                    actual.setDato(siguiente.getDato());
                    siguiente.setDato(temporal);
                    huboIntercambio = true;
                }

                actual = actual.getSiguiente();
            }
        } while (huboIntercambio);
    }
}