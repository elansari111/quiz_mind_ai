package com.quizmindai.evaluation.support;

import com.quizmindai.evaluation.entity.QuestionEval;
import com.quizmindai.evaluation.entity.TypeQuestion;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class EvalAnswerScoring {

    private EvalAnswerScoring() {}

    public static boolean isCorrect(QuestionEval question, String reponseEtudiant) {
        if (reponseEtudiant == null || question.getReponseCorrecte() == null) {
            return false;
        }
        if (question.getType() == TypeQuestion.CHOIX_MULTIPLE) {
            Set<String> expected = splitAnswers(question.getReponseCorrecte());
            Set<String> given = splitAnswers(reponseEtudiant);
            return !expected.isEmpty() && expected.equals(given);
        }
        return normalize(reponseEtudiant).equals(normalize(question.getReponseCorrecte()));
    }

    private static Set<String> splitAnswers(String value) {
        return Arrays.stream(value.split("[,|;]"))
                .map(EvalAnswerScoring::normalize)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase();
    }
}
