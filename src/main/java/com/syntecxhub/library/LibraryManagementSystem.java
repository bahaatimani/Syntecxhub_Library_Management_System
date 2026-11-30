package com.syntecxhub.library;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
public class LibraryManagementSystem {


    private static final int MAX_TEXT_LENGTH = 120;

    private static final Path DATA_FILE = Path.of("library.properties");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Book> books = loadBooks();
        boolean running = true;

        while (running) {
            System.out.println("\n1. Add a book");
            System.out.println("2. Remove a book");
            System.out.println("3. Search books");
            System.out.println("4. View all books");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addBook(scanner, books);
                case "2" -> removeBook(scanner, books);
                case "3" -> searchBooks(scanner, books);
                case "4" -> listBooks(books);
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Please enter 1, 2, 3, or 0.");
            }
        }

        scanner.close();
        System.out.println("Goodbye!");
    }

    private static void addBook(Scanner scanner, List<Book> books) {
        String title = readRequired(scanner, "Title");
        String author = readRequired(scanner, "Author");

        System.out.print("ISBN (optional; press Enter to skip): ");
        String isbn = scanner.nextLine().trim();
        String normalizedIsbn = isbn.replaceAll("[\\s-]", "")
                .toUpperCase(Locale.ROOT);

        if (!normalizedIsbn.isEmpty()
                && !isValidIsbnFormat(normalizedIsbn)) {
            System.out.println("Enter a 10- or 13-character ISBN, or leave it blank.");
            return;
        }

        if (!normalizedIsbn.isEmpty()) {
            for (Book book : books) {
                String existingIsbn = book.getIsbn()
                        .replaceAll("[\\s-]", "")
                        .toUpperCase(Locale.ROOT);

                if (existingIsbn.equals(normalizedIsbn)) {
                    System.out.println("A book with that ISBN is already in the catalogue.");
                    return;
                }
            }
        }

        books.add(new Book(title, author, normalizedIsbn));
        saveBooks(books);
        System.out.println("Book added.");
    }



    private static String readRequired(Scanner scanner, String label) {
        while (true) {
            System.out.print(label + ": ");
            String value = scanner.nextLine().trim();

            if (value.isEmpty()) {
                System.out.println(label + " cannot be blank.");
            } else if (value.length() > MAX_TEXT_LENGTH) {
                System.out.println(label + " must be 120 characters or fewer.");
            } else {
                return value;
            }
        }
    }




    private static void listBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("The catalogue is empty.");
            return;
        }

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            System.out.println((i + 1) + ". " + book.getTitle()
                    + " by " + book.getAuthor()
                    + " (ISBN: " + (book.getIsbn().isEmpty() ? "not provided" : book.getIsbn()) + ")");
        }
    }




    private static void removeBook(Scanner scanner, List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("The catalogue is empty.");
            return;
        }

        listBooks(books);
        System.out.print("Enter the book number to remove (0 to cancel): ");
        String input = scanner.nextLine().trim();

        int number;
        try {
            number = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
            return;
        }

        if (number == 0) {
            System.out.println("Removal cancelled.");
        } else if (number < 1 || number > books.size()) {
            System.out.println("That book number is not in the list.");
        } else {
            Book removed = books.remove(number - 1);
            saveBooks(books);
            System.out.println("Removed: " + removed.getTitle());
        }
    }


    private static void searchBooks(Scanner scanner, List<Book> books) {
        System.out.print("Search by title, author, or ISBN: ");
        String query = scanner.nextLine().trim().toLowerCase(Locale.ROOT);

        if (query.isEmpty()) {
            System.out.println("Enter a search term.");
            return;
        }

        boolean found = false;

        for (Book book : books) {
            if (book.getTitle().toLowerCase(Locale.ROOT).contains(query)
                    || book.getAuthor().toLowerCase(Locale.ROOT).contains(query)
                    || book.getIsbn().toLowerCase(Locale.ROOT).contains(query)) {
                System.out.println(book.getTitle() + " by " + book.getAuthor()
                        + " (ISBN: " + (book.getIsbn().isEmpty() ? "not provided" : book.getIsbn()) + ")");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching books found.");
        }
    }



    private static List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();

        if (Files.notExists(DATA_FILE)) {
            return books;
        }

        Properties savedData = new Properties();

        try (Reader reader = Files.newBufferedReader(DATA_FILE)) {
            savedData.load(reader);

            int bookCount = Integer.parseInt(
                    savedData.getProperty("book.count", "0")
            );

            for (int i = 0; i < bookCount; i++) {
                String prefix = "book." + i + ".";
                String title = savedData.getProperty(prefix + "title");
                String author = savedData.getProperty(prefix + "author");
                String isbn = savedData.getProperty(prefix + "isbn", "");

                if (title != null && author != null) {
                    books.add(new Book(title, author, isbn));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read saved books: " + e.getMessage());
        }

        return books;
    }




    private static void saveBooks(List<Book> books) {
        Properties savedData = new Properties();
        savedData.setProperty("book.count", String.valueOf(books.size()));

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            String prefix = "book." + i + ".";

            savedData.setProperty(prefix + "title", book.getTitle());
            savedData.setProperty(prefix + "author", book.getAuthor());
            savedData.setProperty(prefix + "isbn", book.getIsbn());
        }

        try (Writer writer = Files.newBufferedWriter(DATA_FILE)) {
            savedData.store(writer, "Library catalogue");
        } catch (IOException e) {
            System.out.println("Could not save books: " + e.getMessage());
        }
    }



    private static boolean isValidIsbnFormat(String isbn) {
        return isbn.matches("\\d{13}") || isbn.matches("\\d{9}[\\dX]");
    }



}