package com.quizmindai.service.impl;

import com.quizmindai.dto.ExamAttemptDto;
import com.quizmindai.dto.ExamLeaderboardEntryDto;
import com.quizmindai.dto.ExamStatisticsDto;
import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Submission;
import com.quizmindai.entity.Submission.SubmissionStatus;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import com.quizmindai.repository.ExamRepository;
import com.quizmindai.repository.SubmissionRepository;
import com.quizmindai.service.ExamMonitoringService;
import com.quizmindai.websocket.ExamLiveEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ExamMonitoringServiceImpl implements ExamMonitoringService {

    private final ExamRepository examRepository;
    private final SubmissionRepository submissionRepository;
    private final ExamLiveEventPublisher liveEvents;

    public ExamMonitoringServiceImpl(ExamRepository examRepository,
                                     SubmissionRepository submissionRepository,
                                     ExamLiveEventPublisher liveEvents) {
        this.examRepository = examRepository;
        this.submissionRepository = submissionRepository;
        this.liveEvents = liveEvents;
    }

    @Override
    public List<ExamAttemptDto> getAttempts(Long examId, String professorEmail) {
        Exam exam = findOwnedExam(examId, professorEmail);
        return submissionRepository.findByExamIdWithStudent(exam.getId()).stream()
                .map(s -> toAttemptDto(s, exam))
                .collect(Collectors.toList());
    }

    @Override
    public ExamStatisticsDto getStatistics(Long examId, String professorEmail) {
        Exam exam = findOwnedExam(examId, professorEmail);
        List<Submission> submissions = submissionRepository.findByExamIdWithStudent(exam.getId());

        int active = 0;
        int finished = 0;
        int highestScore = 0;
        double sumPct = 0;
        int scoredCount = 0;

        for (Submission s : submissions) {
            if (s.getStatus() == SubmissionStatus.IN_PROGRESS) {
                active++;
            } else if (s.getStatus() == SubmissionStatus.SUBMITTED || s.getStatus() == SubmissionStatus.GRADED) {
                finished++;
                if (s.getTotalScore() != null && s.getTotalScore() > highestScore) {
                    highestScore = s.getTotalScore();
                }
                if (s.getPercentageScore() != null) {
                    sumPct += s.getPercentageScore();
                    scoredCount++;
                }
            } else if (s.getStatus() == SubmissionStatus.EXPIRED) {
                finished++;
            }
        }

        ExamStatisticsDto dto = new ExamStatisticsDto();
        dto.setExamId(exam.getId());
        dto.setExamTitle(exam.getTitle());
        dto.setActiveStudentsCount(active);
        dto.setFinishedStudentsCount(finished);
        dto.setTotalStudentsCount(submissions.size());
        dto.setHighestScore(highestScore);
        if (scoredCount > 0) {
            double avgPct = sumPct / scoredCount;
            dto.setAveragePercentage(avgPct);
            dto.setHighestPercentage(submissions.stream()
                    .map(Submission::getPercentageScore)
                    .filter(p -> p != null)
                    .max(Double::compareTo)
                    .orElse(avgPct));
            dto.setAverageScore(submissions.stream()
                    .filter(s -> s.getTotalScore() != null)
                    .mapToInt(Submission::getTotalScore)
                    .average()
                    .orElse(0));
        } else {
            dto.setAveragePercentage(0.0);
            dto.setAverageScore(0.0);
            dto.setHighestPercentage(0.0);
        }
        return dto;
    }

    @Override
    public List<ExamLeaderboardEntryDto> getLeaderboard(Long examId, String professorEmail) {
        findOwnedExam(examId, professorEmail);
        return buildLeaderboard(submissionRepository.findByExamIdWithStudent(examId));
    }

    @Override
    @Transactional
    public void notifyExamStarted(Long examId, SubmissionDto submission) {
        Map<String, Object> payload = basePayload(submission);
        payload.put("startedAt", submission.getStartedAt() != null ? submission.getStartedAt().toString() : null);
        liveEvents.publish(examId, "STUDENT_STARTED_EXAM", payload);
        broadcastLeaderboardUpdate(examId);
    }

    @Override
    @Transactional
    public void notifyAnswerSubmitted(Long examId, SubmissionDto submission) {
        Map<String, Object> payload = basePayload(submission);
        payload.put("answeredQuestions", submission.getAnsweredQuestions());
        payload.put("totalQuestions", submission.getTotalQuestions());
        liveEvents.publish(examId, "ANSWER_SUBMITTED", payload);
    }

    @Override
    @Transactional
    public void notifyExamFinished(Long examId, SubmissionDto submission) {
        Map<String, Object> payload = basePayload(submission);
        payload.put("score", submission.getTotalScore());
        payload.put("maxScore", submission.getMaxScore());
        payload.put("percentage", submission.getPercentageScore());
        payload.put("completedAt", submission.getSubmittedAt() != null ? submission.getSubmittedAt().toString() : null);
        liveEvents.publish(examId, "STUDENT_FINISHED_EXAM", payload);
        broadcastLeaderboardUpdate(examId);
    }

    @Override
    @Transactional
    public void broadcastLeaderboardUpdate(Long examId) {
        List<ExamLeaderboardEntryDto> leaderboard = buildLeaderboard(
                submissionRepository.findByExamIdWithStudent(examId));
        Map<String, Object> payload = new HashMap<>();
        payload.put("leaderboard", leaderboard);
        liveEvents.publish(examId, "LEADERBOARD_UPDATED", payload);
    }

    private List<ExamLeaderboardEntryDto> buildLeaderboard(List<Submission> submissions) {
        List<ExamLeaderboardEntryDto> entries = submissions.stream()
                .filter(s -> s.getStatus() == SubmissionStatus.SUBMITTED
                        || s.getStatus() == SubmissionStatus.GRADED
                        || s.getStatus() == SubmissionStatus.EXPIRED)
                .map(this::toLeaderboardEntry)
                .sorted(Comparator
                        .comparing(ExamLeaderboardEntryDto::getScore, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ExamLeaderboardEntryDto::getCompletionDurationSeconds,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setRank(i + 1);
        }
        return entries;
    }

    private ExamLeaderboardEntryDto toLeaderboardEntry(Submission s) {
        ExamLeaderboardEntryDto e = new ExamLeaderboardEntryDto();
        e.setStudentId(s.getStudent().getId());
        e.setStudentName(s.getStudent().getFirstName() + " " + s.getStudent().getLastName());
        e.setScore(s.getTotalScore() != null ? s.getTotalScore() : 0);
        e.setPercentage(s.getPercentageScore() != null ? s.getPercentageScore() : 0.0);
        e.setStatus(s.getStatus());
        if (s.getStartedAt() != null && s.getSubmittedAt() != null) {
            e.setCompletionDurationSeconds(Duration.between(s.getStartedAt(), s.getSubmittedAt()).getSeconds());
        }
        return e;
    }

    private ExamAttemptDto toAttemptDto(Submission s, Exam exam) {
        ExamAttemptDto dto = new ExamAttemptDto();
        dto.setSubmissionId(s.getId());
        dto.setStudentId(s.getStudent().getId());
        dto.setStudentName(s.getStudent().getFirstName() + " " + s.getStudent().getLastName());
        dto.setStatus(s.getStatus());
        dto.setStartedAt(s.getStartedAt());
        dto.setCompletedAt(s.getSubmittedAt());
        dto.setScore(s.getTotalScore());
        dto.setMaxScore(s.getMaxScore());
        dto.setPercentage(s.getPercentageScore());
        int totalQ = exam.getQuestions() != null ? exam.getQuestions().size() : 0;
        int answered = s.getStudentAnswers() != null ? s.getStudentAnswers().size() : 0;
        dto.setAnsweredQuestions(answered);
        dto.setTotalQuestions(totalQ);
        if (s.getStartedAt() != null && s.getSubmittedAt() != null) {
            dto.setCompletionDurationSeconds(Duration.between(s.getStartedAt(), s.getSubmittedAt()).getSeconds());
        }
        if (s.getStatus() == SubmissionStatus.IN_PROGRESS && s.getStartedAt() != null && exam.getDurationMinutes() != null) {
            LocalDateTime deadline = s.getStartedAt().plusMinutes(exam.getDurationMinutes());
            long remaining = Duration.between(LocalDateTime.now(), deadline).getSeconds();
            dto.setRemainingTimeSeconds(Math.max(0, remaining));
        }
        return dto;
    }

    private Map<String, Object> basePayload(SubmissionDto submission) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("submissionId", submission.getId());
        payload.put("studentId", submission.getStudentId());
        payload.put("studentName",
                (submission.getStudentFirstName() != null ? submission.getStudentFirstName() : "")
                        + " "
                        + (submission.getStudentLastName() != null ? submission.getStudentLastName() : ""));
        payload.put("status", submission.getStatus() != null ? submission.getStatus().name() : null);
        return payload;
    }

    private Exam findOwnedExam(Long examId, String professorEmail) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId.toString()));
        if (exam.getCreatedBy() == null || !exam.getCreatedBy().getEmail().equals(professorEmail)) {
            throw new UnauthorizedAccessException("Vous n'êtes pas l'auteur de cet examen");
        }
        return exam;
    }
}
