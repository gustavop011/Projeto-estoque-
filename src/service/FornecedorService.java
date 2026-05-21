
package service;


import dao.FornecedorDAO;
import daoImpl.FornecedorDAOImpl;
import model.Fornecedor;
import security.Authorization;
import util.ValidationUtil;

import java.util.List;

public class FornecedorService {
    private final FornecedorDAO dao = new FornecedorDAOImpl();

    public Fornecedor salvar(Fornecedor f) {
        Authorization.exigirLogin();
        ValidationUtil.required(f.getRazaoSocial(), "razão social");

        if (f.getId() == null) return dao.salvar(f);

        dao.atualizar(f);
        return f;
    }

    public void inativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, false);
    }

    public void ativar(Long id) {
        Authorization.exigirAdmin();
        dao.alterarStatus(id, true);
    }

    public List<Fornecedor> listar(String filtro) {
        Authorization.exigirLogin();
        return dao.listar(filtro);
    }

    public List<Fornecedor> listarAtivos() {
        Authorization.exigirLogin();
        return dao.listarAtivos();
    }
}