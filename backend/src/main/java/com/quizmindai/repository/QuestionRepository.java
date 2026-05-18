package com.quizmindai.repository;

import com.quizmindai.entity.Question;
import com.quizmindai.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    List<Question> findByQuiz(Quiz quiz);
    
    List<Question> findByQuizOrderByOrderIndex(Quiz quiz);
    
    @Query("SELECT q FROM Question q WHERE q.quiz.id = :quizId ORDER BY q.orderIndex")
    List<Question> findByQuizIdOrderByOrderIndex(@Param("quizId") Long quizId);
    
    @Query("SELECT q FROM Question q WHERE q.quiz.id = :quizId AND q.questionType = :questionType")
    List<Question> findByQuizIdAndQuestionType(@Param("quizId") Long quizId, @Param("questionType") Question.QuestionType questionType);
}
