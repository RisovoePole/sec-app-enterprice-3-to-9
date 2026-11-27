package org.example.support.repository;
import org.example.support.domain.entity.SupportCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SupportCommentRepository extends JpaRepository<SupportCommentEntity, Long> {}
