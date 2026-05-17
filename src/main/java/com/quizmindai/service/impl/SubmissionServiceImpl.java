package com.quizmindai.service.impl;

import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.dto.StudentAnswerDto;
import com.quizmindai.entity.*;
import com.quizmindai.exception.ResourceNotFoundException;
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
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final StudentAnswerRepository studentAnswerRepository;

    public SubmissionServiceImpl(SubmissionRepository submissionRepository,
                                 QuizRepository quizRepository,
                                 ExamRepository examRepository,
                                 QuestionRepository questionRepository,
                                 AnswerRepository answerRepository,
                                 UserRepository userRepository,
                                 StudentAnswerRepository studentAnswerRepository) {
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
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

        Question question = questionRepository.findById(studentAnswerDto.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));
        
        Answer selectedAnswer = null;
        if (studentAnswerDto.getSelectedAnswerId() != null) {
            selectedAnswer = answerRepository.findById(studentAnswerDto.getSelectedAnswerId())
                    .orElse(null);
        }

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

        studentAnswerRepository.save(studentAnswer);
        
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
        calculateScore(submission.getId());
        
        Submission updatedSubmission = submissionRepository.findById(submissionId).get();
        return convertToDto(updatedSubmission);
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
        int maxScore = 0;

        for (StudentAnswer answer : answers) {
            Question question = answer.getQuestion();
            int questionPoints = question.getPoints();
            maxScore += questionPoints;

            boolean isCorrect = false;
            
            if (question.getQuestionType() == Question.QuestionType.MULTIPLE_CHOICE || 
                question.getQuestionType() == Question.QuestionType.TRUE_FALSE) {
                if (answer.getSelectedAnswer() != null && Boolean.TRUE.equals(answer.getSelectedAnswer().getIsCorrect())) {
                    isCorrect = true;
                }
            } else if (question.getQuestionType() == Question.QuestionType.SHORT_ANSWER) {
                String studentText = answer.getTextAnswer() != null ? answer.getTextAnswer().trim().toLowerCase() : "";
                // Check against correct answers
                isCorrect = question.getAnswers().stream()
                        .filter(a -> Boolean.TRUE.equals(a.getIsCorrect()))
                        .anyMatch(a -> a.getAnswerText().trim().toLowerCase().equals(studentText));
            }
            // ESSAY questions need manual grading, so isCorrect remains false by default

            answer.setIsCorrect(isCorrect);
            answer.setScore(isCorrect ? questionPoints : 0);
            if (isCorrect) totalScore += questionPoints;
            
            studentAnswerRepository.save(answer);
        }

        submission.setTotalScore(totalScore);
        submission.setMaxScore(maxScore);
        submission.setPercentageScore(maxScore > 0 ? (double) totalScore / maxScore * 100 : 0.0);
        submission.setStatus(Submission.SubmissionStatus.SUBMITTED);
        submission.setSubmittedAt(java.time.LocalDateTime.now());

        Submission updatedSubmission = submissionRepository.save(submission);
        return convertToDto(updatedSubmission);
    }

    @Override
    public SubmissionDto submitFullQuiz(com.quizmindai.dto.SubmissionRequest request, Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Quiz quiz = null;
        Exam exam = null;

        if (request.getQuizId() != null) {
            quiz = quizRepository.findById(request.getQuizId())
                    .orElseThrow(() -> new RuntimeException("Quiz not found"));
        } else if (request.getExamId() != null) {
            exam = examRepository.findById(request.getExamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", request.getExamId().toString()));
        } else {
            throw new RuntimeException("Ni Quiz ID ni Exam ID fournis");
        }

        Submission submission = Submission.builder()
                .student(student)
                .quiz(quiz)
                .exam(exam)
                .status(Submission.SubmissionStatus.SUBMITTED)
                .startedAt(java.time.LocalDateTime.now().minusMinutes(5)) // Mock start time
                .submittedAt(java.time.LocalDateTime.now())
                .build();

        Submission savedSubmission = submissionRepository.save(submission);

        for (com.quizmindai.dto.StudentAnswerDto answerDto : request.getAnswers()) {
            Question question = questionRepository.findById(answerDto.getQuestionId())
                    .orElseThrow(() -> new RuntimeException("Question not found: " + answerDto.getQuestionId()));
            
            Answer selectedAnswer = null;
            if (answerDto.getSelectedAnswerId() != null) {
                selectedAnswer = answerRepository.findById(answerDto.getSelectedAnswerId())
                        .orElse(null);
            }

            StudentAnswer studentAnswer = StudentAnswer.builder()
                    .submission(savedSubmission)
                    .question(question)
                    .selectedAnswer(selectedAnswer)
                    .textAnswer(answerDto.getTextAnswer())
                    .answeredAt(java.time.LocalDateTime.now())
                    .build();
            
            studentAnswerRepository.save(studentAnswer);
            savedSubmission.getStudentAnswers().add(studentAnswer);
        }

        return calculateScore(savedSubmission.getId());
    }

    private SubmissionDto convertToDto(Submission submission) {
        List<StudentAnswerDto> studentAnswerDtos = submission.getStudentAnswers().stream()
                .map(this::convertStudentAnswerToDto)
                .collect(Collectors.toList());

        Quiz quiz = submission.getQuiz();
        Exam exam = submission.getExam();
        
        int totalQuestions = 0;
        if (quiz != null) totalQuestions = quiz.getQuestions().size();
        else if (exam != null) totalQuestions = exam.getQuestions().size();

        return SubmissionDto.builder()
                .id(submission.getId())
                .startedAt(submission.getStartedAt())
                .submittedAt(submission.getSubmittedAt())
                .totalScore(submission.getTotalScore())
                .maxScore(submission.getMaxScore())
                .percentageScore(submission.getPercentageScore())
                .feedbackIA(submission.getFeedbackIA())
                .status(submission.getStatus())
                .studentId(submission.getStudent().getId())
                .studentFirstName(submission.getStudent().getFirstName())
                .studentLastName(submission.getStudent().getLastName())
                .quizId(quiz != null ? quiz.getId() : null)
                .quizTitle(quiz != null ? quiz.getTitle() : null)
                .examId(exam != null ? exam.getId() : null)
                .examTitle(exam != null ? exam.getTitle() : null)
                .studentAnswers(studentAnswerDtos)
                .answeredQuestions(studentAnswerDtos.size())
                .totalQuestions(totalQuestions)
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
