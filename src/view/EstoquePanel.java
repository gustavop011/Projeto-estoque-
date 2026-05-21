
package view;


import controller.EstoqueController;
import controller.ProdutoController;
import model.MovimentacaoEstoque;
import model.Produto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class EstoquePanel extends JPanel {
    private final ProdutoController produtoController = new ProdutoController();
    private final EstoqueController estoqueController = new EstoqueController();

    private final JComboBox<Produto> cbProduto = new JComboBox<>();
    private final JTextField txtQuantidade = new JTextField("1");
    private final JTextField txtObservacao = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Data", "Produto", "Tipo", "Qtd", "Anterior", "Atual", "Usuário", "Obs"}, 0);
    private final JTable table = new JTable(model);

    public EstoquePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.add(new JLabel("Produto")); form.add(cbProduto);
        form.add(new JLabel("Quantidade / Novo estoque")); form.add(txtQuantidade);
        form.add(new JLabel("Observação")); form.add(txtObservacao);

        JButton entrada = new JButton("Entrada");
        JButton saida = new JButton("Saída");
        JButton ajuste = new JButton("Ajuste");
        JButton atualizar = new JButton("Atualizar histórico");

        form.add(entrada);
        form.add(saida);
        form.add(ajuste);
        form.add(atualizar);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        entrada.addActionListener(e -> movimentar("ENTRADA"));
        saida.addActionListener(e -> movimentar("SAIDA"));
        ajuste.addActionListener(e -> movimentar("AJUSTE"));
        atualizar.addActionListener(e -> carregarHistorico());

        carregarProdutos();
        carregarHistorico();
    }

    private void carregarProdutos() {
        cbProduto.removeAllItems();
        produtoController.listar("", true).forEach(cbProduto::addItem);
    }

    private void movimentar(String tipo) {
        try {
            Produto produto = (Produto) cbProduto.getSelectedItem();
            if (produto == null) {
                DialogUtil.info("Selecione um produto.");
                return;
            }

            int valor = Integer.parseInt(txtQuantidade.getText());

            if ("ENTRADA".equals(tipo)) estoqueController.entrada(produto.getId(), valor, txtObservacao.getText());
            if ("SAIDA".equals(tipo)) estoqueController.saida(produto.getId(), valor, txtObservacao.getText());
            if ("AJUSTE".equals(tipo)) estoqueController.ajuste(produto.getId(), valor, txtObservacao.getText());

            carregarProdutos();
            carregarHistorico();
            DialogUtil.info("Movimentação realizada.");
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }

    private void carregarHistorico() {
        try {
            model.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (MovimentacaoEstoque m : estoqueController.ultimasMovimentacoes(100)) {
                model.addRow(new Object[]{
                        m.getCriadoEm() == null ? "" : m.getCriadoEm().format(fmt),
                        m.getProduto().getNome(),
                        m.getTipo(),
                        m.getQuantidade(),
                        m.getEstoqueAnterior(),
                        m.getEstoqueAtual(),
                        m.getUsuario().getNome(),
                        m.getObservacao()
                });
            }
        } catch (Exception e) {
            DialogUtil.erro(e);
        }
    }
}