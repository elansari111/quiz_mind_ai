package com.quizmindai.service.impl;

import com.quizmindai.dto.ExamRequest;
import com.quizmindai.dto.ExamResponse;
import com.quizmindai.dto.ImportAiQuestionsRequest;
import com.quizmindai.dto.QuestionDto;
import com.quizmindai.entity.Answer;
import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Exam.ExamStatus;
import com.quizmindai.entity.Question;
import com.quizmindai.entity.Quiz;
import com.quizmindai.entity.User;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import com.quizmindai.exception.QuizMindAiException;
import com.quizmindai.repository.ExamRepository;
import com.quizmindai.repository.QuizRepository;
import com.quizmindai.repository.UserRepository;
import com.quizmindai.service.AiQuestionImporter;
import com.quizmindai.service.ExamService;
import com.quizmindai.service.QuestionMapper;
import com.quizmindai.websocket.ExamWebSocketController;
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
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final AiQuestionImporter aiQuestionImporter;
    private final QuestionMapper questionMapper;
    private final ExamWebSocketController examWebSocketController;

    public ExamServiceImpl(ExamRepository examRepository,
                           QuizRepository quizRepository,
                           UserRepository userRepository,
                           SimpMessagingTemplate messagingTemplate,
                           AiQuestionImporter aiQuestionImporter,
                           QuestionMapper questionMapper,
                           ExamWebSocketController examWebSocketController) {
        this.examRepository = examRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
        this.aiQuestionImporter = aiQuestionImporter;
        this.questionMapper = questionMapper;
        this.examWebSocketController = examWebSocketController;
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
        if (status == ExamStatus.ACTIVE) {
            return examRepository.findAll().stream()
                    .filter(e -> e.getStatut() == ExamStatus.ACTIVE || e.getStatut() == ExamStatus.LOBBY)
                    .map(this::toResponse)
                    .collect(Collectors.toList());
        }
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
    public ExamResponse openLobby(Long id, String professorEmail) {
        try {
            Exam exam = findExam(id);
            checkOwnership(exam, professorEmail);
            exam.setStatut(ExamStatus.LOBBY);
            ExamResponse response = toResponse(examRepository.save(exam));
            
            // Construction sûre du message sans utiliser Map.of (qui crashe si null)
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("event", "EXAM_STARTED");
            payload.put("examId", id);
            payload.put("title", exam.getTitle() != null ? exam.getTitle() : "Examen");
            payload.put("status", "LOBBY");
            
            // Notifier tous les étudiants connectés
            messagingTemplate.convertAndSend("/topic/notifications", payload);
            return response;
        } catch (Exception e) {
            System.err.println("❌ ERREUR LORS DE L'OUVERTURE DU LOBBY : " + e.getMessage());
            e.printStackTrace();
            throw new QuizMindAiException("Erreur d'ouverture du lobby : " + e.getMessage());
        }
    }

    @Override
    public ExamResponse startExam(Long id, String professorEmail) {
        try {
            Exam exam = findExam(id);
            checkOwnership(exam, professorEmail);
            exam.setStatut(ExamStatus.ACTIVE);

            // Reset startedAt to NOW for all student submissions that are in progress
            if (exam.getSubmissions() != null) {
                java.time.LocalDateTime now = java.time.LocalDateTime.now();
                for (com.quizmindai.entity.Submission sub : exam.getSubmissions()) {
                    if (sub.getStatus() == com.quizmindai.entity.Submission.SubmissionStatus.IN_PROGRESS) {
                        sub.setStartedAt(now);
                    }
                }
            }

            ExamResponse response = toResponse(examRepository.save(exam));
            
            // Construction sûre du message sans utiliser Map.of (qui crashe si null)
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("event", "EXAM_LAUNCHED");
            payload.put("examId", id);
            payload.put("title", exam.getTitle() != null ? exam.getTitle() : "Examen");
            
            // Notifier tous les étudiants dans le lobby via WebSocket
            messagingTemplate.convertAndSend("/topic/exam/" + id, payload);
            
            if (exam.getDurationMinutes() != null && exam.getDurationMinutes() > 0) {
                examWebSocketController.startTimer(id, exam.getDurationMinutes() * 60);
            }
            return response;
        } catch (Exception e) {
            System.err.println("❌ ERREUR LORS DU LANCEMENT DE L'EXAMEN : " + e.getMessage());
            e.printStackTrace();
            throw new QuizMindAiException("Erreur de lancement : " + e.getMessage());
        }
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
    public ExamResponse importQuestionsFromQuiz(Long examId, Long quizId, String professorEmail) {
        Exam exam = findExam(examId);
        checkOwnership(exam, professorEmail);

        if (exam.getStatut() == ExamStatus.FINISHED || exam.getStatut() == ExamStatus.CANCELLED) {
            throw new QuizMindAiException("Impossible d'ajouter des questions à un examen terminé ou annulé");
        }

        if (quizId == null) {
            throw new ResourceNotFoundException("Quiz", "id", "null");
        }

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", "id", quizId.toString()));

        // Vérifier aussi que le prof est l'auteur du quiz (sécurité)
        if (!quiz.getCreatedBy().getEmail().equals(professorEmail)) {
            throw new UnauthorizedAccessException("Vous n'êtes pas l'auteur du quiz source");
        }

        int startIndex = exam.getQuestions().size();
        List<Question> quizQuestions = quiz.getQuestions();
        
        for (int i = 0; i < quizQuestions.size(); i++) {
            Question original = quizQuestions.get(i);
            Question clone = new Question();
            clone.setQuestionText(original.getQuestionText());
            clone.setQuestionType(original.getQuestionType());
            clone.setPoints(original.getPoints() != null ? original.getPoints() : 1);
            clone.setOrderIndex(startIndex + i);
            clone.setExplicationIA(original.getExplicationIA());
            clone.setExam(exam);

            // Copier les réponses
            if (original.getAnswers() != null) {
                for (Answer originalAnswer : original.getAnswers()) {
                    Answer cloneAnswer = new Answer();
                    cloneAnswer.setAnswerText(originalAnswer.getAnswerText());
                    cloneAnswer.setIsCorrect(originalAnswer.getIsCorrect());
                    cloneAnswer.setOrderIndex(originalAnswer.getOrderIndex());
                    cloneAnswer.setQuestion(clone);
                    clone.getAnswers().add(cloneAnswer);
                }
            }
            exam.getQuestions().add(clone);
        }

        Exam saved = examRepository.saveAndFlush(exam);
        return toResponse(saved);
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
        if (id == null) {
            throw new ResourceNotFoundException("Exam", "id", "null");
        }
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", id.toString()));
    }

    private User findUser(String email) {
        if (email == null) {
            throw new ResourceNotFoundException("User", "email", "null");
        }
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    private void checkOwnership(Exam exam, String email) {
        if (exam.getCreatedBy() == null || !exam.getCreatedBy().getEmail().equals(email)) {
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
                .createdById(exam.getCreatedBy() != null ? exam.getCreatedBy().getId() : null)
                .createdByName(exam.getCreatedBy() != null ? 
                    exam.getCreatedBy().getFirstName() + " " + exam.getCreatedBy().getLastName() : "Inconnu")
                .createdAt(exam.getCreatedAt())
                .totalQuestions(exam.getQuestions() != null ? exam.getQuestions().size() : 0)
                .totalSubmissions(exam.getSubmissions() != null ? exam.getSubmissions().size() : 0)
                .build();
    }
}
