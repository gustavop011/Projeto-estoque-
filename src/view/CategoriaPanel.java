
package view;
import controller.CategoriaController;
import model.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoriaPanel extends JPanel {
    private final CategoriaController controller = new CategoriaController();
    private final JTextField txtFiltro = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtDescricao = new JTextField();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Nome", "Descrição", "Ativo"}, 0);
    private final JTable table = new JTable(model);
    private Categoria selecionada;

    public CategoriaPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel busca = new JPanel(new BorderLayout(8, 8));
        JButton btnBuscar = new JButton("Buscar");
        busca.add(txtFiltro, BorderLayout.CENTER);
        busca.add(btnBuscar, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Nome"));
        form.add(txtNome);
        form.add(new JLabel("Descrição"));
        form.add(txtDescricao);

        JButton novo = new JButton("Novo");
        JButton salvar = new JButton("Salvar");
        form.add(novo);
        form.add(salvar);

        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> carregar());
        salvar.addActionListener(e -> salvar());
        novo.addActionListener(e -> limpar());
        table.getSelectionModel().addListSelectionListener(e -> selecionar());

        carregar();
    }

    private void carregar() {
        try {
            model.setRowCount(0);
            controller.listar(txtFiltro.getText()).forEach(c ->
                    model.addRow(new Object[]{c.getId(), c.getNome(), c.getDescricao(), c.isAtivo()}));
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void selecionar() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        selecionada = new Categoria();
        selecionada.setId(Long.valueOf(model.getValueAt(row, 0).toString()));
        selecionada.setNome(String.valueOf(model.getValueAt(row, 1)));
        selecionada.setDescricao(String.valueOf(model.getValueAt(row, 2)));
        selecionada.setAtivo(Boolean.parseBoolean(model.getValueAt(row, 3).toString()));

        txtNome.setText(selecionada.getNome());
        txtDescricao.setText(selecionada.getDescricao());
    }

    private void salvar() {
        try {
            Categoria c = selecionada == null ? new Categoria() : selecionada;
            c.setNome(txtNome.getText());
            c.setDescricao(txtDescricao.getText());
            c.setAtivo(true);

            controller.salvar(c);
            limpar();
            carregar();
            DialogUtil.info("Categoria salva.");
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void limpar() {
        selecionada = null;
        txtNome.setText("");
        txtDescricao.setText("");
        table.clearSelection();
    }
}