
package dao;

import model.Categoria;
import java.util.List;
import java.util.Optional;

public interface CategoriaDAO {
    Categoria salvar(Categoria categoria);
    void atualizar(Categoria categoria);
    void alterarStatus(Long id, boolean ativo);
    Optional<Categoria> buscarPorId(Long id);
    List<Categoria> listar(String filtro);
    List<Categoria> listarAtivas();
}

