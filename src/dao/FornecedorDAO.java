
package dao;

import model.Fornecedor;
import java.util.List;
import java.util.Optional;

public interface FornecedorDAO {
    Fornecedor salvar(Fornecedor fornecedor);
    void atualizar(Fornecedor fornecedor);
    void alterarStatus(Long id, boolean ativo);
    Optional<Fornecedor> buscarPorId(Long id);
    List<Fornecedor> listar(String filtro);
    List<Fornecedor> listarAtivos();
}
