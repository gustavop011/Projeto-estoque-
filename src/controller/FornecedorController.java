
package controller;

import model.Fornecedor;
import service.FornecedorService;

import java.util.List;

public class FornecedorController {
    private final FornecedorService service = new FornecedorService();

    public Fornecedor salvar(Fornecedor fornecedor) { return service.salvar(fornecedor); }
    public void ativar(Long id) { service.ativar(id); }
    public void inativar(Long id) { service.inativar(id); }
    public List<Fornecedor> listar(String filtro) { return service.listar(filtro); }
    public List<Fornecedor> listarAtivos() { return service.listarAtivos(); }
}

