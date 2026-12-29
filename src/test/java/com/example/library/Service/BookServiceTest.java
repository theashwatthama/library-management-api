package com.example.library.Service;

import com.example.library.advices.ResourceNotFoundException;
import com.example.library.dto.BookDTO;
import com.example.library.entity.AuthorEntity;
import com.example.library.entity.BookEntity;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private AuthorRepository authorRepository;

    @Spy
    private ModelMapper modelMapper;

    @InjectMocks
    private BookService bookService;

    private AuthorEntity mockAuthor;
    private BookEntity mockBook;
    private BookDTO mockBookDto;

    @BeforeEach
    void setUp(){

        mockAuthor = AuthorEntity.builder()
                .id(2L)
                .name("Robert Martin")
                .email("robert@gmail.com")
                .build();

        mockBook = BookEntity.builder()
                .id(1L)
                .title("Clean Code")
                .isbn("9780132350884")
                .price(new BigDecimal("500.00"))
                .publishedDate(LocalDate.of(2008, 8, 1))
                .author(mockAuthor)
                .build();
        mockBookDto =  modelMapper.map(mockBook, BookDTO.class);
    }

    @Test
    void testCreateBook_WhenValidBook_thenCreate(){
        mockBookDto.setId(null);
         when(authorRepository.findById(2L)).thenReturn(Optional.of(mockAuthor));
         when(bookRepository.save(any(BookEntity.class))).thenReturn(mockBook);

         BookDTO result = bookService.createBook(mockBookDto);

         assertThat(result).isNotNull();
         assertThat(result.getTitle()).isEqualTo(mockBook.getTitle());

        ArgumentCaptor<BookEntity> captor = ArgumentCaptor.forClass(BookEntity.class);

        verify(bookRepository).save(captor.capture());
        BookEntity capturedBook= captor.getValue();
        assertThat(capturedBook.getTitle()).isEqualTo(mockBookDto.getTitle());
        assertThat(capturedBook.getAuthor()).isSameAs(mockAuthor);

    }

    @Test
    void testCreateBook_WhenAuthorNotFound_ThenThrowException() {

        when(authorRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.createBook(mockBookDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author not found with id:2");

        verify(bookRepository, never()).save(any());
    }

    @Test
    void testGetAll_WhenBooksExist_ThenReturnBooks() {

        when(bookRepository.findAll())
                .thenReturn(List.of(mockBook));

        List<BookDTO> result = bookService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle())
                .isEqualTo(mockBook.getTitle());

        verify(bookRepository).findAll();
    }

    @Test
    void testGetAll_WhenNoBooksExist_ThenReturnEmptyList() {

        when(bookRepository.findAll())
                .thenReturn(List.of());

        List<BookDTO> result = bookService.getAll();

        assertThat(result).isEmpty();

        verify(bookRepository).findAll();
    }

    @Test
    void testGetBookById_WhenBookExists_ThenReturnBookDto() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(mockBook));

        BookDTO result = bookService.getBookById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo(mockBook.getTitle());

        verify(bookRepository).findById(1L);
    }

    @Test
    void testGetBookById_WhenBookNotFound_ThenThrowException() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage(" Book not found with id: 1");

        verify(bookRepository).findById(1L);
    }

    @Test
    void testUpdateBook_WhenBookExists_ThenUpdateBook() {

        // Arrange
        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(mockBook));

        AuthorEntity author = new AuthorEntity();
        author.setId(2L);

        mockBookDto.setAuthorId(author.getId());

        when(authorRepository.findById(author.getId()))
                .thenReturn(Optional.of(author));

        mockBookDto.setTitle("Updated Clean Code");
        mockBookDto.setPrice(new BigDecimal("700.00"));

        when(bookRepository.save(mockBook))
                .thenReturn(mockBook);

        // Act
        BookDTO result = bookService.updateBook(1L, mockBookDto);

        // Assert
        assertThat(result.getTitle())
                .isEqualTo("Updated Clean Code");

        assertThat(result.getPrice())
                .isEqualByComparingTo(new BigDecimal("700.00"));

        assertThat(result.getId()).isEqualTo(1L);

        verify(authorRepository).findById(author.getId());
        verify(bookRepository).save(mockBook);
    }

    @Test
    void testUpdateBook_WhenBookNotFound_ThenThrowException() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.updateBook(1L, mockBookDto))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book not found with id: 1");

        verify(bookRepository, never()).save(any());
    }

    @Test
    void testIsExists_WhenBookExists_ThenReturnTrue() {

        when(bookRepository.existsById(1L))
                .thenReturn(true);

        boolean result = bookService.isExists(1L);

        assertThat(result).isTrue();

        verify(bookRepository).existsById(1L);
    }

    @Test
    void testIsExists_WhenBookNotFound_ThenThrowException() {

        when(bookRepository.existsById(1L))
                .thenReturn(false);

        assertThatThrownBy(() -> bookService.isExists(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book not found with id: 1");
    }

    @Test
    void testDeleteBook_WhenBookExists_ThenDeleteBook() {

        when(bookRepository.existsById(1L))
                .thenReturn(true);

        boolean result = bookService.deleteBook(1L);

        assertThat(result).isTrue();

        verify(bookRepository).existsById(1L);
        verify(bookRepository).deleteById(1L);
    }

    @Test
    void testDeleteBook_WhenBookNotFound_ThenThrowException() {

        when(bookRepository.existsById(1L))
                .thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book not found with id: 1");

        verify(bookRepository, never()).deleteById(anyLong());
    }

    @Test
    void testAssignAuthor_WhenBookAndAuthorExist_ThenAssignAuthor() {

        AuthorEntity newAuthor = new AuthorEntity();
        newAuthor.setId(3L);
        newAuthor.setName("James");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(mockBook));

        when(authorRepository.findById(3L))
                .thenReturn(Optional.of(newAuthor));

        when(bookRepository.save(mockBook))
                .thenReturn(mockBook);

        BookDTO result = bookService.assignAuthor(3L, 1L);

        assertThat(result.getAuthorId()).isEqualTo(3L);
        assertThat(mockBook.getAuthor()).isSameAs(newAuthor);

        verify(bookRepository).save(mockBook);
    }

    @Test
    void testAssignAuthor_WhenBookNotFound_ThenThrowException() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.assignAuthor(2L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Book not found with Id: 1");

        verifyNoInteractions(authorRepository);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void testAssignAuthor_WhenAuthorNotFound_ThenThrowException() {

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(mockBook));

        when(authorRepository.findById(2L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.assignAuthor(2L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Author Not Found with Id: 2");

        verify(bookRepository, never()).save(any());
    }

    @Test
    void testSearchBookByTitle_WhenTitleMatches_ThenReturnBooks() {

        when(bookRepository.findByTitleContainingIgnoreCase("clean"))
                .thenReturn(List.of(mockBook));

        List<BookDTO> result = bookService.searchBookByTitle("clean");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle())
                .isEqualTo(mockBook.getTitle());

        verify(bookRepository).findByTitleContainingIgnoreCase("clean");
    }

    @Test
    void testSearchBookByTitle_WhenTitleDoesNotMatch_ThenReturnEmptyList() {

        when(bookRepository.findByTitleContainingIgnoreCase("unknown"))
                .thenReturn(List.of());

        List<BookDTO> result =
                bookService.searchBookByTitle("unknown");

        assertThat(result).isEmpty();
    }

    @Test
    void testFindByPublishedAfter_WhenBooksMatch_ThenReturnBooks() {

        LocalDate date = LocalDate.of(2000, 1, 1);

        when(bookRepository.findByPublishedDateAfter(date))
                .thenReturn(List.of(mockBook));

        List<BookDTO> result = bookService.findByPublishedAfter(date);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPublishedDate()).isAfter(date);

        verify(bookRepository).findByPublishedDateAfter(date);
    }

    @Test
    void testFindByPublishedAfter_WhenNoBooksMatch_ThenReturnEmptyList() {

        LocalDate date = LocalDate.of(2025, 1, 1);

        when(bookRepository.findByPublishedDateAfter(date))
                .thenReturn(List.of());

        List<BookDTO> result = bookService.findByPublishedAfter(date);

        assertThat(result).isEmpty();
    }

    @Test
    void testFindByAuthorId_WhenBooksExist_ThenReturnBooks() {

        when(bookRepository.findByAuthorId(2L))
                .thenReturn(List.of(mockBook));

        List<BookDTO> result = bookService.findByAuthorId(2L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAuthorId()).isEqualTo(2L);

        verify(bookRepository).findByAuthorId(2L);
    }

    @Test
    void testFindByAuthorId_WhenNoBooksExist_ThenReturnEmptyList() {

        when(bookRepository.findByAuthorId(2L))
                .thenReturn(List.of());

        List<BookDTO> result = bookService.findByAuthorId(2L);

        assertThat(result).isEmpty();
    }


}