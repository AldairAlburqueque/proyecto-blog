package com.blog.proyecto_blog.domain.services.interfaces;

import com.blog.proyecto_blog.application.usescases.dto.request.BlogRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogResponse;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IBlogService {
    BlogResponse createBlogService(BlogRequest request);
    BlogResponse updateBlogService(Long id, BlogRequest request);
    BlogResponse getBlogByIdService(Long id);
    Page<BlogSummaryResponse> getAllBlogsService(Pageable pageable);
    void deleteBlogService(Long id);
    Page<BlogSummaryResponse> getBlogByCategoryService(Long categoryId, Pageable pageable);
    //Probando traer los blogs del usuario logueado
    Page<BlogSummaryResponse> getBlogByUserService( Pageable pageable);
    Page<BlogSummaryResponse> findByTitleContainingIgnoreCaseService(String title, Pageable pageable);
}
