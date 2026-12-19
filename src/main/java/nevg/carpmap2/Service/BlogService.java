package nevg.carpmap2.Service;

import nevg.carpmap2.Models.DTO.Blog.BlogDetailsDTO;
import nevg.carpmap2.Models.DTO.Blog.BlogPackagesDTO;

import java.util.List;

public interface BlogService {

    void addBlog();

    List<BlogDetailsDTO> getDetailsBlog();

    List<BlogPackagesDTO> getBlogPackages();
}
