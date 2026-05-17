package com.quizmindai.evaluation.repository;

import com.quizmindai.evaluation.entity.QuestionEval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionEvalRepository extends JpaRepository<QuestionEval, Long> {

    List<QuestionEval> findByQuiz_IdOrderByIdAsc(Long quizId);
}
