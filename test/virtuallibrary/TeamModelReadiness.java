/*
 * Project: G8 Virtual Library
 * Author: Isaac Apgar
 * Date: December 9, 2026
 * Integration readiness checks against Drew's and Keren's actual classes.
 */

package virtuallibrary;

public final class TeamModelReadiness {
    private static int failures;

    // Exercises the real model and exits unsuccessfully when any contract is unfinished.
    public static void main(String[] args) {
        Book book = new Book("The Hobbit", "J. R. R. Tolkien", "B001");
        check("Book constructor/getters", "The Hobbit".equals(book.getTitle())
                && "J. R. R. Tolkien".equals(book.getAuthor())
                && "B001".equals(book.getCatalogId()) && !book.isCheckedOut());

        Library library = new Library();
        library.addBook(book);
        check("Library.addBook stores the actual book", library.getCatalog().contains(book));
        check("Library.searchBooks finds a title", library.searchBooks("Hobbit").contains(book));
        check("Library.searchBooks finds an author", library.searchBooks("Tolkien").contains(book));
        check("Library.searchBooks empty query shows all", library.searchBooks("").contains(book));
        boolean borrowed = library.checkoutBook(book);
        check("Library.checkoutBook changes availability", borrowed && book.isCheckedOut());
        boolean returned = library.returnBook(book);
        check("Library.returnBook restores availability", returned && !book.isCheckedOut());
        if (failures > 0) {
            System.err.println(failures + " team model checks remain unfinished.");
            System.exit(1);
        }
        System.out.println("Basic team model checks passed; reader/loan integration still required.");
    }

    // Prints one named contract outcome and records failures for the process exit code.
    private static void check(String name, boolean passed) {
        System.out.println((passed ? "PASS: " : "PENDING: ") + name);
        if (!passed) {
            failures++;
        }
    }
}
