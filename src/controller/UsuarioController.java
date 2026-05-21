
package controller;

import model.PerfilUsuario;
import model.Usuario;
import service.UsuarioService;

import java.util.List;

public class UsuarioController {
    private final UsuarioService service = new UsuarioService();

    public Usuario criar(String nome, String login, String senha, PerfilUsuario perfil) {
        return service.criar(nome, login, senha, perfil);
    }

    public void atualizar(Usuario usuario, String novaSenhaOuNula) {
        service.atualizar(usuario, novaSenhaOuNula);
    }

    public void ativar(Long id) { service.ativar(id); }
    public void inativar(Long id) { service.inativar(id); }
    public List<Usuario> listar(String filtro) { return service.listar(filtro); }
}