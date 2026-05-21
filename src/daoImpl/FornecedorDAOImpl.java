
package daoImpl;

import dao.FornecedorDAO;
import exception.AppExeption;
import model.Fornecedor;
import util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FornecedorDAOImpl implements FornecedorDAO {
    @Override
    public Fornecedor salvar(Fornecedor f) {
        String sql = "INSERT INTO fornecedores (razao_social, nome_fantasia, cnpj, telefone, email, ativo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencher(ps, f);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) f.setId(rs.getLong(1));
            }

            return f;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao salvar fornecedor.", e);
        }
    }

    @Override
    public void atualizar(Fornecedor f) {
        String sql = "UPDATE fornecedores SET razao_social=?, nome_fantasia=?, cnpj=?, telefone=?, email=?, ativo=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencher(ps, f);
            ps.setLong(7, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao atualizar fornecedor.", e);
        }
    }

    private void preencher(PreparedStatement ps, Fornecedor f) throws SQLException {
        ps.setString(1, f.getRazaoSocial());
        ps.setString(2, f.getNomeFantasia());
        ps.setString(3, f.getCnpj());
        ps.setString(4, f.getTelefone());
        ps.setString(5, f.getEmail());
        ps.setBoolean(6, f.isAtivo());
    }

    @Override
    public void alterarStatus(Long id, boolean ativo) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE fornecedores SET ativo=? WHERE id=?")) {

            ps.setBoolean(1, ativo);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao alterar status do fornecedor.", e);
        }
    }

    @Override
    public Optional<Fornecedor> buscarPorId(Long id) {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM fornecedores WHERE id=?")) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new AppExeption("Erro ao buscar fornecedor.", e);
        }
    }

    @Override
    public List<Fornecedor> listar(String filtro) {
        String sql = "SELECT * FROM fornecedores WHERE razao_social LIKE ? OR nome_fantasia LIKE ? OR cnpj LIKE ? ORDER BY razao_social";
        List<Fornecedor> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String f = "%" + (filtro == null ? "" : filtro) + "%";
            ps.setString(1, f);
            ps.setString(2, f);
            ps.setString(3, f);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(map(rs));
            }

            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar fornecedores.", e);
        }
    }

    @Override
    public List<Fornecedor> listarAtivos() {
        List<Fornecedor> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM fornecedores WHERE ativo=true ORDER BY razao_social");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add(map(rs));
            return lista;
        } catch (SQLException e) {
            throw new AppExeption("Erro ao listar fornecedores ativos.", e);
        }
    }

    private Fornecedor map(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setId(rs.getLong("id"));
        f.setRazaoSocial(rs.getString("razao_social"));
        f.setNomeFantasia(rs.getString("nome_fantasia"));
        f.setCnpj(rs.getString("cnpj"));
        f.setTelefone(rs.getString("telefone"));
        f.setEmail(rs.getString("email"));
        f.setAtivo(rs.getBoolean("ativo"));
        return f;
    }
}