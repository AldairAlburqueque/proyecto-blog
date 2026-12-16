package com.blog.proyecto_blog.application.usescases.interfaces;

import com.blog.proyecto_blog.application.usescases.dto.request.BlogRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogResponse;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogSummaryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface  IBlogInterface {
    BlogResponse createBlog(BlogRequest request);
    BlogResponse updateBlog(Long id, BlogRequest request);
    BlogResponse getBlogById(Long id);
    Page<BlogSummaryResponse> getAllBlogs(Pageable pageable);
    void deleteBlog(Long id);
    Page<BlogSummaryResponse> getBlogByUser(Pageable pageable);
    Page<BlogSummaryResponse> getBlogByCategory(Long categoryId, Pageable pageable);
    Page<BlogSummaryResponse> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
