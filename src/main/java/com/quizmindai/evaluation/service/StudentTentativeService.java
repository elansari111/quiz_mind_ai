package com.quizmindai.evaluation.service;

import com.quizmindai.evaluation.dto.ReponseDTO;
import com.quizmindai.evaluation.dto.SubmitTentativeResultDTO;

import java.util.List;

public interface StudentTentativeService {

    SubmitTentativeResultDTO submitTentative(Long tentativeId, Long studentId, String tabSessionId,
                                             List<ReponseDTO> reponses);
}
