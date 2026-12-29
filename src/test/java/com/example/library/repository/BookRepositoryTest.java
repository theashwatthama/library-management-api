package com.example.library.repository;

import com.example.library.AbstractConfigurationClass;
import com.example.library.entity.AuthorEntity;
import com.example.library.entity.BookEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;


class BookRepositoryTest extends AbstractConfigurationClass {



    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private AuthorRepository authorRepository;

    private AuthorEntity author;
    private BookEntity book;

    @BeforeEach
    void setUp(){
        author=AuthorEntity.builder()
                .name("Preet")
                .email("preet@gmail.com")
                .bio("Software Engineering Author")
                .build();
        authorRepository.saveAndFlush(author);

        book=BookEntity.builder()
                .title("Clean Code")
                .isbn("9780132350884")
                .price(new BigDecimal("500.00"))
                .publishedDate(LocalDate.of(2008,8,1))
                .author(author)
                .build();
        bookRepository.saveAndFlush(book);
    }

    @Test
    void testFindByTitle_WhenTitleMatches_thenReturnBooks(){

        List<BookEntity> books=bookRepository.findByTitleContainingIgnoreCase("clean");

        Assertions.assertThat(books).hasSize(1);
        Assertions.assertThat(books.getFirst().getTitle()).isEqualTo(book.getTitle());
    }

    @Test
    void testFindByTittle_WhenTitleDoesNotMatch(){

        List<BookEntity> books=bookRepository.findByTitleContainingIgnoreCase("Unknown");

        Assertions.assertThat(books).isEmpty();

    }

    @Test
    void testFindByPublishedDateAfter_whenBookMatches_thenReturnBooks(){

        LocalDate date = LocalDate.of(2000,1,1);

        List<BookEntity> books = bookRepository.findByPublishedDateAfter(date);

        Assertions.assertThat(books).isNotNull();
        Assertions.assertThat(books.getFirst().getPublishedDate()).isAfter(date);
    }

    @Test
    void testFindByPublishedDateAfter_WhenNoBooksMatches_thenReturnEmptyList() {

        LocalDate date = LocalDate.of(2010, 1, 1);
        List<BookEntity> books = bookRepository.findByPublishedDateAfter(date);

        Assertions.assertThat(books).isEmpty();
    }

    @Test
    void testFindByAuthorId_whenAuthorHaveBooks_thenReturnBooks(){

        List<BookEntity> books = bookRepository.findByAuthorId(author.getId());

        Assertions.assertThat(books).hasSize(1);
        Assertions.assertThat(books.get(0).getAuthor()).isEqualTo(author);

    }

    @Test
    void testFindByAuthorId_WhenAuthorHaveNoBooks_ReturnEmptyList(){

        AuthorEntity newAuthor=AuthorEntity.builder()
                .name("Choco")
                .email("Choco@gmail.com")
                .build();
        authorRepository.saveAndFlush(newAuthor);

        List<BookEntity> books = bookRepository.findByAuthorId(newAuthor.getId());

        Assertions.assertThat(books).isEmpty();
    }

    @Test
    void testExistsByAuthorId_WhenBooksExists_ThenReturnTrue(){
        Long invalidId = Long.MAX_VALUE;

        // WHEN
        boolean exists =
                bookRepository.existsByAuthorId(invalidId);

        // THEN
        Assertions.assertThat(exists).isFalse();
    }

    @Test
    void testExistsByAuthorId_WhenBooksDoNotExist_ThenReturnFalse() {

        // GIVEN
        Long invalidId = Long.MAX_VALUE;

        // WHEN
        boolean exists =
                bookRepository.existsByAuthorId(invalidId);

        // THEN
        Assertions.assertThat(exists).isFalse();
    }
}