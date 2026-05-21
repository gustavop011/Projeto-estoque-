
package config;

import exception.AppExeption;

import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {
    private static String url;
    private static String user;
    private static String password;

    private DatabaseConfig() {}

    public static void load() {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) throw new AppExeption("Arquivo application.properties não encontrado.");

            Properties props = new Properties();
            props.load(input);

            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");

            if (url == null || user == null) throw new AppExeption("Configuração do banco incompleta.");
        } catch (Exception e) {
            throw new AppExeption("Erro ao carregar configurações do banco: " + e.getMessage(), e);
        }
    }

    public static String getUrl() { return url; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}

