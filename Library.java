import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;

/**
 * A library management class. Has a simple shell that users can interact with
 * to add/remove/checkout/list books in the library.
 * Also allows saving the library state to a file and reloading it from the
 * file.
 */
public class Library {

    // Books keyed by ISBN, so lookups by ISBN are O(1) on average
    private final Map<String, Book> books = new HashMap<>();
    // Extra indexes so title and author searches do not have to scan every book
    private final Map<String, List<Book>> byTitle = new HashMap<>();
    private final Map<String, List<Book>> byAuthor = new HashMap<>();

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
     * @throws IllegalArgumentException if the ISBN is used by a different book or the book is null.
     */
    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }

        Book existing = books.get(book.getIsbn());
        if (existing == null) {
            books.put(book.getIsbn(), book);
            byTitle.computeIfAbsent(book.getTitle(), k -> new ArrayList<>()).add(book);
            byAuthor.computeIfAbsent(book.getAuthor(), k -> new ArrayList<>()).add(book);
        } else if (existing.equals(book)) {
            existing.addCopies(book.getNumberOfCopies());
        } else {
            throw new IllegalArgumentException(book.getIsbn() + " already belongs to a different book");
        }
    }

    /**
     * Removes a book (all of its copies) from the library.
     * Assumption: a book cannot be removed while any copy is checked out.
     * Big-O: O(k), where k is the number of books sharing its title or author
     *
     * @throws NoSuchElementException if no book has this ISBN.
     * @throws IllegalStateException  if a copy is checked out.
     */
    public void removeBook(String isbn) {
        Book book = findByISBN(isbn);
        if (book.getAvailableCopies() < book.getNumberOfCopies()) {
            throw new IllegalStateException("Cannot remove " + isbn + " while copies are checked out");
        }
        books.remove(isbn);
        byTitle.get(book.getTitle()).remove(book);
        byAuthor.get(book.getAuthor()).remove(book);
    }

    /**
     * Checks out the given book from the library. Throw the appropriate
     * exception if book doesnt exist or there are no more copies available.
     * Big-O: O(1) average
     * 
     * @throws NoSuchElementException if no book matches the ISBN
     */
    public void checkout(String isbn) {
        Book book = findByISBN(isbn);
        book.checkout();
    }

    /**
     * Returns a book to the library through its ISBN.
     * Big-O: O(1) average
     * 
     * @throws NoSuchElementException if no book matches the ISBN
     */
    public void returnBook(String isbn) {
        Book book = findByISBN(isbn);
        book.checkin();
    }

    /**
     * Finds this book in the library. Throws appropriate exception if the book
     * doesnt exist.
     * Assumption: searches are exact and case sensitive. If two editions share a
     * title and author, the one added first is returned.
     * Big-O: O(k), where k is the number of books with this title
     *
     * @throws NoSuchElementException if no book matches.
     */
    public Book findByTitleAndAuthor(String title, String author) {
        for (Book book : byTitle.getOrDefault(title, Collections.emptyList())) {
            if (book.getAuthor().equals(author)) {
                return book;
            }
        }
        throw new NoSuchElementException("No book titled " + title + " by " + author);
    }

    /**
     * @return every book with this title, or an empty list if there are none.
     *         Big-O: O(k), where k is the number of matches
     */
    public List<Book> findByTitle(String title) {
        return new ArrayList<>(byTitle.getOrDefault(title, Collections.emptyList()));
    }

    /**
     * @return every book by this author, or an empty list if there are none.
     *         Big-O: O(k), where k is the number of matches
     */
    public List<Book> findByAuthor(String author) {
        return new ArrayList<>(byAuthor.getOrDefault(author, Collections.emptyList()));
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
     * @return the books with at least one copy available, sorted by title.
     *         Big-O: O(n log n), where n is the number of books
     */
    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.getAvailableCopies() > 0) {
                available.add(book);
            }
        }
        available.sort(Comparator.comparing(Book::getTitle));
        return available;
    }

    /**
     * Saves the contents of this library to the given file.
     * Big-O: O(n), where n is the number of books
     * 
     */
    public void save(String filename) {
        List<String> rows = new ArrayList<>();
        for (Book b : books.values()) {
            rows.add(escape(b.getTitle()) + "," + escape(b.getAuthor()) + "," + escape(b.getIsbn()) + ","
                    + b.getPublicationYear() + "," + b.getNumberOfCopies() + ","
                    + b.getAvailableCopies());
        }
        try {
            Files.write(Paths.get(filename), rows, StandardCharsets.UTF_8);
            System.out.println("Saved to " + filename);
        } catch (IOException | InvalidPathException e) {
            System.out.println("Error: could not save file " + filename);
        }
    }

    /**
     * Loads the contents of this library from the given file. All existing data
     * in this library is cleared before loading from the file.
     * Big-O: O(n), where n is the number of lines in the file
     */
    public void load(String filename) {
        List<String> rows;
        try {
            // Read the whole file first so a failed read leaves the library untouched
            rows = Files.readAllLines(Paths.get(filename), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException e) {
            System.out.println("Error: could not load file " + filename);
            return;
        }
        books.clear();
        byTitle.clear();
        byAuthor.clear();
        int lineNum = 0;
        for (String line : rows) {
            lineNum++;
            String row = line.trim();
            if (row.isEmpty())
                continue;
            String[] f = row.split(",");
            if (f.length != 6) {
                System.out.println("Skipping bad line " + lineNum);
                continue;
            }
            try {
                Book b = new Book(unescape(f[0]), unescape(f[1]), unescape(f[2]),
                        Integer.parseInt(f[3]), Integer.parseInt(f[4]));
                int available = Integer.parseInt(f[5]);
                // a saved file never repeats an ISBN or has impossible counts
                if (books.containsKey(b.getIsbn()) || available < 0 || available > b.getNumberOfCopies()) {
                    throw new IllegalArgumentException("invalid book entry");
                }
                b.setAvailableCopies(available);
                addBook(b);
            } catch (IllegalArgumentException e) {
                System.out.println("Skipping bad line " + lineNum);
            }
        }
        System.out.println("Loaded from " + filename);
    }

    // Commas separate the fields in a saved file, so commas inside a field are stored as %2C
    private static String escape(String field) {
        return field.replace("%", "%25").replace(",", "%2C");
    }

    private static String unescape(String field) {
        return field.replace("%2C", ",").replace("%25", "%");
    }

    private static void printBooks(List<Book> found) {
        if (found.isEmpty()) {
            System.out.println("No books found");
        }
        for (Book b : found) {
            System.out.println(b.getTitle() + " by " + b.getAuthor() + ", ISBN: " + b.getIsbn()
                    + ", year: " + b.getPublicationYear() + ", copies: " + b.getNumberOfCopies()
                    + ", available: " + b.getAvailableCopies());
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Library library = new Library();

        while (true) {
            System.out.print("library> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String[] parts = scanner.nextLine().trim().split("\\s+");
            String command = parts[0];
            if (command.equals("add")) {
                // The format of the line is
                // add title author isbn publicationYear numberOfCopies
                // e.g. add Star_Trek Gene_Roddenberry ISBN-1234 1965 10
                // NOTE: If a book already exists in the library, then the number of copies
                // should be incremented by this amount.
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
            } else if (command.equals("remove")) {
                // remove <isbn>
                if (parts.length != 2) {
                    System.out.println("Usage: remove <isbn>");
                    continue;
                }
                try {
                    library.removeBook(parts[1]);
                    System.out.println("Removed " + parts[1]);
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (command.equals("checkout")) {
                // The format of the line is
                // checkout isbn
                // e.g. checkout ISBN-1234
                // NOTE: If the book doesnt exist in the library, then the code should print an
                // error.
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
            } else if (command.equals("findByTitleAndAuthor")) {
                // The format of the line is
                // findByTitleAndAuthor <title> <author>
                // e.g. findByTitleAndAuthor Star_Trek Gene_Roddenberry
                // NOTE: If the book doesnt exist in the library, then the code should print an
                // error.
                // If the book exists in the library, this code should print the ISBN, number of
                // copies in the library, and the number of copies availabvle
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
            } else if (command.equals("findByTitle")) {
                // findByTitle <title>
                if (parts.length != 2) {
                    System.out.println("Usage: findByTitle <title>");
                    continue;
                }
                printBooks(library.findByTitle(parts[1]));
            } else if (command.equals("findByAuthor")) {
                // findByAuthor <author>
                if (parts.length != 2) {
                    System.out.println("Usage: findByAuthor <author>");
                    continue;
                }
                printBooks(library.findByAuthor(parts[1]));
            } else if (command.equals("available")) {
                // lists every book that can be checked out right now
                printBooks(library.getAvailableBooks());
            } else if (command.equals("return")) {
                // Format of the line is
                // return <isbn>
                // e.g. return ISBN-1234
                // NOTE: If the book was never checked out, this code should print an error.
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
            } else if (command.equals("list")) {
                // Format of the line is
                // list <isnb>
                // e.g. list ISBN-1234
                // NOTE: This code should print out the number of copies in the library and the
                // number of copies available.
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
            } else if (command.equals("save")) {
                // Format of the line is
                // save <filename>
                // e.g. save LbraryFile.dat
                if (parts.length != 2) {
                    System.out.println("Usage: save <filename>");
                    continue;
                }
                library.save(parts[1]);
            } else if (command.equals("load")) {
                // Format of the line is:
                // load <filename>
                // e.g. load LibraryFile.dat
                if (parts.length != 2) {
                    System.out.println("Usage: load <filename>");
                    continue;
                }
                library.load(parts[1]);
            } else if (command.equals("exit")) {
                break;
            } else if (!command.isEmpty()) {
                System.out.println("Unknown command: " + command);
                System.out.println("Commands: add, remove, checkout, return, list, available, findByTitle, "
                        + "findByAuthor, findByTitleAndAuthor, save, load, exit");
            }
        }
        scanner.close();
    }
}