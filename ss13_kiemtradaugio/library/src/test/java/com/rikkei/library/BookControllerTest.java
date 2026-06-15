package com.rikkei.library;

import com.rikkei.library.controller.BookController;
import com.rikkei.library.entity.Book;
import com.rikkei.library.exception.BookNotFoundException;
import com.rikkei.library.exception.GlobalExceptionHandler;
import com.rikkei.library.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean; // Cập nhật thư viện Mock mới của Spring Boot 3.4+
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {BookController.class, GlobalExceptionHandler.class})
public class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Thay thế @MockBean lỗi thời bằng @MockitoBean để không bị gạch ngang cảnh báo
    @MockitoBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAll_shouldReturn200AndList() throws Exception {
        // 1. Mock dữ liệu giả lập: bookService.getAllBooks() trả về 1 list có sách
        Book book = new Book(1L, "Java Programming", "Author A", "IT", 10);
        List<Book> bookList = Arrays.asList(book);

        when(bookService.getAllBooks()).thenReturn(bookList);

        // 2, 3, 4. Thực hiện request và kiểm tra kết quả
        mockMvc.perform(get("/api/books")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Trả về HTTP Status 200
                .andExpect(jsonPath("$.length()").value(1)) // Số lượng sách trong danh sách là 1
                .andExpect(jsonPath("$[0].title").value("Java Programming"));

        verify(bookService, times(1)).getAllBooks();
    }

    @Test
    void getById_found_shouldReturn200() throws Exception {
        // 1. Mock dữ liệu giả lập: bookService.getBookById(1L) trả về 1 Book
        Book book = new Book(1L, "Spring Boot Microservices", "Author B", "IT", 5);

        when(bookService.getBookById(1L)).thenReturn(book);

        // 2, 3, 4. Thực hiện request và kiểm tra kết quả
        mockMvc.perform(get("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Trả về HTTP Status 200
                .andExpect(jsonPath("$.id").value(1)) // Kiểm tra trường id bằng 1
                .andExpect(jsonPath("$.title").value("Spring Boot Microservices"));

        verify(bookService, times(1)).getBookById(1L);
    }

    @Test
    void getById_notFound_shouldReturn404() throws Exception {
        // 1. Mock dữ liệu giả lập: bookService.getBookById(99L) ném ra ngoại lệ BookNotFoundException
        when(bookService.getBookById(99L)).thenThrow(new BookNotFoundException(99L));

        // 2, 3. Thực hiện request và kiểm tra xem GlobalExceptionHandler có bắt được lỗi để trả về 404 không
        mockMvc.perform(get("/api/books/99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Trả về HTTP Status 404 Not Found

        verify(bookService, times(1)).getBookById(99L);
    }
}