package com.quizmindai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "answers")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Answer text is required")
    @Size(max = 500, message = "Answer text must not exceed 500 characters")
    @Column(name = "answer_text", nullable = false)
    private String answerText;

    @Column(name = "is_correct")
    private Boolean isCorrect = false;

    @Column(name = "order_index")
    private Integer orderIndex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @OneToMany(mappedBy = "selectedAnswer")
    private List<StudentAnswer> studentAnswers = new ArrayList<>();

    public Answer() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Answer instance = new Answer();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder answerText(String answerText) { instance.answerText = answerText; return this; }
        public Builder isCorrect(Boolean isCorrect) { instance.isCorrect = isCorrect; return this; }
        public Builder orderIndex(Integer orderIndex) { instance.orderIndex = orderIndex; return this; }
        public Builder question(Question question) { instance.question = question; return this; }
        public Builder studentAnswers(List<StudentAnswer> studentAnswers) { instance.studentAnswers = studentAnswers != null ? studentAnswers : new ArrayList<>(); return this; }
        public Answer build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAnswerText() { return answerText; }
    public void setAnswerText(String answerText) { this.answerText = answerText; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
    public List<StudentAnswer> getStudentAnswers() { return studentAnswers; }
    public void setStudentAnswers(List<StudentAnswer> studentAnswers) { this.studentAnswers = studentAnswers; }
}
