/*
 * Project: G8 Virtual Library
 * Author: Isaac Apgar
 * Date: December 2, 2026
 * Swing catalog interface and desktop entry point.
 */

package virtuallibrary;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public final class LibraryWindow extends JPanel {
    private static final long serialVersionUID = 1L;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryWindow(LibraryCatalog.sample()).openWindow());
    }

    private final transient CatalogActions catalog;
    private final String windowTitle;
    private final JComboBox<String> account = new JComboBox<String>();
    private final JTextField accountName = new JTextField(13);
    private final JTextField query = new JTextField(23);
    private final JTextField bookId = new JTextField(8);
    private final JTextField bookTitle = new JTextField(20);
    private final JTextField bookAuthor = new JTextField(17);
    private final JLabel loanCount = new JLabel();
    private final JLabel status = new JLabel(" ");
    private final JLabel resultCount = new JLabel(" ");
    private final JButton borrow = new JButton("Check out");
    private final JButton returnBook = new JButton("Return book");
    private final DefaultTableModel rows = new DefaultTableModel(
            new String[]{"Catalog ID", "Title", "Author", "Status", "Borrower"}, 0) {
        private static final long serialVersionUID = 1L;

        // Keeps catalog values read-only; changes go through the model actions.
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(rows);
    private boolean refreshing;
    private boolean catalogAvailable;

    // Creates the interface with the normal application title.
    public LibraryWindow(CatalogActions catalog) {
        this(catalog, "G8 Virtual Library");
    }

    // Creates a reusable view with the supplied model and window title.
    public LibraryWindow(CatalogActions catalog, String windowTitle) {
        requireEventThread();
        this.catalog = Objects.requireNonNull(catalog, "Catalog actions are required.");
        this.windowTitle = Objects.requireNonNull(windowTitle, "Window title is required.");
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(1120, 650));
        add(buildHeader(), BorderLayout.NORTH);
        table.setName("catalog");
        table.getAccessibleContext().setAccessibleName("Book catalog");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(29);
        table.setFillsViewportHeight(true);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getSelectionModel().addListSelectionListener(event -> updateLoanButtons());
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
        refreshCatalog();
    }

    // Creates the heading, reader-account controls, and search controls.
    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridLayout(0, 1, 5, 5));
        JLabel heading = new JLabel(windowTitle);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 26f));
        header.add(heading);
        header.add(new JLabel("Find a book, choose a reader, and manage your loans."));
        JPanel readers = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        account.setPreferredSize(new Dimension(180, 28));
        addField(readers, "Reader", "reader", account);
        account.addActionListener(event -> {
            if (!refreshing) {
                updateLoanCount();
                updateLoanButtons();
            }
        });
        addField(readers, "New reader", "newReader", accountName);
        readers.add(button("Create account", "createAccount", this::createAccount));
        accountName.addActionListener(event -> createAccount());
        loanCount.setName("loanCount");
        readers.add(loanCount);
        header.add(readers);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addField(search, "Title, author, or ID", "query", query);
        search.add(button("Search", "search", this::refreshCatalog));
        query.addActionListener(event -> refreshCatalog());
        search.add(button("Show all", "showAll", () -> {
            query.setText("");
            refreshCatalog();
        }));
        resultCount.setName("resultCount");
        search.add(resultCount);
        header.add(search);
        return header;
    }

    // Creates loan actions, the new-book form, and persistent feedback.
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new GridLayout(0, 1, 7, 7));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        borrow.setName("borrow");
        borrow.setMnemonic('B');
        borrow.addActionListener(event -> changeLoan(false));
        returnBook.setName("return");
        returnBook.setMnemonic('R');
        returnBook.addActionListener(event -> changeLoan(true));
        actions.add(borrow);
        actions.add(returnBook);
        actions.add(new JLabel("Select a row to check out or return a book."));
        footer.add(actions);
        JPanel add = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addField(add, "ID", "bookId", bookId);
        addField(add, "Title", "bookTitle", bookTitle);
        addField(add, "Author", "bookAuthor", bookAuthor);
        add.add(button("Add book", "addBook", this::createBook));
        bookAuthor.addActionListener(event -> createBook());
        footer.add(add);
        status.setName("status");
        status.getAccessibleContext().setAccessibleName("Action feedback");
        footer.add(status);
        footer.add(new JLabel("Local reader accounts have no passwords. Data lasts for this session only."));
        return footer;
    }

    // Creates a named action button usable with either keyboard or mouse.
    private JButton button(String text, String name, Runnable action) {
        JButton button = new JButton(text);
        button.setName(name);
        button.addActionListener(event -> action.run());
        return button;
    }

    // Gives each input a visible label and an accessible name.
    private void addField(JPanel panel, String text, String name, JComponent input) {
        JLabel label = new JLabel(text + ":");
        label.setLabelFor(input);
        input.setName(name);
        input.getAccessibleContext().setAccessibleName(text);
        panel.add(label);
        panel.add(input);
    }

    // Returns the display title used when opening the desktop window.
    public String getWindowTitle() {
        return windowTitle;
    }

    // Returns the current search query without changing the catalog.
    public String getSearchQuery() {
        return query.getText();
    }

    // Sets the search field; refreshCatalog applies it to the model.
    public void setSearchQuery(String text) {
        requireEventThread();
        query.setText(text == null ? "" : text);
    }

    // Returns the selected catalog ID, correctly translating a sorted table row.
    public String getSelectedBookId() {
        int viewRow = table.getSelectedRow();
        return viewRow < 0 ? null
                : (String) rows.getValueAt(table.convertRowIndexToModel(viewRow), 0);
    }

    // Selects a visible book by stable ID, or clears selection if it is absent.
    public void setSelectedBookId(String id) {
        requireEventThread();
        table.clearSelection();
        if (id != null) {
            for (int modelRow = 0; modelRow < rows.getRowCount(); modelRow++) {
                if (id.equals(rows.getValueAt(modelRow, 0))) {
                    int viewRow = table.convertRowIndexToView(modelRow);
                    table.setRowSelectionInterval(viewRow, viewRow);
                    table.scrollRectToVisible(table.getCellRect(viewRow, 0, true));
                    break;
                }
            }
        }
    }

    // Reloads snapshots, preserving selection by ID; false means refresh failed.
    public boolean refreshCatalog() {
        requireEventThread();
        String reader = (String) account.getSelectedItem();
        String selectedId = getSelectedBookId();
        try {
            List<String> readers = catalog.getAccounts();
            List<BookRow> books = catalog.searchBooks(query.getText().trim());
            refreshing = true;
            account.removeAllItems();
            for (String name : readers) {
                account.addItem(name);
            }
            if (readers.contains(reader)) {
                account.setSelectedItem(reader);
            }
            rows.setRowCount(0);
            for (BookRow book : books) {
                rows.addRow(new Object[]{book.id, book.title, book.author,
                    book.borrower.isEmpty() ? "Available" : "Checked out", book.borrower});
            }
            resultCount.setText(books.size() + " book(s)");
            setSelectedBookId(selectedId);
            catalogAvailable = true;
            showStatus(books.isEmpty() ? "No matching books. Try another search or add a book."
                    : "Catalog updated. Choose a book to get started.", false);
            return updateLoanCount();
        } catch (IllegalArgumentException | IllegalStateException exception) {
            catalogAvailable = false;
            rows.setRowCount(0);
            resultCount.setText("Catalog unavailable");
            showStatus("Unable to refresh: " + exception.getMessage(), true);
            return false;
        } finally {
            refreshing = false;
            updateLoanButtons();
        }
    }

    // Displays the loan count, reporting failures without guessing a count.
    private boolean updateLoanCount() {
        String reader = (String) account.getSelectedItem();
        if (reader == null) {
            loanCount.setText("Create a reader account to borrow.");
            return true;
        }
        try {
            loanCount.setText(catalog.getLoanCount(reader) + " / "
                    + catalog.getLoanLimit() + " books borrowed");
            return true;
        } catch (IllegalArgumentException | IllegalStateException exception) {
            loanCount.setText("Loan count unavailable");
            showStatus(exception.getMessage(), true);
            return false;
        }
    }

    // Enables only loan actions supported by the selected row and reader.
    private void updateLoanButtons() {
        if (refreshing) {
            return;
        }
        int selected = table.getSelectedRow();
        String reader = (String) account.getSelectedItem();
        boolean ready = catalogAvailable && selected >= 0 && reader != null;
        String borrower = ready ? (String) rows.getValueAt(
                table.convertRowIndexToModel(selected), 4) : "";
        borrow.setEnabled(ready && borrower.isEmpty());
        returnBook.setEnabled(ready && reader.equals(borrower));
        borrow.setToolTipText("Borrow the selected available book for the selected reader.");
        returnBook.setToolTipText("Only the current borrower can return a checked-out book.");
    }

    // Rejects blank form values before invoking model operations.
    private String required(JTextField input, String label) {
        String value = input.getText().trim();
        if (value.isEmpty()) {
            input.requestFocusInWindow();
            throw new IllegalArgumentException(label + " is required.");
        }
        return value;
    }

    // Adds a reader, preserving the typed value if model validation fails.
    private void createAccount() {
        try {
            String name = required(accountName, "Reader name");
            catalog.addAccount(name);
            accountName.setText("");
            if (refreshCatalog()) {
                account.setSelectedItem(name);
                showStatus("Created reader: " + name, false);
            } else {
                showStatus("Reader created, but refresh failed. Use Show all to retry.", true);
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showStatus(exception.getMessage(), true);
        }
    }

    // Adds a book through the model and retains form values on failure.
    private void createBook() {
        try {
            String id = required(bookId, "Catalog ID");
            String title = required(bookTitle, "Title");
            String author = required(bookAuthor, "Author");
            catalog.addBook(id, title, author);
            bookId.setText("");
            bookTitle.setText("");
            bookAuthor.setText("");
            query.setText("");
            if (refreshCatalog()) {
                setSelectedBookId(id);
                showStatus("Added book: " + title, false);
            } else {
                showStatus("Book added, but refresh failed. Use Show all to retry.", true);
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showStatus(exception.getMessage(), true);
        }
    }

    // Sends the stable book ID and selected reader to checkout or return.
    private void changeLoan(boolean returning) {
        String id = getSelectedBookId();
        String reader = (String) account.getSelectedItem();
        if (id == null || reader == null) {
            showStatus("Select a book and a reader first.", true);
            return;
        }
        try {
            if (returning) {
                catalog.returnBook(id, reader);
            } else {
                catalog.checkoutBook(id, reader);
            }
            if (refreshCatalog()) {
                showStatus(id + (returning ? " returned." : " checked out to " + reader + "."), false);
            } else {
                showStatus("Loan updated, but refresh failed. Use Show all to retry.", true);
            }
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showStatus(exception.getMessage(), true);
        }
    }

    // Shows literal text, preventing user-supplied HTML from becoming Swing markup.
    private void showStatus(String message, boolean error) {
        status.putClientProperty("html.disable", Boolean.TRUE);
        status.setText((error ? "Error: " : "") + message);
        status.setToolTipText(status.getText());
        status.setForeground(error ? new Color(150, 35, 35) : new Color(26, 70, 110));
    }

    // Opens a desktop frame around this panel on Swing's event thread.
    public JFrame openWindow() {
        requireEventThread();
        JFrame frame = new JFrame(windowTitle);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(this);
        frame.pack();
        frame.setMinimumSize(new Dimension(1080, 580));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        return frame;
    }

    // Rejects off-thread UI changes so tests and adapters use Swing consistently.
    private static void requireEventThread() {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalStateException("Create and update the interface on the Swing event thread.");
        }
    }

    // Immutable display snapshot; it is not Drew's domain Book class.
    public static final class BookRow {
        public final String id;
        public final String title;
        public final String author;
        public final String borrower;

        // Stores display fields for one book; empty borrower means available.
        public BookRow(String id, String title, String author, String borrower) {
            this.id = Objects.requireNonNull(id, "Book ID is required.");
            this.title = Objects.requireNonNull(title, "Book title is required.");
            this.author = Objects.requireNonNull(author, "Book author is required.");
            this.borrower = borrower == null ? "" : borrower;
        }
    }

    // LibraryCatalog connects these UI operations to Library and Book.
    public interface CatalogActions {
        // Returns a snapshot of reader names in display order.
        List<String> getAccounts();

        // Searches title, author, and ID; empty query returns all books.
        List<BookRow> searchBooks(String query);

        // Returns active loans for an existing reader.
        int getLoanCount(String reader);

        // Returns the configured maximum loans per reader.
        int getLoanLimit();

        // Adds a unique reader or throws a validation exception.
        void addAccount(String name);

        // Adds a unique book or throws a validation exception.
        void addBook(String id, String title, String author);

        // Checks out a book, enforcing availability and the loan limit.
        void checkoutBook(String id, String reader);

        // Returns a book only for its current borrower.
        void returnBook(String id, String reader);
    }
}
