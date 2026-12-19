# G8 Virtual Library

INFO-C211 Programming 2, Fall 2026

Virtual Library is a Java Swing application for lending books. Each copy has
a catalog ID. Readers can hold up to five books at once. Returning a book
makes it available to the next reader.

## Run the app

Download [VirtualLibrary.jar](dist/VirtualLibrary.jar) and open it with Java 8
or later. From the project folder, run the following command.

```text
java -jar dist/VirtualLibrary.jar
```

The app starts with seven books and two sample readers. All data lives in
memory. Closing the window resets the catalog, readers and loans.

## Try a checkout

1. Choose **Demo Reader** or enter a new name and click **Create account**.
2. Search for `Shelley` and select *Frankenstein*. Click **Check out**.
3. Click **Show all**. The borrower column identifies who holds the book.
   Choose **Second Reader** to see that another reader cannot return it.
4. Switch back to the borrower, select the book and click **Return book**.
5. To add a copy, enter a unique ID, title and author, then click **Add book**.
   Click any column heading to sort. Search matches part of a title, author or ID.

![Seven books in the catalog](media/catalog.png)

![Frankenstein checked out to Demo Reader](media/checkout.png)

## Team and source files

| Contributor | Files | Responsibility |
| --- | --- | --- |
| Drew McCarty | [Book.java](src/virtuallibrary/Book.java) | Stores a copy's ID, title, author and checked-out status. |
| Keren Binderman | [Library.java](src/virtuallibrary/Library.java) | Manages the ArrayList catalog, searches, checkouts and returns. A HashMap associates reader IDs with borrowed books. |
| Isaac Apgar | [LibraryWindow.java](src/virtuallibrary/LibraryWindow.java), [LibraryCatalog.java](src/virtuallibrary/LibraryCatalog.java) | Swing controls, reader creation, validation, integration of the team classes, tests, packaging and documentation. |

The interface uses standard Java Swing components. Sample records include
only book titles and author names. The application has no third-party runtime
dependencies.

## Build and test

With a JDK 9 or later and PowerShell, run `./scripts/build.ps1` from the
project folder. If the JDK is outside your PATH, supply `-JdkHome` with its
installation directory. The script targets Java 8 and builds the JAR after
[the tests](test/virtuallibrary/LibraryWindowTest.java) pass.

To compile and test manually with a recent JDK, create a build directory
and run these commands from the project folder.

```text
javac --release 8 -d build src/virtuallibrary/*.java test/virtuallibrary/LibraryWindowTest.java
java -Djava.awt.headless=true -cp build virtuallibrary.LibraryWindowTest
java -cp build virtuallibrary.LibraryWindow
```

The tests cover sorted and filtered selections, duplicate IDs, missing fields,
loan limits, borrower checks, returns and recovery from a failed refresh.

