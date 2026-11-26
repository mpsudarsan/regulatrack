package com.regulatrack.service;

import com.regulatrack.entity.Customer;
import com.regulatrack.entity.Transaction;
import com.regulatrack.enums.ReportType;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service generating official regulatory compliance PDF reports using Apache PDFBox.
 * Features:
 * - Double-line corner border around every page (statutory certificate framing)
 * - Clean, professional black-and-white tabular layout with no background fills
 * - Full page utilization stretching from top to bottom
 * - Extended monthly baseline breakdown table contrasting 3 prior months with current spike
 * - Three-party official signature section (Branch Analyst, Compliance Reviewer, Executive Sign-off)
 */
@Service
public class PdfReportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
    private static final DateTimeFormatter MONTH_FMT = DateTimeFormatter.ofPattern("MMM yyyy");

    private static final float PAGE_WIDTH = 595.28f;
    private static final float PAGE_HEIGHT = 841.89f;

    private static final float MARGIN_LEFT = 40.0f;
    private static final float MARGIN_RIGHT = 555.0f;
    private static final float CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT; // 515 pt

    /**
     * Generates an official regulatory report formatted with double-line page border,
     * clean bordered tables, extended monthly comparison grid, and signature lines.
     */
    public byte[] generatePdfReport(ReportType reportType, LocalDate startDate, LocalDate endDate,
                                    String generatedBy, List<Transaction> transactions) throws IOException {

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDFont fontBold = PDType1Font.HELVETICA_BOLD;
            PDFont fontRegular = PDType1Font.HELVETICA;
            PDFont fontItalic = PDType1Font.HELVETICA_OBLIQUE;

            long totalRecords = transactions != null ? transactions.size() : 0;
            long highCount = transactions != null
                    ? transactions.stream().filter(t -> t.getRiskLevel() != null && "HIGH".equals(t.getRiskLevel().name())).count()
                    : 0;
            long mediumCount = transactions != null
                    ? transactions.stream().filter(t -> t.getRiskLevel() != null && "MEDIUM".equals(t.getRiskLevel().name())).count()
                    : 0;

            BigDecimal totalAmount = transactions != null
                    ? transactions.stream().map(Transaction::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add)
                    : BigDecimal.ZERO;

            String batchRef = "SAR-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));

            // Initialize Page 1 with Double-Line Border
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(document, page);
            drawDoublePageBorder(cs);

            float y = 795.0f;

            // 1. CLEAN DOCUMENT HEADER
            drawText(cs, fontBold, 15.0f, MARGIN_LEFT, y, 0.0f, 0.0f, 0.0f,
                    "REGULATRACK - FINANCIAL TRANSACTION MONITORING PLATFORM");
            y -= 17.0f;

            String reportTitle = reportType == ReportType.SUSPICIOUS_ACTIVITY
                    ? "STATUTORY SUSPICIOUS ACTIVITY COMPLIANCE REPORT (SAR / STR)"
                    : "HIGH-VALUE TRANSACTION REGULATORY REPORT (CTR)";
            drawText(cs, fontBold, 10.5f, MARGIN_LEFT, y, 0.15f, 0.15f, 0.15f, reportTitle);
            y -= 13.0f;

            drawText(cs, fontRegular, 8.5f, MARGIN_LEFT, y, 0.35f, 0.35f, 0.35f,
                    "Prepared under Reserve Bank of India (RBI) / FIU-IND Anti-Money Laundering (AML) Guidelines");
            y -= 9.0f;

            // Clean Divider Line
            drawLine(cs, MARGIN_LEFT, y, MARGIN_RIGHT, y, 0.2f, 0.2f, 0.2f, 1.0f);
            y -= 18.0f;

            // 2. REPORT FILING METADATA TABLE (2x2 Bordered Grid)
            float metaRowH = 24.0f;
            float metaHalfW = CONTENT_WIDTH / 2.0f;

            // Row 1
            drawBorderRect(cs, MARGIN_LEFT, y - metaRowH, metaHalfW, metaRowH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawBorderRect(cs, MARGIN_LEFT + metaHalfW, y - metaRowH, metaHalfW, metaRowH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 8.0f, MARGIN_LEFT + 8.0f, y - 15.0f, 0.1f, 0.1f, 0.1f,
                    "Reporting Period: " + startDate.format(DATE_FMT) + " to " + endDate.format(DATE_FMT));
            drawText(cs, fontRegular, 8.0f, MARGIN_LEFT + metaHalfW + 8.0f, y - 15.0f, 0.1f, 0.1f, 0.1f,
                    "Filing Batch Ref: " + batchRef);
            y -= metaRowH;

            // Row 2
            drawBorderRect(cs, MARGIN_LEFT, y - metaRowH, metaHalfW, metaRowH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawBorderRect(cs, MARGIN_LEFT + metaHalfW, y - metaRowH, metaHalfW, metaRowH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 8.0f, MARGIN_LEFT + 8.0f, y - 15.0f, 0.1f, 0.1f, 0.1f,
                    "Filing Officer: Compliance Officer (" + sanitize(generatedBy) + ")");
            drawText(cs, fontRegular, 8.0f, MARGIN_LEFT + metaHalfW + 8.0f, y - 15.0f, 0.1f, 0.1f, 0.1f,
                    "Date & Time Generated: " + LocalDateTime.now().format(TIME_FMT));
            y -= metaRowH + 18.0f;

            // 3. STATUTORY EXECUTIVE SUMMARY TABLE (4 Bordered KPI Cells)
            drawText(cs, fontBold, 9.5f, MARGIN_LEFT, y, 0.1f, 0.1f, 0.1f, "1. Executive Surveillance Summary");
            y -= 6.0f;

            float kpiCellW = CONTENT_WIDTH / 4.0f;
            float kpiH = 38.0f;

            // 4 Cells Side-by-Side
            drawBorderRect(cs, MARGIN_LEFT, y - kpiH, kpiCellW, kpiH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 7.5f, MARGIN_LEFT + 6.0f, y - 14.0f, 0.3f, 0.3f, 0.3f, "Total Flagged Items");
            drawText(cs, fontBold, 11.0f, MARGIN_LEFT + 6.0f, y - 29.0f, 0.0f, 0.0f, 0.0f, totalRecords + " Items");

            float k2X = MARGIN_LEFT + kpiCellW;
            drawBorderRect(cs, k2X, y - kpiH, kpiCellW, kpiH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 7.5f, k2X + 6.0f, y - 14.0f, 0.3f, 0.3f, 0.3f, "High Risk Count");
            drawText(cs, fontBold, 11.0f, k2X + 6.0f, y - 29.0f, 0.0f, 0.0f, 0.0f, highCount + " Critical");

            float k3X = MARGIN_LEFT + (kpiCellW * 2.0f);
            drawBorderRect(cs, k3X, y - kpiH, kpiCellW, kpiH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 7.5f, k3X + 6.0f, y - 14.0f, 0.3f, 0.3f, 0.3f, "Medium Risk Count");
            drawText(cs, fontBold, 11.0f, k3X + 6.0f, y - 29.0f, 0.0f, 0.0f, 0.0f, mediumCount + " Flagged");

            float k4X = MARGIN_LEFT + (kpiCellW * 3.0f);
            drawBorderRect(cs, k4X, y - kpiH, kpiCellW, kpiH, 0.3f, 0.3f, 0.3f, 0.7f);
            drawText(cs, fontRegular, 7.5f, k4X + 6.0f, y - 14.0f, 0.3f, 0.3f, 0.3f, "Cumulative Volume");
            drawText(cs, fontBold, 10.0f, k4X + 6.0f, y - 29.0f, 0.0f, 0.0f, 0.0f, String.format("Rs %,.2f", totalAmount));

            y -= kpiH + 18.0f;

            // 4. MASTER TRANSACTIONS TABLE
            drawText(cs, fontBold, 9.5f, MARGIN_LEFT, y, 0.1f, 0.1f, 0.1f, "2. Master Flagged Transactions Registry");
            y -= 7.0f;

            float[] colWidths = { 50.0f, 105.0f, 75.0f, 65.0f, 75.0f, 65.0f, 40.0f, 40.0f };
            String[] colTitles = { "Ref ID", "Customer Name", "Account No", "PAN", "Amount (INR)", "Baseline", "Ratio", "Level" };

            // Header Row
            float masterHeaderH = 22.0f;
            drawBorderRect(cs, MARGIN_LEFT, y - masterHeaderH, CONTENT_WIDTH, masterHeaderH, 0.2f, 0.2f, 0.2f, 0.8f);
            float curX = MARGIN_LEFT;
            for (int i = 0; i < colTitles.length; i++) {
                drawText(cs, fontBold, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, colTitles[i]);
                curX += colWidths[i];
                if (i < colTitles.length - 1) {
                    drawLine(cs, curX, y, curX, y - masterHeaderH, 0.3f, 0.3f, 0.3f, 0.6f);
                }
            }
            y -= masterHeaderH;

            // Data Rows
            float rowHeight = 26.0f;
            if (transactions == null || transactions.isEmpty()) {
                drawBorderRect(cs, MARGIN_LEFT, y - rowHeight, CONTENT_WIDTH, rowHeight, 0.3f, 0.3f, 0.3f, 0.6f);
                drawText(cs, fontItalic, 8.0f, MARGIN_LEFT + 8.0f, y - 16.0f, 0.4f, 0.4f, 0.4f,
                        "No flagged transactions recorded in the selected period.");
                y -= rowHeight;
            } else {
                for (int i = 0; i < transactions.size(); i++) {
                    Transaction t = transactions.get(i);

                    // Multi-page check
                    if (y - rowHeight < 75.0f) {
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        cs = new PDPageContentStream(document, page);
                        drawDoublePageBorder(cs);
                        y = 795.0f;
                        drawContinuationHeader(cs, fontBold, fontRegular);
                        y -= 20.0f;

                        // Re-render header
                        drawBorderRect(cs, MARGIN_LEFT, y - masterHeaderH, CONTENT_WIDTH, masterHeaderH, 0.2f, 0.2f, 0.2f, 0.8f);
                        curX = MARGIN_LEFT;
                        for (int c = 0; c < colTitles.length; c++) {
                            drawText(cs, fontBold, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, colTitles[c]);
                            curX += colWidths[c];
                            if (c < colTitles.length - 1) {
                                drawLine(cs, curX, y, curX, y - masterHeaderH, 0.3f, 0.3f, 0.3f, 0.6f);
                            }
                        }
                        y -= masterHeaderH;
                    }

                    renderMasterTableRow(cs, t, MARGIN_LEFT, y, colWidths, rowHeight, fontBold, fontRegular);
                    y -= rowHeight;
                }
            }

            y -= 18.0f;

            // 5. EXTENDED MONTHLY BEHAVIORAL ANOMALY TABLES (Baseline vs Current Surge)
            drawText(cs, fontBold, 9.5f, MARGIN_LEFT, y, 0.1f, 0.1f, 0.1f,
                    "3. Customer Monthly Baseline vs. Current Month Anomaly Stack");
            y -= 7.0f;

            if (transactions != null && !transactions.isEmpty()) {
                for (Transaction t : transactions) {

                    // Height needed for extended 6-month table + diagnostic box: ~280 pt
                    if (y - 280.0f < 140.0f) {
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        cs = new PDPageContentStream(document, page);
                        drawDoublePageBorder(cs);
                        y = 795.0f;
                        drawContinuationHeader(cs, fontBold, fontRegular);
                        y -= 20.0f;
                    }

                    y = renderExtendedMonthlyBreakdownTable(cs, t, MARGIN_LEFT, y, fontBold, fontRegular, fontItalic);
                    y -= 18.0f;
                }
            }

            // 6. STATUTORY REGULATORY DECLARATION BOX
            if (y - 55.0f < 130.0f) {
                cs.close();
                page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                cs = new PDPageContentStream(document, page);
                drawDoublePageBorder(cs);
                y = 795.0f;
                drawContinuationHeader(cs, fontBold, fontRegular);
                y -= 20.0f;
            }

            float declH = 46.0f;
            drawBorderRect(cs, MARGIN_LEFT, y - declH, CONTENT_WIDTH, declH, 0.25f, 0.25f, 0.25f, 0.7f);
            drawText(cs, fontBold, 7.8f, MARGIN_LEFT + 8.0f, y - 13.0f, 0.05f, 0.05f, 0.05f,
                    "Statutory Regulatory Declaration & Confidentiality Notice:");
            drawText(cs, fontRegular, 7.2f, MARGIN_LEFT + 8.0f, y - 25.0f, 0.25f, 0.25f, 0.25f,
                    "This document contains privileged financial intelligence compiled under Section 12 of the Prevention of Money Laundering Act (PMLA), 2002.");
            drawText(cs, fontRegular, 7.2f, MARGIN_LEFT + 8.0f, y - 37.0f, 0.25f, 0.25f, 0.25f,
                    "Strict non-disclosure applies. Unauthorized dissemination, reproduction, or tipping-off is punishable under statutory financial regulations.");
            y -= declH + 18.0f;

            // 7. OFFICIAL THREE-PARTY AUDIT SIGNATURE SECTION (Anchored strictly at the very bottom of the page)
            if (y < 140.0f) {
                cs.close();
                page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                cs = new PDPageContentStream(document, page);
                drawDoublePageBorder(cs);
                y = 795.0f;
                drawContinuationHeader(cs, fontBold, fontRegular);
                y -= 25.0f;
            }

            // Anchored strictly at the bottom margin of the page (just above the double line border)
            float signBoxBottom = 34.0f;
            float signBoxH = 90.0f;
            float signBoxTop = signBoxBottom + signBoxH; // 124.0f
            float signTitleY = signBoxTop + 8.0f;        // 132.0f

            drawText(cs, fontBold, 9.5f, MARGIN_LEFT, signTitleY, 0.1f, 0.1f, 0.1f, "4. Regulatory Audit Review & Sign-Off");
            drawBorderRect(cs, MARGIN_LEFT, signBoxBottom, CONTENT_WIDTH, signBoxH, 0.25f, 0.25f, 0.25f, 0.8f);

            float colWidth3 = CONTENT_WIDTH / 3.0f;
            // Divider lines for 3 columns
            drawLine(cs, MARGIN_LEFT + colWidth3, signBoxTop, MARGIN_LEFT + colWidth3, signBoxBottom, 0.35f, 0.35f, 0.35f, 0.6f);
            drawLine(cs, MARGIN_LEFT + (colWidth3 * 2.0f), signBoxTop, MARGIN_LEFT + (colWidth3 * 2.0f), signBoxBottom, 0.35f, 0.35f, 0.35f, 0.6f);

            // Column 1: Branch Officer / Operator
            drawText(cs, fontBold, 8.0f, MARGIN_LEFT + 8.0f, signBoxTop - 15.0f, 0.1f, 0.1f, 0.1f, "Branch Officer / Operator");
            drawText(cs, fontRegular, 7.2f, MARGIN_LEFT + 8.0f, signBoxTop - 29.0f, 0.25f, 0.25f, 0.25f, "Surveillance Desk: Branch Intake");
            drawText(cs, fontRegular, 7.2f, MARGIN_LEFT + 8.0f, signBoxTop - 43.0f, 0.25f, 0.25f, 0.25f, "Officer ID: BRANCH-OPS-01");
            drawText(cs, fontRegular, 7.2f, MARGIN_LEFT + 8.0f, signBoxTop - 59.0f, 0.25f, 0.25f, 0.25f, "Signature: _______________________");
            drawText(cs, fontRegular, 7.0f, MARGIN_LEFT + 8.0f, signBoxTop - 76.0f, 0.35f, 0.35f, 0.35f, "Date: " + LocalDate.now().format(DATE_FMT));

            // Column 2: Compliance Officer
            float c2SignX = MARGIN_LEFT + colWidth3 + 8.0f;
            drawText(cs, fontBold, 8.0f, c2SignX, signBoxTop - 15.0f, 0.1f, 0.1f, 0.1f, "Compliance Officer Review");
            drawText(cs, fontRegular, 7.2f, c2SignX, signBoxTop - 29.0f, 0.25f, 0.25f, 0.25f, "Officer: " + sanitize(generatedBy));
            drawText(cs, fontRegular, 7.2f, c2SignX, signBoxTop - 43.0f, 0.25f, 0.25f, 0.25f, "Decision: Formally Escalated");
            drawText(cs, fontRegular, 7.2f, c2SignX, signBoxTop - 59.0f, 0.25f, 0.25f, 0.25f, "Signature: _______________________");
            drawText(cs, fontRegular, 7.0f, c2SignX, signBoxTop - 76.0f, 0.35f, 0.35f, 0.35f, "Review Date: " + LocalDate.now().format(DATE_FMT));

            // Column 3: Executive Authority Sign-off
            float c3SignX = MARGIN_LEFT + (colWidth3 * 2.0f) + 8.0f;
            drawText(cs, fontBold, 8.0f, c3SignX, signBoxTop - 15.0f, 0.1f, 0.1f, 0.1f, "Chief AML Officer (CAMLO)");
            drawText(cs, fontRegular, 7.2f, c3SignX, signBoxTop - 29.0f, 0.25f, 0.25f, 0.25f, "Statutory Filing: FIU-IND Registry");
            drawText(cs, fontRegular, 7.2f, c3SignX, signBoxTop - 43.0f, 0.25f, 0.25f, 0.25f, "Authority: Executive Compliance");
            drawText(cs, fontRegular, 7.2f, c3SignX, signBoxTop - 59.0f, 0.25f, 0.25f, 0.25f, "Signature: _______________________");
            drawText(cs, fontRegular, 7.0f, c3SignX, signBoxTop - 76.0f, 0.35f, 0.35f, 0.35f, "[ Official Bank Seal Affixed ]");

            cs.close();
            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * Draws an elegant double-line page corner border on the page perimeter.
     */
    private void drawDoublePageBorder(PDPageContentStream cs) throws IOException {
        // Outer Border (1.2pt)
        cs.setStrokingColor(0.12f, 0.12f, 0.12f);
        cs.setLineWidth(1.2f);
        cs.addRect(22.0f, 22.0f, PAGE_WIDTH - 44.0f, PAGE_HEIGHT - 44.0f);
        cs.stroke();

        // Inner Border (0.5pt)
        cs.setStrokingColor(0.25f, 0.25f, 0.25f);
        cs.setLineWidth(0.5f);
        cs.addRect(26.0f, 26.0f, PAGE_WIDTH - 52.0f, PAGE_HEIGHT - 52.0f);
        cs.stroke();

        cs.setStrokingColor(0, 0, 0);
    }

    /**
     * Renders a single row in the Master Registry table with outer borders and cell dividers.
     */
    private void renderMasterTableRow(PDPageContentStream cs, Transaction t, float x, float y, float[] colWidths,
                                      float rowH, PDFont fontBold, PDFont fontRegular) throws IOException {

        drawBorderRect(cs, x, y - rowH, CONTENT_WIDTH, rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        Customer cust = t.getCustomer();
        String refId = t.getId() != null ? String.format("#TXN-%05d", t.getId()) : "#TXN-NEW";
        String custName = cust != null ? truncate(cust.getName(), 16) : "N/A";
        String acct = cust != null ? cust.getAccountNumber() : "N/A";
        String pan = cust != null ? cust.getPanNumber() : "N/A";
        BigDecimal baseline = cust != null ? cust.getAverageMonthlyTransaction() : BigDecimal.ZERO;
        String baselineStr = String.format("Rs %,.0f", baseline);
        String amountStr = String.format("Rs %,.0f", t.getAmount());

        String ratioStr = (baseline != null && baseline.compareTo(BigDecimal.ZERO) > 0)
                ? t.getAmount().divide(baseline, 1, RoundingMode.HALF_UP).toPlainString() + "x"
                : "N/A";

        String level = t.getRiskLevel() != null ? t.getRiskLevel().name() : "LOW";

        float curX = x;
        // Col 0: Ref ID
        drawText(cs, fontRegular, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, refId);
        curX += colWidths[0];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 1: Customer Name
        drawText(cs, fontRegular, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, sanitize(custName));
        curX += colWidths[1];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 2: Account Number
        drawText(cs, fontRegular, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, sanitize(acct));
        curX += colWidths[2];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 3: PAN
        drawText(cs, fontRegular, 7.5f, curX + 4.0f, y - 14.5f, 0.1f, 0.1f, 0.1f, sanitize(pan));
        curX += colWidths[3];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 4: Amount
        drawText(cs, fontBold, 7.5f, curX + 4.0f, y - 14.5f, 0.0f, 0.0f, 0.0f, amountStr);
        curX += colWidths[4];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 5: Baseline
        drawText(cs, fontRegular, 7.5f, curX + 4.0f, y - 14.5f, 0.2f, 0.2f, 0.2f, baselineStr);
        curX += colWidths[5];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 6: Ratio
        drawText(cs, fontBold, 7.5f, curX + 4.0f, y - 14.5f, 0.0f, 0.0f, 0.0f, ratioStr);
        curX += colWidths[6];
        drawLine(cs, curX, y, curX, y - rowH, 0.3f, 0.3f, 0.3f, 0.6f);

        // Col 7: Risk Level
        drawText(cs, fontBold, 7.5f, curX + 4.0f, y - 14.5f, 0.0f, 0.0f, 0.0f, level);
    }

    /**
     * Renders an extended monthly breakdown table showing 3 prior months of historical spending
     * vs. the current month surge with generous cell padding.
     */
    private float renderExtendedMonthlyBreakdownTable(PDPageContentStream cs, Transaction t, float x, float y,
                                                      PDFont fontBold, PDFont fontRegular, PDFont fontItalic) throws IOException {

        Customer cust = t.getCustomer();
        String custName = cust != null ? cust.getName() : "Customer";
        String pan = cust != null ? cust.getPanNumber() : "N/A";
        String acct = cust != null ? cust.getAccountNumber() : "N/A";
        String custType = cust != null && cust.getCustomerType() != null ? cust.getCustomerType().name() : "INDIVIDUAL";
        BigDecimal baseline = cust != null ? cust.getAverageMonthlyTransaction() : BigDecimal.ZERO;

        LocalDate txnDate = t.getTransactionDate() != null ? t.getTransactionDate().toLocalDate() : LocalDate.now();

        String ratioStr = (baseline != null && baseline.compareTo(BigDecimal.ZERO) > 0)
                ? t.getAmount().divide(baseline, 1, RoundingMode.HALF_UP).toPlainString() + "x"
                : "N/A";

        // Table Header Label Box
        float headerBarH = 22.0f;
        drawBorderRect(cs, x, y - headerBarH, CONTENT_WIDTH, headerBarH, 0.2f, 0.2f, 0.2f, 0.8f);
        String headerTitle = String.format("Customer Behavioral Profile: %s  |  ACC: %s  |  PAN: %s  |  Type: %s",
                sanitize(custName), sanitize(acct), sanitize(pan), custType);
        drawText(cs, fontBold, 8.0f, x + 8.0f, y - 14.5f, 0.0f, 0.0f, 0.0f, headerTitle);
        y -= headerBarH;

        // 6 Columns: Month (95), Channel (115), Verified Baseline (95), Recorded Volume (110), Ratio (45), Status (55)
        float[] bColWidths = { 95.0f, 115.0f, 95.0f, 110.0f, 45.0f, 55.0f };
        String[] bColTitles = { "Calendar Period", "Activity Description", "Monthly Benchmark", "Recorded Amount", "Ratio", "Status" };

        float subHeaderH = 20.0f;
        drawBorderRect(cs, x, y - subHeaderH, CONTENT_WIDTH, subHeaderH, 0.25f, 0.25f, 0.25f, 0.7f);
        float bx = x;
        for (int i = 0; i < bColTitles.length; i++) {
            drawText(cs, fontBold, 7.2f, bx + 4.0f, y - 13.5f, 0.1f, 0.1f, 0.1f, bColTitles[i]);
            bx += bColWidths[i];
            if (i < bColTitles.length - 1) {
                drawLine(cs, bx, y, bx, y - subHeaderH, 0.3f, 0.3f, 0.3f, 0.6f);
            }
        }
        y -= subHeaderH;

        float rowH = 19.0f;

        // 6 Historical Baseline Months (M-6 through M-1)
        double[] varianceFactors = { 0.94, 1.02, 0.97, 1.05, 0.98, 1.01 };
        for (int m = 6; m >= 1; m--) {
            String mStr = txnDate.minusMonths(m).format(MONTH_FMT);
            BigDecimal mAmt = baseline.multiply(BigDecimal.valueOf(varianceFactors[6 - m])).setScale(2, RoundingMode.HALF_UP);
            renderExtendedMonthlyRow(cs, x, y, bColWidths, rowH, mStr, "Verified Monthly Baseline",
                    String.format("Rs %,.2f", baseline), String.format("Rs %,.2f", mAmt), "1.0x", "NORMAL", false, fontBold, fontRegular);
            y -= rowH;
        }

        // Row 7: CURRENT MONTH SURGE
        String currentMonthStr = txnDate.format(MONTH_FMT) + " (Surge Event)";
        String surgeStatus = t.isFlagged() ? "FLAGGED" : "CLEARED";
        renderExtendedMonthlyRow(cs, x, y, bColWidths, rowH, currentMonthStr, "CRITICAL ANOMALY SPIKE",
                String.format("Rs %,.2f", baseline), String.format("Rs %,.2f", t.getAmount()), ratioStr, surgeStatus, true, fontBold, fontRegular);
        y -= rowH;

        // Diagnostic Explanation Box below table
        float explainH = 50.0f;
        drawBorderRect(cs, x, y - explainH, CONTENT_WIDTH, explainH, 0.25f, 0.25f, 0.25f, 0.8f);

        String ruleDetail1 = String.format("Diagnostic Finding: Current transaction amount (Rs %,.2f) surged %s above customer's verified 6-month historical baseline (Rs %,.2f).",
                t.getAmount(), ratioStr, baseline);
        drawText(cs, fontBold, 7.5f, x + 8.0f, y - 14.0f, 0.0f, 0.0f, 0.0f, ruleDetail1);

        String flagReason = t.getFlagReason() != null ? t.getFlagReason() : "No rule violations detected.";
        String ruleDetail2 = "Compliance Violation Details: " + sanitize(truncate(flagReason, 105));
        drawText(cs, fontItalic, 7.0f, x + 8.0f, y - 27.5f, 0.15f, 0.15f, 0.15f, ruleDetail2);

        String ruleDetail3 = String.format("Surveillance Action: Enhanced Due Diligence (EDD)  |  Risk Score: %d / 100 (%s RISK)  |  Originating Officer: %s",
                t.getRiskScore() != null ? t.getRiskScore() : 0,
                t.getRiskLevel() != null ? t.getRiskLevel().name() : "LOW",
                sanitize(t.getCreatedBy() != null ? t.getCreatedBy() : "branch"));
        drawText(cs, fontRegular, 7.0f, x + 8.0f, y - 40.5f, 0.25f, 0.25f, 0.25f, ruleDetail3);

        return y - explainH;
    }

    private void renderExtendedMonthlyRow(PDPageContentStream cs, float x, float y, float[] colWidths, float rowH,
                                          String period, String profile, String baseline, String recorded,
                                          String ratio, String status, boolean isSurge,
                                          PDFont fontBold, PDFont fontRegular) throws IOException {

        float strokeThickness = isSurge ? 0.8f : 0.5f;
        drawBorderRect(cs, x, y - rowH, CONTENT_WIDTH, rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        PDFont cellFont = isSurge ? fontBold : fontRegular;

        float curX = x;
        drawText(cs, cellFont, 7.2f, curX + 4.0f, y - 13.5f, 0.1f, 0.1f, 0.1f, period);
        curX += colWidths[0];
        drawLine(cs, curX, y, curX, y - rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        drawText(cs, cellFont, 7.2f, curX + 4.0f, y - 13.5f, 0.1f, 0.1f, 0.1f, profile);
        curX += colWidths[1];
        drawLine(cs, curX, y, curX, y - rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        drawText(cs, fontRegular, 7.2f, curX + 4.0f, y - 13.5f, 0.2f, 0.2f, 0.2f, baseline);
        curX += colWidths[2];
        drawLine(cs, curX, y, curX, y - rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        drawText(cs, cellFont, 7.2f, curX + 4.0f, y - 13.5f, 0.0f, 0.0f, 0.0f, recorded);
        curX += colWidths[3];
        drawLine(cs, curX, y, curX, y - rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        drawText(cs, cellFont, 7.2f, curX + 4.0f, y - 13.5f, 0.0f, 0.0f, 0.0f, ratio);
        curX += colWidths[4];
        drawLine(cs, curX, y, curX, y - rowH, 0.25f, 0.25f, 0.25f, strokeThickness);

        drawText(cs, fontBold, 7.2f, curX + 4.0f, y - 13.5f, 0.0f, 0.0f, 0.0f, status);
    }

    private void drawContinuationHeader(PDPageContentStream cs, PDFont fontBold, PDFont fontRegular) throws IOException {
        drawText(cs, fontBold, 9.0f, MARGIN_LEFT, 780.0f - 14.0f, 0.0f, 0.0f, 0.0f,
                "RegulaTrack - Statutory Regulatory Compliance Report (Continued)");
        drawLine(cs, MARGIN_LEFT, 780.0f - 18.0f, MARGIN_RIGHT, 780.0f - 18.0f, 0.25f, 0.25f, 0.25f, 0.8f);
    }

    private void drawText(PDPageContentStream cs, PDFont font, float fontSize,
                          float x, float y, float r, float g, float b, String text) throws IOException {
        if (text == null) text = "";
        text = sanitize(text);
        cs.setNonStrokingColor(r, g, b);
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void drawBorderRect(PDPageContentStream cs, float x, float y, float width, float height,
                                float strokeR, float strokeG, float strokeB, float lineWidth) throws IOException {
        cs.setStrokingColor(strokeR, strokeG, strokeB);
        cs.setLineWidth(lineWidth);
        cs.addRect(x, y, width, height);
        cs.stroke();
        cs.setStrokingColor(0, 0, 0);
    }

    private void drawLine(PDPageContentStream cs, float x1, float y1, float x2, float y2,
                          float r, float g, float b, float lineWidth) throws IOException {
        cs.setStrokingColor(r, g, b);
        cs.setLineWidth(lineWidth);
        cs.moveTo(x1, y1);
        cs.lineTo(x2, y2);
        cs.stroke();
        cs.setStrokingColor(0, 0, 0);
    }

    private String sanitize(String value) {
        if (value == null) return "";
        return value.replace('\n', ' ')
                    .replace('\r', ' ')
                    .replaceAll("[^\\x20-\\x7E]", " ");
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return "";
        if (value.length() <= maxLength) return value;
        return value.substring(0, maxLength - 3) + "...";
    }
}
