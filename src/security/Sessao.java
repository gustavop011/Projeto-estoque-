
package security;


import model.Usuario;

public final class Sessao {
    private static Usuario usuarioLogado;

    private Sessao() {}

    public static void iniciar(Usuario usuario) { usuarioLogado = usuario; }
    public static Usuario usuario() { return usuarioLogado; }
    public static boolean logado() { return usuarioLogado != null; }
    public static boolean admin() { return logado() && usuarioLogado.isAdmin(); }
    public static void encerrar() { usuarioLogado = null; }
}