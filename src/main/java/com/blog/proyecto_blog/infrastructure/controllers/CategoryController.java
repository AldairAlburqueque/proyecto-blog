package com.blog.proyecto_blog.infrastructure.controllers;

import com.blog.proyecto_blog.application.usescases.dto.request.CategoryRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.CategoryResponse;
import com.blog.proyecto_blog.application.usescases.interfaces.ICategoryInterface;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final ICategoryInterface iCategoryInterface;

    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/save")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = iCategoryInterface.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("update/{id}")
    public ResponseEntity<CategoryResponse> updateUser(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequest request
    ) {
        Long idUser = Long.parseLong(id);
        return ResponseEntity.ok(iCategoryInterface.updateCategory(idUser, request));
    }

    @GetMapping("/list")
    public ResponseEntity<List<CategoryResponse>> getAllCategory() {
        return ResponseEntity.ok(iCategoryInterface.getAllCategories());
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getByIdCategory(@PathVariable Long id) {
        return ResponseEntity.ok(iCategoryInterface.getCategoryById(id));
    }

    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        iCategoryInterface.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
