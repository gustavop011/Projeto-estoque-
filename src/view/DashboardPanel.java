
package view;

import controller.EstoqueController;
import controller.ProdutoController;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    public DashboardPanel() {
        setLayout(new GridLayout(3, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        ProdutoController produtoController = new ProdutoController();
        EstoqueController estoqueController = new EstoqueController();

        try {
            add(card("Produtos ativos", String.valueOf(produtoController.listar("", true).size())));
            add(card("Itens com estoque baixo", String.valueOf(produtoController.listarEstoqueBaixo().size())));
            add(card("Últimas movimentações", String.valueOf(estoqueController.ultimasMovimentacoes(100).size())));
        } catch (Exception e) {
            add(new JLabel("Erro ao carregar dashboard: " + e.getMessage()));
        }
    }

    private JPanel card(String titulo, String valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.blue),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel t = new JLabel(titulo);
        t.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel v = new JLabel(valor);
        v.setFont(new Font("Arial", Font.BOLD, 34));

        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}