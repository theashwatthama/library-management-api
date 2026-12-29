package com.example.library.Controller;

import com.example.library.TestContainerConfiguration;
import com.example.library.dto.AuthorDTO;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Import(TestContainerConfiguration.class)
class AuthorControllerTestIntegrationTest  {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    private AuthorEntity author;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();

        author = new AuthorEntity();
        author.setName("Preet");
        author.setEmail("preet@gmail.com");
        author.setBio("Software Engineering Author");

        author = authorRepository.saveAndFlush(author);
    }

    @Test
    void testGetAuthorById_WhenAuthorExists_thenReturnAuthor(){
        webTestClient.get()
                .uri("/author/{id}", author.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.id").isEqualTo(author.getId())
                .jsonPath("$.data.name").isEqualTo(author.getName())
                .jsonPath("$.data.email").isEqualTo(author.getEmail());
    }

    @Test
    void testGetAllAuthor_WhenAuthorsExists_ThenReturnAuthors(){

        webTestClient.get()
                .uri("/author")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].name").isEqualTo("Preet");
    }

    @Test
    void testCreateAuthor_WhenValidAuthor_thenCreateAuthor(){
        AuthorDTO authorDTO = new AuthorDTO();
        authorDTO.setName("James");
        authorDTO.setEmail("james@gmail.com");
        authorDTO.setBio("Java Author");

        webTestClient.post()
                .uri("/author")
                .bodyValue(authorDTO)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.data.id").exists()
                .jsonPath("$.data.name").isEqualTo("James")
                .jsonPath("$.data.email").isEqualTo("james@gmail.com");

        assertThat(authorRepository.count()).isEqualTo(2);
    }

    @Test
    void testCreateAuthor_WhenEmailInvalid_ThenReturnBadRequest() {

        AuthorDTO authorDto = new AuthorDTO();

        authorDto.setName("James");
        authorDto.setEmail("invalid-email");

        webTestClient.post()
                .uri("/author")
                .bodyValue(authorDto)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.apiError.message")
                .isEqualTo("Failed To Validate");

        assertThat(authorRepository.count()).isEqualTo(1);
    }

    @Test
    void testCreateAuthor_WhenEmailAlreadyExists_ThenReturnConflict() {

        AuthorDTO authorDto = new AuthorDTO();

        authorDto.setName("James");
        authorDto.setEmail(author.getEmail());

        webTestClient.post()
                .uri("/author")
                .bodyValue(authorDto)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.apiError.message").exists();

        assertThat(authorRepository.count()).isEqualTo(1);
    }

    @Test
    void testUpdateAuthor_WhenValidAuthor_ThenUpdateAuthor() {

        AuthorDTO authorDto = new AuthorDTO();

        authorDto.setName("Updated Preet");
        authorDto.setEmail(author.getEmail());
        authorDto.setBio("Updated Bio");

        webTestClient.put()
                .uri("/author/{id}", author.getId())
                .bodyValue(authorDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.name").isEqualTo("Updated Preet")
                .jsonPath("$.data.bio").isEqualTo("Updated Bio");

        AuthorEntity updatedAuthor =
                authorRepository.findById(author.getId()).orElseThrow();

        assertThat(updatedAuthor.getName())
                .isEqualTo("Updated Preet");
    }

    @Test
    void testSearchAuthor_WhenNameMatches_ThenReturnAuthors() {

        webTestClient.get()
                .uri("/author/search?name=preet")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(1)
                .jsonPath("$.data[0].name").isEqualTo("Preet");
    }

    @Test
    void testSearchAuthor_WhenNameDoesNotMatch_ThenReturnEmptyList() {

        webTestClient.get()
                .uri("/author/search?name=unknown")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.data.length()").isEqualTo(0);
    }

    @Test
    void testDeleteAuthor_WhenAuthorExists_ThenDeleteAuthor() {

        webTestClient.delete()
                .uri("/author/{id}", author.getId())
                .exchange()
                .expectStatus().isNoContent();

        assertThat(authorRepository.existsById(author.getId()))
                .isFalse();
    }

    @Test
    void testDeleteAuthor_WhenAuthorNotFound_ThenReturnNotFound() {

        webTestClient.delete()
                .uri("/author/{id}", Long.MAX_VALUE)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.apiError.message")
                .isEqualTo("Author not found with id: " + Long.MAX_VALUE);
    }

    @Test
    void testDeleteAuthor_WhenBooksAssigned_ThenReturnConflict() {

        // GIVEN
        BookEntity book = new BookEntity();

        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");
        book.setPrice(new BigDecimal("500.00"));
        book.setPublishedDate(LocalDate.of(2008, 8, 1));
        book.setAuthor(author);

        bookRepository.saveAndFlush(book);

        // WHEN & THEN
        webTestClient.delete()
                .uri("/author/{id}", author.getId())
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.apiError.message")
                .isEqualTo(
                        "Cannot delete author because books are assigned to this author"
                );

        assertThat(authorRepository.existsById(author.getId()))
                .isTrue();
    }
}