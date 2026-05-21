
package daoImpl;
import dao.UsuarioDAO;
import exception.AppExeption;
import model.PerfilUsuario;
import model.Usuario;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOImpl implements UsuarioDAO {
    @Override
    public Usuario salvar(Usuario u) {
        String sql = "INSERT INTO usuarios (nome, login, senha_hash, perfil, ativo) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getNome());
            ps.setString(2, u.getLogin());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) u.setId(rs.getLong(1));
            }

            return u;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao salvar usuário. Verifique se o login já existe.", e);
        }
    }

    @Override
    public void atualizar(Usuario u) {
        String sql = "UPDATE usuarios SET nome=?, login=?, senha_hash=?, perfil=?, ativo=? WHERE id=?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, u.getNome());
            ps.setString(2, u.getLogin());
            ps.setString(3, u.getSenhaHash());
            ps.setString(4, u.getPerfil().name());
            ps.setBoolean(5, u.isAtivo());
            ps.setLong(6, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao atualizar usuário.", e);
        }
    }

    @Override
    public void alterarStatus(Long id, boolean ativo) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE usuarios SET ativo=? WHERE id=?")) {
            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao alterar status do usuário.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        return buscar("SELECT * FROM usuarios WHERE id=?", id);
    }

    @Override
    public Optional<Usuario> buscarPorLogin(String login) {
        return buscar("SELECT * FROM usuarios WHERE login=?", login);
    }

    private Optional<Usuario> buscar(String sql, Object param) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param instanceof Long) ps.setLong(1, (Long) param);
            else ps.setString(1, String.valueOf(param));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao buscar usuário.", e);
        }
    }

    @Override
    public List<Usuario> listar(String filtro) {
        String sql = "SELECT * FROM usuarios WHERE nome LIKE ? OR login LIKE ? ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String f = "%" + (filtro == null ? "" : filtro) + "%";
            ps.setString(1, f);
            ps.setString(2, f);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar usuários.", e);
        }
    }

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getLong("id"));
        u.setNome(rs.getString("nome"));
        u.setLogin(rs.getString("login"));
        u.setSenhaHash(rs.getString("senha_hash"));
        u.setPerfil(PerfilUsuario.valueOf(rs.getString("perfil")));
        u.setAtivo(rs.getBoolean("ativo"));
        Timestamp ts = rs.getTimestamp("criado_em");
        if (ts != null) u.setCriadoEm(ts.toLocalDateTime());
        return u;
    }
}