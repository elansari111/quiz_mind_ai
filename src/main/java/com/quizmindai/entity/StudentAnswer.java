package com.quizmindai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_answers")
public class StudentAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 1000, message = "Text answer must not exceed 1000 characters")
    @Column(name = "text_answer", columnDefinition = "TEXT")
    private String textAnswer;

    @Column(name = "score")
    private Integer score;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private Submission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_answer_id")
    private Answer selectedAnswer;

    public StudentAnswer() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private StudentAnswer instance = new StudentAnswer();

        public Builder id(Long id) {
            instance.id = id;
            return this;
        }

        public Builder textAnswer(String textAnswer) {
            instance.textAnswer = textAnswer;
            return this;
        }

        public Builder score(Integer score) {
            instance.score = score;
            return this;
        }

        public Builder isCorrect(Boolean isCorrect) {
            instance.isCorrect = isCorrect;
            return this;
        }

        public Builder answeredAt(LocalDateTime answeredAt) {
            instance.answeredAt = answeredAt;
            return this;
        }

        public Builder submission(Submission submission) {
            instance.submission = submission;
            return this;
        }

        public Builder question(Question question) {
            instance.question = question;
            return this;
        }

        public Builder selectedAnswer(Answer selectedAnswer) {
            instance.selectedAnswer = selectedAnswer;
            return this;
        }

        public StudentAnswer build() {
            return instance;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTextAnswer() { return textAnswer; }
    public void setTextAnswer(String textAnswer) { this.textAnswer = textAnswer; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }

    public LocalDateTime getAnsweredAt() { return answeredAt; }
    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }

    public Submission getSubmission() { return submission; }
    public void setSubmission(Submission submission) { this.submission = submission; }

    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }

    public Answer getSelectedAnswer() { return selectedAnswer; }
    public void setSelectedAnswer(Answer selectedAnswer) { this.selectedAnswer = selectedAnswer; }

    public Answer getAnswer() { return selectedAnswer; }

    @PrePersist
    protected void onCreate() {
        answeredAt = LocalDateTime.now();
    }
}
