package com.speedyjob.smartfit.controller;

import com.speedyjob.smartfit.dto.SmartFitResult;
import com.speedyjob.smartfit.service.AiAnalysisService;
import com.speedyjob.smartfit.service.FileParserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SmartFitController {

    private final AiAnalysisService aiAnalysisService;
    private final FileParserService fileParserService;

    @PostMapping("/analyze")
    public SmartFitResult analyze(@RequestBody Map<String, String> request) {
        log.info("SmartFit Analysis Request Received");
        return aiAnalysisService.compareAndAnalyze(request.get("resume"), request.get("jd"));
    }

    @PostMapping("/upload-resume")
    public String uploadResume(@RequestParam("file") MultipartFile file) throws Exception {
        return fileParserService.parseFile(file);
    }
}
