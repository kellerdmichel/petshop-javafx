package org.example.demo1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.demo1.model.Servico;
import org.example.demo1.persistencia.JpaUtil;
import org.example.demo1.persistencia.PersistenciaException;

import java.math.BigDecimal;
import java.util.List;

public class ServicoRepository {

    public List<Servico> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT s FROM Servico s ORDER BY s.nome ASC", Servico.class)
                    .getResultList();
        } catch (Exception ex) {
            throw new PersistenciaException("Erro ao consultar serviços do pet shop.", ex);
        } finally {
            em.close();
        }
    }

    public void garantirServicosPadrao() {
        if (!listarTodos().isEmpty()) {
            return;
        }
        salvar(new Servico("Banho", new BigDecimal("55.00"), "Banho completo com shampoo neutro e secagem"));
        salvar(new Servico("Tosa Higiênica", new BigDecimal("40.00"), "Aparação de patas, barriga e região íntima"));
        salvar(new Servico("Tosa Completa", new BigDecimal("75.00"), "Tosa estilizada conforme raça e pelagem"));
        salvar(new Servico("Consulta Veterinária", new BigDecimal("120.00"), "Avaliação clínica geral do pet"));
    }

    public Servico salvar(Servico servico) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Servico gerenciado = (servico.getId() == null) ? persistNovo(em, servico) : em.merge(servico);
            tx.commit();
            return gerenciado;
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Erro ao salvar serviço.", ex);
        } finally {
            em.close();
        }
    }

    private Servico persistNovo(EntityManager em, Servico servico) {
        em.persist(servico);
        return servico;
    }

    public void excluir(Servico servico) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Servico alvo = em.find(Servico.class, servico.getId());
            if (alvo != null) {
                em.remove(alvo);
            }
            tx.commit();
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível excluir o serviço (pode estar vinculado a um atendimento).", ex);
        } finally {
            em.close();
        }
    }
}