package com.quizmindai.evaluation.service.impl;

import com.quizmindai.evaluation.dto.StartQuizResponseDTO;
import com.quizmindai.evaluation.entity.QuizEval;
import com.quizmindai.evaluation.entity.RoleUtilisateur;
import com.quizmindai.evaluation.entity.StatutTentative;
import com.quizmindai.evaluation.entity.TentativeQuiz;
import com.quizmindai.evaluation.entity.Utilisateur;
import com.quizmindai.evaluation.exception.DuplicateTabSessionException;
import com.quizmindai.evaluation.repository.QuizEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import com.quizmindai.evaluation.service.StudentQuizService;
import com.quizmindai.evaluation.websocket.QuizWebSocketController;
import com.quizmindai.evaluation.websocket.dto.StudentDuplicateTabMessage;
import com.quizmindai.evaluation.websocket.dto.StudentStartedQuizMessage;
import com.quizmindai.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class StudentQuizServiceImpl implements StudentQuizService {

    private final QuizEvalRepository quizRepository;
    private final TentativeQuizRepository tentativeRepository;
    private final UtilisateurEvalRepository utilisateurRepository;
    private final QuizWebSocketController webSocketController;

    public StudentQuizServiceImpl(QuizEvalRepository quizRepository,
                                  TentativeQuizRepository tentativeRepository,
                                  UtilisateurEvalRepository utilisateurRepository,
                                  QuizWebSocketController webSocketController) {
        this.quizRepository = quizRepository;
        this.tentativeRepository = tentativeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.webSocketController = webSocketController;
    }

    @Override
    public StartQuizResponseDTO startQuiz(Long quizId, Long studentId, String tabSessionId) {
        Utilisateur etudiant = utilisateurRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", studentId));

        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new IllegalArgumentException("L'utilisateur doit être un étudiant");
        }

        QuizEval quiz = quizRepository.findByIdWithProfesseur(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));

        if (quiz.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Ce quiz n'est pas encore disponible");
        }

        String sessionId = (tabSessionId != null && !tabSessionId.isBlank())
                ? tabSessionId
                : UUID.randomUUID().toString();

        Optional<TentativeQuiz> existing = tentativeRepository.findByEtudiant_IdAndQuiz_IdAndStatut(
                studentId, quizId, StatutTentative.EN_COURS);

        if (existing.isPresent()) {
            TentativeQuiz enCours = existing.get();
            webSocketController.studentDuplicateTab(
                    quiz.getProfesseur().getId(),
                    new StudentDuplicateTabMessage(quizId, etudiant.getNom(), enCours.getId()));
            throw new DuplicateTabSessionException(
                    "Une tentative est déjà en cours sur un autre onglet");
        }

        LocalDateTime startedAt = LocalDateTime.now();
        TentativeQuiz tentative = new TentativeQuiz();
        tentative.setEtudiant(etudiant);
        tentative.setQuiz(quiz);
        tentative.setDateDebut(startedAt);
        tentative.setStatut(StatutTentative.EN_COURS);
        tentative.setTabSessionId(sessionId);

        TentativeQuiz saved = tentativeRepository.save(tentative);

        webSocketController.studentStartedQuiz(
                quiz.getProfesseur().getId(),
                new StudentStartedQuizMessage(quizId, etudiant.getNom(), startedAt));

        return new StartQuizResponseDTO(saved.getId(), sessionId);
    }
}
