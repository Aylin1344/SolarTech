package vista;

import estructura.ArbolBSTCotizaciones;
import estructura.ListaCotizaciones;
import modelo.Cotizacion;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.text.Normalizer;

public class FrmEstadisticas extends JFrame {

    private ListaCotizaciones listaDatos;
    private ArbolBSTCotizaciones arbolBST;

    private JTabbedPane pestanias;

    // Pestaña A: Sede vs Sistema
    private JComboBox<String> cboFiltroSedeA;
    private JTable tblEstadisticaA;
    private DefaultTableModel modeloA;

    // Pestaña B: Cliente vs Estado
    private JComboBox<String> cboFiltroClienteB;
    private JTable tblEstadisticaB;
    private DefaultTableModel modeloB;

    // Pestaña C: Asesor vs Estado
    private JComboBox<String> cboFiltroAsesorC;
    private JTable tblEstadisticaC;
    private DefaultTableModel modeloC;

    // Botones de persistencia y consulta BST
    private JButton btnExportarCSV;
    private JButton btnExportarPDF;
    private JButton btnConsultarBST;

    public FrmEstadisticas() {
        this(new ListaCotizaciones());
    }

    public FrmEstadisticas(ListaCotizaciones lista) {
        this.listaDatos = (lista != null) ? lista : new ListaCotizaciones();
        this.arbolBST = new ArbolBSTCotizaciones();
        this.arbolBST.cargarDesdeLista(this.listaDatos);

        setTitle("Panel de Estadísticas Comerciales - SolarTech");
        setSize(950, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        construirInterfaz();
        generarEstadisticas();
    }

    private void construirInterfaz() {
        pestanias = new JTabbedPane();

        // ================= PESTAÑA A: SEDE VS SISTEMA =================
        JPanel panelA = new JPanel(new BorderLayout(5, 5));
        JPanel filtroA = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroA.add(new JLabel("Filtrar por Sede:"));

        cboFiltroSedeA = new JComboBox<>(new String[]{
            "-- Todas las Sedes --", "Norte", "Sur", "Centro", "Este"
        });
        filtroA.add(cboFiltroSedeA);

        modeloA = new DefaultTableModel(
                new String[]{
                    "Sede Comercial",
                    "Tipo de Sistema",
                    "Cantidad Cotizaciones",
                    "Importe Total Cotizado (S/)"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tblEstadisticaA = new JTable(modeloA);
        panelA.add(filtroA, BorderLayout.NORTH);
        panelA.add(new JScrollPane(tblEstadisticaA), BorderLayout.CENTER);

        cboFiltroSedeA.addActionListener(
                e -> calcularReporteA((String) cboFiltroSedeA.getSelectedItem())
        );

        // ================= PESTAÑA B: CLIENTE VS ESTADO =================
        JPanel panelB = new JPanel(new BorderLayout(5, 5));
        JPanel filtroB = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroB.add(new JLabel("Filtrar por Tipo de Cliente:"));

        cboFiltroClienteB = new JComboBox<>(new String[]{
            "-- Todos los Clientes --", "Residencial", "Comercial", "Industrial"
        });
        filtroB.add(cboFiltroClienteB);

        modeloB = new DefaultTableModel(
                new String[]{
                    "Tipo de Cliente",
                    "Estado Cotización",
                    "Cantidad Cotizaciones",
                    "Potencia Total (kW)"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tblEstadisticaB = new JTable(modeloB);
        panelB.add(filtroB, BorderLayout.NORTH);
        panelB.add(new JScrollPane(tblEstadisticaB), BorderLayout.CENTER);

        cboFiltroClienteB.addActionListener(
                e -> calcularReporteB((String) cboFiltroClienteB.getSelectedItem())
        );

        // ================= PESTAÑA C: ASESOR VS ESTADO =================
        JPanel panelC = new JPanel(new BorderLayout(5, 5));
        JPanel filtroC = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroC.add(new JLabel("Filtrar por Asesor Comercial:"));

        cboFiltroAsesorC = new JComboBox<>();
        poblarComboAsesores();
        filtroC.add(cboFiltroAsesorC);

        modeloC = new DefaultTableModel(
                new String[]{
                    "Asesor Comercial",
                    "Estado Cotización",
                    "Cantidad Cotizaciones",
                    "Importe Total Cotizado (S/)"
                }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tblEstadisticaC = new JTable(modeloC);
        panelC.add(filtroC, BorderLayout.NORTH);
        panelC.add(new JScrollPane(tblEstadisticaC), BorderLayout.CENTER);

        cboFiltroAsesorC.addActionListener(
                e -> calcularReporteC((String) cboFiltroAsesorC.getSelectedItem())
        );

        pestanias.addTab("A. Sede vs Sistema", panelA);
        pestanias.addTab("B. Cliente vs Estado", panelB);
        pestanias.addTab("C. Asesor vs Estado", panelC);

        add(pestanias, BorderLayout.CENTER);

        // ================= PANEL INFERIOR DE ACCIONES =================
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        btnConsultarBST = new JButton("Búsqueda Rápida BST (Código)");
        btnExportarCSV = new JButton("Exportar Estadística a CSV");
        btnExportarPDF = new JButton("Imprimir / PDF");

        panelSur.add(btnConsultarBST);
        panelSur.add(btnExportarCSV);
        panelSur.add(btnExportarPDF);

        add(panelSur, BorderLayout.SOUTH);

        btnConsultarBST.addActionListener(e -> consultarCodigoEnBST());
        btnExportarCSV.addActionListener(e -> exportarTablaActivaCSV());
        btnExportarPDF.addActionListener(e -> exportarTablaActivaPDF());
    }

    private void generarEstadisticas() {
        if (listaDatos == null || listaDatos.getTamanio() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay cotizaciones cargadas en memoria para calcular estadísticas.",
                    "Datos Vacíos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        calcularReporteA("-- Todas las Sedes --");
        calcularReporteB("-- Todos los Clientes --");
        calcularReporteC("-- Todos los Asesores --");
    }

    private void poblarComboAsesores() {
        cboFiltroAsesorC.addItem("-- Todos los Asesores --");

        if (listaDatos == null) {
            return;
        }

        int total = listaDatos.getTamanio();
        String[] unicos = new String[total];
        int cantUnicos = 0;

        for (int i = 0; i < total; i++) {
            Cotizacion c = listaDatos.obtener(i);
            if (c == null || c.getAsesor() == null || c.getAsesor().trim().isEmpty()) {
                continue;
            }

            String asesor = c.getAsesor().trim();
            boolean existe = false;

            for (int j = 0; j < cantUnicos; j++) {
                if (iguales(unicos[j], asesor)) {
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                unicos[cantUnicos++] = asesor;
                cboFiltroAsesorC.addItem(asesor);
            }
        }
    }

    // REPORTE A: Sede vs Tipo de Sistema
    private void calcularReporteA(String sedeFiltro) {
        modeloA.setRowCount(0);

        if (listaDatos == null || listaDatos.getTamanio() == 0) {
            return;
        }

        String[] sedes = {"Norte", "Sur", "Centro", "Este"};
        String[] sistemas = {"On-Grid", "Off-Grid", "Híbrido"};

        for (String sede : sedes) {
            if (!iguales(sedeFiltro, "-- Todas las Sedes --") && !iguales(sede, sedeFiltro)) {
                continue;
            }

            for (String sist : sistemas) {
                int cantidad = 0;
                double importeTotal = 0.0;

                for (int i = 0; i < listaDatos.getTamanio(); i++) {
                    Cotizacion c = listaDatos.obtener(i);
                    if (c != null && iguales(c.getSede(), sede) && iguales(c.getTipoSistema(), sist)) {
                        cantidad++;
                        importeTotal += c.getImporte();
                    }
                }

                if (cantidad > 0) {
                    modeloA.addRow(new Object[]{
                        sede,
                        sist,
                        cantidad,
                        String.format("S/ %.2f", importeTotal)
                    });
                }
            }
        }
    }

    // REPORTE B: Tipo de Cliente vs Estado
    private void calcularReporteB(String clienteFiltro) {
        modeloB.setRowCount(0);

        if (listaDatos == null || listaDatos.getTamanio() == 0) {
            return;
        }

        String[] clientes = {"Residencial", "Comercial", "Industrial"};
        String[] estados = {"Aprobada", "Pendiente", "Rechazada"};

        for (String cli : clientes) {
            if (!iguales(clienteFiltro, "-- Todos los Clientes --") && !iguales(cli, clienteFiltro)) {
                continue;
            }

            for (String est : estados) {
                int cantidad = 0;
                double potenciaTotal = 0.0;

                for (int i = 0; i < listaDatos.getTamanio(); i++) {
                    Cotizacion c = listaDatos.obtener(i);
                    if (c != null && iguales(c.getTipoCliente(), cli) && iguales(c.getEstado(), est)) {
                        cantidad++;
                        potenciaTotal += c.getPotenciaKw();
                    }
                }

                if (cantidad > 0) {
                    modeloB.addRow(new Object[]{
                        cli,
                        est,
                        cantidad,
                        String.format("%.2f kW", potenciaTotal)
                    });
                }
            }
        }
    }

    // REPORTE C: Asesor Comercial vs Estado
    private void calcularReporteC(String asesorFiltro) {
        modeloC.setRowCount(0);

        if (listaDatos == null || listaDatos.getTamanio() == 0) {
            return;
        }

        int total = listaDatos.getTamanio();
        String[] asesores = new String[total];
        int totalAsesores = 0;

        for (int i = 0; i < total; i++) {
            Cotizacion c = listaDatos.obtener(i);
            if (c == null || c.getAsesor() == null || c.getAsesor().trim().isEmpty()) {
                continue;
            }

            String asesor = c.getAsesor().trim();
            boolean existe = false;

            for (int j = 0; j < totalAsesores; j++) {
                if (iguales(asesores[j], asesor)) {
                    existe = true;
                    break;
                }
            }

            if (!existe) {
                asesores[totalAsesores++] = asesor;
            }
        }

        String[] estados = {"Aprobada", "Pendiente", "Rechazada"};

        for (int a = 0; a < totalAsesores; a++) {
            String asesor = asesores[a];
            if (!iguales(asesorFiltro, "-- Todos los Asesores --") && !iguales(asesor, asesorFiltro)) {
                continue;
            }

            for (String est : estados) {
                int cantidad = 0;
                double importeTotal = 0.0;

                for (int i = 0; i < total; i++) {
                    Cotizacion c = listaDatos.obtener(i);
                    if (c != null && iguales(c.getAsesor(), asesor) && iguales(c.getEstado(), est)) {
                        cantidad++;
                        importeTotal += c.getImporte();
                    }
                }

                if (cantidad > 0) {
                    modeloC.addRow(new Object[]{
                        asesor,
                        est,
                        cantidad,
                        String.format("S/ %.2f", importeTotal)
                    });
                }
            }
        }
    }

    private void consultarCodigoEnBST() {
        String codigo = JOptionPane.showInputDialog(
                this,
                "Ingrese el código de cotización a buscar en el Árbol Binario:",
                "Consulta Indexada BST",
                JOptionPane.QUESTION_MESSAGE
        );

        if (codigo == null || codigo.trim().isEmpty()) {
            return;
        }

        Cotizacion c = arbolBST.buscarPorCodigo(codigo.trim());

        if (c != null) {
            String detalle = String.format(
                    "Registro localizado en Árbol BST:\n\n"
                    + "Código: %s\nFecha: %s\nCliente: %s (%s)\n"
                    + "Sede: %s | Sistema: %s (%.1f kW)\n"
                    + "Asesor: %s\nImporte: S/ %.2f | Estado: %s",
                    c.getCodigo(), c.getFecha(), c.getCliente(), c.getTipoCliente(),
                    c.getSede(), c.getTipoSistema(), c.getPotenciaKw(),
                    c.getAsesor(), c.getImporte(), c.getEstado()
            );

            JOptionPane.showMessageDialog(
                    this,
                    detalle,
                    "Resultado BST",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "El código '" + codigo.trim() + "' no existe en el índice BST.",
                    "Sin Coincidencias",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private JTable obtenerTablaActiva() {
        int idx = pestanias.getSelectedIndex();
        if (idx == 0) return tblEstadisticaA;
        if (idx == 1) return tblEstadisticaB;
        return tblEstadisticaC;
    }

    private String obtenerTituloTabActiva() {
        return pestanias.getTitleAt(pestanias.getSelectedIndex());
    }

    private void exportarTablaActivaCSV() {
        JTable tabla = obtenerTablaActiva();

        if (tabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay datos estadísticos para exportar.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar Reporte Estadístico CSV");
        chooser.setSelectedFile(new File("estadistica_solartech.csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".csv")) {
                archivo = new File(archivo.getAbsolutePath() + ".csv");
            }

            try (PrintWriter pw = new PrintWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(archivo),
                            StandardCharsets.UTF_8
                    )
            )) {
                for (int col = 0; col < tabla.getColumnCount(); col++) {
                    pw.print(escaparCSV(tabla.getColumnName(col)));
                    if (col < tabla.getColumnCount() - 1) {
                        pw.print(";");
                    }
                }
                pw.println();

                for (int row = 0; row < tabla.getRowCount(); row++) {
                    for (int col = 0; col < tabla.getColumnCount(); col++) {
                        Object valor = tabla.getValueAt(row, col);
                        pw.print(escaparCSV(valor != null ? valor.toString() : ""));
                        if (col < tabla.getColumnCount() - 1) {
                            pw.print(";");
                        }
                    }
                    pw.println();
                }

                if (pw.checkError()) {
                    throw new java.io.IOException("No se pudo completar la exportación.");
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Estadística exportada exitosamente:\n" + archivo.getAbsolutePath(),
                        "Exportación Exitosa",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error al exportar CSV: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void exportarTablaActivaPDF() {
        JTable tabla = obtenerTablaActiva();

        if (tabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay datos estadísticos para imprimir.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            MessageFormat header = new MessageFormat(
                    "SOLARTECH S.A.C. - Reporte Estadístico (" + obtenerTituloTabActiva() + ")"
            );
            MessageFormat footer = new MessageFormat("Página {0,number,integer}");

            boolean completo = tabla.print(JTable.PrintMode.FIT_WIDTH, header, footer);

            if (completo) {
                JOptionPane.showMessageDialog(
                        this,
                        "El reporte fue enviado a impresión. "
                        + "Para obtener un PDF, seleccione una impresora PDF "
                        + "en el diálogo de impresión.",
                        "Impresión Finalizada",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Error al imprimir el reporte: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String normalizado = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD);
        return normalizado.replaceAll("\\p{M}", "").toLowerCase();
    }

    private boolean iguales(String texto1, String texto2) {
        return normalizar(texto1).equals(normalizar(texto2));
    }

    private String escaparCSV(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}