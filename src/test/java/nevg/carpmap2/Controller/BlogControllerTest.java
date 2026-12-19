package nevg.carpmap2.Controller;

import nevg.carpmap2.Models.DTO.Blog.BlogDetailsDTO;
import nevg.carpmap2.Service.BlogService;
import nevg.carpmap2.Service.IpAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BlogControllerTest {

    @Mock
    private BlogService blogService;

    @Mock
    private IpAddressService ipAddressService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private BlogController blogController;

    @Test
    void blog_ShouldReturnBlogViewWithBlogsDetailsCurrentUrlAndNavbar() {
        BlogDetailsDTO blogDetailsDTO = new BlogDetailsDTO();
        List<BlogDetailsDTO> blogDetails = List.of(blogDetailsDTO);
        when(request.getRemoteAddr()).thenReturn("192.168.1.10");
        when(request.getRequestURI()).thenReturn("/blog");
        when(blogService.getDetailsBlog()).thenReturn(blogDetails);

        ModelAndView result = blogController.blog(request);

        assertEquals("blog", result.getViewName());
        assertSame(blogDetails, result.getModel().get("blogsDetails"));
        assertEquals("/blog", result.getModel().get("currentUrl"));
        assertEquals("navbar", result.getModel().get("navbar"));
        verify(ipAddressService).checkIpAddressAndAddToDB("192.168.1.10");
        verify(blogService).getDetailsBlog();
    }
}
