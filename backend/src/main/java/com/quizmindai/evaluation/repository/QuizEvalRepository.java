package com.quizmindai.evaluation.repository;

import com.quizmindai.evaluation.entity.QuizEval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuizEvalRepository extends JpaRepository<QuizEval, Long> {

    @Query("SELECT q FROM EvalQuiz q WHERE q.professeur.id = :profId ORDER BY q.dateCreation DESC")
    List<QuizEval> findAllByProfesseurId(@Param("profId") Long profId);

    @Query("SELECT q FROM EvalQuiz q JOIN FETCH q.professeur WHERE q.id = :id")
    Optional<QuizEval> findByIdWithProfesseur(@Param("id") Long id);

    @Query("""
            SELECT q FROM EvalQuiz q
            WHERE q.dateDebut <= :now
            AND NOT EXISTS (
                SELECT t FROM EvalTentativeQuiz t
                WHERE t.quiz = q
                AND t.etudiant.id = :studentId
                AND t.statut = com.quizmindai.evaluation.entity.StatutTentative.TERMINE
            )
            ORDER BY q.dateDebut DESC
            """)
    List<QuizEval> findActiveQuizzesForStudent(
            @Param("now") LocalDateTime now,
            @Param("studentId") Long studentId);
}
