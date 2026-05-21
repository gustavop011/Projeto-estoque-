
package service;

import dao.ProdutoDAO;
import daoImpl.ProdutoDAOImpl;
import exception.AppExeption;
import model.Produto;
import security.Authorization;
import util.ValidationUtil;

import java.util.List;

public class ProdutoService {
    private final ProdutoDAO dao = new ProdutoDAOImpl();

    public Produto salvar(Produto p) {
        Authorization.exigirLogin();

        ValidationUtil.required(p.getNome(), "nome do produto");
        ValidationUtil.positiveOrZero(p.getPrecoCusto(), "preço de custo");
        ValidationUtil.positiveOrZero(p.getPrecoVenda(), "preço de venda");
        ValidationUtil.positiveOrZero(p.getEstoqueAtual(), "estoque atual");
        ValidationUtil.positiveOrZero(p.getEstoqueMinimo(), "estoque mínimo");

        if (p.getPrecoVenda().compareTo(p.getPrecoCusto()) < 0) {
            throw new AppExeption("Preço de venda não deve ser menor que o preço de custo.");
        }

        if (p.getId() == null) return dao.salvar(p);

        dao.atualizar(p);
        return p;
    }

    public void inativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, false);
    }

    public void ativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, true);
    }

    public List<Produto> listar(String filtro, Boolean somenteAtivos) {
        Authorization.exigirLogin();
        return dao.listar(filtro, somenteAtivos);
    }

    public Produto buscarPorId(Long id) {
        Authorization.exigirLogin();
        return dao.buscarPorId(id).orElseThrow(() -> new AppExeption("Produto não encontrado."));
    }

    public List<Produto> listarEstoqueBaixo() {
        Authorization.exigirLogin();
        return dao.listarEstoqueBaixo();
    }
}