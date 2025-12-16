package com.opencv.springboot.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

@Service
public class VideoThumbnailService {

    private final SupabaseStorageService supabaseService;
    private final Map<String, String> jobResults = new ConcurrentHashMap<>();

    public VideoThumbnailService(SupabaseStorageService supabaseService) {
        this.supabaseService = supabaseService;
    }

    public String createJob(String videoUrl, int second) {
        String jobId = UUID.randomUUID().toString();
        jobResults.put(jobId, "PROCESSING");
        processAsync(jobId, videoUrl, second);
        return jobId;
    }

    public String getResult(String jobId) {
        return jobResults.get(jobId);
    }

    @Async
    public void processAsync(String jobId, String videoUrl, int second) {

        Path video = null;
        Path image = null;

        try {
            video = Files.createTempFile("video-", ".mp4");
            image = Files.createTempFile("thumb-", ".jpg");

            downloadVideo(videoUrl, video);
            runFFmpeg(video, image, second);

            byte[] imageBytes = Files.readAllBytes(image);
            String url = supabaseService.uploadImage(imageBytes, jobId + ".jpg");

            jobResults.put(jobId, url);

        } catch (Exception e) {
            jobResults.put(jobId, "FAILED");
            e.printStackTrace();
        } finally {
            try {
                if (video != null) Files.deleteIfExists(video);
                if (image != null) Files.deleteIfExists(image);
            } catch (IOException ignored) {}
        }
    }

    private void downloadVideo(String videoUrl, Path target) throws IOException {
        URL url = new URL(videoUrl);
        try (InputStream in = url.openStream();
             OutputStream out = Files.newOutputStream(target)) {

            byte[] buffer = new byte[8192];
            int r;
            long start = System.currentTimeMillis();

            while ((r = in.read(buffer)) != -1) {
                out.write(buffer, 0, r);
                if (System.currentTimeMillis() - start > 30_000)
                    throw new IOException("Download timeout");
            }
        }
    }

    private void runFFmpeg(Path video, Path image, int second)
            throws IOException, InterruptedException {

        ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg", "-y",
                "-ss", String.valueOf(second),
                "-i", video.toString(),
                "-frames:v", "1",
                image.toString()
        );

        pb.redirectErrorStream(true);
        Process p = pb.start();

        new Thread(() -> {
            try (BufferedReader r =
                         new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                while (r.readLine() != null) {}
            } catch (IOException ignored) {}
        }).start();

        if (!p.waitFor(15, TimeUnit.SECONDS)) {
            p.destroyForcibly();
            throw new RuntimeException("FFmpeg timeout");
        }
    }
}
