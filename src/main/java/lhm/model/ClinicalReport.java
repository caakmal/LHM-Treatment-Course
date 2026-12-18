package lhm.model;

import java.time.LocalDate;

public class ClinicalReport {
    private final String reportId;
    private final String content;
    private final LocalDate date;

    public ClinicalReport(String reportId, String content, LocalDate date) {
        this.reportId = reportId;
        this.content = content;
        this.date = date;
    }

    public String getReport() { return reportId + " (" + date + "): " + content; }
}
