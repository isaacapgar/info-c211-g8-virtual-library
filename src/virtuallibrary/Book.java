/*
- Project: Virtual Library
- Author: Drew
- Date: December 2, 2026
- Description: Stub of the Book class. Holds book details (title, author,
- catalog identifier) and checkout status for the library catalog.
 */

package virtuallibrary;

public class Book {

    private String title;
    private String author;
    private String catalogId;
    private boolean checkedOut;

    // Constructor: creates a new book with availability set to not checked out
    public Book(String title, String author, String catalogId) {
        this.title = title;
        this.author = author;
        this.catalogId = catalogId;
        this.checkedOut = false;
    }

    // Returns the title of the book
    public String getTitle() {
        return title;
    }

    // Sets the title of the book
    public void setTitle(String title) {
        this.title = title;
    }

    // Returns the author of the book
    public String getAuthor() {
        return author;
    }

    // Sets the author of the book
    public void setAuthor(String author) {
        this.author = author;
    }

    // Returns the catalog identifier of the book
    public String getCatalogId() {
        return catalogId;
    }

    // Sets the catalog identifier of the book
    public void setCatalogId(String catalogId) {
        this.catalogId = catalogId;
    }

    // Returns whether the book is currently checked out
    public boolean isCheckedOut() {
        return checkedOut;
    }

    // Sets the checkout status of the book
    public void setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
    }

    // Returns a readable summary of the book
    @Override
    public String toString() {
        return title + " by " + author + " [" + catalogId + "] - " + (checkedOut ? "Checked Out" : "Available");
    }
}
