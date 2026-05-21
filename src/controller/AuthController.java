
package controller;
import model.Usuario;
import service.AuthService;

public class AuthController {
    private final AuthService service = new AuthService();

    public Usuario login(String login, String senha) {
        return service.login(login, senha);
    }

    public void logout() {
        service.logout();
    }
}

