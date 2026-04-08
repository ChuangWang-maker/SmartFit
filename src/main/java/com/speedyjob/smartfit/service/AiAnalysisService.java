package com.speedyjob.smartfit.service;

import com.speedyjob.smartfit.dto.SmartFitResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AiAnalysisService {

    private final AnalysisProvider provider;

    public SmartFitResult compareAndAnalyze(String resume, String jd) {
        return provider.analyze(jd, resume);
    }
}
