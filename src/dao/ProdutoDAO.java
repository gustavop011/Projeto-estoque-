
package dao;
import model.Produto;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface ProdutoDAO {
    Produto salvar(Produto produto);
    void atualizar(Produto produto);
    void alterarStatus(Long id, boolean ativo);
    void atualizarEstoque(Connection conn, Long produtoId, int novoEstoque);
    Optional<Produto> buscarPorId(Long id);
    List<Produto> listar(String filtro, Boolean somenteAtivos);
    List<Produto> listarEstoqueBaixo();
}