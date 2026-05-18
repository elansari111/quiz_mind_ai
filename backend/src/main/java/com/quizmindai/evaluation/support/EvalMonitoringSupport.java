package com.quizmindai.evaluation.support;

import com.quizmindai.evaluation.dto.QuizLeaderboardEntryDTO;
import com.quizmindai.evaluation.dto.QuizStatisticsDTO;
import com.quizmindai.evaluation.entity.QuestionEval;
import com.quizmindai.evaluation.entity.QuizEval;
import com.quizmindai.evaluation.entity.StatutTentative;
import com.quizmindai.evaluation.entity.TentativeQuiz;
import com.quizmindai.evaluation.repository.QuestionEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class EvalMonitoringSupport {

    private final TentativeQuizRepository tentativeRepository;
    private final QuestionEvalRepository questionRepository;

    public EvalMonitoringSupport(TentativeQuizRepository tentativeRepository,
                                 QuestionEvalRepository questionRepository) {
        this.tentativeRepository = tentativeRepository;
        this.questionRepository = questionRepository;
    }

    public List<QuizLeaderboardEntryDTO> buildLeaderboard(Long quizId, Long profId) {
        List<TentativeQuiz> tentatives = tentativeRepository.findByQuizIdAndProfesseurId(quizId, profId);
        int totalPoints = totalPointsForQuiz(quizId);
        List<QuizLeaderboardEntryDTO> entries = tentatives.stream()
                .filter(t -> t.getStatut() == StatutTentative.TERMINE || t.getStatut() == StatutTentative.EXPIRE)
                .map(t -> toLeaderboardEntry(t, totalPoints))
                .sorted(Comparator
                        .comparing(QuizLeaderboardEntryDTO::getScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(QuizLeaderboardEntryDTO::getCompletionDurationSeconds,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }
        return entries;
    }

    public QuizStatisticsDTO buildStatistics(QuizEval quiz, Long profId) {
        List<TentativeQuiz> tentatives = tentativeRepository.findByQuizIdAndProfesseurId(quiz.getId(), profId);
        int active = 0;
        int finished = 0;
        int highest = 0;
        double sumPct = 0;
        int scored = 0;
        int totalPoints = totalPointsForQuiz(quiz.getId());

        for (TentativeQuiz t : tentatives) {
            if (t.getStatut() == StatutTentative.EN_COURS) {
                active++;
            } else if (t.getStatut() == StatutTentative.TERMINE || t.getStatut() == StatutTentative.EXPIRE) {
                finished++;
                int score = t.getScore() != null ? t.getScore() : 0;
                if (score > highest) {
                    highest = score;
                }
                if (totalPoints > 0) {
                    sumPct += (score * 100.0) / totalPoints;
                    scored++;
                }
            }
        }

        QuizStatisticsDTO dto = new QuizStatisticsDTO();
        dto.setQuizId(quiz.getId());
        dto.setQuizTitre(quiz.getTitre());
        dto.setActiveStudentsCount(active);
        dto.setFinishedStudentsCount(finished);
        dto.setTotalStudentsCount(tentatives.size());
        dto.setHighestScore(highest);
        if (scored > 0) {
            dto.setAveragePercentage(sumPct / scored);
            dto.setAverageScore(tentatives.stream()
                    .filter(t -> t.getScore() != null)
                    .mapToInt(TentativeQuiz::getScore)
                    .average()
                    .orElse(0));
        } else {
            dto.setAveragePercentage(0.0);
            dto.setAverageScore(0.0);
        }
        return dto;
    }

    public int resolveRank(Long quizId, Long profId, Long studentId) {
        return buildLeaderboard(quizId, profId).stream()
                .filter(e -> e.getStudentId().equals(studentId))
                .mapToInt(QuizLeaderboardEntryDTO::getRank)
                .findFirst()
                .orElse(0);
    }

    private QuizLeaderboardEntryDTO toLeaderboardEntry(TentativeQuiz t, int totalPoints) {
        QuizLeaderboardEntryDTO e = new QuizLeaderboardEntryDTO();
        e.setStudentId(t.getEtudiantId());
        e.setStudentName(t.getEtudiant().getNom());
        e.setTentativeId(t.getId());
        e.setScore(t.getScore() != null ? t.getScore() : 0);
        e.setTotalPoints(totalPoints);
        e.setPercentage(totalPoints > 0 && t.getScore() != null
                ? (t.getScore() * 100.0) / totalPoints
                : 0.0);
        e.setStatut(t.getStatut());
        if (t.getDateDebut() != null && t.getDateFin() != null) {
            e.setCompletionDurationSeconds(Duration.between(t.getDateDebut(), t.getDateFin()).getSeconds());
        }
        return e;
    }

    private int totalPointsForQuiz(Long quizId) {
        return questionRepository.findByQuiz_IdOrderByIdAsc(quizId).stream()
                .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
                .sum();
    }
}
