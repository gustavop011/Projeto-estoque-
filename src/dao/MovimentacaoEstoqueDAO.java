
package dao;

import model.MovimentacaoEstoque;
import java.sql.Connection;
import java.util.List;

public interface MovimentacaoEstoqueDAO {
    void registrar(Connection conn, MovimentacaoEstoque movimentacao);
    List<MovimentacaoEstoque> listarUltimas(int limite);
}