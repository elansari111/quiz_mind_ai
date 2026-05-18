package com.quizmindai.evaluation.repository;

import com.quizmindai.evaluation.entity.StatutTentative;
import com.quizmindai.evaluation.entity.TentativeQuiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TentativeQuizRepository extends JpaRepository<TentativeQuiz, Long> {

    List<TentativeQuiz> findByEtudiant_Id(Long etudiantId);

    Optional<TentativeQuiz> findByEtudiant_IdAndQuiz_IdAndStatut(
            Long etudiantId, Long quizId, StatutTentative statut);

    boolean existsByEtudiant_IdAndQuiz_IdAndStatut(
            Long etudiantId, Long quizId, StatutTentative statut);

    @Query("""
            SELECT t FROM EvalTentativeQuiz t
            JOIN FETCH t.quiz q
            JOIN FETCH q.professeur
            JOIN FETCH t.etudiant
            WHERE t.id = :id
            """)
    Optional<TentativeQuiz> findByIdWithDetails(@Param("id") Long id);

    @Query("""
            SELECT t FROM EvalTentativeQuiz t
            JOIN FETCH t.etudiant
            JOIN FETCH t.quiz q
            JOIN FETCH q.professeur
            WHERE q.id = :quizId AND q.professeur.id = :profId
            ORDER BY t.dateDebut DESC
            """)
    List<TentativeQuiz> findByQuizIdAndProfesseurId(
            @Param("quizId") Long quizId, @Param("profId") Long profId);

    @Query("""
            SELECT t FROM EvalTentativeQuiz t
            JOIN FETCH t.etudiant
            JOIN FETCH t.quiz q
            JOIN FETCH q.professeur
            WHERE t.id = :tentativeId AND q.professeur.id = :profId
            """)
    Optional<TentativeQuiz> findByIdAndProfesseurId(
            @Param("tentativeId") Long tentativeId, @Param("profId") Long profId);

    @Query("""
            SELECT t FROM EvalTentativeQuiz t
            JOIN FETCH t.etudiant e
            JOIN FETCH t.quiz
            WHERE e.id = :studentId AND t.quiz.id = :quizId
            ORDER BY t.dateDebut DESC
            """)
    List<TentativeQuiz> findByEtudiant_IdAndQuiz_Id(
            @Param("studentId") Long studentId, @Param("quizId") Long quizId);

    long countByQuiz_Id(Long quizId);
}
