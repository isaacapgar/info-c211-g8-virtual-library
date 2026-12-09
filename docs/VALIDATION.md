# UI development validation

December 2, 2026. Branch: `isaac/final-ui-2026-12-02`.

Build: JDK 21.0.12.1, `javac --release 8 -Xlint:all,-options -Werror`.
No external libraries. The UI tests run with `java.awt.headless=true` on the
Swing event dispatch thread. They exercise the actual control listeners using
public Swing component APIs and a separate temporary model fixture.

Result: **56 checks passed**. Preview JAR packaged successfully.

Coverage includes:

- Off-EDT construction rejection; initial and empty catalogs; read-only rows.
- Search by mixed-case author, whitespace trimming, Enter-to-search, and Show all.
- Correct catalog ID after title sorting; preserved selection after refresh.
- Successful checkout and return, displayed borrower and updated count.
- Disabled loan controls without selection/readers or with a different borrower.
- Blank/duplicate reader and book input, retained rejected input, cleared success fields.
- Adding the first book/reader from an empty state and selecting a new book.
- Five-loan cap, rejected sixth loan, and freed capacity after a return.
- Model read failure, cleared stale rows, disabled actions, recovery, and a
  successful mutation followed by a failed refresh without duplicate retry.

Desktop observation: opened the packaged preview, selected B001, checked it out
to Demo Reader, verified 1/5 and borrower display, returned it, and verified 0/5.
The two `media/ui-preview-*.png` images show those real preview states.
Text-entry automation did not reliably enter the search term during the desktop
pass, so no manual search success is claimed. Search is covered by the automated
Swing test. Desktop input was stopped after focus changed to another application.

Limits: preview fixtures are not the final Book/Library implementation. The build
intentionally excludes Keren's unfinished Library stub and Drew's real Book.
Final integration and real model acceptance tests remain outstanding.

December 9 refresh: merged Drew's original commits into this branch. The UI
build again passes all 56 checks. `check-team-model.ps1` compiles the actual Book
and Library and reports one passing constructor/getter check and six pending
Library checks (add, title search, author search, empty search, checkout, return).
That script intentionally exits unsuccessfully while those methods are stubs.
No replacement implementation has been attributed to Keren or Drew.
