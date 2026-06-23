package isi.nour.repositories;

import isi.nour.entities.Book;
import isi.nour.entities.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class BookRepositorie {

    // ===================== CREATE =====================

    // Crée un nouveau livre, en générant automatiquement son ISBN
    public Book createBook(Book book) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // Génération automatique de l'ISBN-13
            book.setIsbn(generateIsbn());

            // Si la catégorie vient du Main avec juste un id, on la rattache
            // à l'EntityManager courant pour que la relation soit correcte
            if (book.getCategory() != null) {
                book.setCategory(em.find(Category.class, book.getCategory().getId()));
            }

            em.persist(book);
            tx.commit();
            System.out.println("Livre créé avec succès ! ISBN généré : " + book.getIsbn());
            return book;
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

    // ===================== READ =====================

    // Liste tous les livres, triés par titre
    public List<Book> listAllBooks() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT b FROM Book b ORDER BY b.title ASC", Book.class)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Récupère un livre par son id, lève une exception si introuvable
    public Book findBookById(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Book book = em.find(Book.class, id);
            if (book == null) {
                throw new EntityNotFoundException("Book not found with id: " + id);
            }
            return book;
        } finally {
            em.close();
        }
    }

    // Récupère un livre par son ISBN (champ unique)
    public Book findBookByIsbn(String isbn) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT b FROM Book b WHERE b.isbn = :isbn", Book.class)
                    .setParameter("isbn", isbn)
                    .getSingleResult();
        } catch (NoResultException e) {
            throw new EntityNotFoundException("Book not found with isbn: " + isbn);
        } finally {
            em.close();
        }
    }

    // ===================== UPDATE =====================

    // Met à jour un livre existant (l'ISBN n'est pas modifié, il reste celui généré à la création)
    public Book updateBook(int id, Book newBook) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Book book = em.find(Book.class, id); // find() DANS la transaction
            if (book == null) {
                throw new EntityNotFoundException("Book not found with id: " + id);
            }
            book.setTitle(newBook.getTitle());
            book.setAuthor(newBook.getAuthor());
            book.setPublicationYear(newBook.getPublicationYear());
            book.setCountPages(newBook.getCountPages());
            if (newBook.getCategory() != null) {
                book.setCategory(em.find(Category.class, newBook.getCategory().getId()));
            }
            book.setUserUpdated(newBook.getUserUpdated());
            // dirty checking : pas besoin de merge() ici, l'entité est déjà managée
            tx.commit();
            System.out.println("Livre mis à jour avec succès !");
            return book;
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

    // ===================== DELETE =====================

    // Supprime un livre par son id
    public void deleteBook(int id) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            Book book = em.find(Book.class, id);
            if (book == null) {
                throw new EntityNotFoundException("Book not found with id: " + id);
            }
            em.remove(book);
            tx.commit();
            System.out.println("Livre supprimé avec succès !");
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    // ===================== RECHERCHES =====================

    // Liste tous les livres d'une catégorie donnée, par son nom
    public List<Book> listBooksByCategory(String categoryName) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery(
                            "SELECT b FROM Book b WHERE LOWER(b.category.name) = LOWER(:catName) ORDER BY b.title",
                            Book.class)
                    .setParameter("catName", categoryName)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Recherche des livres par mot-clé dans le titre (insensible à la casse)
    public List<Book> searchBooksByTitle(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT b FROM Book b WHERE LOWER(b.title) LIKE :kw ORDER BY b.title", Book.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Recherche des livres par mot-clé dans le nom de l'auteur (insensible à la casse)
    public List<Book> searchBooksByAuthor(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery("SELECT b FROM Book b WHERE LOWER(b.author) LIKE :kw ORDER BY b.author", Book.class)
                    .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // Liste les livres publiés strictement après une année donnée
    public List<Book> searchBooksAfterYear(int year) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em
                    .createQuery(
                            "SELECT b FROM Book b WHERE b.publicationYear > :year ORDER BY b.publicationYear ASC",
                            Book.class)
                    .setParameter("year", year)
                    .getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        } finally {
            em.close();
        }
    }

    // ===================== STATISTIQUES =====================

    // Compte le nombre de livres, groupés par nom de catégorie
    public Map<String, Long> countBooksByCategory() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Object[]> results = em
                    .createQuery(
                            "SELECT b.category.name, COUNT(b) FROM Book b GROUP BY b.category.name ORDER BY b.category.name",
                            Object[].class)
                    .getResultList();

            Map<String, Long> counts = new HashMap<>();
            for (Object[] row : results) {
                counts.put((String) row[0], (Long) row[1]);
            }
            return counts;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyMap();
        } finally {
            em.close();
        }
    }

    // Compte le nombre total de livres
    public long countAllBooks() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(b.id) FROM Book b", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }

    // ===================== GÉNÉRATION ISBN =====================

    private String generateIsbn() {
        // Préfixe ISBN-13 : 978 ou 979
        String[] prefixes = {"978", "979"};
        Random random = new Random();
        String prefix = prefixes[random.nextInt(2)];        // 978 ou 979
        String group = String.valueOf(random.nextInt(2));    // 0 ou 1 (groupe langue)
        String publisher = String.format("%04d", random.nextInt(10000));   // éditeur 4 chiffres
        String title    = String.format("%04d", random.nextInt(10000));    // titre   4 chiffres

        // Calcul du chiffre de contrôle (checksum ISBN-13)
        String base = prefix + group + publisher + title;   // 12 chiffres
        int checkDigit = computeIsbn13CheckDigit(base);

        // Format lisible : 978-X-XXXX-XXXX-X
        return String.format("%s-%s-%s-%s-%d",
                prefix, group, publisher, title, checkDigit);
    }

    private int computeIsbn13CheckDigit(String base12) {
        int sum = 0;
        for (int i = 0; i < 12; i++) {
            int digit = Character.getNumericValue(base12.charAt(i));
            sum += (i % 2 == 0) ? digit : digit * 3;   // alternance poids 1 et 3
        }
        int remainder = sum % 10;
        return remainder == 0 ? 0 : 10 - remainder;
    }
}