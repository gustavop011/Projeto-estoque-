
package view;

import controller.CategoriaController;
import controller.FornecedorController;
import controller.ProdutoController;
import model.Categoria;
import model.Fornecedor;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class ProdutoPanel extends JPanel {
    private final ProdutoController controller = new ProdutoController();
    private final CategoriaController categoriaController = new CategoriaController();
    private final FornecedorController fornecedorController = new FornecedorController();

    private final JTextField txtFiltro = new JTextField();
    private final JTextField txtCodigo = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtDescricao = new JTextField();
    private final JTextField txtPrecoCusto = new JTextField("0.00");
    private final JTextField txtPrecoVenda = new JTextField("0.00");
    private final JTextField txtEstoqueAtual = new JTextField("0");
    private final JTextField txtEstoqueMinimo = new JTextField("0");

    private final JComboBox<Categoria> cbCategoria = new JComboBox<>();
    private final JComboBox<Fornecedor> cbFornecedor = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Código", "Nome", "Categoria", "Fornecedor", "Custo", "Venda", "Estoque", "Mínimo", "Ativo"}, 0);
    private final JTable table = new JTable(model);
    private Produto selecionado;

    public ProdutoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel busca = new JPanel(new BorderLayout(8, 8));
        JButton btnBuscar = new JButton("Buscar");
        busca.add(txtFiltro, BorderLayout.CENTER);
        busca.add(btnBuscar, BorderLayout.EAST);

        JPanel form = new JPanel(new GridLayout(6, 4, 8, 8));
        form.add(new JLabel("Código barras")); form.add(txtCodigo);
        form.add(new JLabel("Nome")); form.add(txtNome);
        form.add(new JLabel("Descrição")); form.add(txtDescricao);
        form.add(new JLabel("Categoria")); form.add(cbCategoria);
        form.add(new JLabel("Fornecedor")); form.add(cbFornecedor);
        form.add(new JLabel("Preço custo")); form.add(txtPrecoCusto);
        form.add(new JLabel("Preço venda")); form.add(txtPrecoVenda);
        form.add(new JLabel("Estoque atual")); form.add(txtEstoqueAtual);
        form.add(new JLabel("Estoque mínimo")); form.add(txtEstoqueMinimo);

        JButton novo = new JButton("Novo");
        JButton salvar = new JButton("Salvar");
        JButton apagar = new JButton("Apagar");
        form.add(novo); form.add(salvar); form.add(apagar); form.add(new JLabel(""));

        add(busca, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> carregar());
        novo.addActionListener(e -> limpar());
        salvar.addActionListener(e -> salvar());
        apagar.addActionListener(e -> apagar());
        table.getSelectionModel().addListSelectionListener(e -> selecionar());

        carregarCombos();
        carregar();
    }

    private void carregarCombos() {
        cbCategoria.removeAllItems();
        cbFornecedor.removeAllItems();
        categoriaController.listarAtivas().forEach(cbCategoria::addItem);
        fornecedorController.listarAtivos().forEach(cbFornecedor::addItem);
    }

    private void carregar() {
        try {
            model.setRowCount(0);
            controller.listar(txtFiltro.getText(), false).forEach(p -> model.addRow(new Object[]{
                    p.getId(), p.getCodigoBarras(), p.getNome(),
                    p.getCategoria() == null ? "" : p.getCategoria().getNome(),
                    p.getFornecedor() == null ? "" : p.getFornecedor().toString(),
                    p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoqueAtual(), p.getEstoqueMinimo(), p.isAtivo()
            }));
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void selecionar() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        try {
            Long id = Long.valueOf(model.getValueAt(row, 0).toString());
            selecionado = controller.buscarPorId(id);

            txtCodigo.setText(selecionado.getCodigoBarras());
            txtNome.setText(selecionado.getNome());
            txtDescricao.setText(selecionado.getDescricao());
            txtPrecoCusto.setText(selecionado.getPrecoCusto().toString());
            txtPrecoVenda.setText(selecionado.getPrecoVenda().toString());
            txtEstoqueAtual.setText(String.valueOf(selecionado.getEstoqueAtual()));
            txtEstoqueMinimo.setText(String.valueOf(selecionado.getEstoqueMinimo()));
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void salvar() {
        try {
            Produto p = selecionado == null ? new Produto() : selecionado;

            p.setCodigoBarras(txtCodigo.getText().isBlank() ? null : txtCodigo.getText());
            p.setNome(txtNome.getText());
            p.setDescricao(txtDescricao.getText());
            p.setCategoria((Categoria) cbCategoria.getSelectedItem());
            p.setFornecedor((Fornecedor) cbFornecedor.getSelectedItem());
            p.setPrecoCusto(new BigDecimal(txtPrecoCusto.getText().replace(",", ".")));
            p.setPrecoVenda(new BigDecimal(txtPrecoVenda.getText().replace(",", ".")));
            p.setEstoqueAtual(Integer.parseInt(txtEstoqueAtual.getText()));
            p.setEstoqueMinimo(Integer.parseInt(txtEstoqueMinimo.getText()));
            p.setAtivo(true);

            controller.salvar(p);
            limpar();
            carregar();
            DialogUtil.info("Produto salvo.");
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void apagar() {
        if (selecionado == null) {
            DialogUtil.info("Selecione um produto.");
            return;
        }

        if (DialogUtil.confirmar("Deseja apagar este produto?")) {
            try {
                controller.inativar(selecionado.getId());
                limpar();
                carregar();
            } catch (Exception e) {
                DialogUtil.erro(e);
            }
        }
    }

    private void limpar() {
        selecionado = null;
        txtCodigo.setText("");
        txtNome.setText("");
        txtDescricao.setText("");
        txtPrecoCusto.setText("0.00");
        txtPrecoVenda.setText("0.00");
        txtEstoqueAtual.setText("0");
        txtEstoqueMinimo.setText("0");
        table.clearSelection();
    }
}
