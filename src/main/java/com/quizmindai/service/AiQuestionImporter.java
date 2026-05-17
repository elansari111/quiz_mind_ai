package com.quizmindai.service;

import com.quizmindai.dto.AiGeneratedAnswerDto;
import com.quizmindai.dto.AiGeneratedQuestionDto;
import com.quizmindai.entity.Answer;
import com.quizmindai.entity.Exam;
import com.quizmindai.entity.Question;
import com.quizmindai.entity.Quiz;
import org.springframework.stereotype.Component;

@Component
public class AiQuestionImporter {

    public void importToQuiz(Quiz quiz, AiGeneratedQuestionDto item, int orderIndex) {
        attachQuestion(item, orderIndex, question -> question.setQuiz(quiz), quiz.getQuestions());
    }

    public void importToExam(Exam exam, AiGeneratedQuestionDto item, int orderIndex) {
        attachQuestion(item, orderIndex, question -> question.setExam(exam), exam.getQuestions());
    }

    private void attachQuestion(
            AiGeneratedQuestionDto item,
            int orderIndex,
            java.util.function.Consumer<Question> parentLinker,
            java.util.List<Question> targetList) {
        Question question = new Question();
        question.setQuestionText(item.getQuestionText());
        question.setQuestionType(mapAiQuestionType(item.getType()));
        question.setPoints(item.getPoints() != null ? item.getPoints() : 1);
        question.setOrderIndex(orderIndex);
        question.setExplicationIA(item.getExplanation());
        parentLinker.accept(question);

        if (item.getAnswers() != null && !item.getAnswers().isEmpty()) {
            int answerIndex = 0;
            for (AiGeneratedAnswerDto answerDto : item.getAnswers()) {
                if (answerDto.getText() == null || answerDto.getText().isBlank()) {
                    continue;
                }
                Answer answer = Answer.builder()
                        .answerText(answerDto.getText().trim())
                        .isCorrect(Boolean.TRUE.equals(answerDto.getIsCorrect()))
                        .orderIndex(answerIndex++)
                        .question(question)
                        .build();
                question.getAnswers().add(answer);
            }
        } else if (item.getExpectedAnswer() != null && !item.getExpectedAnswer().isBlank()) {
            Answer modelAnswer = Answer.builder()
                    .answerText(item.getExpectedAnswer().trim())
                    .isCorrect(true)
                    .orderIndex(0)
                    .question(question)
                    .build();
            question.getAnswers().add(modelAnswer);
        }

        targetList.add(question);
    }

    public static Question.QuestionType mapAiQuestionType(String type) {
        if (type == null || type.isBlank()) {
            return Question.QuestionType.MULTIPLE_CHOICE;
        }
        return switch (type.toUpperCase()) {
            case "TRUE_FALSE", "VRAI_FAUX" -> Question.QuestionType.TRUE_FALSE;
            case "SHORT_ANSWER", "OPEN", "OUVERT" -> Question.QuestionType.SHORT_ANSWER;
            case "ESSAY" -> Question.QuestionType.ESSAY;
            default -> Question.QuestionType.MULTIPLE_CHOICE;
        };
    }
}
