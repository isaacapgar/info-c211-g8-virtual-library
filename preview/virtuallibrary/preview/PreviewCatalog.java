/*
 * Project: G8 Virtual Library - UI preview fixture
 * Author: Isaac Apgar
 * Date: December 2, 2026
 * Disposable in-memory data for exercising LibraryWindow while team models are
 * unfinished. This is not Keren's Library implementation or Drew's Book class.
 */

package virtuallibrary.preview;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import virtuallibrary.LibraryWindow.BookRow;
import virtuallibrary.LibraryWindow.CatalogActions;

public class PreviewCatalog implements CatalogActions {
    private static final int LOAN_LIMIT = 5;
    private final List<String> readers = new ArrayList<String>();
    private final List<BookRow> books = new ArrayList<BookRow>();

    // Creates an empty preview fixture for independent test scenarios.
    public PreviewCatalog() {
    }

    // Returns an isolated catalog with seven sample titles and two readers.
    public static PreviewCatalog sample() {
        PreviewCatalog catalog = new PreviewCatalog();
        catalog.addAccount("Demo Reader");
        catalog.addAccount("Second Reader");
        catalog.addBook("B001", "Pride and Prejudice", "Jane Austen");
        catalog.addBook("B002", "The Time Machine", "H. G. Wells");
        catalog.addBook("B003", "Frankenstein", "Mary Shelley");
        catalog.addBook("B004", "The Adventures of Sherlock Holmes", "Arthur Conan Doyle");
        catalog.addBook("B005", "Little Women", "Louisa May Alcott");
        catalog.addBook("B006", "The Wonderful Wizard of Oz", "L. Frank Baum");
        catalog.addBook("B007", "A Christmas Carol", "Charles Dickens");
        return catalog;
    }

    // Returns a copy so the UI cannot change fixture accounts accidentally.
    @Override
    public List<String> getAccounts() {
        return new ArrayList<String>(readers);
    }

    // Returns immutable row snapshots matching title, author, or catalog ID.
    @Override
    public List<BookRow> searchBooks(String query) {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<BookRow> matches = new ArrayList<BookRow>();
        for (BookRow book : books) {
            if (book.id.toLowerCase(Locale.ROOT).contains(needle)
                    || book.title.toLowerCase(Locale.ROOT).contains(needle)
                    || book.author.toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(book);
            }
        }
        return matches;
    }

    // Counts checked-out preview books for a known reader.
    @Override
    public int getLoanCount(String reader) {
        requireReader(reader);
        int count = 0;
        for (BookRow book : books) {
            if (book.borrower.equals(reader)) {
                count++;
            }
        }
        return count;
    }

    // Supplies the preview's five-book limit to the view.
    @Override
    public int getLoanLimit() {
        return LOAN_LIMIT;
    }

    // Adds a reader and rejects duplicate names without regard to case.
    @Override
    public void addAccount(String name) {
        String clean = required(name, "Reader name");
        for (String reader : readers) {
            if (reader.equalsIgnoreCase(clean)) {
                throw new IllegalArgumentException("That reader already exists.");
            }
        }
        readers.add(clean);
    }

    // Adds an available preview book with a unique case-insensitive ID.
    @Override
    public void addBook(String id, String title, String author) {
        String clean = required(id, "Catalog ID");
        for (BookRow book : books) {
            if (book.id.equalsIgnoreCase(clean)) {
                throw new IllegalArgumentException("That catalog ID already exists.");
            }
        }
        books.add(new BookRow(clean, required(title, "Title"), required(author, "Author"), ""));
    }

    // Simulates model validation for an available book and an eligible reader.
    @Override
    public void checkoutBook(String id, String reader) {
        requireReader(reader);
        int index = findBook(id);
        BookRow book = books.get(index);
        if (!book.borrower.isEmpty()) {
            throw new IllegalStateException("This book is already checked out.");
        }
        if (getLoanCount(reader) >= LOAN_LIMIT) {
            throw new IllegalStateException("Return a book before borrowing more than five.");
        }
        books.set(index, new BookRow(book.id, book.title, book.author, reader));
    }

    // Simulates returning a book, rejecting a different reader's loan.
    @Override
    public void returnBook(String id, String reader) {
        requireReader(reader);
        int index = findBook(id);
        BookRow book = books.get(index);
        if (!reader.equals(book.borrower)) {
            throw new IllegalStateException("Only the current borrower can return this book.");
        }
        books.set(index, new BookRow(book.id, book.title, book.author, ""));
    }

    // Looks up a stable catalog ID in the fixture.
    private int findBook(String id) {
        for (int index = 0; index < books.size(); index++) {
            if (books.get(index).id.equals(id)) {
                return index;
            }
        }
        throw new IllegalArgumentException("The selected book no longer exists.");
    }

    // Rejects missing or unknown reader selections.
    private void requireReader(String reader) {
        if (!readers.contains(reader)) {
            throw new IllegalArgumentException("Select an existing reader first.");
        }
    }

    // Validates fixture text independently of the UI's required-field checks.
    private String required(String text, String label) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return text.trim();
    }
}
