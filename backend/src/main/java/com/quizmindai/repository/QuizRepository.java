package com.quizmindai.repository;

import com.quizmindai.entity.Quiz;
import com.quizmindai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    
    List<Quiz> findByCreatedBy(User createdBy);
    
    List<Quiz> findByIsActive(Boolean isActive);
    
    @Query("SELECT q FROM Quiz q WHERE q.createdBy.id = :userId AND q.isActive = true")
    List<Quiz> findActiveQuizzesByUser(@Param("userId") Long userId);
    
    @Query("SELECT q FROM Quiz q WHERE q.title LIKE %:title%")
    List<Quiz> findByTitleContaining(@Param("title") String title);
}
