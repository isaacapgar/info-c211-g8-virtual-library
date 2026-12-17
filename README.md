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
| `LibraryWindow` | Isaac Apgar (`isaacapgar`) | Swing window, catalog display, and search/add/checkout/return controls. Isaac's Phase 2 stub is in `src/virtuallibrary/LibraryWindow.java`. |
| `Library` | Keren Binderman (`kbinderman123`) | Catalog, searching, checkout, and return operations. Keren accepted this class on November 23 and uploaded her stub to her fork's `phase-2` branch on December 1. Her original commits are merged here; the unchanged stub is in `src/virtuallibrary/Library.java`. On December 13, Keren merged for finished branch to main containing all the Library functions as well as new functions to help monitor a "books borrowed" record and book-borrow limut on individual readers. |
| `Book` | Drew McCarty (`drewmccarty11`) | Title, author, catalog identifier, and checkout status. Drew accepted the invitation and uploaded his class on December 2 in commits `eca89e2` and `50860da`; it is in `src/virtuallibrary/Book.java`. |

Each member must create and upload their own class stub from their own GitHub
account. No teammate contributions are attributed before their actual upload
is available. The current team is Isaac, Keren, and Drew.

## Current code

The default branch contains the Phase 2 work, not a finished application.
Isaac's window stub has two constructors, attributes, getters/setters, method
comments, and placeholders for GUI construction and model integration.
All three team classes compile together. The Library operations and window
integration remain placeholders for the final implementation. Keren's ArrayList catalog is permitted by the
project overview, which explicitly allows ArrayList and Arrays.

To compile the Phase 2 checkpoint with JDK 8 or later:

```text
javac -d build src/virtuallibrary/*.java
java -cp build virtuallibrary.LibraryWindow
```

The window is intentionally empty at this checkpoint. The complete controls
and their connection to `Library` and `Book` belong to later implementation.

The separate `isaac/working-draft-2026-11-19` branch is an earlier exploratory
prototype by Isaac. Its model classes are reference work, not Keren's or Drew's
individual contributions, and do not replace their required Phase 2 uploads.

## Remaining team work

- Agree how to represent readers and book borrowers for the five-book loan limit.
- Connect Isaac's implemented interface to the team model and test the final application.

Isaac's implemented UI, runnable preview, tests, and integration notes are on
[`isaac/final-ui-2026-12-02`](https://github.com/isaacapgar/info-c211-g8-virtual-library/tree/isaac/final-ui-2026-12-02).
That preview uses a temporary catalog fixture; it is not the finished team application.

Keren's stub source branch: [kbinderman123/phase-2](https://github.com/kbinderman123/info-c211-g8-virtual-library/tree/phase-2).
Keren's final source branch: [https://github.com/isaacapgar/info-c211-g8-virtual-library/tree/keren/final-library]
Her commits are preserved. Isaac moved her unchanged file
into the matching Java package directory after merging it. 
Keren's final source branch: [https://github.com/isaacapgar/info-c211-g8-virtual-library/tree/keren/final-library]
Keren merged her branch into main. 

Phase 2 is due December 4. The final project is due December 17; each member must
also submit an individual description of the project and their actual contributions.

