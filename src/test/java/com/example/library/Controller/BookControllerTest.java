package com.example.library.Controller;

import com.example.library.TestContainerConfiguration;
import com.example.library.dto.BookDTO;
import com.example.library.entity.AuthorEntity;
import com.example.library.entity.BookEntity;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Import(TestContainerConfiguration.class)
class BookControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    private AuthorEntity author;
    private BookEntity book;
    private BookDTO bookDTO;


    @BeforeEach
    void setUp() {

        bookRepository.deleteAll();
        authorRepository.deleteAll();

        author = new AuthorEntity();
        author.setName("Preet");
        author.setEmail("preet@gmail.com");

        author = authorRepository.saveAndFlush(author);

        book = new BookEntity();
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");
        book.setPrice(BigDecimal.valueOf(500));
        book.setPublishedDate(LocalDate.of(2008, 8, 1));
        book.setAuthor(author);

        book = bookRepository.saveAndFlush(book);

        bookDTO = new BookDTO(
                null,
                "Effective Java",
                "9780134685991",
                LocalDate.of(2018, 1, 1),
                BigDecimal.valueOf(700),
                author.getId()
        );
    }

    @Test
    void testCreateBook_whenValidBook_thenCreateBook() {

        webTestClient.post()
                .uri("/book")
                .bodyValue(bookDTO)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.data.id").exists()
                .jsonPath("$.data.title").isEqualTo(bookDTO.getTitle())
                .jsonPath("$.data.isbn").isEqualTo(bookDTO.getIsbn());

        assertThat(bookRepository.count()).isEqualTo(2);
    }

    @Test
    void testCreateBook_whenInvalidPrice_thenBadRequest() {

        bookDTO.setPrice(BigDecimal.ZERO);

        webTestClient.post()
                .uri("/book")
                .bodyValue(bookDTO)
                .exchange()
                .expectStatus().isBadRequest();

        assertThat(bookRepository.count()).isEqualTo(1);
    }

    @Test
    void testCreateBook_whenAuthorNotFound_thenNotFound() {

        bookDTO.setAuthorId(Long.MAX_VALUE);

        webTestClient.post()
                .uri("/book")
                .bodyValue(bookDTO)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testGetAllBooks_thenReturnBookList() {

        webTestClient.get()
                .uri("/book")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].title").isEqualTo(book.getTitle());
    }

    @Test
    void testGetBookById_whenValidId_thenReturnBook() {

        webTestClient.get()
                .uri("/book/{id}", book.getId())
                .exchange()
                .expectStatus().isFound()
                .expectBody()
                .jsonPath("$.data.id").isEqualTo(book.getId())
                .jsonPath("$.data.title").isEqualTo(book.getTitle());
    }

    @Test
    void testGetBookById_whenInvalidId_thenNotFound() {

        webTestClient.get()
                .uri("/book/{id}", Long.MAX_VALUE)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testUpdateBook_whenValidId_thenUpdateBook() {

        webTestClient.put()
                .uri("/book/{id}", book.getId())
                .bodyValue(bookDTO)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.title").isEqualTo(bookDTO.getTitle());

        BookEntity updatedBook =
                bookRepository.findById(book.getId()).orElseThrow();

        assertThat(updatedBook.getTitle())
                .isEqualTo(bookDTO.getTitle());
    }

    @Test
    void testUpdateBook_whenInvalidId_thenNotFound() {

        webTestClient.put()
                .uri("/book/{id}", Long.MAX_VALUE)
                .bodyValue(bookDTO)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testDeleteBook_whenValidId_thenDeleteBook() {

        webTestClient.delete()
                .uri("/book/{id}", book.getId())
                .exchange()
                .expectStatus().isNoContent();

        assertThat(bookRepository.existsById(book.getId()))
                .isFalse();
    }

    @Test
    void testDeleteBook_whenInvalidId_thenNotFound() {

        webTestClient.delete()
                .uri("/book/{id}", Long.MAX_VALUE)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testAssignAuthor_whenValidIds_thenAssignAuthor() {

        AuthorEntity newAuthor = new AuthorEntity();
        newAuthor.setName("Alex");
        newAuthor.setEmail("alex@gmail.com");

        newAuthor = authorRepository.saveAndFlush(newAuthor);

        webTestClient.patch()
                .uri("/book/{bookid}/author/{authorid}",
                        book.getId(), newAuthor.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.authorId")
                .isEqualTo(newAuthor.getId());

        assertThat(bookRepository.findByAuthorId(newAuthor.getId()))
                .extracting(BookEntity::getId)
                .containsExactly(book.getId());
    }

    @Test
    void testAssignAuthor_whenBookNotFound_thenNotFound() {

        webTestClient.patch()
                .uri("/book/{bookid}/author/{authorid}",
                        Long.MAX_VALUE, author.getId())
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testAssignAuthor_whenAuthorNotFound_thenNotFound() {

        webTestClient.patch()
                .uri("/book/{bookid}/author/{authorid}",
                        book.getId(), Long.MAX_VALUE)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testSearchBook_whenTitleMatches_thenReturnBooks() {

        webTestClient.get()
                .uri("/book/search?title=clean")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].title").isEqualTo(book.getTitle());
    }

    @Test
    void testSearchBook_whenTitleNotFound_thenEmptyList() {

        webTestClient.get()
                .uri("/book/search?title=unknown")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data").isEmpty();
    }

    @Test
    void testPublishedAfter_whenMatchingDate_thenReturnBooks() {

        webTestClient.get()
                .uri("/book/published-after?date=2000-01-01")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1);
    }

    @Test
    void testPublishedAfter_whenSameDate_thenEmptyList() {

        webTestClient.get()
                .uri("/book/published-after?date=2008-08-01")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data").isEmpty();
    }

    @Test
    void testGetBooksByAuthor_whenValidAuthor_thenReturnBooks() {

        webTestClient.get()
                .uri("/book/author/{authorid}", author.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].title").isEqualTo(book.getTitle());
    }

    @Test
    void testGetBooksByAuthor_whenNoBooks_thenEmptyList() {

        webTestClient.get()
                .uri("/book/author/{authorid}", Long.MAX_VALUE)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data").isEmpty();
    }



}