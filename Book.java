import java.util.Objects;

/**
 * Encapusulates information about a book.
 * @author Balaji Srinivasan
 */
public class Book {
    private final String title;
    private final String author;
    private final String isbn;
    private final int publicationYear;
    // number of copies in the library
    // NOTE: This is not the number of copies available in the library
    private int numberOfCopies;
    // number of copies that are not checked out
    private int availableCopies;

    /**
     * Constructor. Most properties (except number of copies are read only)
     * @throws IllegalArgumentException if the number of copies is negative.
     */
    public Book(String title, String author, String isbn, int publicationYear, int numberOfCopies) {
        if (numberOfCopies < 0) {
            throw new IllegalArgumentException("Number of copies cannot be negative");
        }
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.publicationYear = publicationYear;
        this.numberOfCopies = numberOfCopies;
        this.availableCopies = numberOfCopies;
    }

    /**
     * @return The title of the book.
     */
    public String getTitle() {
        return title;
    }

    /**
     * @return The author of the book.
     */
    public String getAuthor() {
        return author;
    }

    /**
     * @return the ISBN for this book.
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * @return The publication year of this book.
     */
    public int getPublicationYear() {
        return publicationYear;
    }

    /**
     * @return The number of copies of this book.
     */
    public int getNumberOfCopies() {
        return numberOfCopies;
    }

    /**
     * @return The number of available copies of this book.
     */
    public int getAvailableCopies() {
        return availableCopies;
    }

    /**
     * Sets the number of available copies. Just used for testing.
     * 
     * @throws IllegalArgumentException if the number is invalid, less than 0 or greater than the total number of copies.
     */
    public void setAvailableCopies(int numCopies) {
        if (numCopies < 0 || numCopies > numberOfCopies) {
            throw new IllegalArgumentException("Invalid number of available copies: " + numCopies);
        }
        availableCopies = numCopies;
    }

    /**
     * Adds the given mumber of copies of this book to the library.
     * @throws IllegalArgumentException if the number is negative or the total would be too large.
     */
    public void addCopies(int numCopiesToAdd) {
        if (numCopiesToAdd < 0 || numCopiesToAdd > Integer.MAX_VALUE - numberOfCopies) {
            throw new IllegalArgumentException("Invalid number of copies to add: " + numCopiesToAdd);
        }
        numberOfCopies += numCopiesToAdd;
        availableCopies += numCopiesToAdd;
    }

    /** 
     * Checks out a book (decrements number of copies available in the library)
     * @throws IllegalStateException if no copies are available to check out.
     */
    public void checkout() {
        if (availableCopies <= 0) {
            throw new IllegalStateException("No copies available");
        }
        availableCopies--;
    } 

    /** 
     * Checks in a book into the library.
     * @throws IllegalStateException if no copies have been checked out.
     */
    public void checkin() {
        if (availableCopies >= numberOfCopies) {
            throw new IllegalStateException("No copies have been checked out");
        }
        availableCopies++;
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, author, isbn);
    }

    @Override
    public boolean equals(Object that) {
        // Two books are the same only if the title, author, and ISBN match
        if (this == that) {
            return true;
        }
        if (!(that instanceof Book)) {
            return false;
        }
        Book other = (Book) that;
        return Objects.equals(title, other.title)
                && Objects.equals(author, other.author)
                && Objects.equals(isbn, other.isbn);
    }
}