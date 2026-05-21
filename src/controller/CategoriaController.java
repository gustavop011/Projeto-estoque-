
package controller;

import model.Categoria;
import service.CategoriaService;

import java.util.List;

public class CategoriaController {
    private final CategoriaService service = new CategoriaService();

    public Categoria salvar(Categoria categoria) { return service.salvar(categoria); }
    public void ativar(Long id) { service.ativar(id); }
    public void inativar(Long id) { service.inativar(id); }
    public List<Categoria> listar(String filtro) { return service.listar(filtro); }
    public List<Categoria> listarAtivas() { return service.listarAtivas(); }
}
