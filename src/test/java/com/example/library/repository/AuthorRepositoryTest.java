package com.example.library.repository;

import com.example.library.AbstractConfigurationClass;
import com.example.library.TestContainerConfiguration;
import com.example.library.entity.AuthorEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;


class AuthorRepositoryTest extends AbstractConfigurationClass {

    @Autowired
    private AuthorRepository authorRepository;

     private AuthorEntity author;

    @BeforeEach
    void setUp(){
        author=AuthorEntity.builder()
                .name("Preet")
                .email("preet@gmail.com")
                .bio("Software Engineering Author")
                .build();
    }

    @Test
    void testFindByName_WhenNameMatches_thenReturnAuthor(){
        authorRepository.saveAndFlush(author);

        List<AuthorEntity> authors = authorRepository.findByNameContainingIgnoreCase("PrEEt");

        assertThat(authors).isNotEmpty();
        assertThat(authors.get(0).getName()).isEqualTo("Preet");

    }

    @Test
    void  testFindByName_whenNameDoesNotExists_thenReturnEmptyList(){
        authorRepository.saveAndFlush(author);
        List<AuthorEntity> authors = authorRepository.findByNameContainingIgnoreCase("Supreet");
        assertThat(authors).isEmpty();
    }





}