
package daoImpl;

import dao.MovimentacaoEstoqueDAO;
import exception.AppExeption;
import model.*;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MovimentacaoEstoqueDAOImpl implements MovimentacaoEstoqueDAO {
    @Override
    public void registrar(Connection conn, MovimentacaoEstoque m) {
        String sql = "INSERT INTO movimentacoes_estoque " +
                "(produto_id, usuario_id, tipo, quantidade, estoque_anterior, estoque_atual, observacao) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, m.getProduto().getId());
            ps.setLong(2, m.getUsuario().getId());
            ps.setString(3, m.getTipo().name());
            ps.setInt(4, m.getQuantidade());
            ps.setInt(5, m.getEstoqueAnterior());
            ps.setInt(6, m.getEstoqueAtual());
            ps.setString(7, m.getObservacao());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao registrar movimentação de estoque.", e);
        }
    }

    @Override
    public List<MovimentacaoEstoque> listarUltimas(int limite) {
        String sql = "SELECT m.*, p.nome AS produto_nome, u.nome AS usuario_nome " +
                "FROM movimentacoes_estoque m " +
                "INNER JOIN produtos p ON p.id = m.produto_id " +
                "INNER JOIN usuarios u ON u.id = m.usuario_id " +
                "ORDER BY m.criado_em DESC LIMIT ?";

        List<MovimentacaoEstoque> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimentacaoEstoque m = new MovimentacaoEstoque();

                    Produto p = new Produto();
                    p.setId(rs.getLong("produto_id"));
                    p.setNome(rs.getString("produto_nome"));

                    Usuario u = new Usuario();
                    u.setId(rs.getLong("usuario_id"));
                    u.setNome(rs.getString("usuario_nome"));

                    m.setId(rs.getLong("id"));
                    m.setProduto(p);
                    m.setUsuario(u);
                    m.setTipo(TipoMovimentacao.valueOf(rs.getString("tipo")));
                    m.setQuantidade(rs.getInt("quantidade"));
                    m.setEstoqueAnterior(rs.getInt("estoque_anterior"));
                    m.setEstoqueAtual(rs.getInt("estoque_atual"));
                    m.setObservacao(rs.getString("observacao"));

                    Timestamp ts = rs.getTimestamp("criado_em");
                    if (ts != null) m.setCriadoEm(ts.toLocalDateTime());

                    lista.add(m);
                }
            }

            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar movimentações.", e);
        }
    }
}