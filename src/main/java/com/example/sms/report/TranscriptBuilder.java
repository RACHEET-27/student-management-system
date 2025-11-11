package com.example.sms.report;

import com.example.sms.util.TableFormatter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Builds human readable transcript tables.
 */
public final class TranscriptBuilder {

    private TranscriptBuilder() {
    }

    public static String buildTable(List<TranscriptEntry> entries) {
        List<String> headers = Arrays.asList("Course", "Title", "Term", "Credits", "Score", "Grade");
        List<List<String>> rows = new ArrayList<>();
        for (TranscriptEntry entry : entries) {
            rows.add(Arrays.asList(
                entry.getCourseCode(),
                entry.getCourseTitle(),
                entry.getTerm(),
                String.valueOf(entry.getCredits()),
                entry.getScore() == null ? "" : String.valueOf(entry.getScore()),
                entry.getLetterGrade() == null ? "" : entry.getLetterGrade().name()
            ));
        }
        return TableFormatter.format(headers, rows);
    }
}
