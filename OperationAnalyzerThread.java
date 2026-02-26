import java.io.*;
import java.util.ArrayList;

public class OperationAnalyzerThread implements Runnable {

    private File file;
    private ArrayList<Book> bookList;
    private String operation;

    private int errorCount = 0;
    private int booksAdded = 0;
    private int searchResults = 0;

    public OperationAnalyzerThread(File file,
                                   ArrayList<Book> bookList,
                                   String operation) {
        this.file = file;
        this.bookList = bookList;
        this.operation = operation;
    }

    public int getErrorCount() { return errorCount; }
    public int getBooksAdded() { return booksAdded; }
    public int getSearchResults() { return searchResults; }

    public void run() {

        try {

            // ADD BOOK
            if (operation.contains(":")) {

                Book newBook = LibraryBookTracker.parseBook(operation);

                for (Book b : bookList) {
                    if (b.getIsbn().equals(newBook.getIsbn())) {
                        throw new DuplicateISBNException("Duplicate ISBN");
                    }
                }

                bookList.add(newBook);

                BufferedWriter writer =
                        new BufferedWriter(new FileWriter(file, true));
                writer.write(operation);
                writer.newLine();
                writer.close();

                booksAdded++;
                System.out.println("Book added.");

            }
            else { // SEARCH

                for (Book b : bookList) {
                    if (b.getTitle().equalsIgnoreCase(operation)
                            || b.getIsbn().equals(operation)) {
                        LibraryBookTracker.printBooks(
                                new ArrayList<Book>() {{ add(b); }}
                        );
                        searchResults++;
                    }
                }

                if (searchResults == 0)
                    System.out.println("No book found.");
            }

        } catch (Exception e) {
            errorCount++;
            LibraryBookTracker.writeToLog(file, operation, e);
            System.out.println("Operation error.");
        }
    }
}