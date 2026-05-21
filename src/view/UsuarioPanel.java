
package view;

import controller.UsuarioController;
import model.PerfilUsuario;
import model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsuarioPanel extends JPanel {
    private final UsuarioController controller = new UsuarioController();

    private final JTextField txtFiltro = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtLogin = new JTextField();
    private final JPasswordField txtSenha = new JPasswordField();
    private final JComboBox<PerfilUsuario> cbPerfil = new JComboBox<>(PerfilUsuario.values());

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Nome", "Login", "Perfil", "Ativo"}, 0);
    private final JTable table = new JTable(model);
    private Usuario selecionado;

    public UsuarioPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel busca = new JPanel(new BorderLayout(8, 8));
        JButton btnBuscar = new JButton("Buscar");
        busca.add(txtFiltro, BorderLayout.CENTER);
        busca.add(btnBuscar, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.add(new JLabel("Nome")); form.add(txtNome);
        form.add(new JLabel("Login")); form.add(txtLogin);
        form.add(new JLabel("Senha")); form.add(txtSenha);
        form.add(new JLabel("Perfil")); form.add(cbPerfil);

        JButton novo = new JButton("Novo");
        JButton salvar = new JButton("Salvar");
        form.add(novo); form.add(salvar);

        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> carregar());
        novo.addActionListener(e -> limpar());
        salvar.addActionListener(e -> salvar());
        table.getSelectionModel().addListSelectionListener(e -> selecionar());

        carregar();
    }

    private void carregar() {
        try {
            model.setRowCount(0);
            controller.listar(txtFiltro.getText()).forEach(u ->
                    model.addRow(new Object[]{u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), u.isAtivo()}));
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void selecionar() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        selecionado = new Usuario();
        selecionado.setId(Long.valueOf(model.getValueAt(row, 0).toString()));
        selecionado.setNome(String.valueOf(model.getValueAt(row, 1)));
        selecionado.setLogin(String.valueOf(model.getValueAt(row, 2)));
        selecionado.setPerfil(PerfilUsuario.valueOf(model.getValueAt(row, 3).toString()));
        selecionado.setAtivo(Boolean.parseBoolean(model.getValueAt(row, 4).toString()));

        txtNome.setText(selecionado.getNome());
        txtLogin.setText(selecionado.getLogin());
        cbPerfil.setSelectedItem(selecionado.getPerfil());
        txtSenha.setText("");
    }

    private void salvar() {
        try {
            String senha = new String(txtSenha.getPassword());

            if (selecionado == null) {
                controller.criar(txtNome.getText(), txtLogin.getText(), senha, (PerfilUsuario) cbPerfil.getSelectedItem());
            } else {
                selecionado.setNome(txtNome.getText());
                selecionado.setLogin(txtLogin.getText());
                selecionado.setPerfil((PerfilUsuario) cbPerfil.getSelectedItem());
                controller.atualizar(selecionado, senha.isBlank() ? null : senha);
            }

            limpar();
            carregar();
            DialogUtil.info("Usuário salvo.");
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void limpar() {
        selecionado = null;
        txtNome.setText("");
        txtLogin.setText("");
        txtSenha.setText("");
        cbPerfil.setSelectedItem(PerfilUsuario.OPERADOR);
        table.clearSelection();
    }
}
