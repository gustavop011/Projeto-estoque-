
package security;

import exception.AppExeption;

public final class Authorization {
    private Authorization() {}

    public static void exigirLogin() {
        if (!Sessao.logado()) throw new AppExeption("Usuário não autenticado.");
    }

    public static void exigirAdmin() {
        exigirLogin();
        if (!Sessao.admin()) throw new AppExeption("Acesso permitido somente para administrador.");
    }
}

