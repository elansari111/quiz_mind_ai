package com.quizmindai.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * Question liée à un Quiz OU à un Exam.
 * On rend quiz nullable et on ajoute exam pour supporter les deux cas.
 */
@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Question text is required")
    @Size(max = 2000)
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @NotNull(message = "Question type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType questionType;

    @Column(name = "points")
    private Integer points = 1;

    @Column(name = "order_index")
    private Integer orderIndex;

    /** Explication générée par IA après correction */
    @Column(name = "explication_ia", columnDefinition = "TEXT")
    private String explicationIA;

    /** Lié à un Quiz (nullable si lié à un Exam) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = true)
    private Quiz quiz;

    /** Lié à un Exam (nullable si lié à un Quiz) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = true)
    private Exam exam;

    /** Choix de réponses (pour QCM et Vrai/Faux) */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers = new ArrayList<>();

    /** Réponses soumises par les étudiants */
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StudentAnswer> studentAnswers = new ArrayList<>();

    public Question() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Question instance = new Question();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder questionText(String t) { instance.questionText = t; return this; }
        public Builder questionType(QuestionType qt) { instance.questionType = qt; return this; }
        public Builder points(Integer p) { instance.points = p; return this; }
        public Builder orderIndex(Integer o) { instance.orderIndex = o; return this; }
        public Builder explicationIA(String e) { instance.explicationIA = e; return this; }
        public Builder quiz(Quiz q) { instance.quiz = q; return this; }
        public Builder exam(Exam e) { instance.exam = e; return this; }
        public Builder answers(List<Answer> a) { instance.answers = a != null ? a : new ArrayList<>(); return this; }
        public Question build() { return instance; }
    }

    // ─── Getters & Setters ───────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public QuestionType getQuestionType() { return questionType; }
    public void setQuestionType(QuestionType questionType) { this.questionType = questionType; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public String getExplicationIA() { return explicationIA; }
    public void setExplicationIA(String explicationIA) { this.explicationIA = explicationIA; }
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }
    public List<Answer> getAnswers() { return answers; }
    public void setAnswers(List<Answer> answers) { this.answers = answers; }
    public List<StudentAnswer> getStudentAnswers() { return studentAnswers; }
    public void setStudentAnswers(List<StudentAnswer> studentAnswers) { this.studentAnswers = studentAnswers; }

    public enum QuestionType {
        MULTIPLE_CHOICE,  // QCM
        TRUE_FALSE,       // Vrai/Faux
        SHORT_ANSWER,     // Réponse courte
        ESSAY             // Question ouverte
    }
}
