package com.quizmindai.service;

import com.quizmindai.dto.ExamAttemptDto;
import com.quizmindai.dto.ExamLeaderboardEntryDto;
import com.quizmindai.dto.ExamStatisticsDto;
import com.quizmindai.dto.SubmissionDto;

import java.util.List;

public interface ExamMonitoringService {

    List<ExamAttemptDto> getAttempts(Long examId, String professorEmail);

    ExamStatisticsDto getStatistics(Long examId, String professorEmail);

    List<ExamLeaderboardEntryDto> getLeaderboard(Long examId, String professorEmail);

    void notifyExamStarted(Long examId, SubmissionDto submission);

    void notifyAnswerSubmitted(Long examId, SubmissionDto submission);

    void notifyExamFinished(Long examId, SubmissionDto submission);

    void broadcastLeaderboardUpdate(Long examId);
}
