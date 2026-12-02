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
| `Library` | Keren Binderman (`kbinderman123`) | Array or linked-list catalog, searching, checkout, and return operations. Keren accepted this class on November 23 and reported uploading a stub on a `phase-2` branch on December 1. Its location in the shared repository still needs confirmation. |
| `Book` | Drew McCarty (`drewmccarty11`), proposed | Title, author, catalog identifier, and checkout status. Drew joined the current team and provided his GitHub username on December 2; his confirmation of this class and his own stub upload are pending. |

Each member must create and upload their own class stub from their own GitHub
account. No teammate contributions are attributed before their actual upload
is available. The current team is Isaac, Keren, and Drew.

## Current code

The default branch contains the Phase 2 work, not a finished application.
Isaac's window stub has two constructors, attributes, getters/setters, method
comments, and placeholders for GUI construction and model integration.
It compiles independently while the team agrees the model interfaces.

To compile Isaac's stub with JDK 8 or later:

```text
javac -d build src/virtuallibrary/LibraryWindow.java
java -cp build virtuallibrary.LibraryWindow
```

The window is intentionally empty at this checkpoint. The complete controls
and their connection to `Library` and `Book` belong to later implementation.

The separate `isaac/working-draft-2026-11-19` branch is an earlier exploratory
prototype by Isaac. Its model classes are reference work, not Keren's or Drew's
individual contributions, and do not replace their required Phase 2 uploads.

## Remaining team work

- Confirm the location of Keren's reported `phase-2` branch and preserve her commits.
- Confirm Drew's `Book` assignment and have Drew upload his own stub.
- Agree the `Book` and `Library` method interfaces before integration.
- Review the complete team checkpoint before submitting the repository link.

Phase 2 is due December 4. The final project is due December 17; each member must
also submit an individual description of the project and their actual contributions.

