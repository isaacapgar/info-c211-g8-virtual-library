/*
 * G8 Virtual Library
 * Isaac Apgar - connect the Swing controls to Library and Book.
 */
package virtuallibrary;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import virtuallibrary.LibraryWindow.BookRow;

public class LibraryCatalog implements LibraryWindow.CatalogActions {
    private final Library library = new Library();
    private final List<String> readers = new ArrayList<>();

    // Start each desktop session with enough books to try the loan limit.
    public static LibraryCatalog sample() {
        LibraryCatalog catalog = new LibraryCatalog();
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

    @Override
    public List<String> getAccounts() {
        return new ArrayList<>(readers);
    }

    @Override
    public void addAccount(String name) {
        String reader = required(name, "Reader name");
        for (String existing : readers) {
            if (existing.equalsIgnoreCase(reader)) {
                throw new IllegalArgumentException("That reader already exists.");
            }
        }
        readers.add(reader);
    }

    @Override
    public void addBook(String id, String title, String author) {
        String key = required(id, "Catalog ID");
        for (Book book : library.getCatalog()) {
            if (book.getCatalogId().equalsIgnoreCase(key)) {
                throw new IllegalArgumentException("That catalog ID already exists.");
            }
        }
        library.addBook(new Book(required(title, "Title"), required(author, "Author"), key));
    }

    // Build the borrower column from Library's current records on every refresh.
    @Override
    public List<BookRow> searchBooks(String query) {
        List<Book> books = query == null || query.trim().isEmpty()
                ? library.getCatalog() : library.searchBooks(query);
        Map<Book, String> borrowers = new HashMap<>();
        for (String reader : readers) {
            for (Book loan : library.getBorrowedBooks(reader)) {
                borrowers.put(loan, reader);
            }
        }
        List<BookRow> rows = new ArrayList<>();
        for (Book book : books) {
            rows.add(new BookRow(book.getCatalogId(), book.getTitle(),
                    book.getAuthor(), borrowers.get(book)));
        }
        return rows;
    }

    @Override
    public int getLoanCount(String reader) {
        requireReader(reader);
        return library.getBorrowedCount(reader);
    }

    @Override
    public int getLoanLimit() {
        return Library.MAX_BOOKS_PER_READER;
    }

    @Override
    public void checkoutBook(String id, String reader) {
        requireReader(reader);
        Book book = findBook(id);
        if (!library.canBorrowMore(reader)) {
            throw new IllegalStateException("You can borrow up to " + getLoanLimit()
                    + " books. Return one first.");
        }
        if (!library.checkoutBook(reader, book)) {
            throw new IllegalStateException("This book is already checked out.");
        }
    }

    @Override
    public void returnBook(String id, String reader) {
        requireReader(reader);
        if (!library.returnBook(reader, findBook(id))) {
            throw new IllegalStateException("Only the current borrower can return this book.");
        }
    }

    private Book findBook(String id) {
        for (Book book : library.getCatalog()) {
            if (book.getCatalogId().equals(id)) {
                return book;
            }
        }
        throw new IllegalArgumentException("Select a book in this catalog.");
    }

    private void requireReader(String reader) {
        if (!readers.contains(reader)) {
            throw new IllegalArgumentException("Select an existing reader.");
        }
    }

    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }
}
