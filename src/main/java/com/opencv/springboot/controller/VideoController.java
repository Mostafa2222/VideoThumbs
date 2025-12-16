package com.opencv.springboot.controller;

import com.opencv.springboot.dto.JobResponse;
import com.opencv.springboot.service.VideoThumbnailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/video")
public class VideoController {

    private final VideoThumbnailService service;

    public VideoController(VideoThumbnailService service) {
        this.service = service;
    }

    @PostMapping("/thumbnail")
    public ResponseEntity<JobResponse> createThumbnail(
            @RequestParam String videoUrl,
            @RequestParam(defaultValue = "2") int second
    ) {
        String jobId = service.createJob(videoUrl, second);
        return ResponseEntity.accepted()
                .body(new JobResponse(jobId, "PROCESSING"));
    }

    @GetMapping("/thumbnail/{jobId}")
    public ResponseEntity<?> getThumbnail(@PathVariable String jobId) {
        String result = service.getResult(jobId);

        if (result == null)
            return ResponseEntity.notFound().build();

        if (result.equals("PROCESSING"))
            return ResponseEntity.accepted().body("PROCESSING");

        if (result.equals("FAILED"))
            return ResponseEntity.status(500).body("FAILED");

        return ResponseEntity.ok(
                new JobResponse(jobId, "DONE", result)
        );
    }
}
