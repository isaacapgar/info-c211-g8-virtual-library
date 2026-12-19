/*
 * Project: G8 Virtual Library - interface tests
 * Author: Isaac Apgar
 * Date: December 2, 2026
 * Swing interaction tests using the team's in-memory catalog.
 */

package virtuallibrary;

import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import virtuallibrary.LibraryWindow.BookRow;

public final class LibraryWindowTest {
    private static int checks;

    // Runs all UI scenarios on Swing's event thread, with no desktop required.
    public static void main(String[] args) throws Exception {
        boolean rejected = false;
        try {
            new LibraryWindow(new LibraryCatalog());
        } catch (IllegalStateException expected) {
            rejected = true;
        }
        check(rejected, "Reject construction outside the event thread");
        SwingUtilities.invokeAndWait(() -> {
            basicInteractions();
            loanLimit();
            emptyCatalog();
            rejectedLoans();
            refreshFailures();
        });
        System.out.println("PASS: " + checks + " UI checks (headless Swing, Java 8 compatible).");
    }

    // Exercises sorting, filtering, account changes, forms, and borrowing.
    private static void basicInteractions() {
        LibraryCatalog model = LibraryCatalog.sample();
        LibraryWindow ui = new LibraryWindow(model);
        JTable table = table(ui);
        check(table.getRowCount() == 7, "Initial catalog has seven rows");
        check(!table.isCellEditable(0, 0), "Catalog is read-only");
        check(!button(ui, "borrow").isEnabled(), "No checkout without selection");
        check(!button(ui, "return").isEnabled(), "No return without selection");
        check(label(ui, "loanCount").contains("0 / 5"), "Initial loan count");
        ui.setSearchQuery("  sHeLlEy  ");
        text(ui, "query").postActionEvent();
        check(table.getRowCount() == 1, "Enter searches author case-insensitively");
        check("B003".equals(table.getValueAt(0, 0)), "Correct author match");
        click(ui, "showAll");
        check(ui.getSearchQuery().isEmpty() && table.getRowCount() == 7, "Show all clears query");
        table.getRowSorter().toggleSortOrder(1);
        check("B007".equals(table.getValueAt(0, 0)), "Title sorting changes first row");
        table.setRowSelectionInterval(0, 0);
        check("B007".equals(ui.getSelectedBookId()), "Selection maps view row to model ID");
        click(ui, "borrow");
        check("Demo Reader".equals(model.searchBooks("B007").get(0).borrower), "Sorted row checkout targets correct book");
        check(model.searchBooks("B001").get(0).borrower.isEmpty(), "Original first row stays available");
        check("B007".equals(ui.getSelectedBookId()), "Refresh preserves selected ID");
        check(label(ui, "loanCount").contains("1 / 5"), "Loan count updates");
        check(!button(ui, "borrow").isEnabled() && button(ui, "return").isEnabled(), "Borrowed row only permits return");
        reader(ui).setSelectedItem("Second Reader");
        check(!button(ui, "return").isEnabled(), "Wrong reader cannot return selected loan");
        check(!button(ui, "borrow").isEnabled(), "Wrong reader cannot re-borrow unavailable copy");
        reader(ui).setSelectedItem("Demo Reader");
        click(ui, "return");
        check(model.getLoanCount("Demo Reader") == 0, "Return releases the loan");
        check(button(ui, "borrow").isEnabled(), "Returned row is borrowable");
        ui.setSearchQuery("no matching title");
        click(ui, "search");
        check(table.getRowCount() == 0 && ui.getSelectedBookId() == null, "Empty result clears selection");
        check(label(ui, "status").contains("No matching"), "Empty search gives guidance");
        check(!button(ui, "borrow").isEnabled(), "No checkout on empty results");
        text(ui, "newReader").setText("   ");
        click(ui, "createAccount");
        check(label(ui, "status").contains("required"), "Blank reader rejected");
        text(ui, "newReader").setText("  Alice  ");
        text(ui, "newReader").postActionEvent();
        check("Alice".equals(reader(ui).getSelectedItem()), "New reader selected after trim");
        check(text(ui, "newReader").getText().isEmpty(), "Successful reader form clears");
        text(ui, "newReader").setText("alice");
        click(ui, "createAccount");
        check(label(ui, "status").contains("already exists"), "Duplicate reader error displayed");
        check("alice".equals(text(ui, "newReader").getText()), "Rejected reader input retained");
        fillBook(ui, "B100", "  New Book  ", " ");
        click(ui, "addBook");
        check(label(ui, "status").contains("Author is required"), "Blank book author rejected");
        check("B100".equals(text(ui, "bookId").getText()), "Invalid book input retained");
        text(ui, "bookAuthor").setText("  New Author  ");
        text(ui, "bookAuthor").postActionEvent();
        check(table.getRowCount() == 8 && ui.getSearchQuery().isEmpty(), "Add book clears filter and updates rows");
        check("B100".equals(ui.getSelectedBookId()), "New book selected by ID");
        check("New Book".equals(model.searchBooks("B100").get(0).title), "Book fields trimmed");
        check(text(ui, "bookId").getText().isEmpty(), "Successful book form clears");
        fillBook(ui, "b100", "Duplicate", "Other Author");
        click(ui, "addBook");
        check(label(ui, "status").contains("already exists"), "Duplicate catalog ID error displayed");
        check("Duplicate".equals(text(ui, "bookTitle").getText()), "Rejected duplicate form retained");
        check(table.getRowCount() == 8, "Duplicate rejection does not add a row");
        ui.setSelectedBookId("not-present");
        check(ui.getSelectedBookId() == null, "Missing selection ID clears selection");
        ui.setSearchQuery(null);
        check(ui.getSearchQuery().isEmpty(), "Null query becomes empty field");
    }

    // Verifies model limit errors leave the UI and catalog consistent.
    private static void loanLimit() {
        LibraryCatalog model = LibraryCatalog.sample();
        LibraryWindow ui = new LibraryWindow(model);
        for (int number = 1; number <= 5; number++) {
            ui.setSelectedBookId("B00" + number);
            click(ui, "borrow");
        }
        check(label(ui, "loanCount").contains("5 / 5"), "Five loans shown");
        ui.setSelectedBookId("B006");
        click(ui, "borrow");
        check(label(ui, "status").contains("Return one first"), "Sixth-loan rejection shown");
        check(model.searchBooks("B006").get(0).borrower.isEmpty(), "Rejected sixth book remains available");
        check(model.getLoanCount("Demo Reader") == 5, "Rejected loan does not increment count");
        ui.setSelectedBookId("B001");
        click(ui, "return");
        ui.setSelectedBookId("B006");
        click(ui, "borrow");
        check("Demo Reader".equals(model.searchBooks("B006").get(0).borrower), "Returning frees one loan slot");
    }

    // Verifies first-use behavior with no seeded readers or books.
    private static void emptyCatalog() {
        LibraryCatalog model = new LibraryCatalog();
        LibraryWindow ui = new LibraryWindow(model);
        check(table(ui).getRowCount() == 0, "Empty catalog initializes");
        check(label(ui, "loanCount").contains("Create a reader"), "Empty reader guidance");
        fillBook(ui, "FIRST", "First Book", "Author");
        click(ui, "addBook");
        check(!button(ui, "borrow").isEnabled(), "A book alone is not enough to borrow");
        text(ui, "newReader").setText("First Reader");
        click(ui, "createAccount");
        check(button(ui, "borrow").isEnabled(), "Creating first reader enables selected book");
        click(ui, "borrow");
        check(model.getLoanCount("First Reader") == 1, "First-use checkout works");
    }

    // Check the model even when the UI would disable a button.
    private static void rejectedLoans() {
        LibraryCatalog model = LibraryCatalog.sample();
        model.checkoutBook("B001", "Demo Reader");
        expectRejection(() -> model.checkoutBook("B001", "Second Reader"));
        expectRejection(() -> model.returnBook("B001", "Second Reader"));
        expectRejection(() -> model.checkoutBook("B002", "Unknown"));
        expectRejection(() -> model.checkoutBook("UNKNOWN", "Demo Reader"));
        check(model.getLoanCount("Demo Reader") == 1, "Original loan remains active");
        check(model.getLoanCount("Second Reader") == 0, "Rejected borrower has no loans");
        model.returnBook("B001", "Demo Reader");
        model.checkoutBook("B001", "Second Reader");
        check("Second Reader".equals(model.searchBooks("b001").get(0).borrower),
                "Another account can borrow a returned book");
        check(LibraryCatalog.sample().getLoanCount("Demo Reader") == 0, "Fresh session");
    }

    private static void expectRejection(Runnable operation) {
        try {
            operation.run();
            throw new AssertionError("Invalid loan operation succeeded");
        } catch (IllegalArgumentException | IllegalStateException expected) {
            checks++;
        }
    }

    // Exercises read failures and a saved change followed by a failed refresh.
    private static void refreshFailures() {
        FailingCatalog model = new FailingCatalog();
        model.addAccount("Reader");
        model.addBook("A", "Alpha", "Author");
        LibraryWindow ui = new LibraryWindow(model);
        ui.setSelectedBookId("A");
        model.failSearch = true;
        check(!ui.refreshCatalog(), "Refresh failure reported to caller");
        check(table(ui).getRowCount() == 0, "Failed refresh clears stale actionable rows");
        check(!button(ui, "borrow").isEnabled(), "Failed refresh disables loan actions");
        check(label(ui, "status").contains("unavailable"), "Model read error displayed");
        model.failSearch = false;
        check(ui.refreshCatalog() && table(ui).getRowCount() == 1, "Refresh recovers without restarting");
        model.failAfterAdd = true;
        fillBook(ui, "B", "Beta", "Author");
        click(ui, "addBook");
        check(label(ui, "status").contains("Book added, but refresh failed"), "Saved mutation distinguished from failed refresh");
        model.failSearch = false;
        click(ui, "showAll");
        check(table(ui).getRowCount() == 2, "Recovery reveals saved book without duplicate creation");
    }

    // Fixture with controlled read failures; no production model is replaced.
    private static final class FailingCatalog extends LibraryCatalog {
        private boolean failSearch;
        private boolean failAfterAdd;

        // Simulates a model that temporarily cannot return a catalog snapshot.
        @Override
        public List<BookRow> searchBooks(String query) {
            if (failSearch) {
                throw new IllegalStateException("Catalog temporarily unavailable.");
            }
            return super.searchBooks(query);
        }

        // Optionally makes the first read after a successful addition fail.
        @Override
        public void addBook(String id, String title, String author) {
            super.addBook(id, title, author);
            failSearch = failAfterAdd;
        }
    }

    // Fills the add-book fields through their public Swing component APIs.
    private static void fillBook(LibraryWindow ui, String id, String title, String author) {
        text(ui, "bookId").setText(id);
        text(ui, "bookTitle").setText(title);
        text(ui, "bookAuthor").setText(author);
    }

    // Invokes a UI button through the same listener used by the desktop.
    private static void click(LibraryWindow ui, String name) {
        button(ui, name).doClick(0);
    }

    // Looks up a named button without accessing private implementation fields.
    private static JButton button(LibraryWindow ui, String name) {
        return (JButton) find(ui, name);
    }

    // Looks up a named input field.
    private static JTextField text(LibraryWindow ui, String name) {
        return (JTextField) find(ui, name);
    }

    // Reads a named feedback label.
    private static String label(LibraryWindow ui, String name) {
        return ((JLabel) find(ui, name)).getText();
    }

    // Returns the catalog table.
    private static JTable table(LibraryWindow ui) {
        return (JTable) find(ui, "catalog");
    }

    // Returns the reader selection control.
    private static JComboBox<?> reader(LibraryWindow ui) {
        return (JComboBox<?>) find(ui, "reader");
    }

    // Searches the component tree using stable names assigned by the view.
    private static Component find(Component component, String name) {
        if (name.equals(component.getName())) {
            return component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component match = find(child, name);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    // Fails the process immediately when an expected user-visible behavior changes.
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }
}
