package com.quizmindai.service.impl;

import com.quizmindai.dto.QuizDto;
import com.quizmindai.dto.QuestionDto;
import com.quizmindai.entity.Quiz;
import com.quizmindai.entity.Question;
import com.quizmindai.entity.User;
import com.quizmindai.repository.QuizRepository;
import com.quizmindai.repository.UserRepository;
import com.quizmindai.service.QuizService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    public QuizServiceImpl(QuizRepository quizRepository, UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
    }

    @Override
    public QuizDto createQuiz(QuizDto quizDto, Long createdBy) {
        User user = userRepository.findById(createdBy)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Quiz quiz = Quiz.builder()
                .title(quizDto.getTitle())
                .description(quizDto.getDescription())
                .durationMinutes(quizDto.getDurationMinutes())
                .isActive(true)
                .createdBy(user)
                .build();

        Quiz savedQuiz = quizRepository.save(quiz);
        return convertToDto(savedQuiz);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<QuizDto> getQuizById(Long id) {
        return quizRepository.findById(id)
                .map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizDto> getQuizzesByCreatedBy(Long createdBy) {
        return quizRepository.findByCreatedBy(
                userRepository.findById(createdBy)
                        .orElseThrow(() -> new RuntimeException("User not found"))
        ).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizDto> getActiveQuizzes() {
        return quizRepository.findByIsActive(true).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public QuizDto updateQuiz(Long id, QuizDto quizDto) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        quiz.setTitle(quizDto.getTitle());
        quiz.setDescription(quizDto.getDescription());
        quiz.setDurationMinutes(quizDto.getDurationMinutes());
        quiz.setIsActive(quizDto.getIsActive());

        Quiz updatedQuiz = quizRepository.save(quiz);
        return convertToDto(updatedQuiz);
    }

    @Override
    public void deleteQuiz(Long id) {
        if (!quizRepository.existsById(id)) {
            throw new RuntimeException("Quiz not found");
        }
        quizRepository.deleteById(id);
    }

    @Override
    public QuizDto activateQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        quiz.setIsActive(true);
        Quiz updatedQuiz = quizRepository.save(quiz);
        return convertToDto(updatedQuiz);
    }

    @Override
    public QuizDto deactivateQuiz(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        quiz.setIsActive(false);
        Quiz updatedQuiz = quizRepository.save(quiz);
        return convertToDto(updatedQuiz);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizDto> searchQuizzesByTitle(String title) {
        return quizRepository.findByTitleContaining(title).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private QuizDto convertToDto(Quiz quiz) {
        List<QuestionDto> questionDtos = quiz.getQuestions().stream()
                .map(this::convertQuestionToDto)
                .collect(Collectors.toList());

        return QuizDto.builder()
                .id(quiz.getId())
                .title(quiz.getTitle())
                .description(quiz.getDescription())
                .durationMinutes(quiz.getDurationMinutes())
                .isActive(quiz.getIsActive())
                .createdById(quiz.getCreatedBy().getId())
                .createdByFirstName(quiz.getCreatedBy().getFirstName())
                .createdByLastName(quiz.getCreatedBy().getLastName())
                .createdAt(quiz.getCreatedAt())
                .updatedAt(quiz.getUpdatedAt())
                .questions(questionDtos)
                .totalQuestions(questionDtos.size())
                .maxScore(questionDtos.stream()
                        .mapToInt(QuestionDto::getPoints)
                        .sum())
                .build();
    }

    private QuestionDto convertQuestionToDto(Question question) {
        return QuestionDto.builder()
                .id(question.getId())
                .questionText(question.getQuestionText())
                .questionType(question.getQuestionType())
                .points(question.getPoints())
                .orderIndex(question.getOrderIndex())
                .quizId(question.getQuiz().getId())
                .correctAnswerCount((int) question.getAnswers().stream()
                        .filter(answer -> answer.getIsCorrect())
                        .count())
                .build();
    }
}
