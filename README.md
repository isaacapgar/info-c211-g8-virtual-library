# Virtual Library

INFO-C211 Programming 2 team project for G8, Fall 2026.

## Purpose

A small Java desktop application for maintaining a book catalog. Users will be
able to add books, search by title or author, and check books out and back in.
The application will use an in-memory array or linked list and a Swing window.
The final delivery will include source code, an executable JAR, usage instructions,
and screenshots.

## Phase 2 class distribution

| Class | Responsible team member | Responsibility and status |
| --- | --- | --- |
| `LibraryWindow` | Isaac Apgar (`isaacapgar`) | Swing window, catalog display, and search/add/checkout/return controls. Isaac's implemented UI is on this branch; the Phase 2 stub remains on main at `src/virtuallibrary/LibraryWindow.java`. |
| `Library` | Keren Binderman (`kbinderman123`) | Catalog, searching, checkout, and return operations. Keren accepted this class on November 23 and uploaded her stub to her fork's `phase-2` branch on December 1. Her original commits are merged here; the unchanged stub is in `src/virtuallibrary/Library.java`. |
| `Book` | Drew McCarty (`drewmccarty11`) | Title, author, catalog identifier, and checkout status. Drew accepted the invitation and uploaded his class on December 2 in commits `eca89e2` and `50860da`; it is in `src/virtuallibrary/Book.java`. |

Each member must create and upload their own class stub from their own GitHub
account. No teammate contributions are attributed before their actual upload
is available. The current team is Isaac, Keren, and Drew.

## Isaac's final UI development branch

This branch, `isaac/final-ui-2026-12-02`, develops Isaac's graphical interface.
`main` retains the team's Phase 2 checkpoint. This is not the completed team
project: Drew's actual Book is now merged; Keren's Library operations remain pending.

The interface supports reader creation/selection, title/author/ID search,
sortable read-only catalog rows, book creation, checkout, return, loan counts,
required-field feedback, model validation errors, empty results, and failed
refresh recovery. Selecting a sorted row still acts on the correct catalog ID.
An unsuccessful addition preserves the entered fields. A successful mutation
followed by a failed refresh explicitly says the change was saved.

### Files and responsibilities

| File | Purpose |
| --- | --- |
| `src/virtuallibrary/LibraryWindow.java` | Isaac's Swing panel and desktop frame launcher. Includes a small `CatalogActions` interface and immutable `BookRow` display snapshots. |
| `src/virtuallibrary/Library.java` | Keren's unchanged Phase 2 stub, preserved with original authorship. Not compiled by the independent UI-preview build. |
| `preview/virtuallibrary/preview/PreviewCatalog.java` | Isaac's temporary data fixture for UI demonstrations and tests. It does not replace either teammate's class. |
| `preview/virtuallibrary/preview/PreviewMain.java` | Starts the clearly labeled preview window on the Swing event thread. |
| `test/virtuallibrary/LibraryWindowTest.java` | 56 headless Swing checks, including sorted-row checkout, invalid input, duplicate rejection, five-loan limits, and refresh failures. |
| `scripts/build-ui.ps1` | Builds Java 8-compatible UI classes, runs the tests, and packages the preview JAR. |
| `docs/INTEGRATION.md` | Maps the UI boundary to current team APIs and records remaining integration decisions. |
| `docs/Isaac-contribution-DRAFT.md` | Current individual contribution report; update after final integration before submission. |

### Build and run the UI preview

Use JDK 17 or later to build (tested with JDK 21). The resulting JAR runs on
Java 8 or later. There are no external dependencies or downloads.

```powershell
.\scripts\build-ui.ps1 -JdkHome 'C:\path\to\your\jdk'
java -jar .\dist\virtual-library-ui-preview.jar
```

If `JAVA_HOME` or `javac` on PATH points to your JDK, the `-JdkHome` argument
can be omitted. A failed compilation or test stops packaging. The preview
compiles only Isaac's UI and explicitly named fixture sources, not the incomplete
team source set. Do not submit this JAR as the final team application.

1. Select a reader, or type a new reader name and choose **Create account**.
2. Search by title, author, or ID. Enter also runs a search; **Show all** resets it.
3. Click a column header to sort, then select a book.
4. Choose **Check out** for an available book. The fixture allows five loans per reader.
5. Choose **Return book** as the current borrower to free a loan slot.
6. To add a book, fill ID, title, and author; choose **Add book** or press Enter in Author.

The fixture starts with seven sample books and two reader names. All data is
in memory and disappears when the process exits. Reader selection is not
authentication. Input labels have accessible names; Tab navigates controls,
Alt+B checks out, and Alt+R returns a selected book when those actions are enabled.

### Verification and screenshots

The build passed 56 UI checks with compiler warnings treated as errors.
A live desktop check verified launch, row selection, checkout, and return.
Search/form validation were exercised by automated Swing tests. The screenshots
below show the preview fixture, not the final integrated team application.
Replace them with final application screenshots after model integration.

![Catalog after returning a book](media/ui-preview-catalog.png)
![Checkout with borrower and updated loan count](media/ui-preview-checkout.png)

See [validation record](docs/VALIDATION.md) for scope and limitations. No external
graphics, sounds, tutorials, or libraries were incorporated into this UI work.
The interface uses Java's standard Swing components and book-title sample text.

The separate `isaac/working-draft-2026-11-19` branch is an earlier exploratory
prototype by Isaac. Its model classes are reference work, not Keren's or Drew's
individual contributions, and do not replace their required Phase 2 uploads.

## Remaining team work

- Complete Keren's Library operation methods.
- Agree the `Book` and `Library` method interfaces before integration.
- Phase 2 was compiled and submitted December 9; retain the checkpoint on main.
- Implement the final model adapter, verify the real account/loan rules, and run
  the integrated application tests. Keren's ArrayList is explicitly allowed by
  the project overview.
- Package the final application, capture final screenshots, and finish each
  member's accurate individual report before the final project submission.

Keren's source branch: [kbinderman123/phase-2](https://github.com/kbinderman123/info-c211-g8-virtual-library/tree/phase-2).
Her commits `b7104da` and `d4836ef` are preserved. Isaac moved her unchanged file
into the matching Java package directory after merging it. Write-access
invitations to Keren and Drew were sent December 2. Both have Write access,
verified December 9. All three members' genuine Phase 2 uploads are present.

Phase 2 is due December 4. The final project is due December 17; each member must
also submit an individual description of the project and their actual contributions.


