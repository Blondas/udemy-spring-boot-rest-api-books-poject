package com.chacaroja.books.controller;

import com.chacaroja.books.entity.Book;
import com.chacaroja.books.exception.BookNotFoundException;
import com.chacaroja.books.request.BookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Tag(name="Books", description = "Book management API")
@RestController
@RequestMapping("/api/books")
public class BookController {
    private final List<Book> books = new ArrayList<>();

    public BookController() {
        initializeBooks();
    }

    private void initializeBooks() {
        books.addAll(List.of(
            new Book(1, "title 1", "1984", "George Orwell", 1),
            new Book(2, "title 2", "To Kill a Mockingbird", "Harper Lee", 3),
            new Book(3,"title 3", "The Great Gatsby", "F. Scott Fitzgerald", 3)
        ));
    }

    @Operation(summary = "Get books by category", description = "Retrieve a list of books")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<Book> getBooks(@Parameter(description = "Optional query parameter")
                               @RequestParam(required = false) @Size(min=1, max =100) String category) {
        if (category == null || category.isEmpty()) {
            return books;
        }
        return books
                .stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    @Operation(summary = "Get book by id", description = "Retrieve a book by its ID")
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public Book getBookById(@Parameter(description = "Id of the book to be retrieve")
                                  @PathVariable @Min(1) int id) {
        return books.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElseThrow(
                        () -> new BookNotFoundException("Book with id " + id + " not found")
                );
    }

    @Operation(summary = "Create a new book", description = "Add a new book to the collection")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/create")
    public void createBook(@Valid @RequestBody BookRequest bookRequest) {
        int id = books.isEmpty() ? 1 : books.getLast().getId() + 1;

        Book book = convertToBook(id, bookRequest);

        books.add(book);
    }

    @Operation(summary = "Update an existing book", description = "Update the details of an existing book by its ID")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PutMapping("/{id}")
    public Book updateBook(@Parameter(description = "Id of the book to be updated")
                               @PathVariable @Min(1) int id, @Valid @RequestBody BookRequest bookRequest) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == id) {
                Book book = convertToBook(id, bookRequest);
                books.set(i, book);
                return book;
            }
        }
        throw new BookNotFoundException("Book with id " + id + " not found");
    }

    @Operation(summary = "Delete a book", description = "Remove a book from the collection by its ID")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteBook(@Parameter(description = "Id of the book to be deleted")
                               @PathVariable @Min(1) int id) {
        books.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElseThrow(
                        () -> new BookNotFoundException("Book with id " + id + " not found")
                );

        books.removeIf(b -> b.getId() == id);
    }

    private Book convertToBook(int id, BookRequest bookRequest) {
        return new Book(
                id,
                bookRequest.getTitle(),
                bookRequest.getAuthor(),
                bookRequest.getCategory(),
                bookRequest.getRating()
        );
    }
}
