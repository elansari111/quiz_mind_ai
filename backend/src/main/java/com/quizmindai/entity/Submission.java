package com.quizmindai.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Soumission d'un étudiant pour un Quiz OU un Exam.
 * quiz et exam sont mutuellement exclusifs (l'un est null).
 */
@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "total_score")
    private Integer totalScore;

    @Column(name = "max_score")
    private Integer maxScore;

    @Column(name = "percentage_score")
    private Double percentageScore;

    /** Feedback global généré par l'IA */
    @Column(name = "feedback_ia", columnDefinition = "TEXT")
    private String feedbackIA;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SubmissionStatus status = SubmissionStatus.IN_PROGRESS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    /** Lié à un Quiz (null si c'est un examen) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    /** Lié à un Exam (null si c'est un quiz) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentAnswer> studentAnswers = new ArrayList<>();

    public Submission() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Submission instance = new Submission();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder startedAt(LocalDateTime s) { instance.startedAt = s; return this; }
        public Builder submittedAt(LocalDateTime s) { instance.submittedAt = s; return this; }
        public Builder totalScore(Integer t) { instance.totalScore = t; return this; }
        public Builder maxScore(Integer m) { instance.maxScore = m; return this; }
        public Builder percentageScore(Double p) { instance.percentageScore = p; return this; }
        public Builder feedbackIA(String f) { instance.feedbackIA = f; return this; }
        public Builder status(SubmissionStatus s) { instance.status = s; return this; }
        public Builder student(User u) { instance.student = u; return this; }
        public Builder quiz(Quiz q) { instance.quiz = q; return this; }
        public Builder exam(Exam e) { instance.exam = e; return this; }
        public Builder studentAnswers(List<StudentAnswer> a) { instance.studentAnswers = a != null ? a : new ArrayList<>(); return this; }
        public Submission build() { return instance; }
    }

    @PrePersist
    protected void onCreate() {
        if (startedAt == null) startedAt = LocalDateTime.now();
    }

    // ─── Getters & Setters ───────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    public Double getPercentageScore() { return percentageScore; }
    public void setPercentageScore(Double percentageScore) { this.percentageScore = percentageScore; }
    public String getFeedbackIA() { return feedbackIA; }
    public void setFeedbackIA(String feedbackIA) { this.feedbackIA = feedbackIA; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }
    public List<StudentAnswer> getStudentAnswers() { return studentAnswers; }
    public void setStudentAnswers(List<StudentAnswer> studentAnswers) { this.studentAnswers = studentAnswers; }

    public enum SubmissionStatus { IN_PROGRESS, SUBMITTED, GRADED, EXPIRED }
}
