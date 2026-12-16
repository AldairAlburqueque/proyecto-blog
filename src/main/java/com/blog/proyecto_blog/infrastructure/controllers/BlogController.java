package com.blog.proyecto_blog.infrastructure.controllers;

import com.blog.proyecto_blog.application.usescases.dto.request.BlogRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogResponse;
import com.blog.proyecto_blog.application.usescases.dto.response.BlogSummaryResponse;
import com.blog.proyecto_blog.application.usescases.interfaces.IBlogInterface;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestController
@RequestMapping("/blog")
@RequiredArgsConstructor
public class BlogController {
    private final IBlogInterface iBlogInterface;

    // CREATE
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/create")
    public ResponseEntity<BlogResponse> createBlog(@Valid @RequestBody BlogRequest request) {
        BlogResponse response = iBlogInterface.createBlog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // UPDATE
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/update/{id}")
    public ResponseEntity<BlogResponse> updateBlog(
            @PathVariable Long id,
            @Valid @RequestBody BlogRequest request
    ) {
        return ResponseEntity.ok(iBlogInterface.updateBlog(id, request));
    }

    // DELETE
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar un blog")
    @ApiResponse(
            responseCode = "204",
            description = "Blog eliminado correctamente"
    )
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id) {
        iBlogInterface.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }


    // GET BY ID
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<BlogResponse> getBlogById(@PathVariable Long id) {
        return ResponseEntity.ok(iBlogInterface.getBlogById(id));
    }

    // LIST ALL
    @GetMapping("/list")
    public ResponseEntity<Page<BlogSummaryResponse>> getAllBlogs(
            @ParameterObject
            @PageableDefault(size = 12, sort = "createdAt")Pageable pageable
            ) {
        return ResponseEntity.ok(iBlogInterface.getAllBlogs(pageable));
    } 

    // LISTAR POR USER
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public ResponseEntity<Page<BlogSummaryResponse>> getBlogsByUser(
            @ParameterObject
            @PageableDefault(size = 12, sort = "createdAt")
            Pageable pageable
    ) {
        return ResponseEntity.ok(iBlogInterface.getBlogByUser(pageable));
    }

    // LISTAR POR CATEGORY
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<BlogSummaryResponse>> getBlogsByCategory(
            @PathVariable Long categoryId,
            @ParameterObject
            @PageableDefault(size = 12, sort = "createdAt")
            Pageable pageable
    ) {
        return ResponseEntity.ok(iBlogInterface.getBlogByCategory(categoryId, pageable));
    }

    //BUSCAR POR TITLE
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/search")
    public ResponseEntity<Page<BlogSummaryResponse>> searchBlogs(
             @Parameter(description = "Título o parte del título a buscar", required = true)
             @RequestParam String title,
             @ParameterObject
             Pageable pageable
    ) {
        return ResponseEntity.ok(iBlogInterface.findByTitleContainingIgnoreCase(title, pageable));
    }
}