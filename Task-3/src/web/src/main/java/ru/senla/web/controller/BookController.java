package ru.senla.web.controller;

import features.books.Book;
import features.books.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.senla.web.dto.book.BookDto;
import ru.senla.web.dto.book.BookUpsertDto;
import ru.senla.web.mapper.BookMapper;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookDto> getAll() {
        return bookService.getAllBooks().stream()
                .map(BookMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    public BookDto getById(@PathVariable long id) {
        Book b = bookService.getBookById(id);
        return BookMapper.toDto(b);
    }

    @GetMapping("/by-title")
    public BookDto getByTitle(@RequestParam String title) {
        Book b = bookService.getBookByTitle(title);
        return BookMapper.toDto(b);
    }

    @GetMapping("/by-title-author")
    public BookDto getByTitleAndAuthor(@RequestParam String title,
                                       @RequestParam String author) {
        Book b = bookService.getBookByTitleAndAuthor(title, author);
        return BookMapper.toDto(b);
    }

    @PostMapping
    public ResponseEntity<Void> add(@Valid @RequestBody BookUpsertDto dto) {
        Book book = BookMapper.fromUpsert(dto);
        bookService.addBook(book);
        return ResponseEntity.status(201).build();
    }


    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable long id,
                                       @Valid @RequestBody BookUpsertDto dto) {
        Book book = BookMapper.fromUpsert(id, dto);
        bookService.updateBook(book);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}