package com.speedyjob.smartfit.service;

import com.speedyjob.smartfit.dto.SmartFitResult;

public interface AnalysisProvider {
    SmartFitResult analyze(String jd, String resume);
}