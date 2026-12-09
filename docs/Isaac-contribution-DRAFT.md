# Individual contribution report - draft

Isaac Apgar | G8 Virtual Library | Updated December 9, 2026

This is a work-in-progress report, not the final submission. Update it after
integrating the team's completed model classes and verifying the final JAR.

## Project description

The planned application is a Java desktop virtual library. A reader can search
the book catalog, add catalog entries, borrow available books, and return loans.
Local reader accounts track who borrowed each book, with a five-book limit in
the current preview. The team model will use an in-memory collection; the course
permits ArrayList. The interface is built with standard Swing components.

## My completed contributions

- Set up the shared GitHub repository and project description, and coordinated
  class responsibilities through the Canvas group discussion.
- Created and uploaded my LibraryWindow Phase 2 stub with constructors,
  attributes, accessors, method comments, and application structure.
- Implemented the final-project interface on my development branch: reader
  selection/creation, catalog table, sorting, title/author/ID searching, book
  entry, checkout/return controls, counts, validation feedback, and error states.
- Kept the selected book identified by its catalog ID when the table is sorted
  or refreshed. Added behavior to preserve rejected form input and distinguish
  a saved change from a subsequent failed refresh.
- Defined a small UI integration interface and immutable display snapshots so
  my view can be tested before the team's real model classes are complete.
- Created separate temporary preview data, a runnable preview JAR, a build
  script, and 56 automated Swing checks. These testing aids are my work and are
  not attributed to other team members.
- Checked launch, selection, checkout, and return in the running desktop preview
  and captured two preview screenshots. Wrote usage and integration documentation.
- Located and merged Keren's original Library stub commits without changing
  her source content; moved the file into its matching Java package directory.
- Merged Drew's original Book commits into the UI branch, verified the complete
  Phase 2 compilation, updated the README, and submitted the checkpoint URL.
- Added a separate readiness check against the actual team model. It confirms
  Drew's constructor/getters and identifies unfinished Library behavior.

## Team contributions and remaining work

Keren authored the Library stub in her own fork. Her original commits are
preserved in the shared repository. Drew uploaded his Book class on December 2;
his original commits are preserved in this branch. The team's Library operations,
reader/borrower model, and final adapter are not complete yet.

My earlier exploratory prototype and current UI preview must not be credited
as either teammate's individual implementation. The final report should list
their actual delivered contributions after integration.

## Validation and limitations

The independent UI build targets Java 8 and passes 56 automated checks with
compiler warnings treated as errors. Tests cover normal interactions, sorted
selection, searches, empty state, form validation, duplicates, a five-loan limit,
borrower-specific returns, and refresh failure/recovery.

These results validate the interface with a temporary fixture. They do not
establish correctness of the unfinished real team model. Final integrated
tests and screenshots remain required. Data is session-only; selecting a reader
is not authentication. This is a classroom desktop application.
