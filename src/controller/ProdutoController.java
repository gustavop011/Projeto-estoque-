
package controller;
import model.Produto;
import service.ProdutoService;

import java.util.List;

public class ProdutoController {
    private final ProdutoService service = new ProdutoService();

    public Produto salvar(Produto produto) { return service.salvar(produto); }
    public void ativar(Long id) { service.ativar(id); }
    public void inativar(Long id) { service.inativar(id); }
    public List<Produto> listar(String filtro, Boolean somenteAtivos) { return service.listar(filtro, somenteAtivos); }
    public Produto buscarPorId(Long id) { return service.buscarPorId(id); }
    public List<Produto> listarEstoqueBaixo() { return service.listarEstoqueBaixo(); }
}