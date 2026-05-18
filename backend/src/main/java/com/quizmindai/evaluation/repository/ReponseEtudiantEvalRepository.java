package com.quizmindai.evaluation.repository;

import com.quizmindai.evaluation.entity.ReponseEtudiantEval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReponseEtudiantEvalRepository extends JpaRepository<ReponseEtudiantEval, Long> {

    @Query("""
            SELECT r FROM EvalReponseEtudiant r
            JOIN FETCH r.question
            WHERE r.tentative.id = :tentativeId
            ORDER BY r.question.id
            """)
    List<ReponseEtudiantEval> findByTentativeIdWithQuestion(@Param("tentativeId") Long tentativeId);
}
