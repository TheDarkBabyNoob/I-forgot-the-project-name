import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * A library management class. Has a simple shell that users can interact with
 * to add/remove/checkout/list books in the library.
 * Also allows saving the library state to a file and reloading it from the
 * file.
 */
public class Library {

    // Books keyed by ISBN, so lookups by ISBN are O(1) on average
    private final Map<String, Book> books = new HashMap<>();

    /**
     * @return the number of books (not number of copies) in the library.
     *         Big-O: O(1)
     */
    public int getNumberOfBooks() {
        return books.size();
    }

    /**
     * Adds a book to the library. If the library already has this book then it
     * adds the number of copies the library has.
     * Assumption: an ISBN belongs to only one book.
     * Big-O: O(1) average
     * 
     * @throws IllegalArgumentException if the ISBN is used by a different book.
     */
    public void addBook(Book book) {
        Book existing = books.get(book.getIsbn());
        if (existing == null) {
            books.put(book.getIsbn(), book);
        } else if (existing.equals(book)) {
            existing.addCopies(book.getNumberOfCopies());
        } else {
            throw new IllegalArgumentException(book.getIsbn() + " already belongs to a different book");
        }
    }

    /**
     * Checks out the given book from the library. Throw the appropriate
     * exception if book doesnt exist or there are no more copies available.
     */
    public void checkout(String isbn) {
        // TODO: Implement this method.
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Returns a book to the library
     */
    public void returnBook(String isnb) {
        // TODO: Implement this method.
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Finds this book in the library. Throws appropriate exception if the book
     * doesnt exist.
     */
    public Book findByTitleAndAuthor(String title, String author) {
        // TODO: Implement this method.
        throw new UnsupportedOperationException("not implemented");
    }

    /**
     * Finds this book in the library. Throws appropriate exception if the book
     * doesnt exist.
     * Big-O: O(1) average
     * 
     * @throws NoSuchElementException if no book has this ISBN.
     */
    public Book findByISBN(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            throw new NoSuchElementException("No book with ISBN " + isbn);
        }
        return book;
    }

    /**
     * Saves the contents of this library to the given file.
     */
    public void save(String filename) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            for (Book b : books.values()) {
                out.println(b.getTitle() + "," + b.getAuthor() + "," + b.getIsbn() + ","
                        + b.getPublicationYear() + "," + b.getNumberOfCopies() + ","
                        + b.getAvailableCopies());
            }
            System.out.println("Saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error: could not save file " + filename);

        }
    }

    /**
     * Loads the contents of this library from the given file. All existing data
     * in this library is cleared before loading from the file.
     */
    public void load(String filename) {
        try (Scanner in = new Scanner(new File(filename))) {
            books.clear();
            int lineNum = 0;
            while (in.hasNextLine()) {
                lineNum++;
                String row = in.nextLine().trim();
                if (row.isEmpty())
                    continue;
                String[] f = row.split(",");
                if (f.length != 6) {
                    System.out.println("Skipping bad line" + lineNum);
                    continue;
                }
                try {
                    Book b = new Book(f[0], f[1], f[2], Integer.parseInt(f[3]), Integer.parseInt(f[4]));
                    b.setAvailableCopies(Integer.parseInt(f[5]));
                    addBook(b);
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line" + lineNum);
                }
            }
            System.out.println("Loaded from " + filename);
        } catch (FileNotFoundException e) {
            System.out.println("Error: could not load file " + filename);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Library library = new Library();

        while (true) {
            System.out.print("library> ");
            String line = scanner.nextLine();
            // TODO: Implement code
            if (line.startsWith("add")) {
                // The format of the line is
                // add title author isbn publicationYear numberOfCopies
                // e.g. add Star_Trek Gene_Roddenberry ISBN-1234 1965 10
                // NOTE: If a book already exists in the library, then the number of copies
                // should be incremented by this amount.
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 6) {
                    System.out.println("Usage: add <title> <author> <isbn> <publicationYear> <numberOfCopies>");
                    continue;
                }
                try {
                    int year = Integer.parseInt(parts[4]);
                    int copies = Integer.parseInt(parts[5]);
                    if (copies <= 0) {
                        System.out.println("Error: numberOfCopies must be positive");
                        continue;
                    }
                    library.addBook(new Book(parts[1], parts[2], parts[3], year, copies));
                } catch (NumberFormatException e) {
                    System.out.println("Error: publicationYear and numberOfCopies must be whole numbers");
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (line.startsWith("checkout")) {
                // The format of the line is
                // checkout isbn
                // e.g. checkout ISBN-1234
                // NOTE: If the book doesnt exist in the library, then the code should print an
                // error.
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Usage: checkout <isbn>");
                    continue;
                }
                try {
                    library.checkout(parts[1]);
                    System.out.println("Check out " + parts[1]);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (line.startsWith("findByTitleAndAuthor")) {

                // The format of the line is
                // findByTitleAndAuthor <title> <author>
                // e.g. findByTitleAndAuthor Star_Trek Gene_Roddenberry
                // NOTE: If the book doesnt exist in the library, then the code should print an
                // error.
                // If the book exists in the library, this code should print the ISBN, number of
                // copies in the library, and the number of copies availabvle
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 3) {
                    System.out.println("Usage: findByTitleAndAuthor <title> <author>");
                    continue;
                }
                try {
                    Book b = library.findByTitleAndAuthor(parts[1], parts[2]);
                    System.out.println("ISBN: " + b.getIsbn() + ", copies: " + b.getNumberOfCopies()
                            + ", available: " + b.getAvailableCopies());
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (line.startsWith("return")) {
                // Format of the line is
                // return <isbn>
                // e.g. return ISBN-1234
                // NOTE: If the book was never checked out, this code should print an error.
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Usage: return <isbn>");
                    continue;
                }
                try {
                    library.returnBook(parts[1]);
                    System.out.println("Return " + parts[1]);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (line.startsWith("list")) {
                // Format of the line is
                // list <isnb>
                // e.g. list ISBN-1234
                // NOTE: This code should print out the number of copies in the library and the
                // number of copies available.
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Usage: list <isbn>");
                    continue;
                }
                try {
                    Book b = library.findByISBN(parts[1]);
                    System.out.println("Copies: " + b.getNumberOfCopies()
                            + ", available: " + b.getAvailableCopies());
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (line.startsWith("save")) {
                // Format of the line is
                // save <filename>
                // e.g. save LbraryFile.dat
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Usage: save <filename>");
                    continue;
                }
                library.save(parts[1]);
            } else if (line.startsWith("load")) {
                // Format of the line is:
                // load <filename>
                // e.g. load LibraryFile.dat
                String[] parts = line.trim().split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Usage: load <filename>");
                    continue;
                }
                library.load(parts[1]);
            } else if (line.startsWith("exit")) {
                break;
            }
        }
    }
}
