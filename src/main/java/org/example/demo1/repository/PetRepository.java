package org.example.demo1.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.example.demo1.model.Cliente;
import org.example.demo1.model.Pet;
import org.example.demo1.persistencia.JpaUtil;
import org.example.demo1.persistencia.PersistenciaException;

import java.util.List;

public class PetRepository {

    public List<Pet> listarTodos() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Pet p JOIN FETCH p.tutor ORDER BY p.nome ASC", Pet.class)
                    .getResultList();
        } catch (Exception ex) {
            throw new PersistenciaException("Erro ao consultar pets no banco de dados.", ex);
        } finally {
            em.close();
        }
    }

    public Pet salvar(Pet pet) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            if (pet.getTutor() != null && pet.getTutor().getId() != null) {
                Cliente tutorGerenciado = em.find(Cliente.class, pet.getTutor().getId());
                pet.setTutor(tutorGerenciado);
            }
            Pet gerenciado = (pet.getId() == null) ? persistNovo(em, pet) : em.merge(pet);
            tx.commit();
            return gerenciado;
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível salvar o pet. A transação foi desfeita.", ex);
        } finally {
            em.close();
        }
    }

    private Pet persistNovo(EntityManager em, Pet pet) {
        em.persist(pet);
        return pet;
    }

    public void excluir(Pet pet) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Pet alvo = em.find(Pet.class, pet.getId());
            if (alvo != null) {
                em.remove(alvo);
            }
            tx.commit();
        } catch (Exception ex) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw new PersistenciaException("Não foi possível excluir o pet (pode haver atendimentos registrados para ele).", ex);
        } finally {
            em.close();
        }
    }
}
