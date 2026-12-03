package virtuallibrary;

public class Book {
    private String title;
    private String author;
    private String catalogId;
    private boolean checkedOut;

    public Book(String title, String author, String catalogId) {
        this.title = title;
        this.author = author;
        this.catalogId = catalogId;
        this.checkedOut = false;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getCatalogId() {
        return catalogId;
    }

    public void setCatalogId(String catalogId) {
        this.catalogId = catalogId;
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public void setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
    }

    @Override
    public String toString() {
        return title + " by " + author + " [" + catalogId + "] - " + (checkedOut ? "Checked Out" : "Available");
    }
}
