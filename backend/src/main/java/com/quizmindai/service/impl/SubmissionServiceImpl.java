package com.quizmindai.service.impl;

import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.dto.StudentAnswerDto;
import com.quizmindai.entity.*;
import com.quizmindai.entity.Exam.ExamStatus;
import com.quizmindai.exception.QuizMindAiException;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import com.quizmindai.repository.*;
import com.quizmindai.service.ExamMonitoringService;
import com.quizmindai.service.SubmissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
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
    private final ExamMonitoringService examMonitoringService;

    public SubmissionServiceImpl(SubmissionRepository submissionRepository,
                                 QuizRepository quizRepository,
                                 ExamRepository examRepository,
                                 QuestionRepository questionRepository,
                                 AnswerRepository answerRepository,
                                 UserRepository userRepository,
                                 StudentAnswerRepository studentAnswerRepository,
                                 ExamMonitoringService examMonitoringService) {
        this.submissionRepository = submissionRepository;
        this.quizRepository = quizRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
        this.studentAnswerRepository = studentAnswerRepository;
        this.examMonitoringService = examMonitoringService;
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
    public SubmissionDto startExam(Long examId, Long studentId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId.toString()));
        if (exam.getStatut() != ExamStatus.ACTIVE && exam.getStatut() != ExamStatus.LOBBY) {
            throw new QuizMindAiException("Cet examen n'est pas actif");
        }
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", studentId.toString()));

        Optional<Submission> existing = submissionRepository.findByStudentAndExamAndStatus(
                student, exam, Submission.SubmissionStatus.IN_PROGRESS);
        if (existing.isPresent()) {
            SubmissionDto dto = convertToDto(existing.get());
            examMonitoringService.notifyExamStarted(examId, dto);
            return dto;
        }

        int maxScore = exam.getQuestions() != null
                ? exam.getQuestions().stream().mapToInt(Question::getPoints).sum()
                : 0;

        Submission submission = Submission.builder()
                .exam(exam)
                .student(student)
                .status(Submission.SubmissionStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .maxScore(maxScore)
                .build();

        Submission saved = submissionRepository.save(submission);
        SubmissionDto dto = convertToDto(saved);
        examMonitoringService.notifyExamStarted(examId, dto);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SubmissionDto> getActiveExamSubmission(Long examId, Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", studentId.toString()));
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam", "id", examId.toString()));
        return submissionRepository.findByStudentAndExamAndStatus(
                        student, exam, Submission.SubmissionStatus.IN_PROGRESS)
                .map(this::convertToDto);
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

        Submission updatedSubmission = submissionRepository.findById(submissionId).get();
        rejectIfExamDeadlineExceeded(updatedSubmission);
        SubmissionDto dto = convertToDto(updatedSubmission);
        if (updatedSubmission.getExam() != null) {
            examMonitoringService.notifyAnswerSubmitted(updatedSubmission.getExam().getId(), dto);
        }
        return dto;
    }

    @Override
    public SubmissionDto submitQuiz(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));

        rejectIfExamDeadlineExceeded(submission);
        submission.setSubmittedAt(LocalDateTime.now());
        submission.setStatus(Submission.SubmissionStatus.SUBMITTED);

        SubmissionDto result = calculateScore(submission.getId());
        if (submission.getExam() != null) {
            examMonitoringService.notifyExamFinished(submission.getExam().getId(), result);
        }
        return result;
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

        Submission submission;
        if (exam != null) {
            Optional<Submission> inProgress = submissionRepository.findByStudentAndExamAndStatus(
                    student, exam, Submission.SubmissionStatus.IN_PROGRESS);
            if (inProgress.isPresent()) {
                submission = inProgress.get();
                rejectIfExamDeadlineExceeded(submission);
            } else {
                submission = Submission.builder()
                        .student(student)
                        .exam(exam)
                        .status(Submission.SubmissionStatus.IN_PROGRESS)
                        .startedAt(LocalDateTime.now())
                        .maxScore(exam.getQuestions() != null
                                ? exam.getQuestions().stream().mapToInt(Question::getPoints).sum()
                                : 0)
                        .build();
                submission = submissionRepository.save(submission);
            }
        } else {
            submission = Submission.builder()
                    .student(student)
                    .quiz(quiz)
                    .status(Submission.SubmissionStatus.SUBMITTED)
                    .startedAt(LocalDateTime.now())
                    .submittedAt(LocalDateTime.now())
                    .build();
            submission = submissionRepository.save(submission);
        }

        if (exam != null && submission.getId() != null) {
            List<StudentAnswer> existingAnswers = studentAnswerRepository.findBySubmission(submission);
            studentAnswerRepository.deleteAll(existingAnswers);
            submission.getStudentAnswers().clear();
        }

        Submission savedSubmission = submission;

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

        SubmissionDto result = calculateScore(savedSubmission.getId());
        if (exam != null) {
            examMonitoringService.notifyExamFinished(exam.getId(), result);
        }
        return result;
    }

    @Override
    public void reportExamProgress(Long submissionId, Long studentId, int answeredCount, int totalQuestions) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission", submissionId));
        if (!submission.getStudent().getId().equals(studentId)) {
            throw new UnauthorizedAccessException("Cette soumission ne vous appartient pas");
        }
        if (submission.getExam() == null || submission.getStatus() != Submission.SubmissionStatus.IN_PROGRESS) {
            return;
        }
        SubmissionDto dto = convertToDto(submission);
        dto.setAnsweredQuestions(answeredCount);
        dto.setTotalQuestions(totalQuestions);
        examMonitoringService.notifyAnswerSubmitted(submission.getExam().getId(), dto);
    }

    private void rejectIfExamDeadlineExceeded(Submission submission) {
        if (submission.getExam() == null || submission.getStartedAt() == null) {
            return;
        }
        Exam exam = submission.getExam();
        if (exam.getDurationMinutes() == null) {
            return;
        }
        LocalDateTime deadline = submission.getStartedAt().plusMinutes(exam.getDurationMinutes());
        if (LocalDateTime.now().isAfter(deadline)) {
            submission.setStatus(Submission.SubmissionStatus.EXPIRED);
            submission.setSubmittedAt(LocalDateTime.now());
            submissionRepository.save(submission);
            throw new QuizMindAiException("Soumission refusée : temps imparti dépassé");
        }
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

        SubmissionDto dto = SubmissionDto.builder()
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

        if (submission.getStatus() == Submission.SubmissionStatus.IN_PROGRESS
                && exam != null
                && submission.getStartedAt() != null
                && exam.getDurationMinutes() != null) {
            LocalDateTime deadline = submission.getStartedAt().plusMinutes(exam.getDurationMinutes());
            long remaining = Duration.between(LocalDateTime.now(), deadline).getSeconds();
            dto.setRemainingTimeSeconds(Math.max(0, remaining));
        }
        return dto;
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
