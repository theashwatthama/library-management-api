package com.example.library.Service;

import com.example.library.advices.ResourceNotFoundException;
import com.example.library.dto.AuthorDTO;
import com.example.library.entity.AuthorEntity;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorRepository authorRepository;

    @Mock
    private BookRepository bookRepository;

    @Spy
    private ModelMapper modelMapper;

    @InjectMocks
    private AuthorService authorService;

    private AuthorEntity mockAuthor;
    private AuthorDTO mockAuthorDto;

    @BeforeEach
    void setUp(){
        mockAuthor=AuthorEntity.builder()
                .id(1L)
                .name("Preet")
                .email("preet@gmail.com")
                .bio("Software Engineering Author")
                .build();
        mockAuthorDto =modelMapper.map(mockAuthor,AuthorDTO.class);
    }

    @Test
    void testGetAuthorById_whenAuthorExists_ThenReturnAuthorDto(){
        when(authorRepository.findById(1L)).thenReturn(Optional.of(mockAuthor));

        AuthorDTO result= authorService.getAutherById(1L);

        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getEmail()).isEqualTo(mockAuthor.getEmail());

        verify(authorRepository).findById(1L);
    }

    @Test
    void testGetAuthorById_WhenAuthorDoesNotExists_TheThrowException(){
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(()->authorService.getAutherById(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Author with id 1 not found");

        verify(authorRepository).findById(1L);

    }

    @Test
    void testGetAllAuthors_WhenAuthorsExists_ReturnAllAuthorsList(){
        when(authorRepository.findAll()).thenReturn(List.of(mockAuthor));

        List<AuthorDTO> authors = authorService.getAllAuthors();

        Assertions.assertThat(authors).hasSize(1);

        Assertions.assertThat(authors.get(0).getName()).isEqualTo(mockAuthor.getName());
        verify(authorRepository).findAll();
    }

    @Test
    void testGetAllAuthors_whenNoAuthorsExists_ThenReturnEmptyList(){
        when(authorRepository.findAll()).thenReturn(List.of());

        List<AuthorDTO> authors = authorService.getAllAuthors();

        assertThat(authors).isEmpty();
        verify(authorRepository).findAll();
    }

    @Test
    void testCreateAuthor_whenValidAuthor_thenCreateAuthor(){
        mockAuthorDto.setId(null);
        when(authorRepository.save(any(AuthorEntity.class))).thenReturn(mockAuthor);

        AuthorDTO result= authorService.createAuthor(mockAuthorDto);
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(mockAuthorDto.getEmail());

        ArgumentCaptor<AuthorEntity> captor = ArgumentCaptor.forClass(AuthorEntity.class);

        verify(authorRepository).save(captor.capture());

        AuthorEntity capturedAuthor = captor.getValue();
        assertThat(capturedAuthor.getEmail()).isEqualTo(mockAuthorDto.getEmail());

    }

    @Test
    void testFindByName_WhenNameMatches_ThenReturnAuthors(){
        when(authorRepository.findByNameContainingIgnoreCase("preet")).thenReturn(List.of(mockAuthor));

        List<AuthorDTO> result = authorService.findByName("preet");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo(mockAuthor.getEmail());
        verify(authorRepository).findByNameContainingIgnoreCase("preet");
    }

    @Test
    void testFindByName_WhenNameDoesNotMatches_ThenReturnEmptyList(){
        when(authorRepository.findByNameContainingIgnoreCase("Random")).thenReturn(List.of());

        List<AuthorDTO> result = authorService.findByName("Random");
        assertThat(result).hasSize(0);
        assertThat(result).isEmpty();

        verify(authorRepository).findByNameContainingIgnoreCase("Random");
    }

    @Test
    void testDeleteAuthor_WhenNoBooksAssigned_ThenDeleteAuthor(){
        when(authorRepository.findById(1L)).thenReturn(Optional.of(mockAuthor));
        when(bookRepository.existsByAuthorId(1L)).thenReturn(false);

        authorService.deleteAuthor(1L);

        verify(authorRepository).findById(1L);
        verify(bookRepository).existsByAuthorId(1L);
        verify(authorRepository).delete(mockAuthor);
    }

    @Test
    void testDeleteAuthor_whenAuthorNotFound_thenThrowException(){
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->authorService.deleteAuthor(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author not found with id: 1");

        verify(authorRepository,never()).delete(mockAuthor);
        verify(authorRepository).findById(1L);
    }

    @Test
    void testDeleteAuthor_WhenBooksAssigned_thenThrowException(){
        when(authorRepository.findById(1L)).thenReturn(Optional.of(mockAuthor));
        when(bookRepository.existsByAuthorId(1L)).thenReturn(true);

        assertThatThrownBy(()->authorService.deleteAuthor(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot delete author because books are assigned to this author");

        verify(bookRepository).existsByAuthorId(1L);
        verify(authorRepository,never()).delete(any());
    }

    @Test
    void testUpdate_whenAuthorExists_ThenUpdateAuthor(){
        when(authorRepository.findById(1L)).thenReturn(Optional.of(mockAuthor));
        mockAuthorDto.setName("Updated Preet");
        when(authorRepository.save(mockAuthor)).thenReturn(mockAuthor);

        AuthorDTO result= authorService.updateAuthor(1L,mockAuthorDto);
        assertThat(result.getName()).isEqualTo("Updated Preet");
        assertThat(result.getId()).isEqualTo(1L);

        verify(authorRepository).save(mockAuthor);
    }

    @Test
    void testUpdate_whenAuthorNotFound_thenThrowException(){
        when(authorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(()->authorService.updateAuthor(1L,mockAuthorDto))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Author not found with id: 1");
        verify(authorRepository).findById(1L);
        verify(authorRepository,never()).save(any());

    }

    @Test
    void testIsExists_WhenAuthorExists_ThenReturnTrue() {

        when(authorRepository.existsById(1L))
                .thenReturn(true);

        boolean result = authorService.isExists(1L);

        Assertions.assertThat(result).isTrue();

        verify(authorRepository).existsById(1L);
    }

    @Test
    void testIsExists_WhenAuthorNotFound_ThenThrowException() {

        when(authorRepository.existsById(1L))
                .thenReturn(false);

        Assertions.assertThatThrownBy(
                        () -> authorService.isExists(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author not found with id: 1");

        verify(authorRepository).existsById(1L);
    }

}