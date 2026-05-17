package com.quizmindai.service;

import com.quizmindai.dto.AnswerDto;
import com.quizmindai.dto.QuestionDto;
import com.quizmindai.entity.Answer;
import com.quizmindai.entity.Question;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class QuestionMapper {

    public QuestionDto toDto(Question question) {
        List<AnswerDto> answers = question.getAnswers().stream()
                .map(this::toAnswerDto)
                .collect(Collectors.toList());

        return QuestionDto.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType())
                .points(question.getPoints())
                .orderIndex(question.getOrderIndex())
                .quizId(question.getQuiz() != null ? question.getQuiz().getId() : null)
                .examId(question.getExam() != null ? question.getExam().getId() : null)
                .answers(answers)
                .correctAnswerCount((int) question.getAnswers().stream()
                        .filter(a -> Boolean.TRUE.equals(a.getIsCorrect()))
                        .count())
                .build();
    }

    private AnswerDto toAnswerDto(Answer answer) {
        return AnswerDto.builder()
                .id(answer.getId())
                .answerText(answer.getAnswerText())
                .isCorrect(answer.getIsCorrect())
                .orderIndex(answer.getOrderIndex())
                .questionId(answer.getQuestion() != null ? answer.getQuestion().getId() : null)
                .build();
    }
}
