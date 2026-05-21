
package service;

import dao.UsuarioDAO;
import daoImpl.UsuarioDAOImpl;
import exception.AppExeption;
import model.Usuario;
import security.Sessao;
import util.ValidationUtil;

public class AuthService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAOImpl();

    public Usuario login(String login, String senha) {
        ValidationUtil.required(login, "login");
        ValidationUtil.required(senha, "senha");

        Usuario usuario = usuarioDAO.buscarPorLogin(login)
                .orElseThrow(() -> new AppExeption("Login ou senha inválidos."));

        if (!usuario.isAtivo()) throw new AppExeption("Usuário inativo.");

        if (!senha.equals(usuario.getSenhaHash())) {
            throw new AppExeption("Login ou senha inválidos.");
        }

        Sessao.iniciar(usuario);
    
        return usuario;
    }

    public void logout() {
        System.exit(0);
    }
}