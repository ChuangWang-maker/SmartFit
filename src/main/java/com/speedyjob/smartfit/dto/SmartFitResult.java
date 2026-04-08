package com.speedyjob.smartfit.dto;
import java.util.List;
public record SmartFitResult(int score, int delta, String reasoning, double confidenceScore, String critique, List<String> missingSkills, String improvementPatch) {}