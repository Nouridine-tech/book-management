package isi.nour.repositories;

import isi.nour.entities.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityTransaction;

import java.util.Collections;
import java.util.List;

public class CategoryRepositorie {

    // La méthode de création reçoit l'objet Category construit dans le Main
    public void save(Category category) {
        // L'EntityManager est ouvert localement au moment du clic/appel
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();       // Début de la transaction SQL
            em.persist(category); // Commande d'insertion
            tx.commit();      // Validation dans PostgreSQL
            System.out.println("Catégorie enregistrée en BDD avec succès !");
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback(); // Annulation complète en cas de plantage
            }
            e.printStackTrace();
        } finally {
            em.close();       // Libération obligatoire de la connexion
        }
    }

    // Récupère toutes les catégories, triées par nom
    public List<Category> getAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createNamedQuery("Category.findAll", Category.class).getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Récupère une catégorie par son id, lève une exception si introuvable
    public Category getById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new EntityNotFoundException("Category not found with id: " + id);
            }
            return category;
        } finally {
            em.close();
        }
    }

    // Met à jour une catégorie existante avec les nouvelles valeurs
    public Category update(int id, Category newCategory) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category cat = em.find(Category.class, id); // find() DANS la transaction
            if (cat == null) {
                throw new EntityNotFoundException("Category not found with id: " + id);
            }
            cat.setName(newCategory.getName());
            cat.setState(newCategory.isState());
            cat.setUserUpdated(newCategory.getUserUpdated());
            // pas besoin d'appeler merge() ici : l'entité est déjà "managed"
            // par l'EntityManager, Hibernate détecte les changements tout seul (dirty checking)
            tx.commit();
            System.out.println("Catégorie mise à jour avec succès !");
            return cat;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
            return null;
        } finally {
            em.close();
        }
    }

    // Supprime une catégorie par son id
    public void delete(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Category cat = em.find(Category.class, id);
            if (cat == null) {
                throw new EntityNotFoundException("Category not found with id: " + id);
            }
            em.remove(cat);
            tx.commit();
            System.out.println("Catégorie supprimée avec succès !");
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // Recherche des catégories par mot-clé sur le nom (insensible à la casse)
    public List<Category> search(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT c FROM Category c WHERE LOWER(c.name) LIKE :kw ORDER BY c.name", Category.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Compte le nombre total de catégories
    public long countCategories() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c.id) FROM Category c", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    // Récupère uniquement les catégories actives (state = true)
    public List<Category> searchActiveCategories() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT c FROM Category c WHERE c.state = true ORDER BY c.name", Category.class)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }
}