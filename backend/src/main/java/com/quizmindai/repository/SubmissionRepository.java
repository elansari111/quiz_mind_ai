package com.quizmindai.repository;

import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Submission;
import com.quizmindai.entity.User;
import com.quizmindai.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    
    List<Submission> findByStudent(User student);
    
    List<Submission> findByQuiz(Quiz quiz);
    
    Optional<Submission> findByStudentAndQuizAndStatus(User student, Quiz quiz, Submission.SubmissionStatus status);
    
    @Query("SELECT s FROM Submission s WHERE s.student.id = :studentId AND s.quiz.id = :quizId ORDER BY s.submittedAt DESC")
    List<Submission> findByStudentIdAndQuizIdOrderBySubmittedAtDesc(@Param("studentId") Long studentId, @Param("quizId") Long quizId);
    
    @Query("SELECT s FROM Submission s WHERE s.status = :status")
    List<Submission> findByStatus(@Param("status") Submission.SubmissionStatus status);

    @Query("""
            SELECT s FROM Submission s
            JOIN FETCH s.student
            LEFT JOIN FETCH s.studentAnswers
            WHERE s.exam.id = :examId
            ORDER BY s.startedAt DESC
            """)
    List<Submission> findByExamIdWithStudent(@Param("examId") Long examId);

    Optional<Submission> findByStudentAndExamAndStatus(User student, Exam exam, Submission.SubmissionStatus status);
}
