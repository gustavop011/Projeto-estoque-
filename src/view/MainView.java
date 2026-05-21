
package view;

import controller.AuthController;
import security.Sessao;

import javax.swing.*;
import java.awt.*;

public class MainView extends JFrame {
    private final JPanel content = new JPanel(new BorderLayout());

    public MainView() {
        setTitle("Mercadinho ERP - Estoque");
        setSize(1050, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setJMenuBar(criarMenu());

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topo.add(new JLabel("Usuário: " + Sessao.usuario().getNome() + " | Perfil: " + Sessao.usuario().getPerfil()), BorderLayout.WEST);

        add(topo, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        abrir(new DashboardPanel());
    }

    private JMenuBar criarMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu cadastros = new JMenu("Cadastros");
        JMenuItem produtos = new JMenuItem("Produtos");
        JMenuItem categorias = new JMenuItem("Categorias");
        JMenuItem fornecedores = new JMenuItem("Fornecedores");
        JMenuItem usuarios = new JMenuItem("Usuários");

        produtos.addActionListener(e -> abrir(new ProdutoPanel()));
        categorias.addActionListener(e -> abrir(new CategoriaPanel()));
        fornecedores.addActionListener(e -> abrir(new FornecedorPanel()));
        usuarios.addActionListener(e -> abrir(new UsuarioPanel()));

        cadastros.add(produtos);
        cadastros.add(categorias);
        cadastros.add(fornecedores);
        cadastros.addSeparator();
        cadastros.add(usuarios);

        JMenu estoque = new JMenu("Estoque");
        JMenuItem movimentacao = new JMenuItem("Movimentações");
        movimentacao.addActionListener(e -> abrir(new EstoquePanel()));
        estoque.add(movimentacao);

        JMenu sistema = new JMenu("Sistema");
        JMenuItem dashboard = new JMenuItem("Dashboard");
        JMenuItem sair = new JMenuItem("Sair");
        dashboard.addActionListener(e -> abrir(new DashboardPanel()));
        sair.addActionListener(e -> {
            new AuthController().logout();
            dispose();
            new LoginView().setVisible(true);
        });

        sistema.add(dashboard);
        sistema.addSeparator();
        sistema.add(sair);

        bar.add(sistema);
        bar.add(cadastros);
        bar.add(estoque);

        return bar;
    }

    private void abrir(JPanel panel) {
        content.removeAll();
        content.add(panel, BorderLayout.CENTER);
        content.revalidate();
        content.repaint();
    }
}