package com.blog.proyecto_blog.infrastructure.database.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "category")
public class CategoryEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategory;
    @Column(unique = true)
    private String categoria;
    private String description;
    @OneToMany(mappedBy = "category")
    private List<BlogEntity> blogs;
    @Version
    private Long version;

}
