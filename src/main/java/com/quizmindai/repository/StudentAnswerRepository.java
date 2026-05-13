package com.quizmindai.repository;

import com.quizmindai.entity.StudentAnswer;
import com.quizmindai.entity.Submission;
import com.quizmindai.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    
    List<StudentAnswer> findBySubmission(Submission submission);
    
    List<StudentAnswer> findByQuestion(Question question);
    
    Optional<StudentAnswer> findBySubmissionAndQuestion(Submission submission, Question question);
    
    @Query("SELECT sa FROM StudentAnswer sa WHERE sa.submission.id = :submissionId AND sa.question.id = :questionId")
    Optional<StudentAnswer> findBySubmissionIdAndQuestionId(@Param("submissionId") Long submissionId, @Param("questionId") Long questionId);
}
