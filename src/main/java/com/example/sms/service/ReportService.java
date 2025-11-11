package com.example.sms.service;

import com.example.sms.report.TranscriptEntry;

import java.util.List;
import java.util.UUID;

/**
 * Service for building reports such as GPA summaries and transcripts.
 */
public interface ReportService {

    double computeGpa(UUID studentId);

    List<TranscriptEntry> buildTranscript(UUID studentId);
}
