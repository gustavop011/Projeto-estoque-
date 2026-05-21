
package service;

import dao.CategoriaDAO;
import daoImpl.CategoriaDAOImpl;
import model.Categoria;
import security.Authorization;
import util.ValidationUtil;

import java.util.List;

public class CategoriaService {
    private final CategoriaDAO dao = new CategoriaDAOImpl();

    public Categoria salvar(Categoria c) {
        Authorization.exigirLogin();
        ValidationUtil.required(c.getNome(), "nome da categoria");

        if (c.getId() == null) return dao.salvar(c);

        dao.atualizar(c);
        return c;
    }

    public void inativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, false);
    }

    public void ativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, true);
    }

    public List<Categoria> listar(String filtro) {
        Authorization.exigirLogin();
        return dao.listar(filtro);
    }

    public List<Categoria> listarAtivas() {
        Authorization.exigirLogin();
        return dao.listarAtivas();
    }
}