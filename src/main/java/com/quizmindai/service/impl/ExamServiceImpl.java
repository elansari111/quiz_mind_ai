package com.quizmindai.service.impl;

import com.quizmindai.dto.ExamRequest;
import com.quizmindai.dto.ExamResponse;
import com.quizmindai.dto.ImportAiQuestionsRequest;
import com.quizmindai.dto.QuestionDto;
import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Exam.ExamStatus;
import com.quizmindai.entity.User;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import com.quizmindai.repository.ExamRepository;
import com.quizmindai.repository.UserRepository;
import com.quizmindai.service.AiQuestionImporter;
import com.quizmindai.service.ExamService;
import com.quizmindai.service.QuestionMapper;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final AiQuestionImporter aiQuestionImporter;
    private final QuestionMapper questionMapper;

    public ExamServiceImpl(ExamRepository examRepository,
                           UserRepository userRepository,
                           SimpMessagingTemplate messagingTemplate,
                           AiQuestionImporter aiQuestionImporter,
                           QuestionMapper questionMapper) {
        this.examRepository = examRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.aiQuestionImporter = aiQuestionImporter;
        this.questionMapper = questionMapper;
    }

    @Override
    public ExamResponse createExam(ExamRequest request, String professorEmail) {
        User professor = findUser(professorEmail);
        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDateDebut(request.getDateDebut());
        exam.setDateFin(request.getDateFin());
        exam.setDurationMinutes(request.getDurationMinutes());
        exam.setStatut(ExamStatus.DRAFT);
        exam.setCreatedBy(professor);
        return toResponse(examRepository.save(exam));
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(Long id) {
        return toResponse(findExam(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllExams() {
        return examRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getExamsByProfessor(String professorEmail) {
        User professor = findUser(professorEmail);
        return examRepository.findByCreatedBy(professor).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getExamsByStatus(ExamStatus status) {
        return examRepository.findByStatut(status).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public ExamResponse updateExam(Long id, ExamRequest request, String professorEmail) {
        Exam exam = findExam(id);
        checkOwnership(exam, professorEmail);
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDateDebut(request.getDateDebut());
        exam.setDateFin(request.getDateFin());
        exam.setDurationMinutes(request.getDurationMinutes());
        return toResponse(examRepository.save(exam));
    }

    @Override
    public ExamResponse changeStatus(Long id, ExamStatus newStatus, String professorEmail) {
        Exam exam = findExam(id);
        checkOwnership(exam, professorEmail);
        exam.setStatut(newStatus);
        return toResponse(examRepository.save(exam));
    }

    @Override
    public void deleteExam(Long id, String professorEmail) {
        Exam exam = findExam(id);
        checkOwnership(exam, professorEmail);
        examRepository.delete(exam);
    }

    @Override
    public ExamResponse startExam(Long id, String professorEmail) {
        Exam exam = findExam(id);
        checkOwnership(exam, professorEmail);
        exam.setStatut(ExamStatus.ACTIVE);
        ExamResponse response = toResponse(examRepository.save(exam));
        // Notifier tous les étudiants connectés via WebSocket
        messagingTemplate.convertAndSend(
            "/topic/exam/" + id,
            Map.of("event", "EXAM_STARTED", "examId", id, "title", exam.getTitle())
        );
        return response;
    }

    @Override
    public ExamResponse finishExam(Long id, String professorEmail) {
        Exam exam = findExam(id);
        checkOwnership(exam, professorEmail);
        exam.setStatut(ExamStatus.FINISHED);
        ExamResponse response = toResponse(examRepository.save(exam));
        // Notifier fin d'examen via WebSocket
        messagingTemplate.convertAndSend(
            "/topic/exam/" + id,
            Map.of("event", "EXAM_FINISHED", "examId", id)
        );
        return response;
    }

    @Override
    public ExamResponse importAiQuestions(Long examId, ImportAiQuestionsRequest request, String professorEmail) {
        Exam exam = findExam(examId);
        checkOwnership(exam, professorEmail);
        int startIndex = exam.getQuestions().size();
        for (int i = 0; i < request.getQuestions().size(); i++) {
            aiQuestionImporter.importToExam(exam, request.getQuestions().get(i), startIndex + i);
        }
        return toResponse(examRepository.save(exam));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionDto> getExamQuestions(Long examId, boolean revealCorrectAnswers) {
        Exam exam = findExam(examId);
        return exam.getQuestions().stream()
                .map(questionMapper::toDto)
                .map(dto -> revealCorrectAnswers ? dto : hideCorrectAnswers(dto))
                .collect(Collectors.toList());
    }

    private QuestionDto hideCorrectAnswers(QuestionDto dto) {
        if (dto.getAnswers() != null) {
            dto.getAnswers().forEach(a -> a.setIsCorrect(null));
        }
        return dto;
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Exam findExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", id.toString()));
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private void checkOwnership(Exam exam, String email) {
        if (!exam.getCreatedBy().getEmail().equals(email)) {
            throw new UnauthorizedAccessException("Vous n'êtes pas l'auteur de cet examen");
        }
    }

    private ExamResponse toResponse(Exam exam) {
        return ExamResponse.builder()
                .id(exam.getId())
                .title(exam.getTitle())
                .description(exam.getDescription())
                .dateDebut(exam.getDateDebut())
                .dateFin(exam.getDateFin())
                .durationMinutes(exam.getDurationMinutes())
                .statut(exam.getStatut())
                .createdById(exam.getCreatedBy().getId())
                .createdByName(exam.getCreatedBy().getFirstName() + " " + exam.getCreatedBy().getLastName())
                .createdAt(exam.getCreatedAt())
                .totalQuestions(exam.getQuestions().size())
                .totalSubmissions(exam.getSubmissions().size())
                .build();
    }
}
