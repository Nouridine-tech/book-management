package isi.nour.main;

import isi.nour.entities.Book;
import isi.nour.entities.Category;
import isi.nour.repositories.BookRepositorie;
import isi.nour.repositories.CategoryRepositorie;
import isi.nour.repositories.JpaUtil;

import java.util.List;
import java.util.Map;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        CategoryRepositorie categoryRepositorie = new CategoryRepositorie();
        BookRepositorie bookRepositorie = new BookRepositorie();

        // ===== 1. Création d'une catégorie (seulement si elle n'existe pas déjà) =====
        List<Category> existing = categoryRepositorie.search("Roman");
        if (existing.isEmpty()) {
            Category cat = new Category();
            cat.setName("Roman");
            cat.setState(true);
            cat.setUserCreated("Admin_Nour");
            cat.setUserUpdated("Admin_Nour");
            categoryRepositorie.save(cat);
        } else {
            System.out.println("Catégorie \"Roman\" déjà existante, pas de nouvelle création.");
        }

        // ===== 2. Lecture de toutes les catégories =====
        System.out.println("\n--- Toutes les catégories ---");
        List<Category> categories = categoryRepositorie.getAll();
        for (Category c : categories) {
            System.out.println(c);
        }

        // (on relit depuis getAll() car save() ne renvoie pas l'id généré)
        Category romanCategory = categories.isEmpty() ? null : categories.get(categories.size() - 1);

        if (romanCategory != null) {
            // ===== 3. createBook() : l'ISBN est généré automatiquement =====
            Book book = Book.builder()
                    .title("Le Petit Prince")
                    .author("Antoine de Saint-Exupéry")
                    .publicationYear(1943)
                    .countPages(96)
                    .category(romanCategory)
                    .build();
            book.setUserCreated("Admin_Nour");
            book.setUserUpdated("Admin_Nour");
            Book createdBook = bookRepositorie.createBook(book);

            // ===== 4. listAllBooks() =====
            System.out.println("\n--- listAllBooks() ---");
            for (Book b : bookRepositorie.listAllBooks()) {
                System.out.println(b);
            }

            if (createdBook != null) {
                // ===== 5. findBookById() =====
                System.out.println("\n--- findBookById(" + createdBook.getId() + ") ---");
                System.out.println(bookRepositorie.findBookById(createdBook.getId()));

                // ===== 6. findBookByIsbn() =====
                System.out.println("\n--- findBookByIsbn(\"" + createdBook.getIsbn() + "\") ---");
                System.out.println(bookRepositorie.findBookByIsbn(createdBook.getIsbn()));

                // ===== 7. updateBook() =====
                Book updatedData = Book.builder()
                        .title("Le Petit Prince (édition illustrée)")
                        .author("Antoine de Saint-Exupéry")
                        .publicationYear(1943)
                        .countPages(120)
                        .category(romanCategory)
                        .build();
                updatedData.setUserUpdated("Admin_Nour");
                System.out.println("\n--- updateBook(" + createdBook.getId() + ", ...) ---");
                System.out.println(bookRepositorie.updateBook(createdBook.getId(), updatedData));
            }

            // ===== 8. listBooksByCategory() =====
            System.out.println("\n--- listBooksByCategory(\"Roman\") ---");
            for (Book b : bookRepositorie.listBooksByCategory("Roman")) {
                System.out.println(b);
            }

            // ===== 9. searchBooksByTitle() =====
            System.out.println("\n--- searchBooksByTitle(\"prince\") ---");
            for (Book b : bookRepositorie.searchBooksByTitle("prince")) {
                System.out.println(b);
            }

            // ===== 10. searchBooksByAuthor() =====
            System.out.println("\n--- searchBooksByAuthor(\"exupéry\") ---");
            for (Book b : bookRepositorie.searchBooksByAuthor("exupéry")) {
                System.out.println(b);
            }

            // ===== 11. searchBooksAfterYear() =====
            System.out.println("\n--- searchBooksAfterYear(1900) ---");
            for (Book b : bookRepositorie.searchBooksAfterYear(1900)) {
                System.out.println(b);
            }

            // ===== 12. countBooksByCategory() =====
            System.out.println("\n--- countBooksByCategory() ---");
            Map<String, Long> countsByCategory = bookRepositorie.countBooksByCategory();
            for (Map.Entry<String, Long> entry : countsByCategory.entrySet()) {
                System.out.println(entry.getKey() + " : " + entry.getValue() + " livre(s)");
            }

            // ===== 13. countAllBooks() =====
            System.out.println("\n--- countAllBooks() ---");
            System.out.println("Total de livres : " + bookRepositorie.countAllBooks());

            // ===== 14. deleteBook() — décommente pour tester la suppression =====
            // if (createdBook != null) {
            //     bookRepositorie.deleteBook(createdBook.getId());
            // }
        }

        JpaUtil.close();
    }
}