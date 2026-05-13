package com.quizmindai.service.impl;

import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.dto.StudentAnswerDto;
import com.quizmindai.entity.*;
import com.quizmindai.repository.*;
import com.quizmindai.service.SubmissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    public SubmissionServiceImpl(SubmissionRepository submissionRepository, QuizRepository quizRepository,
                                 UserRepository userRepository, StudentAnswerRepository studentAnswerRepository) {
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.studentAnswerRepository = studentAnswerRepository;
    }

    @Override
    public SubmissionDto startQuiz(Long quizId, Long studentId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Check if student already has an in-progress submission
        Optional<Submission> existingSubmission = submissionRepository
                .findByStudentAndQuizAndStatus(student, quiz, Submission.SubmissionStatus.IN_PROGRESS);
        
        if (existingSubmission.isPresent()) {
            return convertToDto(existingSubmission.get());
        }

        Submission submission = Submission.builder()
                .quiz(quiz)
                .student(student)
                .status(Submission.SubmissionStatus.IN_PROGRESS)
                .maxScore(quiz.getQuestions().stream()
                        .mapToInt(Question::getPoints)
                        .sum())
                .build();

        Submission savedSubmission = submissionRepository.save(submission);
        return convertToDto(savedSubmission);
    }

    @Override
    public SubmissionDto submitAnswer(Long submissionId, StudentAnswerDto studentAnswerDto) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        Question question = null; // TODO: Load question from repository
        Answer selectedAnswer = null; // TODO: Load answer from repository

        // Check if answer already exists for this question
        Optional<StudentAnswer> existingAnswer = studentAnswerRepository
                .findBySubmissionAndQuestion(submission, question);

        StudentAnswer studentAnswer;
        if (existingAnswer.isPresent()) {
            studentAnswer = existingAnswer.get();
            studentAnswer.setTextAnswer(studentAnswerDto.getTextAnswer());
            studentAnswer.setSelectedAnswer(selectedAnswer);
        } else {
            studentAnswer = StudentAnswer.builder()
                    .submission(submission)
                    .question(question)
                    .textAnswer(studentAnswerDto.getTextAnswer())
                    .selectedAnswer(selectedAnswer)
                    .build();
        }

        StudentAnswer savedAnswer = studentAnswerRepository.save(studentAnswer);
        
        // Update submission with current answers
        Submission updatedSubmission = submissionRepository.findById(submissionId).get();
        return convertToDto(updatedSubmission);
    }

    @Override
    public SubmissionDto submitQuiz(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        submission.setSubmittedAt(java.time.LocalDateTime.now());
        submission.setStatus(Submission.SubmissionStatus.SUBMITTED);

        // Calculate score
        Submission gradedSubmission = submission;
        calculateScore(submission.getId());
        
        return convertToDto(gradedSubmission);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SubmissionDto> getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        return submissionRepository.findByStudent(student).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByQuiz(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        
        return submissionRepository.findByQuiz(quiz).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionDto> getSubmissionsByStatus(Submission.SubmissionStatus status) {
        return submissionRepository.findByStatus(status).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public SubmissionDto gradeSubmission(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        submission.setStatus(Submission.SubmissionStatus.GRADED);
        Submission gradedSubmission = submissionRepository.save(submission);
        
        return convertToDto(gradedSubmission);
    }

    @Override
    public SubmissionDto calculateScore(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        List<StudentAnswer> answers = studentAnswerRepository.findBySubmission(submission);
        
        int totalScore = 0;
        int correctAnswers = 0;

        for (StudentAnswer answer : answers) {
            boolean isCorrect = false;
            int questionPoints = answer.getQuestion().getPoints();

            // TODO: Implement proper grading logic based on question type
            if (answer.getSelectedAnswer() != null && answer.getSelectedAnswer().getIsCorrect()) {
                isCorrect = true;
                totalScore += questionPoints;
                correctAnswers++;
            }

            answer.setIsCorrect(isCorrect);
            answer.setScore(isCorrect ? questionPoints : 0);
            studentAnswerRepository.save(answer);
        }

        submission.setTotalScore(totalScore);
        submission.setPercentageScore(submission.getMaxScore() > 0 ? 
                (double) totalScore / submission.getMaxScore() * 100 : 0.0);

        Submission updatedSubmission = submissionRepository.save(submission);
        return convertToDto(updatedSubmission);
    }

    private SubmissionDto convertToDto(Submission submission) {
        List<StudentAnswerDto> studentAnswerDtos = submission.getStudentAnswers().stream()
                .map(this::convertStudentAnswerToDto)
                .collect(Collectors.toList());

        return SubmissionDto.builder()
                .id(submission.getId())
                .startedAt(submission.getStartedAt())
                .submittedAt(submission.getSubmittedAt())
                .totalScore(submission.getTotalScore())
                .maxScore(submission.getMaxScore())
                .percentageScore(submission.getPercentageScore())
                .status(submission.getStatus())
                .studentId(submission.getStudent().getId())
                .studentFirstName(submission.getStudent().getFirstName())
                .studentLastName(submission.getStudent().getLastName())
                .quizId(submission.getQuiz().getId())
                .quizTitle(submission.getQuiz().getTitle())
                .studentAnswers(studentAnswerDtos)
                .answeredQuestions(studentAnswerDtos.size())
                .totalQuestions(submission.getQuiz().getQuestions().size())
                .build();
    }

    private StudentAnswerDto convertStudentAnswerToDto(StudentAnswer studentAnswer) {
        return StudentAnswerDto.builder()
                .id(studentAnswer.getId())
                .textAnswer(studentAnswer.getTextAnswer())
                .score(studentAnswer.getScore())
                .isCorrect(studentAnswer.getIsCorrect())
                .answeredAt(studentAnswer.getAnsweredAt())
                .submissionId(studentAnswer.getSubmission().getId())
                .questionId(studentAnswer.getQuestion().getId())
                .questionText(studentAnswer.getQuestion().getQuestionText())
                .selectedAnswerId(studentAnswer.getSelectedAnswer() != null ? 
                        studentAnswer.getSelectedAnswer().getId() : null)
                .selectedAnswerText(studentAnswer.getSelectedAnswer() != null ? 
                        studentAnswer.getSelectedAnswer().getAnswerText() : null)
                .build();
    }
}
