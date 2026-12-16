package com.blog.proyecto_blog.infrastructure.database.repositories;

import com.blog.proyecto_blog.infrastructure.database.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    @EntityGraph(attributePaths = {"rol"})
    Optional<UserEntity> findByEmail(String email);

    @EntityGraph(attributePaths = {"rol"})
    @Override
    Optional<UserEntity> findById(Long id);

    @EntityGraph(attributePaths = {"rol"})
    @Override
    List<UserEntity> findAll();

    boolean existsByRol_Rol(String rol);
}
