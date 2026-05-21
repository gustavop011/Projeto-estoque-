
package view;
import controller.FornecedorController;
import model.Fornecedor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FornecedorPanel extends JPanel {
    private final FornecedorController controller = new FornecedorController();
    private final JTextField txtFiltro = new JTextField();
    private final JTextField txtRazao = new JTextField();
    private final JTextField txtFantasia = new JTextField();
    private final JTextField txtCnpj = new JTextField();
    private final JTextField txtTelefone = new JTextField();
    private final JTextField txtEmail = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Razão Social", "Fantasia", "CNPJ", "Ativo"}, 0);
    private final JTable table = new JTable(model);
    private Fornecedor selecionado;

    public FornecedorPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel busca = new JPanel(new BorderLayout(8, 8));
        JButton btnBuscar = new JButton("Buscar");
        busca.add(txtFiltro, BorderLayout.CENTER);
        busca.add(btnBuscar, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Razão social")); form.add(txtRazao);
        form.add(new JLabel("Nome fantasia")); form.add(txtFantasia);
        form.add(new JLabel("CNPJ")); form.add(txtCnpj);
        form.add(new JLabel("Telefone")); form.add(txtTelefone);
        form.add(new JLabel("E-mail")); form.add(txtEmail);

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
            controller.listar(txtFiltro.getText()).forEach(f ->
                    model.addRow(new Object[]{f.getId(), f.getRazaoSocial(), f.getNomeFantasia(), f.getCnpj(), f.isAtivo()}));
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void selecionar() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        selecionado = new Fornecedor();
        selecionado.setId(Long.valueOf(model.getValueAt(row, 0).toString()));
        selecionado.setRazaoSocial(String.valueOf(model.getValueAt(row, 1)));
        selecionado.setNomeFantasia(String.valueOf(model.getValueAt(row, 2)));
        selecionado.setCnpj(String.valueOf(model.getValueAt(row, 3)));

        txtRazao.setText(selecionado.getRazaoSocial());
        txtFantasia.setText(selecionado.getNomeFantasia());
        txtCnpj.setText(selecionado.getCnpj());
    }

    private void salvar() {
        try {
            Fornecedor f = selecionado == null ? new Fornecedor() : selecionado;
            f.setRazaoSocial(txtRazao.getText());
            f.setNomeFantasia(txtFantasia.getText());
            f.setCnpj(txtCnpj.getText());
            f.setTelefone(txtTelefone.getText());
            f.setEmail(txtEmail.getText());
            f.setAtivo(true);

            controller.salvar(f);
            limpar();
            carregar();
            DialogUtil.info("Fornecedor salvo.");
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void limpar() {
        selecionado = null;
        txtRazao.setText("");
        txtFantasia.setText("");
        txtCnpj.setText("");
        txtTelefone.setText("");
        txtEmail.setText("");
        table.clearSelection();
    }
}
