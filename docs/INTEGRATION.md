# Interface integration notes

Isaac Apgar, G8 Virtual Library, December 2, 2026.

The graphical controls can be developed and tested before the team model is
finished. `LibraryWindow` is a Swing `JPanel`; `openWindow()` puts it in a JFrame.
Create and update it on the Swing event dispatch thread. The constructor takes
a `LibraryWindow.CatalogActions` implementation. The UI never owns or changes
Keren's catalog directly.

## Current team source

- Keren's actual `Library` stub has name/address properties, `ArrayList<Book>`
  catalog accessors, `addBook(Book)`, `searchBooks(String)`, `checkoutBook(Book)`,
  and `returnBook(Book)`. Its action methods are still placeholders.
- Drew uploaded his own `Book` class on December 2, in commits `eca89e2` and
  `50860da`. These original commits are merged into this branch. Its constructor
  is `Book(String title, String author, String catalogId)`. It exposes `getTitle`,
  `getAuthor`, `getCatalogId`, `isCheckedOut`, and the corresponding setters.
  It records availability as a boolean; it does not store a borrower name.
- The preview fixture is Isaac's testing aid in a separate `preview` directory.
  `BookRow` is only an immutable display snapshot, not a replacement Book class.

## Proposed adapter boundary

These are the methods the completed UI calls. The team can keep its preferred
model API and map it through an adapter; these are not demands to rename
Keren's existing methods or to change Drew's eventual implementation.

| UI operation | Mapping / decision still required |
| --- | --- |
| `searchBooks(query)` | Call Keren's search, then convert each real Book into a BookRow with ID, title, author, and borrower. Confirm empty-query behavior and case-insensitive title/author/ID matching. |
| `addBook(id,title,author)` | Construct `new Book(title, author, id)`, validate unique IDs, and call Keren's `addBook(Book)`. |
| `checkoutBook(id,reader)` | Resolve the stable ID to the real Book. Validate reader, availability, and per-reader limit, then use the team's checkout operation. Keren's current method does not yet accept a reader. |
| `returnBook(id,reader)` | Resolve ID and validate the current borrower before calling the team's return operation. |
| `getAccounts()` / `addAccount(name)` | Team needs to decide where reader accounts live. They are not present in the current Library stub. |
| `getLoanCount(reader)` / `getLoanLimit()` | Obtain counts and limit from the final model. The preview uses five; model rules must be authoritative. |

Contract expectations:

- Return non-null snapshots/lists. Account names and catalog IDs must be unique
  and stable. Preserve the submitted trimmed reader name when adding an account.
- A BookRow's empty borrower means available. Otherwise it contains the exact
  display name from `getAccounts()` so the UI can enable the correct action.
- Reject invalid input with `IllegalArgumentException` and rejected loan/state
  operations with `IllegalStateException`, using a user-readable message.
- If Keren's final boolean methods return false, the adapter must turn that into
  a rejection message. A false result must never be shown as successful checkout.
- Validate inside the model even when controls are disabled: a snapshot can be
  outdated and data can change between selection and action.
- Calls currently run synchronously on the EDT for an in-memory catalog. If the
  team later adds disk/network work, use a worker and keep Swing changes on the EDT.

## Integration acceptance checks

1. Drew's actual Book is present. Keren must finish her Library operations;
   preserve her original commits when merging that work.
2. Agree ID, borrower, account, and loan-limit responsibilities with the team.
3. Implement a small production adapter using the real classes; do not rename
   a preview fixture to make it appear to be teammate work.
4. Re-run the UI suite against the adapter where applicable and add model-specific
   tests for duplicates, unknown IDs/readers, unavailable books, five loans,
   returning another reader's book, and freeing a slot on return.
5. Verify the running integrated application with empty and populated catalogs,
   a sorted/filtered selection, invalid forms, and close/reopen behavior.
6. Build a final JAR with the real models, capture final screenshots, and update
   the README and contribution report to describe what was actually delivered.

The Phase 2 stub on main remains available independently of this development
branch. No Canvas final-project submission should claim integration is complete
while these dependencies remain open.

## December 9 readiness check

Both teammates now have Write access. The complete Phase 2 source compiles with
Java 8 compatibility and warnings treated as errors. Isaac submitted the main
repository URL to Canvas on December 9 at 5:28 PM Eastern (late).

Run `scripts/check-team-model.ps1` to test the real classes without preview data.
Its nonzero exit currently identifies unfinished Library behavior. This check
must pass before packaging an integrated application; the independent UI test
suite passing does not establish that the team model works.
