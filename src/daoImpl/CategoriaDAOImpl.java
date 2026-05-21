
package daoImpl;

import dao.CategoriaDAO;
import exception.AppExeption;
import model.Categoria;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoriaDAOImpl implements CategoriaDAO {
    @Override
    public Categoria salvar(Categoria c) {
        String sql = "INSERT INTO categorias (nome, descricao, ativo) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getNome());
            ps.setString(2, c.getDescricao());
            ps.setBoolean(3, c.isAtivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getLong(1));
            }

            return c;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao salvar categoria.", e);
        }
    }

    @Override
    public void atualizar(Categoria c) {
        String sql = "UPDATE categorias SET nome=?, descricao=?, ativo=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getNome());
            ps.setString(2, c.getDescricao());
            ps.setBoolean(3, c.isAtivo());
            ps.setLong(4, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao atualizar categoria.", e);
        }
    }

    @Override
    public void alterarStatus(Long id, boolean ativo) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE categorias SET ativo=? WHERE id=?")) {

            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao alterar status da categoria.", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(Long id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorias WHERE id=?")) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao buscar categoria.", e);
        }
    }

    @Override
    public List<Categoria> listar(String filtro) {
        return listarSql("SELECT * FROM categorias WHERE nome LIKE ? ORDER BY nome", "%" + (filtro == null ? "" : filtro) + "%");
    }

    @Override
    public List<Categoria> listarAtivas() {
        return listarSql("SELECT * FROM categorias WHERE ativo=true ORDER BY nome", null);
    }

    private List<Categoria> listarSql(String sql, String filtro) {
        List<Categoria> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (filtro != null) ps.setString(1, filtro);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar categorias.", e);
        }
    }

    private Categoria map(ResultSet rs) throws SQLException {
        return new Categoria(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"), rs.getBoolean("ativo"));
    }
}
