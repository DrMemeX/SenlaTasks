package ru.senla.web.controller.admin;

import features.books.Book;
import features.books.BookService;
import features.requests.Request;
import features.requests.RequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import ru.senla.web.dto.request.RequestDto;
import ru.senla.web.dto.request.RequestUpsertDto;
import ru.senla.web.mapper.RequestMapper;

import java.util.List;

@RestController
@RequestMapping("/api/admin/requests")
public class AdminRequestController {

    private final RequestService requestService;
    private final BookService bookService;

    public AdminRequestController(RequestService requestService, BookService bookService) {
        this.requestService = requestService;
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<RequestDto>> getAll() {
        List<RequestDto> requests = requestService.getAllRequestsWithDetails().stream()
                .map(RequestMapper::toDto)
                .toList();
        return ResponseEntity.ok(requests);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RequestDto> getById(@PathVariable long id) {
        Request request = requestService.getRequestById(id);
        return ResponseEntity.ok(RequestMapper.toDto(request));
    }

    @GetMapping("/by-book")
    public ResponseEntity<RequestDto> getByBookId(@RequestParam long bookId) {
        Book book = bookService.getBookById(bookId);
        Request request = requestService.findRequestByBook(book);
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Request not found for book id " + bookId);
        }
        return ResponseEntity.ok(RequestMapper.toDto(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable long id,
                                       @RequestBody RequestUpsertDto dto) {
        if (dto.getResolved() != null) {
            requestService.setResolved(id, dto.getResolved());
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        requestService.deleteRequest(id);
        return ResponseEntity.noContent().build();
    }
}