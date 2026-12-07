package org.example.demo1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.demo1.model.Atendimento;
import org.example.demo1.model.Pet;
import org.example.demo1.model.Servico;
import org.example.demo1.persistencia.JpaUtil;
import org.example.demo1.persistencia.PersistenciaException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class AtendimentoRepository {

    public List<Atendimento> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT DISTINCT a FROM Atendimento a " +
                            "JOIN FETCH a.pet p " +
                            "JOIN FETCH p.tutor " +
                            "LEFT JOIN FETCH a.servicos " +
                            "ORDER BY a.dataAtendimento DESC, a.id DESC",
                    Atendimento.class
            ).getResultList();
        } catch (Exception ex) {
            throw new PersistenciaException("Erro ao carregar atendimentos do banco de dados.", ex);
        } finally {
            em.close();
        }
    }

    public Atendimento salvarComRelacionamentos(Atendimento atendimento) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Pet petGerenciado = em.find(Pet.class, atendimento.getPet().getId());
            if (petGerenciado == null) {
                throw new PersistenciaException("O pet selecionado não existe mais no banco.");
            }
            atendimento.setPet(petGerenciado);

            // Evita duplicar o mesmo serviço caso seja passado mais de uma vez
            Set<Long> idsServicos = new LinkedHashSet<>();
            for (Servico s : atendimento.getServicos()) {
                if (s != null && s.getId() != null) {
                    idsServicos.add(s.getId());
                }
            }

            List<Servico> servicosGerenciados = new ArrayList<>();
            for (Long idServico : idsServicos) {
                Servico servicoGerenciado = em.find(Servico.class, idServico);
                if (servicoGerenciado != null) {
                    servicosGerenciados.add(servicoGerenciado);
                }
            }

            if (servicosGerenciados.isEmpty()) {
                throw new PersistenciaException("Selecione ao menos um serviço válido para o atendimento.");
            }

            atendimento.setServicos(servicosGerenciados);
            atendimento.recalcularTotal();

            Atendimento resultado = (atendimento.getId() == null)
                    ? persistNovo(em, atendimento)
                    : em.merge(atendimento);

            tx.commit();
            return resultado;
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Falha ao registrar atendimento com serviços. Transação revertida.", ex);
        } finally {
            em.close();
        }
    }

    private Atendimento persistNovo(EntityManager em, Atendimento atendimento) {
        em.persist(atendimento);
        return atendimento;
    }

    public void excluir(Atendimento atendimento) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Atendimento alvo = em.find(Atendimento.class, atendimento.getId());
            if (alvo != null) {
                alvo.getServicos().clear();
                em.remove(alvo);
            }
            tx.commit();
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível excluir o atendimento.", ex);
        } finally {
            em.close();
        }
    }
}