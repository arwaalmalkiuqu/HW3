import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LibraryBookTracker {

    public static void main(String[] args) {
//counters to track results
        int validRecords = 0; // valid records processed
        int errorCount = 0;// total errors encountered
        int booksAdded = 0;// total books added to catalog
        int searchResults = 0;// total search results found

        File catalogFile = null;

        try {

            // check if user enterd arguments
            if (args.length < 2) {
                throw new InsufficientArgumentsException(
                        "Please provide a catalog file and an operation.");
            }

            // check file name end with .txt
            if (!args[0].endsWith(".txt")) {
                throw new InvalidFileNameException(
                        "File must end with .txt");
            }

            catalogFile = new File(args[0]);

            // create file if not exists
            if (!catalogFile.exists()) {
                catalogFile.createNewFile();
            }

            // shared list for threads to store books
            ArrayList<Book> bookList = new ArrayList<Book>();

            // Thread 1 - read file and parse books
            FileReaderThread fileReader =
                    new FileReaderThread(catalogFile, bookList);

            Thread fileThread = new Thread(fileReader);

            // Thread 2 - analyze operations (add/search)
            OperationAnalyzerThread opAnalyzer =
                    new OperationAnalyzerThread(catalogFile,
                            bookList,
                            args[1]);

            Thread opThread = new Thread(opAnalyzer);

            // start Thread 1
            fileThread.start();
            fileThread.join();   // wait until finished

            // start Thread 2
            opThread.start();
            opThread.join();     // wait until finished

            // collect results
            validRecords = fileReader.getValidRecords();
            errorCount =
                    fileReader.getErrorCount()
                    + opAnalyzer.getErrorCount();

            booksAdded = opAnalyzer.getBooksAdded();
            searchResults = opAnalyzer.getSearchResults();

        }
        catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            errorCount++;
        }
        finally {
// print summary
            System.out.println();
            System.out.println("Number of valid records processed: "
                    + validRecords);

            System.out.println("Number of search results: "
                    + searchResults);

            System.out.println("Number of books added: "
                    + booksAdded);

            System.out.println("Number of errors encountered: "
                    + errorCount);

            System.out.println();
            System.out.println(
                    "Thank you for using the Library Book Tracker.");
        }
    }

    // convert line to Book
    static Book parseBook(String line)
            throws MalformedBookEntryException,
                   InvalidISBNException {

        String[] parts = line.split(":");

        if (parts.length != 4) {
            throw new MalformedBookEntryException(
                    "Invalid format");
        }

        String title = parts[0].trim();
        String author = parts[1].trim();
        String isbn = parts[2].trim();
        String copiesStr = parts[3].trim();
// validate ISBN format
        if (!isbn.matches("\\d{13}")) {
            throw new InvalidISBNException(
                    "ISBN must be 13 digits");
        }

        int copies;

        try {
            copies = Integer.parseInt(copiesStr);
        } catch (Exception e) {
            throw new MalformedBookEntryException(
                    "Copies must be a number");
        }

        return new Book(title, author, isbn, copies);
    }

    // write errors to log
    static void writeToLog(File file,
                           String badText,
                           Exception e) {

        try {
            File logFile = new File("error_log.txt");

            BufferedWriter writer =
                    new BufferedWriter(
                            new FileWriter(logFile, true));

            String time = LocalDateTime.now()
                    .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

            writer.write("[" + time + "] "
                    + badText + " -> "
                    + e.getMessage());

            writer.newLine();
            writer.close();

        } catch (IOException ex) {
            System.out.println("Could not write log.");
        }
    }

    // print books 
    static void printBooks(ArrayList<Book> list) {

        System.out.printf("%-25s %-20s %-15s %5s%n",
                "Title", "Author", "ISBN", "Copies");

        for (Book b : list) {
            System.out.printf("%-25s %-20s %-15s %5d%n",
                    b.getTitle(),
                    b.getAuthor(),
                    b.getIsbn(),
                    b.getCopies());
        }
    }
}