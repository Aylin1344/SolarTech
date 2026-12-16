package vista;

import estructura.ListaCotizaciones;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class FrmPrincipal extends JFrame {

    private JMenuBar barraMenu;
    private JMenu menuOperaciones, menuConsultas, menuSistema;
    private JMenuItem itemCargarCSV, itemBusquedas, itemEstadisticas, itemSalir;
    private ListaCotizaciones listaGlobal;

    public FrmPrincipal() {
        this.listaGlobal = new ListaCotizaciones();

        setTitle("Sistema de Gestión Comercial - SolarTech S.A.C.");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        barraMenu = new JMenuBar();

        menuOperaciones = new JMenu("Operaciones");
        itemCargarCSV = new JMenuItem("Importar Cotizaciones");

        itemCargarCSV.addActionListener((ActionEvent e) -> {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Seleccione el archivo cotizaciones.csv");

            File archivoDefecto = new File("cotizaciones.csv");
            if (archivoDefecto.exists()) {
                selector.setSelectedFile(archivoDefecto);
            }

            int resultado = selector.showOpenDialog(this);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivoSeleccionado = selector.getSelectedFile();

                ListaCotizaciones nuevaLista = util.LectorCSV.cargarCotizaciones(
                        archivoSeleccionado.getAbsolutePath()
                );

                if (nuevaLista != null && nuevaLista.getTamanio() > 0) {
                    listaGlobal = nuevaLista;

                    JOptionPane.showMessageDialog(
                            this,
                            "Se cargaron exitosamente "
                            + listaGlobal.getTamanio()
                            + " cotizaciones a la memoria.\n"
                            + "Ya puedes abrir los módulos de Búsquedas y Estadísticas.",
                            "Importación Exitosa",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "No se encontraron cotizaciones válidas en el archivo seleccionado.\n"
                            + "Se conservarán los datos cargados anteriormente.",
                            "Error de Carga",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        menuOperaciones.add(itemCargarCSV);

        menuConsultas = new JMenu("Módulos Analíticos");
        itemBusquedas = new JMenuItem("Búsquedas y Filtros de Cotizaciones");
        itemEstadisticas = new JMenuItem("Reportes Estadísticos y Potencia");

        menuConsultas.add(itemBusquedas);
        menuConsultas.add(itemEstadisticas);

        menuSistema = new JMenu("Seguridad");
        itemSalir = new JMenuItem("Cerrar Sesión");
        menuSistema.add(itemSalir);

        barraMenu.add(menuOperaciones);
        barraMenu.add(menuConsultas);
        barraMenu.add(menuSistema);

        setJMenuBar(barraMenu);

        JPanel panelBienvenida = new JPanel(new BorderLayout());

        JLabel lblTitulo = new JLabel(
                "SOLARTECH - Panel de Control Comercial",
                SwingConstants.CENTER
        );
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(40, 10, 10, 10));

        JLabel lblSub = new JLabel(
                "Seleccione una opción del menú superior para acceder a los formularios.",
                SwingConstants.CENTER
        );
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        panelBienvenida.add(lblTitulo, BorderLayout.NORTH);
        panelBienvenida.add(lblSub, BorderLayout.CENTER);

        add(panelBienvenida);

        itemBusquedas.addActionListener((ActionEvent e) -> {
            if (listaGlobal == null || listaGlobal.getTamanio() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Primero debe importar el archivo CSV desde el menú Operaciones.",
                        "Sin Datos",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            new FrmBusquedas(listaGlobal).setVisible(true);
        });

        itemEstadisticas.addActionListener((ActionEvent e) -> {
            if (listaGlobal == null || listaGlobal.getTamanio() == 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Primero debe importar el archivo CSV desde el menú Operaciones.",
                        "Sin Datos",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            new FrmEstadisticas(listaGlobal).setVisible(true);
        });

        itemSalir.addActionListener((ActionEvent e) -> {
            dispose();
            new FrmLogin().setVisible(true);
        });
    }
}