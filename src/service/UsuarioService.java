
package service;
import dao.UsuarioDAO;
import daoImpl.UsuarioDAOImpl;
import model.PerfilUsuario;
import model.Usuario;
import security.Authorization;

import util.ValidationUtil;

import java.util.List;

public class UsuarioService {
    private final UsuarioDAO dao = new UsuarioDAOImpl();

    public Usuario criar(String nome, String login, String senha, PerfilUsuario perfil) {
        Authorization.exigirAdmin();
        ValidationUtil.required(nome, "nome");
        ValidationUtil.required(login, "login");
        ValidationUtil.required(senha, "senha");

        Usuario u = new Usuario();
        u.setNome(nome.trim());
        u.setLogin(login.trim());
        u.setPerfil(perfil == null ? PerfilUsuario.OPERADOR : perfil);
        u.setAtivo(true);

        return dao.salvar(u);
    }

    public void atualizar(Usuario u, String novaSenhaOuNula) {
        Authorization.exigirAdmin();
        ValidationUtil.required(u.getNome(), "nome");
        ValidationUtil.required(u.getLogin(), "login");

        if (novaSenhaOuNula != null && !novaSenhaOuNula.isBlank()) {
           
        }

        dao.atualizar(u);
    }

    public void ativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, true);
    }

    public void inativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, false);
    }

    public List<Usuario> listar(String filtro) {
        Authorization.exigirAdmin();
        return dao.listar(filtro);
    }
}
