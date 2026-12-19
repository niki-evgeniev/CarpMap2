package nevg.carpmap2.Service.Impl;


import nevg.carpmap2.Models.DTO.Blog.BlogDetailsDTO;
import nevg.carpmap2.Models.DTO.Blog.BlogPackagesDTO;
import nevg.carpmap2.Models.Entity.Blog;
import nevg.carpmap2.Models.Entity.User;
import nevg.carpmap2.Repository.BlogRepository;
import nevg.carpmap2.Repository.UserRepository;
import nevg.carpmap2.Service.Impl.BlogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BlogServiceTest {
    @Mock
    private BlogRepository blogRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BlogServiceImpl blogService;

    @BeforeEach
    void setUp() {
        blogService = new BlogServiceImpl(blogRepository, userRepository, modelMapper);
    }

    @Test
    void testAddBlog_WhenNoBlogsExistAndUserExists() {
        User user = new User();
        user.setUsername("admin");
        List<LocalDate> savedDates = new ArrayList<>();
        List<String> savedAuthors = new ArrayList<>();
        List<User> savedUsers = new ArrayList<>();

        when(blogRepository.count()).thenReturn(0L);
        when(userRepository.count()).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(blogRepository.save(any(Blog.class))).thenAnswer(invocation -> {
            Blog savedBlog = invocation.getArgument(0);
            savedDates.add(savedBlog.getDateAdded());
            savedAuthors.add(savedBlog.getAuthorName());
            savedUsers.add(savedBlog.getUser());
            return savedBlog;
        });

        blogService.addBlog();

        assertEquals(List.of(
                LocalDate.parse("2023-07-25"),
                LocalDate.parse("2022-05-23"),
                LocalDate.parse("2022-06-12"),
                LocalDate.parse("2021-06-20"),
                LocalDate.parse("2021-09-28")
        ), savedDates);
        assertTrue(savedAuthors.stream().allMatch("admin"::equals));
        assertTrue(savedUsers.stream().allMatch(user::equals));
        verify(blogRepository, times(5)).save(any(Blog.class));
        verify(userRepository).findById(1L);
    }

    @Test
    void testAddBlog_ShouldNotSave_WhenBlogsAlreadyExist() {
        when(blogRepository.count()).thenReturn(1L);

        blogService.addBlog();

        verify(userRepository, never()).count();
        verify(userRepository, never()).findById(anyLong());
        verify(blogRepository, never()).save(any(Blog.class));
    }

    @Test
    void testAddBlog_ShouldNotSave_WhenNoUsersExist() {
        when(blogRepository.count()).thenReturn(0L);
        when(userRepository.count()).thenReturn(0L);

        blogService.addBlog();

        verify(userRepository, never()).findById(anyLong());
        verify(blogRepository, never()).save(any(Blog.class));
    }

    @Test
    void testGetDetailsBlog() {
        Blog blog = new Blog();
        BlogDetailsDTO blogDetailsDTO = new BlogDetailsDTO();
        when(blogRepository.findAll()).thenReturn(List.of(blog));
        when(modelMapper.map(blog, BlogDetailsDTO.class)).thenReturn(blogDetailsDTO);

        List<BlogDetailsDTO> result = blogService.getDetailsBlog();

        assertEquals(1, result.size());
        assertSame(blogDetailsDTO, result.get(0));
        verify(blogRepository).findAll();
        verify(modelMapper).map(blog, BlogDetailsDTO.class);
    }

    @Test
    void testGetDetailsBlog_ShouldReturnEmptyList_WhenNoBlogsExist() {
        when(blogRepository.findAll()).thenReturn(List.of());

        List<BlogDetailsDTO> result = blogService.getDetailsBlog();

        assertTrue(result.isEmpty());
        verify(blogRepository).findAll();
        verify(modelMapper, never()).map(any(Blog.class), eq(BlogDetailsDTO.class));
    }

    @Test
    void testGetBlogPackages() {
        Blog blog = new Blog();
        BlogPackagesDTO blogPackagesDTO = new BlogPackagesDTO();
        when(blogRepository.findAll()).thenReturn(List.of(blog));
        when(modelMapper.map(blog, BlogPackagesDTO.class)).thenReturn(blogPackagesDTO);

        List<BlogPackagesDTO> result = blogService.getBlogPackages();

        assertEquals(1, result.size());
        assertSame(blogPackagesDTO, result.get(0));
        verify(blogRepository).findAll();
        verify(modelMapper).map(blog, BlogPackagesDTO.class);
    }

    @Test
    void testGetBlogPackages_ShouldReturnEmptyList_WhenNoBlogsExist() {
        when(blogRepository.findAll()).thenReturn(List.of());

        List<BlogPackagesDTO> result = blogService.getBlogPackages();

        assertTrue(result.isEmpty());
        verify(blogRepository).findAll();
        verify(modelMapper, never()).map(any(Blog.class), eq(BlogPackagesDTO.class));
    }
}
