package com.quizmindai.evaluation.scheduler;

import com.quizmindai.evaluation.entity.QuizEval;
import com.quizmindai.evaluation.repository.QuizEvalRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Met à jour périodiquement le flag {@code actif} des quiz (module eval).
 */
@Component
public class QuizActifScheduler {

    private final QuizEvalRepository quizRepository;

    public QuizActifScheduler(QuizEvalRepository quizRepository) {
        this.quizRepository = quizRepository;
    }

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void refreshQuizActifFlags() {
        List<QuizEval> quizzes = quizRepository.findAll();
        for (QuizEval quiz : quizzes) {
            quiz.refreshActif();
        }
        quizRepository.saveAll(quizzes);
    }
}
