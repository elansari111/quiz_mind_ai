package com.quizmindai.repository;

import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Exam.ExamStatus;
import com.quizmindai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByCreatedBy(User createdBy);

    List<Exam> findByStatut(ExamStatus statut);

    List<Exam> findByCreatedByAndStatut(User createdBy, ExamStatus statut);

    /** Examens qui doivent démarrer entre now et +5 min (pour le scheduler) */
    @Query("SELECT e FROM Exam e WHERE e.dateDebut BETWEEN :now AND :soon AND e.statut = 'SCHEDULED'")
    List<Exam> findExamsToStart(@Param("now") LocalDateTime now, @Param("soon") LocalDateTime soon);

    /** Examens actifs dont la date de fin est dépassée */
    @Query("SELECT e FROM Exam e WHERE e.dateFin < :now AND e.statut = 'ACTIVE'")
    List<Exam> findExpiredActiveExams(@Param("now") LocalDateTime now);
}
