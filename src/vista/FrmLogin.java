package vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class FrmLogin extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JButton btnIngresar;

    public FrmLogin() {
        setTitle("Acceso al Sistema - SolarTech");
        setSize(380, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel panelCentro = new JPanel(new GridLayout(3, 2, 10, 10));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(25, 25, 20, 25));

        panelCentro.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelCentro.add(txtUsuario);

        panelCentro.add(new JLabel("Contraseña:"));
        txtClave = new JPasswordField();
        panelCentro.add(txtClave);

        btnIngresar = new JButton("Iniciar Sesión");
        panelCentro.add(new JLabel());
        panelCentro.add(btnIngresar);

        add(panelCentro, BorderLayout.CENTER);

        btnIngresar.addActionListener((ActionEvent e) -> iniciarSesion());
        txtClave.addActionListener((ActionEvent e) -> iniciarSesion());
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());

        if (usuario.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe ingresar el usuario y la contraseña.",
                    "Campos Vacíos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (usuario.equals("admin") && clave.equals("admin2026")) {
            dispose();
            new FrmPrincipal().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Credenciales incorrectas (Usuario o contraseña inválida).",
                    "Acceso Denegado",
                    JOptionPane.ERROR_MESSAGE
            );
            txtClave.setText("");
            txtClave.requestFocus();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmLogin().setVisible(true));
    }
}