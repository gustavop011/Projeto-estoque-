
package view;

import controller.AuthController;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {
    private final AuthController controller = new AuthController();
    private final JTextField txtLogin = new JTextField("admin");
    private final JPasswordField txtSenha = new JPasswordField("admin123");

    public LoginView() {
        setTitle("Mercadinho ERP - Login");
        setSize(380, 230);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 6, 6);

        JLabel title = new JLabel("Gerenciamento de Estoque", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        panel.add(title, c);

        c.gridwidth = 1;
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Login:"), c);
        c.gridx = 1;
        panel.add(txtLogin, c);

        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("Senha:"), c);
        c.gridx = 1;
        panel.add(txtSenha, c);

        JButton btnEntrar = new JButton("Entrar");
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        panel.add(btnEntrar, c);

        btnEntrar.addActionListener(e -> entrar());

        add(panel);
    }

    private void entrar() {
        try {
            controller.login(txtLogin.getText(), new String(txtSenha.getPassword()));
            dispose();
            new MainView().setVisible(true);
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }
}
