/*
 * Project: G8 Virtual Library
 * Author: Isaac Apgar
 * Date: December 2, 2026
 * Phase 2 stub for the Swing window and its catalog interaction state.
 */

package virtuallibrary;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class LibraryWindow extends JFrame {
    private static final long serialVersionUID = 1L;
    private String searchQuery;
    private String selectedBookId;

    // Creates the window stub with its default title and empty selection.
    public LibraryWindow() {
        this("G8 Virtual Library", "", "");
    }

    // Creates the window stub with the supplied title, query, and selection.
    public LibraryWindow(String title, String searchQuery, String selectedBookId) {
        super(title);
        this.searchQuery = searchQuery;
        this.selectedBookId = selectedBookId;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    // Returns the title shown in the window's title bar.
    public String getWindowTitle() {
        return getTitle();
    }

    // Changes the title shown in the window's title bar.
    public void setWindowTitle(String title) {
        setTitle(title);
    }

    // Returns the search text to use for a catalog lookup.
    public String getSearchQuery() {
        return searchQuery;
    }

    // Stores the search text to use for a catalog lookup.
    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }

    // Returns the catalog identifier of the selected book.
    public String getSelectedBookId() {
        return selectedBookId;
    }

    // Stores the catalog identifier of the selected book.
    public void setSelectedBookId(String selectedBookId) {
        this.selectedBookId = selectedBookId;
    }

    // Placeholder for building the catalog display and action controls.
    public void buildInterface() {
        // TODO: Add the book list, text fields, buttons, and event listeners.
    }

    // Placeholder for refreshing the display from the team's Library class.
    public void refreshCatalog() {
        // TODO: Connect this window to the agreed Library and Book interfaces.
    }

    // Starts the window stub on Swing's event dispatch thread.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryWindow window = new LibraryWindow();
            window.buildInterface();
            window.setVisible(true);
        });
    }
}

