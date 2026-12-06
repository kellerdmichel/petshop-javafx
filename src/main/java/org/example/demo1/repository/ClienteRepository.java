package org.example.demo1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.demo1.model.Cliente;
import org.example.demo1.persistencia.JpaUtil;
import org.example.demo1.persistencia.PersistenciaException;

import java.util.List;

public class ClienteRepository {

    public List<Cliente> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.nome ASC", Cliente.class)
                    .getResultList();
        } catch (Exception ex) {
            throw new PersistenciaException("Erro ao consultar clientes no banco de dados.", ex);
        } finally {
            em.close();
        }
    }

    public Cliente salvar(Cliente cliente) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Cliente gerenciado = (cliente.getId() == null) ? persistNovo(em, cliente) : em.merge(cliente);
            tx.commit();
            return gerenciado;
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível salvar o cliente. A operação foi revertida.", ex);
        } finally {
            em.close();
        }
    }

    private Cliente persistNovo(EntityManager em, Cliente cliente) {
        em.persist(cliente);
        return cliente;
    }

    public void excluir(Cliente cliente) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Cliente alvo = em.find(Cliente.class, cliente.getId());
            if (alvo != null) {
                em.remove(alvo);
            }
            tx.commit();
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível excluir o cliente (verifique se há atendimentos vinculados).", ex);
        } finally {
            em.close();
        }
    }
}