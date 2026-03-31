package ru.senla.web.mapper;

import features.books.Book;
import ru.senla.web.dto.book.BookDto;
import ru.senla.web.dto.book.BookUpsertDto;

public final class BookMapper {

    private BookMapper() {
    }

    public static BookDto toDto(Book b) {
        if (b == null) return null;

        BookDto dto = new BookDto();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setAuthor(b.getAuthor());
        dto.setPrice(b.getPrice());
        dto.setStatus(b.getStatus());
        dto.setReleaseDate(b.getReleaseDate());
        dto.setAddedDate(b.getAddedDate());
        dto.setDescription(b.getDescription());
        return dto;
    }

    public static Book fromUpsert(BookUpsertDto dto) {
        if (dto == null) return null;

        return new Book(
                dto.getTitle(),
                dto.getAuthor(),
                dto.getPrice(),
                dto.getStatus(),
                dto.getReleaseDate(),
                dto.getAddedDate(),
                dto.getDescription()
        );
    }

    public static Book fromUpsert(long id, BookUpsertDto dto) {
        if (dto == null) return null;

        return new Book(
                id,
                dto.getTitle(),
                dto.getAuthor(),
                dto.getPrice(),
                dto.getStatus(),
                dto.getReleaseDate(),
                dto.getAddedDate(),
                dto.getDescription()
        );
    }
}