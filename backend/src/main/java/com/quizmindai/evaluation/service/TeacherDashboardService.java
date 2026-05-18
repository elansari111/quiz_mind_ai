package com.quizmindai.evaluation.service;

import com.quizmindai.evaluation.dto.QuizLeaderboardEntryDTO;
import com.quizmindai.evaluation.dto.QuizStatisticsDTO;
import com.quizmindai.evaluation.dto.TeacherQuizBoardDTO;
import com.quizmindai.evaluation.dto.TentativeAttemptDTO;
import com.quizmindai.evaluation.dto.TentativeDetailDTO;
import com.quizmindai.evaluation.dto.TeacherQuizSummaryDTO;

import java.util.List;

public interface TeacherDashboardService {

    List<TeacherQuizSummaryDTO> getQuizzesForProf(Long profId);

    TeacherQuizBoardDTO getQuizBoard(Long profId);

    List<TentativeAttemptDTO> getAttemptsForQuiz(Long profId, Long quizId);

    TentativeDetailDTO getTentativeDetail(Long profId, Long tentativeId);

    List<QuizLeaderboardEntryDTO> getLeaderboard(Long profId, Long quizId);

    QuizStatisticsDTO getStatistics(Long profId, Long quizId);
}
