package com.blog.proyecto_blog.infrastructure.controllers;

import com.blog.proyecto_blog.application.usescases.dto.request.CommentRequest;
import com.blog.proyecto_blog.application.usescases.dto.request.CommentUpdateRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.CommentSimpleResponse;
import com.blog.proyecto_blog.application.usescases.interfaces.ICommentInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {
    private final ICommentInterface commentInterface;

    //Guardar comentario
    @PostMapping("/save")
    public ResponseEntity<CommentSimpleResponse> createComment(
            @Valid
            @RequestBody CommentRequest request
    ) {
        CommentSimpleResponse response = commentInterface.createCommnet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("update/{id}")
    public ResponseEntity<CommentSimpleResponse> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentUpdateRequest request
    ) {
        return ResponseEntity.ok(commentInterface.updateComment(id, request));
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentInterface.deleteComment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/blog/{blogId}")
    public ResponseEntity<Page<CommentSimpleResponse>> getCommentsByBlog(
            @PathVariable Long blogId,
            @ParameterObject
            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
                return ResponseEntity.ok(
                        commentInterface.getCommentsByIdBlog(blogId, pageable)
                );
    }

}
