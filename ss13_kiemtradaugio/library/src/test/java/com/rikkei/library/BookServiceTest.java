package com.rikkei.library;

import com.rikkei.library.entity.Book;
import com.rikkei.library.exception.BookNotFoundException;
import com.rikkei.library.repository.BookRepository;
import com.rikkei.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_returnList() {
        Book book1 = new Book(1L, "Java Programming", "Author A", "IT", 10);
        Book book2 = new Book(2L, "Spring Boot Microservices", "Author B", "IT", 5);

        when(bookRepository.findAll()).thenReturn(Arrays.asList(book1, book2));

        List<Book> result = bookService.getAllBooks();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Java Programming", result.get(0).getTitle());

        verify(bookRepository, times(1)).findAll();
    }

    @Test
    void getBookById_found() {
        Book book = new Book(1L, "Java Programming", "Author A", "IT", 10);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Book result = bookService.getBookById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Java Programming", result.getTitle());

        verify(bookRepository, times(1)).findById(1L);
    }

    @Test
    void getBookById_notFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BookNotFoundException.class, () -> {
            bookService.getBookById(99L);
        });

        verify(bookRepository, times(1)).findById(99L);
    }
}