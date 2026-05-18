package com.quizmindai.repository;

import com.quizmindai.entity.Answer;
import com.quizmindai.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Long> {
    
    List<Answer> findByQuestion(Question question);
    
    List<Answer> findByQuestionOrderByOrderIndex(Question question);
    
    List<Answer> findByQuestionAndIsCorrect(Question question, Boolean isCorrect);
}
