package com.opencv.springboot.dto;

public class JobResponse {
    private String jobId;
    private String status;
    private String url;

    public JobResponse(String jobId, String status) {
        this.jobId = jobId;
        this.status = status;
    }

    public JobResponse(String jobId, String status, String url) {
        this.jobId = jobId;
        this.status = status;
        this.url = url;
    }

    public String getJobId() { return jobId; }
    public String getStatus() { return status; }
    public String getUrl() { return url; }
}

