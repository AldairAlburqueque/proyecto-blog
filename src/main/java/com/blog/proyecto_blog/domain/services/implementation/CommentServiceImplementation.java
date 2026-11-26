package com.blog.proyecto_blog.domain.services.implementation;

import com.blog.proyecto_blog.application.usescases.dto.request.CommentRequest;
import com.blog.proyecto_blog.application.usescases.dto.request.CommentUpdateRequest;
import com.blog.proyecto_blog.application.usescases.dto.response.CommentSimpleResponse;
import com.blog.proyecto_blog.application.usescases.mappers.CommentMapper;
import com.blog.proyecto_blog.domain.exceptions.InvalidContentException;
import com.blog.proyecto_blog.domain.exceptions.InvalidCredentialsException;
import com.blog.proyecto_blog.domain.exceptions.ResourceNotFoundException;
import com.blog.proyecto_blog.domain.services.interfaces.ICommentService;
import com.blog.proyecto_blog.infrastructure.UserContentSanitizer;
import com.blog.proyecto_blog.infrastructure.database.entity.BlogEntity;
import com.blog.proyecto_blog.infrastructure.database.entity.CommentEntity;
import com.blog.proyecto_blog.infrastructure.database.entity.UserEntity;
import com.blog.proyecto_blog.infrastructure.database.repositories.BlogRepository;
import com.blog.proyecto_blog.infrastructure.database.repositories.CommentRepository;
import com.blog.proyecto_blog.infrastructure.database.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;
import com.blog.proyecto_blog.domain.exceptions.InvalidSortPropertyException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CommentServiceImplementation implements ICommentService {
    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final BlogRepository blogRepository;
    private final CommentMapper commentMapper;
    private final UserContentSanitizer userContentSanitizer;

    private static final Set<String> ALLOWED_SORT_PROPERTIES = Set.of(
            "createdAt",
            "updatedAt"
    );

    @Override
    @Transactional
    public CommentSimpleResponse createCommnetService(CommentRequest request) {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        BlogEntity blog = blogRepository.findById(request.getBlogId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Blog",
                        request.getBlogId()
                ));

        CommentEntity entity = commentMapper.toEntity(request, user, blog);
        entity.setComment(sanitizeComment(request.getComment()));

        CommentEntity saved = commentRepository.save(entity);

        return commentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CommentSimpleResponse updateCommentService(Long id, CommentUpdateRequest request) {
        String email = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        CommentEntity comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comentario",
                        id
                ));

        if (!comment.getUser().getIdUser().equals(currentUser.getIdUser())) {
            throw new AccessDeniedException(
                    "No tienes permiso para editar este comentario"
            );
        }

        comment.setComment(sanitizeComment(request.getComment()));

        CommentEntity updated = commentRepository.save(comment);

        return commentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCommentService(Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        UserEntity currentUser = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        CommentEntity comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comentario",
                        id
                ));

        boolean isCommentOwner =
                comment.getUser().getIdUser().equals(currentUser.getIdUser());

        boolean isBlogOwner =
                comment.getBlog().getUser().getIdUser().equals(currentUser.getIdUser());

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"));

        if (!isCommentOwner && !isBlogOwner && !isAdmin) {
            throw new AccessDeniedException("No tienes permiso para eliminar este comentario");
        }

        commentRepository.delete(comment);
    }

    @Override
    public List<CommentSimpleResponse> getAllCommentsService() {
        return commentRepository.findAll()
                .stream()
                .map(commentMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<CommentSimpleResponse> getCommentsByIdBlogService(Long blogId, Pageable pageable) {
        validateSortProperties(pageable);

        if (!blogRepository.existsById(blogId)){
            throw new ResourceNotFoundException("Blog", blogId);
        }
        return commentRepository.findByBlog_IdBlog(blogId, pageable)
                .map(commentMapper::toResponse);
    }

    private String sanitizeComment(String content) {
        String sanitized = userContentSanitizer.sanitizerPlainText(content);

        if (!StringUtils.hasText(sanitized)) {
            throw new InvalidContentException();
        }

        return sanitized;
    }

    private void validateSortProperties(Pageable pageable) {
        pageable.getSort().forEach(order -> {
            if (!ALLOWED_SORT_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidSortPropertyException(order.getProperty());
            }
        });
    }
}
