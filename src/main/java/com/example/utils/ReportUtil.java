package com.example.utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportUtil {
    private static final String REPORT_DIR = "target/report";
    private static final String REPORT_FILE = REPORT_DIR + "/report.html";
    private static final String SCREENSHOT_RELATIVE_ROOT = "../screenshots";
    private static final Map<String, ClassReport> CLASS_REPORTS = new LinkedHashMap<>();
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static class TestEntry {
        private final String testName;
        private final String status;
        private final String screenshotPath;

        private TestEntry(String testName, String status, String screenshotPath) {
            this.testName = testName;
            this.status = status;
            this.screenshotPath = screenshotPath;
        }
    }

    private static class ClassReport {
        private final List<TestEntry> tests = new ArrayList<>();
        private int passed;
        private int failed;
        private int skipped;
        private int aborted;

        private void addTest(String testName, String status, String screenshotPath) {
            tests.add(new TestEntry(testName, status, screenshotPath));
            switch (status) {
                case "PASSED" -> passed++;
                case "FAILED" -> failed++;
                case "SKIPPED" -> skipped++;
                case "ABORTED" -> aborted++;
                default -> {
                }
            }
        }

        private int total() {
            return tests.size();
        }
    }

    public static void initReport() {
        FileUtils.ensureDir(REPORT_DIR);
        CLASS_REPORTS.clear();
        writeReport();
    }

    public static String getReportFilePath() {
        return REPORT_FILE;
    }

    public static void logTest(String className, String testName, String status, String screenshotPath) {
        ClassReport classReport = CLASS_REPORTS.computeIfAbsent(className, key -> new ClassReport());
        classReport.addTest(testName, status, screenshotPath);
        writeReport();
    }

    public static void finalizeReport() {
        writeReport();
    }

    public static void refreshReport() {
        writeReport();
    }

    private static void writeReport() {
        try (PrintWriter out = new PrintWriter(new FileWriter(REPORT_FILE, false))) {
            String generatedAt = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            out.println("<html><head><title>Test Report</title>");
            out.println("<style>");
            out.println("body{font-family:Segoe UI, Arial, sans-serif; margin:20px; background:#f7f9fc; color:#222;} ");
            out.println("h1{color:#0b57d0;} h2{color:#444;} .summary{background:white; padding:16px; border-radius:10px; box-shadow:0 2px 8px rgba(0,0,0,0.08);} ");
            out.println("table{border-collapse:collapse;width:100%;margin:12px 0 20px 0; background:white; border-radius:8px; overflow:hidden;} ");
            out.println("th,td{border:1px solid #dfe3e8; padding:10px; text-align:left;} th{background:#e8f0fe; color:#174ea6;} ");
            out.println(".pass{color:#1e8e3e; font-weight:bold;} .fail{color:#d93025; font-weight:bold;} .skip{color:#f9ab00; font-weight:bold;} .aborted{color:#7a4d00; font-weight:bold;} ");
            out.println(".meta{font-size:13px; color:#666; margin-bottom:10px;} .card{background:white; padding:16px; border-radius:10px; margin-bottom:16px; box-shadow:0 2px 8px rgba(0,0,0,0.08);} ");
            out.println("a{color:#0b57d0; text-decoration:none;} a:hover{text-decoration:underline;}");
            out.println("</style>");
            out.println("</head><body>");
            out.println("<h1>Playwright Java Test Report</h1>");
            out.printf("<div class=\"meta\">Generated at: %s</div>", escapeHtml(generatedAt));
            out.println("<div class=\"summary\">");
            out.println("<h2>Class Summary</h2>");
            out.println("<table>");
            out.println("<tr><th>Class</th><th>Total</th><th>Passed</th><th>Failed</th><th>Skipped</th><th>Aborted</th></tr>");

            for (Map.Entry<String, ClassReport> entry : CLASS_REPORTS.entrySet()) {
                ClassReport classReport = entry.getValue();
                out.printf("<tr><td>%s</td><td>%d</td><td>%d</td><td>%d</td><td>%d</td><td>%d</td></tr>",
                        escapeHtml(entry.getKey()), classReport.total(), classReport.passed,
                        classReport.failed, classReport.skipped, classReport.aborted);
            }
            out.println("</table>");
            out.println("</div>");

            for (Map.Entry<String, ClassReport> entry : CLASS_REPORTS.entrySet()) {
                out.printf("<div class=\"card\"><h3>%s</h3>", escapeHtml(entry.getKey()));
                out.println("<table>");
                out.println("<tr><th>Test</th><th>Status</th><th>Screenshot</th></tr>");
                for (TestEntry testEntry : entry.getValue().tests) {
                    out.println("<tr>");
                    out.printf("<td>%s</td>", escapeHtml(testEntry.testName));
                    out.printf("<td class=\"%s\">%s</td>", statusClass(testEntry.status), escapeHtml(testEntry.status));
                    if (testEntry.screenshotPath != null) {
                        String linkTarget = testEntry.screenshotPath.startsWith("http") ? testEntry.screenshotPath : normalizeScreenshotPath(testEntry.screenshotPath);
                        out.printf("<td><a href=\"%s\" target=\"_blank\" rel=\"noopener noreferrer\">Open screenshot</a></td>", escapeHtml(linkTarget));
                    } else {
                        out.println("<td>-</td>");
                    }
                    out.println("</tr>");
                }
                out.println("</table></div>");
            }

            out.println("</body></html>");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "-";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String statusClass(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "PASSED" -> "pass";
            case "FAILED" -> "fail";
            case "SKIPPED" -> "skip";
            case "ABORTED" -> "aborted";
            default -> "";
        };
    }

    private static String normalizeScreenshotPath(String screenshotPath) {
        if (screenshotPath == null || screenshotPath.isBlank()) {
            return "";
        }
        String normalized = screenshotPath.replace("\\", "/");
        if (normalized.startsWith("../") || normalized.startsWith("./")) {
            return normalized;
        }
        return SCREENSHOT_RELATIVE_ROOT + "/" + normalized;
    }
}
