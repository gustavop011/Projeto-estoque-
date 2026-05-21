
package service;

import dao.MovimentacaoEstoqueDAO;
import dao.ProdutoDAO;
import daoImpl.MovimentacaoEstoqueDAOImpl;
import daoImpl.ProdutoDAOImpl;
import exception.AppExeption;
import model.MovimentacaoEstoque;
import model.Produto;
import model.TipoMovimentacao;
import security.Authorization;
import security.Sessao;
import util.ConnectionFactory;
import util.ValidationUtil;

import java.sql.Connection;
import java.util.List;

public class EstoqueService {
    private final ProdutoDAO produtoDAO = new ProdutoDAOImpl();
    private final MovimentacaoEstoqueDAO movimentacaoDAO = new MovimentacaoEstoqueDAOImpl();

    public void entrada(Long produtoId, int quantidade, String observacao) {
        movimentar(produtoId, quantidade, TipoMovimentacao.ENTRADA, observacao);
    }

    public void saida(Long produtoId, int quantidade, String observacao) {
        movimentar(produtoId, quantidade, TipoMovimentacao.SAIDA, observacao);
    }

    public void ajuste(Long produtoId, int novoEstoque, String observacao) {
        Authorization.exigirLogin();
        ValidationUtil.positiveOrZero(novoEstoque, "novo estoque");

        Produto produto = produtoDAO.buscarPorId(produtoId)
                .orElseThrow(() -> new AppExeption("Produto não encontrado."));

        int anterior = produto.getEstoqueAtual();

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            try {
                produtoDAO.atualizarEstoque(conn, produtoId, novoEstoque);

                MovimentacaoEstoque m = montarMovimentacao(produto, TipoMovimentacao.AJUSTE,
                        Math.abs(novoEstoque - anterior), anterior, novoEstoque, observacao);

                movimentacaoDAO.registrar(conn, m);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new AppExeption("Erro ao ajustar estoque: " + e.getMessage(), e);
        }
    }

    private void movimentar(Long produtoId, int quantidade, TipoMovimentacao tipo, String observacao) {
        Authorization.exigirLogin();
        ValidationUtil.positive(quantidade, "quantidade");

        Produto produto = produtoDAO.buscarPorId(produtoId)
                .orElseThrow(() -> new AppExeption("Produto não encontrado."));

        if (!produto.isAtivo()) throw new AppExeption("Produto inativo não pode ser movimentado.");

        int anterior = produto.getEstoqueAtual();
        int novoEstoque = tipo == TipoMovimentacao.ENTRADA ? anterior + quantidade : anterior - quantidade;

        if (novoEstoque < 0) throw new AppExeption("Estoque insuficiente. Atual: " + anterior);

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);

            try {
                produtoDAO.atualizarEstoque(conn, produtoId, novoEstoque);
                movimentacaoDAO.registrar(conn, montarMovimentacao(produto, tipo, quantidade, anterior, novoEstoque, observacao));
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            throw new AppExeption("Erro na movimentação de estoque: " + e.getMessage(), e);
        }
    }

    private MovimentacaoEstoque montarMovimentacao(Produto produto, TipoMovimentacao tipo,
                                                   int quantidade, int anterior, int atual, String observacao) {
        MovimentacaoEstoque m = new MovimentacaoEstoque();
        m.setProduto(produto);
        m.setUsuario(Sessao.usuario());
        m.setTipo(tipo);
        m.setQuantidade(quantidade);
        m.setEstoqueAnterior(anterior);
        m.setEstoqueAtual(atual);
        m.setObservacao(observacao);
        return m;
    }

    public List<MovimentacaoEstoque> ultimasMovimentacoes(int limite) {
        Authorization.exigirLogin();
        return movimentacaoDAO.listarUltimas(limite);
    }
}
