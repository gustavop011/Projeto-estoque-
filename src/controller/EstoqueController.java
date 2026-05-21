
package controller;

import model.MovimentacaoEstoque;
import service.EstoqueService;

import java.util.List;

public class EstoqueController {
    private final EstoqueService service = new EstoqueService();

    public void entrada(Long produtoId, int quantidade, String observacao) {
        service.entrada(produtoId, quantidade, observacao);
    }

    public void saida(Long produtoId, int quantidade, String observacao) {
        service.saida(produtoId, quantidade, observacao);
    }

    public void ajuste(Long produtoId, int novoEstoque, String observacao) {
        service.ajuste(produtoId, novoEstoque, observacao);
    }

    public List<MovimentacaoEstoque> ultimasMovimentacoes(int limite) {
        return service.ultimasMovimentacoes(limite);
    }
}

