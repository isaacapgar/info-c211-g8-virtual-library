/*
 * Project: G8 Virtual Library - UI preview launcher
 * Author: Isaac Apgar
 * Date: December 2, 2026
 * Launches Isaac's interface with clearly identified temporary preview data.
 */

package virtuallibrary.preview;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import virtuallibrary.LibraryWindow;

public final class PreviewMain {
    // Prevents creation of a launcher instance.
    private PreviewMain() {
    }

    // Opens the preview on Swing's event thread with the system appearance.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException exception) {
                // The standard Swing appearance remains usable.
            }
            new LibraryWindow(PreviewCatalog.sample(), "G8 Virtual Library - UI Preview").openWindow();
        });
    }
}
