package com.rikkei.library.service;
import com.rikkei.library.entity.Book;
import com.rikkei.library.exception.BookNotFoundException;
import com.rikkei.library.repository.BookRepository;
import lombok.extern.slf4j.Slf4j; // Thêm import của Slf4j
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAllBooks() {
        log.debug("Thực hiện gọi API lấy toàn bộ danh sách sách.");

        List<Book> books = bookRepository.findAll();

        log.info("Lấy danh sách sách thành công. Tổng số lượng: {}", books.size());
        return books;
    }

    public Book getBookById(Long id) {
        log.debug("Thực hiện tìm kiếm sách với ID = {}", id);

        return bookRepository.findById(id)
                .map(book -> {
                    // INFO: Log khi tìm thấy kết quả thành công
                    log.info("Tìm thấy cuốn sách thành công với ID = {}", id);
                    return book;
                })
                .orElseThrow(() -> {
                    // ERROR: Log message lỗi khi xảy ra ngoại lệ
                    log.error("Không tìm thấy cuốn sách nào có ID = {}", id);
                    return new BookNotFoundException(id);
                });
    }

    public Book createBook(Book book) {
        log.debug("Bắt đầu tạo sách mới với dữ liệu đầu vào: {}", book);

        Book savedBook = bookRepository.save(book);

        log.info("Tạo sách thành công! ID cuốn sách mới: {}", savedBook.getId());
        return savedBook;
    }

    public Book updateBook(Long id, Book book) {
        log.debug("Yêu cầu cập nhật toàn bộ thông tin sách cho ID = {}. Dữ liệu mới: {}", id, book);
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Cập nhật thất bại. Không tìm thấy sách có ID = {}", id);
                    return new BookNotFoundException(id);
                });

        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setCategory(book.getCategory());
        existing.setQuantity(book.getQuantity());

        Book updatedBook = bookRepository.save(existing);
        log.info("Cập nhật toàn bộ thông tin sách thành công cho ID = {}", id);
        return updatedBook;
    }

    public Book patchBook(Long id, Book book) {
        log.debug("Yêu cầu cập nhật một phần thông tin sách cho ID = {}. Dữ liệu: {}", id, book);
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Patch thất bại. Không tìm thấy sách có ID = {}", id);
                    return new BookNotFoundException(id);
                });

        if (book.getTitle() != null) existing.setTitle(book.getTitle());
        if (book.getAuthor() != null) existing.setAuthor(book.getAuthor());
        if (book.getCategory() != null) existing.setCategory(book.getCategory());
        if (book.getQuantity() != null) existing.setQuantity(book.getQuantity());

        Book patchedBook = bookRepository.save(existing);
        log.info("Cập nhật một phần thông tin sách thành công cho ID = {}", id);
        return patchedBook;
    }

    public void deleteBook(Long id) {
        log.debug("Yêu cầu xóa cuốn sách có ID = {}", id);
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Xóa thất bại. Không tìm thấy sách có ID = {}", id);
                    return new BookNotFoundException(id);
                });

        bookRepository.delete(existing);
        log.info("Xóa thành công cuốn sách có ID = {}", id);
    }
}