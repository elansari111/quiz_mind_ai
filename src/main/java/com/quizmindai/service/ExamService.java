package com.quizmindai.service;

import com.quizmindai.dto.ExamRequest;
import com.quizmindai.dto.ExamResponse;
import com.quizmindai.entity.Exam.ExamStatus;

import java.util.List;

public interface ExamService {

    ExamResponse createExam(ExamRequest request, String professorEmail);

    ExamResponse getExamById(Long id);

    List<ExamResponse> getAllExams();

    List<ExamResponse> getExamsByProfessor(String professorEmail);

    List<ExamResponse> getExamsByStatus(ExamStatus status);

    ExamResponse updateExam(Long id, ExamRequest request, String professorEmail);

    ExamResponse changeStatus(Long id, ExamStatus newStatus, String professorEmail);

    void deleteExam(Long id, String professorEmail);

    /** Démarre un examen en temps réel et notifie via WebSocket */
    ExamResponse startExam(Long id, String professorEmail);

    /** Termine un examen et notifie via WebSocket */
    ExamResponse finishExam(Long id, String professorEmail);
}
