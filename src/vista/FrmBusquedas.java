package vista;

import estructura.ColaAtencion;
import estructura.ListaCotizaciones;
import estructura.PilaHistorial;
import modelo.Cotizacion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FrmBusquedas extends JFrame {

    private JComboBox<String> cboCriterio, cboSede, cboTipoCliente, cboTipoSistema, cboEstado;
    private JTextField txtValorBusqueda, txtFechaInicio, txtFechaFin;
    private JButton btnBuscar, btnFiltrar, btnLimpiar, btnOrdenarImporte, btnExportarPDF, btnExportarCSV;
    private JButton btnDeshacerPila, btnAtenderCola;
    private JTable tblResultados;
    private DefaultTableModel modeloTabla;

    private ListaCotizaciones listaOriginal;
    private ListaCotizaciones listaActual;
    private PilaHistorial pilaHistorial;
    private ColaAtencion colaPendientes;

    public FrmBusquedas() {
        this(new ListaCotizaciones());
    }

    public FrmBusquedas(ListaCotizaciones lista) {
        this.listaOriginal = (lista != null) ? lista : new ListaCotizaciones();
        this.listaActual = this.listaOriginal;
        this.pilaHistorial = new PilaHistorial();
        this.colaPendientes = new ColaAtencion();
        this.colaPendientes.cargarPendientesDesdeLista(this.listaOriginal);

        setTitle("Módulo de Búsquedas, Filtros y Flujo Dinámico - SolarTech");
        setSize(1180, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        construirInterfaz();
        cargarDatosEnTabla(this.listaActual);
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(10, 10));

        JPanel panelFiltros = new JPanel(new GridLayout(3, 4, 8, 8));
        panelFiltros.setBorder(
                BorderFactory.createTitledBorder("Criterios de Búsqueda y Filtros Combinados")
        );

        cboCriterio = new JComboBox<>(new String[]{
            "Código de Cotización", "Cliente", "Fecha", "Asesor"
        });
        txtValorBusqueda = new JTextField();
        btnBuscar = new JButton("Buscar Registro");

        cboSede = new JComboBox<>(new String[]{
            "-- Todas las Sedes --", "Norte", "Sur", "Centro", "Este"
        });
        cboTipoCliente = new JComboBox<>(new String[]{
            "-- Tipo Cliente --", "Residencial", "Comercial", "Industrial"
        });
        cboTipoSistema = new JComboBox<>(new String[]{
            "-- Tipo Sistema --", "On-Grid", "Off-Grid", "Híbrido"
        });
        cboEstado = new JComboBox<>(new String[]{
            "-- Estado --", "Aprobada", "Rechazada", "Pendiente"
        });

        txtFechaInicio = new JTextField("2026-01-01");
        txtFechaFin = new JTextField("2026-12-31");

        JPanel panelBotonesFiltro = new JPanel(new GridLayout(1, 2, 5, 0));
        btnFiltrar = new JButton("Aplicar Filtros");
        btnLimpiar = new JButton("Limpiar / Restablecer");
        panelBotonesFiltro.add(btnFiltrar);
        panelBotonesFiltro.add(btnLimpiar);

        panelFiltros.add(new JLabel("Buscar por:"));
        panelFiltros.add(cboCriterio);
        panelFiltros.add(txtValorBusqueda);
        panelFiltros.add(btnBuscar);

        panelFiltros.add(cboSede);
        panelFiltros.add(cboTipoCliente);
        panelFiltros.add(cboTipoSistema);
        panelFiltros.add(cboEstado);

        panelFiltros.add(new JLabel("Rango Fechas:"));
        panelFiltros.add(txtFechaInicio);
        panelFiltros.add(txtFechaFin);
        panelFiltros.add(panelBotonesFiltro);

        add(panelFiltros, BorderLayout.NORTH);

        String[] columnas = {
            "Código", "Fecha", "Cliente", "Tipo Cliente",
            "Sede", "Sistema", "Potencia (kW)",
            "Asesor", "Importe (S/)", "Estado"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblResultados = new JTable(modeloTabla);
        add(new JScrollPane(tblResultados), BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));

        btnDeshacerPila = new JButton("Deshacer Filtro");
        btnAtenderCola = new JButton("Atender Pendiente (Cola: " + colaPendientes.getTamanio() + ")");
        btnOrdenarImporte = new JButton("Ordenar por Importe (Mayor a Menor)");
        btnExportarCSV = new JButton("Exportar a CSV");
        btnExportarPDF = new JButton("Imprimir / PDF");

        panelInferior.add(btnDeshacerPila);
        panelInferior.add(btnAtenderCola);
        panelInferior.add(btnOrdenarImporte);
        panelInferior.add(btnExportarCSV);
        panelInferior.add(btnExportarPDF);

        add(panelInferior, BorderLayout.SOUTH);

        configurarEventos();
    }

    private void configurarEventos() {
        btnBuscar.addActionListener((ActionEvent e) -> {
            String criterio = cboCriterio.getSelectedItem().toString();
            String valor = txtValorBusqueda.getText().trim();

            if (valor.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ingrese un término para realizar la búsqueda.",
                        "Aviso",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            pilaHistorial.push(listaActual);
            listaActual = listaOriginal.buscarPorCriterio(criterio, valor);
            cargarDatosEnTabla(listaActual);

            if (listaActual.getTamanio() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No se encontraron cotizaciones con el criterio especificado.",
                        "Sin Resultados",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        btnFiltrar.addActionListener((ActionEvent e) -> {
            String sede = cboSede.getSelectedItem().toString();
            String tipoCliente = cboTipoCliente.getSelectedItem().toString();
            String tipoSistema = cboTipoSistema.getSelectedItem().toString();
            String estado = cboEstado.getSelectedItem().toString();
            String fInicio = txtFechaInicio.getText().trim();
            String fFin = txtFechaFin.getText().trim();

            if (!fechasValidas(fInicio, fFin)) {
                return;
            }

            pilaHistorial.push(listaActual);
            listaActual = listaOriginal.filtrarMulticriterio(
                    sede, tipoCliente, tipoSistema, estado, fInicio, fFin
            );
            cargarDatosEnTabla(listaActual);

            if (listaActual.getTamanio() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No existen cotizaciones que cumplan todos los filtros seleccionados.",
                        "Filtro Vacío",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        btnDeshacerPila.addActionListener((ActionEvent e) -> {
            if (pilaHistorial.estaVacia()) {
                JOptionPane.showMessageDialog(
                        this,
                        "La Pila de Historial está vacía. No hay consultas anteriores para restaurar.",
                        "Historial Vacío (Pila)",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            listaActual = pilaHistorial.pop();
            cargarDatosEnTabla(listaActual);

            JOptionPane.showMessageDialog(
                    this,
                    "Vista anterior restaurada desde la Pila. Estados restantes en pila: "
                    + pilaHistorial.getTamanio(),
                    "Operación POP Ejecutada",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnAtenderCola.addActionListener((ActionEvent e) -> {
            if (colaPendientes.estaVacia()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No quedan cotizaciones 'Pendiente' por atender en la Cola FIFO.",
                        "Cola de Atención Vacía",
                        JOptionPane.INFORMATION_MESSAGE
                );
                return;
            }

            Cotizacion siguiente = colaPendientes.dequeue();
            btnAtenderCola.setText("Atender Pendiente (Cola: " + colaPendientes.getTamanio() + ")");

            String ficha = String.format(
                    "Siguiente Cotización Pendiente:\n\n"
                    + "Código: %s | Fecha: %s\n"
                    + "Cliente: %s (%s)\n"
                    + "Sede: %s | Sistema: %s (%.1f kW)\n"
                    + "Asesor Asignado: %s\n"
                    + "Importe: S/ %.2f\n\n"
                    + "Pendientes restantes en Cola: %d",
                    siguiente.getCodigo(), siguiente.getFecha(),
                    siguiente.getCliente(), siguiente.getTipoCliente(),
                    siguiente.getSede(), siguiente.getTipoSistema(), siguiente.getPotenciaKw(),
                    siguiente.getAsesor(), siguiente.getImporte(), colaPendientes.getTamanio()
            );

            JOptionPane.showMessageDialog(
                    this,
                    ficha,
                    "Atención de Seguimiento",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnLimpiar.addActionListener((ActionEvent e) -> {
            txtValorBusqueda.setText("");
            cboCriterio.setSelectedIndex(0);
            cboSede.setSelectedIndex(0);
            cboTipoCliente.setSelectedIndex(0);
            cboTipoSistema.setSelectedIndex(0);
            cboEstado.setSelectedIndex(0);
            txtFechaInicio.setText("2026-01-01");
            txtFechaFin.setText("2026-12-31");

            pilaHistorial.limpiar();
            listaActual = listaOriginal;
            colaPendientes.cargarPendientesDesdeLista(listaOriginal);
            btnAtenderCola.setText("Atender Pendiente (Cola: " + colaPendientes.getTamanio() + ")");
            cargarDatosEnTabla(listaActual);
        });

        btnOrdenarImporte.addActionListener((ActionEvent e) -> {
            if (listaActual.getTamanio() > 1) {
                pilaHistorial.push(listaActual);
                listaActual.ordenarPorImporte(false);
                cargarDatosEnTabla(listaActual);

                JOptionPane.showMessageDialog(
                        this,
                        "Registros ordenados por Importe de mayor a menor.",
                        "Ordenamiento Completado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        btnExportarCSV.addActionListener((ActionEvent e) -> {
            if (tblResultados.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No hay datos en la tabla para exportar.",
                        "Tabla Vacía",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Guardar consulta como CSV");
            selector.setSelectedFile(new File("reporte_cotizaciones_filtradas.csv"));

            int respuesta = selector.showSaveDialog(this);

            if (respuesta == JFileChooser.APPROVE_OPTION) {
                File destino = selector.getSelectedFile();
                if (!destino.getName().toLowerCase().endsWith(".csv")) {
                    destino = new File(destino.getAbsolutePath() + ".csv");
                }

                try (PrintWriter pw = new PrintWriter(
                        new OutputStreamWriter(
                                new FileOutputStream(destino),
                                StandardCharsets.UTF_8
                        )
                )) {
                    for (int i = 0; i < tblResultados.getColumnCount(); i++) {
                        pw.print(escaparCSV(tblResultados.getColumnName(i)));
                        if (i < tblResultados.getColumnCount() - 1) {
                            pw.print(";");
                        }
                    }
                    pw.println();

                    for (int row = 0; row < tblResultados.getRowCount(); row++) {
                        for (int col = 0; col < tblResultados.getColumnCount(); col++) {
                            Object val = tblResultados.getValueAt(row, col);
                            pw.print(escaparCSV(val != null ? val.toString() : ""));
                            if (col < tblResultados.getColumnCount() - 1) {
                                pw.print(";");
                            }
                        }
                        pw.println();
                    }

                    if (pw.checkError()) {
                        throw new IOException("No se pudo completar la exportación.");
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            "Archivo CSV exportado exitosamente:\n" + destino.getAbsolutePath(),
                            "Exportación Exitosa",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Error al escribir el archivo: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        btnExportarPDF.addActionListener((ActionEvent e) -> {
            if (tblResultados.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "No hay datos en la tabla para imprimir.",
                        "Tabla Vacía",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try {
                boolean completado = tblResultados.print(
                        JTable.PrintMode.FIT_WIDTH,
                        new java.text.MessageFormat("SOLARTECH S.A.C. - REPORTE DE COTIZACIONES"),
                        new java.text.MessageFormat("Página {0} - Generado por Sistema SolarTech")
                );

                if (completado) {
                    JOptionPane.showMessageDialog(
                            this,
                            "El reporte fue enviado a impresión. "
                            + "Para obtener un PDF, seleccione una impresora PDF "
                            + "en el diálogo de impresión.",
                            "Impresión Finalizada",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            } catch (java.awt.print.PrinterException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error al imprimir el documento: " + ex.getMessage(),
                        "Error de Impresión",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }

    private boolean fechasValidas(String inicio, String fin) {
        if (inicio.isEmpty() || fin.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar la fecha inicial y la fecha final.",
                    "Fechas Incompletas",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        try {
            LocalDate fechaInicio = LocalDate.parse(inicio);
            LocalDate fechaFin = LocalDate.parse(fin);

            if (fechaInicio.isAfter(fechaFin)) {
                JOptionPane.showMessageDialog(
                        this,
                        "La fecha inicial no puede ser posterior a la fecha final.",
                        "Rango de Fechas Incorrecto",
                        JOptionPane.WARNING_MESSAGE
                );
                return false;
            }

            return true;
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingrese las fechas en formato AAAA-MM-DD.\nEjemplo: 2026-03-15",
                    "Formato de Fecha Incorrecto",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }
    }

    private String escaparCSV(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    public void cargarDatosEnTabla(ListaCotizaciones lista) {
        modeloTabla.setRowCount(0);

        if (lista == null || lista.getTamanio() == 0) {
            return;
        }

        for (int i = 0; i < lista.getTamanio(); i++) {
            Cotizacion c = lista.obtener(i);
            if (c != null) {
                modeloTabla.addRow(new Object[]{
                    c.getCodigo(),
                    c.getFecha(),
                    c.getCliente(),
                    c.getTipoCliente(),
                    c.getSede(),
                    c.getTipoSistema(),
                    c.getPotenciaKw(),
                    c.getAsesor(),
                    String.format("%.2f", c.getImporte()),
                    c.getEstado()
                });
            }
        }
    }
}