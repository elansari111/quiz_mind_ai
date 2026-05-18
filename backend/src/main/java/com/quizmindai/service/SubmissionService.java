package com.quizmindai.service;

import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.dto.StudentAnswerDto;
import com.quizmindai.dto.SubmissionRequest;
import com.quizmindai.entity.Submission;

import java.util.List;
import java.util.Optional;

public interface SubmissionService {
    
    SubmissionDto startQuiz(Long quizId, Long studentId);

    SubmissionDto startExam(Long examId, Long studentId);
    
    SubmissionDto submitAnswer(Long submissionId, StudentAnswerDto studentAnswerDto);
    
    SubmissionDto submitQuiz(Long submissionId);
    
    Optional<SubmissionDto> getSubmissionById(Long id);
    
    List<SubmissionDto> getSubmissionsByStudent(Long studentId);
    
    List<SubmissionDto> getSubmissionsByQuiz(Long quizId);
    
    List<SubmissionDto> getSubmissionsByStatus(Submission.SubmissionStatus status);
    
    SubmissionDto gradeSubmission(Long submissionId);
    
    SubmissionDto calculateScore(Long submissionId);

    SubmissionDto submitFullQuiz(SubmissionRequest request, Long studentId);

    Optional<SubmissionDto> getActiveExamSubmission(Long examId, Long studentId);

    void reportExamProgress(Long submissionId, Long studentId, int answeredCount, int totalQuestions);
}
