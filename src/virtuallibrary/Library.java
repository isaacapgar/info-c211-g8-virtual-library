/*
 * Project: G8 Virtual Library
 * Author: Keren Binderman
 * Date: December 13, 2026
 * Description: The Library class. It holds the catalog of books and provides
 * search, checkout, and return operations. It also tracks each reader's
 * borrowed books (keyed by reader ID) and enforces a five-book limit.
 */

package virtuallibrary;

import java.util.ArrayList;
import java.util.HashMap;

public class Library {

    // Maximum number of books a single reader may have checked out at once
    public static final int MAX_BOOKS_PER_READER = 5;

    private String name;
    private String address;
    private ArrayList<Book> catalog;

    // Tracks the books each reader currently has, keyed by reader ID
    private HashMap<String, ArrayList<Book>> borrowedBooks;

    // Default constructor: creates an empty library with a default name and address
    public Library() {
        this.name = "Virtual Library";
        this.address = "";
        this.catalog = new ArrayList<Book>();
        this.borrowedBooks = new HashMap<String, ArrayList<Book>>();
    }

    // Constructor: creates an empty library with the given name and address
    public Library(String name, String address) {
        this.name = name;
        this.address = address;
        this.catalog = new ArrayList<Book>();
        this.borrowedBooks = new HashMap<String, ArrayList<Book>>();
    }

    // Returns the name of the library
    public String getName() {
        return name;
    }

    // Sets the name of the library
    public void setName(String name) {
        this.name = name;
    }

    // Returns the address of the library
    public String getAddress() {
        return address;
    }

    // Sets the address of the library
    public void setAddress(String address) {
        this.address = address;
    }

    // Returns the list of books in the catalog
    public ArrayList<Book> getCatalog() {
        return catalog;
    }

    // Replaces the catalog with the given list of books and clears old loan records
    public void setCatalog(ArrayList<Book> catalog) {
        this.catalog = catalog;
        this.borrowedBooks.clear();
    }

    // Adds a book to the catalog; ignores null books and duplicate catalog IDs
    public void addBook(Book book) {
        if (book == null) {
            return;
        }
        for (Book existing : catalog) {
            if (existing.getCatalogId().equals(book.getCatalogId())) {
                return;
            }
        }
        catalog.add(book);
    }

    // Searches the catalog for books whose title, author, or catalog ID
    // contains the query (case-insensitive)
    public ArrayList<Book> searchBooks(String query) {
        ArrayList<Book> results = new ArrayList<Book>();
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        String q = query.trim().toLowerCase();
        for (Book book : catalog) {
            if (book.getTitle().toLowerCase().contains(q)
                    || book.getAuthor().toLowerCase().contains(q)
                    || book.getCatalogId().toLowerCase().contains(q)) {
                results.add(book);
            }
        }
        return results;
    }

    // Checks out the given book to the reader. Returns false if the reader ID
    // is invalid, the book is not in the catalog, the book is already checked
    // out, or the reader already has five books.
    public boolean checkoutBook(String readerId, Book book) {
        if (readerId == null || readerId.trim().isEmpty() || book == null) {
            return false;
        }
        if (!catalog.contains(book) || book.isCheckedOut()) {
            return false;
        }
        if (getBorrowedCount(readerId) >= MAX_BOOKS_PER_READER) {
            return false;
        }

        ArrayList<Book> readerBooks = borrowedBooks.get(readerId);
        if (readerBooks == null) {
            readerBooks = new ArrayList<Book>();
            borrowedBooks.put(readerId, readerBooks);
        }
        readerBooks.add(book);
        book.setCheckedOut(true);
        return true;
    }

    // Returns the given book to the library. Returns false if this reader
    // does not currently have the book checked out.
    public boolean returnBook(String readerId, Book book) {
        if (readerId == null || book == null) {
            return false;
        }
        ArrayList<Book> readerBooks = borrowedBooks.get(readerId);
        if (readerBooks == null || !readerBooks.remove(book)) {
            return false;
        }
        book.setCheckedOut(false);
        if (readerBooks.isEmpty()) {
            borrowedBooks.remove(readerId);
        }
        return true;
    }

    // Returns a copy of the list of books the reader currently has checked out
    public ArrayList<Book> getBorrowedBooks(String readerId) {
        ArrayList<Book> readerBooks = borrowedBooks.get(readerId);
        if (readerBooks == null) {
            return new ArrayList<Book>();
        }
        return new ArrayList<Book>(readerBooks);
    }

    // Returns how many books the reader currently has checked out
    public int getBorrowedCount(String readerId) {
        ArrayList<Book> readerBooks = borrowedBooks.get(readerId);
        return (readerBooks == null) ? 0 : readerBooks.size();
    }

    // Returns true if the reader is still under the five-book limit
    public boolean canBorrowMore(String readerId) {
        return getBorrowedCount(readerId) < MAX_BOOKS_PER_READER;
    }
}
