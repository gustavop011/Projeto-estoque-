
package dao;

import model.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Usuario salvar(Usuario usuario);
    void atualizar(Usuario usuario);
    void alterarStatus(Long id, boolean ativo);
    Optional<Usuario> buscarPorId(Long id);
    Optional<Usuario> buscarPorLogin(String login);
    List<Usuario> listar(String filtro);
}
