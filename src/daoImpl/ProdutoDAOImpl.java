
package daoImpl;

import dao.ProdutoDAO;
import exception.AppExeption;
import model.Categoria;
import model.Fornecedor;
import model.Produto;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoDAOImpl implements ProdutoDAO {
    private static final String SELECT_BASE =
            "SELECT p.*, c.nome AS categoria_nome, f.razao_social AS fornecedor_razao, f.nome_fantasia AS fornecedor_fantasia " +
            "FROM produtos p " +
            "LEFT JOIN categorias c ON c.id = p.categoria_id " +
            "LEFT JOIN fornecedores f ON f.id = p.fornecedor_id ";

    @Override
    public Produto salvar(Produto p) {
        String sql = "INSERT INTO produtos " +
                "(codigo_barras, nome, descricao, categoria_id, fornecedor_id, preco_custo, preco_venda, estoque_atual, estoque_minimo, ativo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencher(ps, p);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) p.setId(rs.getLong(1));
            }

            return p;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao salvar produto. Verifique código de barras duplicado.", e);
        }
    }

    @Override
    public void atualizar(Produto p) {
        String sql = "UPDATE produtos SET codigo_barras=?, nome=?, descricao=?, categoria_id=?, fornecedor_id=?, " +
                "preco_custo=?, preco_venda=?, estoque_atual=?, estoque_minimo=?, ativo=?, atualizado_em=NOW() WHERE id=?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencher(ps, p);
            ps.setLong(11, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao atualizar produto.", e);
        }
    }

    private void preencher(PreparedStatement ps, Produto p) throws SQLException {
        ps.setString(1, p.getCodigoBarras());
        ps.setString(2, p.getNome());
        ps.setString(3, p.getDescricao());

        if (p.getCategoria() != null && p.getCategoria().getId() != null) ps.setLong(4, p.getCategoria().getId());
        else ps.setNull(4, Types.BIGINT);

        if (p.getFornecedor() != null && p.getFornecedor().getId() != null) ps.setLong(5, p.getFornecedor().getId());
        else ps.setNull(5, Types.BIGINT);

        ps.setBigDecimal(6, p.getPrecoCusto());
        ps.setBigDecimal(7, p.getPrecoVenda());
        ps.setInt(8, p.getEstoqueAtual());
        ps.setInt(9, p.getEstoqueMinimo());
        ps.setBoolean(10, p.isAtivo());
    }

    @Override
    public void alterarStatus(Long id, boolean ativo) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE produtos SET ativo=?, atualizado_em=NOW() WHERE id=?")) {

            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao alterar status do produto.", e);
        }
    }

    @Override
    public void atualizarEstoque(Connection conn, Long produtoId, int novoEstoque) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE produtos SET estoque_atual=?, atualizado_em=NOW() WHERE id=?")) {
            ps.setInt(1, novoEstoque);
            ps.setLong(2, produtoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao atualizar estoque.", e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE p.id=?")) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao buscar produto.", e);
        }
    }

    @Override
    public List<Produto> listar(String filtro, Boolean somenteAtivos) {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        sql.append(" WHERE (p.nome LIKE ? OR p.codigo_barras LIKE ? OR c.nome LIKE ?) ");
        if (Boolean.TRUE.equals(somenteAtivos)) sql.append(" AND p.ativo=true ");
        sql.append(" ORDER BY p.nome ");

        List<Produto> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            String f = "%" + (filtro == null ? "" : filtro) + "%";
            ps.setString(1, f);
            ps.setString(2, f);
            ps.setString(3, f);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar produtos.", e);
        }
    }

    @Override
    public List<Produto> listarEstoqueBaixo() {
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " WHERE p.ativo=true AND p.estoque_atual <= p.estoque_minimo ORDER BY p.nome");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add(map(rs));
            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar produtos com estoque baixo.", e);
        }
    }

    private Produto map(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getLong("id"));
        p.setCodigoBarras(rs.getString("codigo_barras"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setPrecoCusto(rs.getBigDecimal("preco_custo"));
        p.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        p.setEstoqueAtual(rs.getInt("estoque_atual"));
        p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
        p.setAtivo(rs.getBoolean("ativo"));

        Long categoriaId = rs.getObject("categoria_id", Long.class);
        if (categoriaId != null) {
            Categoria c = new Categoria();
            c.setId(categoriaId);
            c.setNome(rs.getString("categoria_nome"));
            p.setCategoria(c);
        }

        Long fornecedorId = rs.getObject("fornecedor_id", Long.class);
        if (fornecedorId != null) {
            Fornecedor f = new Fornecedor();
            f.setId(fornecedorId);
            f.setRazaoSocial(rs.getString("fornecedor_razao"));
            f.setNomeFantasia(rs.getString("fornecedor_fantasia"));
            p.setFornecedor(f);
        }

        return p;
    }
}
