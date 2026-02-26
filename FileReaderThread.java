import java.io.*;
import java.util.ArrayList;

public class FileReaderThread implements Runnable {

    private File file;
    private ArrayList<Book> bookList;
    private int validRecords = 0;
    private int errorCount = 0;

    public FileReaderThread(File file, ArrayList<Book> bookList) {
        this.file = file;
        this.bookList = bookList;
    }

    public int getValidRecords() { return validRecords; }

    public int getErrorCount() { return errorCount; }

    public void run() {

        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    Book b = LibraryBookTracker.parseBook(line);
                    bookList.add(b);
                    validRecords++;
                } catch (Exception e) {
                    errorCount++;
                    LibraryBookTracker.writeToLog(file, line, e);
                }
            }

            reader.close();

        } catch (IOException e) {
            errorCount++;
            System.out.println("File reading error");
        }
    }
}