package com.hrms.payroll.service;

import com.hrms.auth.domain.model.Role;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.payroll.domain.model.PayrollCalculation;
import com.hrms.payroll.domain.model.PayrollRecord;
import com.hrms.payroll.domain.model.PayrollStatus;
import com.hrms.payroll.exception.PayrollNotConfirmedException;
import com.hrms.payroll.repository.PayrollCalculationRepository;
import com.hrms.payroll.repository.PayrollRecordRepository;
import com.hrms.payroll.service.dto.PayslipResponse;
import com.hrms.shared.exception.EntityNotFoundException;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PayslipService {

    private final EmployeeRepository employeeRepository;
    private final PayrollRecordRepository recordRepository;
    private final PayrollCalculationRepository calculationRepository;

    public List<PayslipResponse> getMyPayslips(UUID userId) {
        Employee employee = resolveEmployeeByUserId(userId);
        List<PayrollRecord> records = recordRepository.findByEmployeeId(employee.getId());
        return enrichAndSort(records);
    }

    public PayslipResponse getMyPayslip(UUID recordId, UUID userId, Role role) {
        PayrollRecord record = findRecordOrThrow(recordId);
        if (role == Role.EMPLOYEE) {
            Employee employee = resolveEmployeeByUserId(userId);
            assertOwnership(record, employee.getId());
        }
        PayrollCalculation calc = findCalculationOrThrow(record.getCalculationId());
        return toPayslipResponse(record, calc);
    }

    public byte[] generatePayslipPdf(UUID recordId, UUID userId, Role role) {
        PayrollRecord record = findRecordOrThrow(recordId);
        if (role == Role.EMPLOYEE) {
            Employee employee = resolveEmployeeByUserId(userId);
            assertOwnership(record, employee.getId());
        }
        PayrollCalculation calc = findCalculationOrThrow(record.getCalculationId());
        if (calc.getStatus() != PayrollStatus.CONFIRMED) {
            throw new PayrollNotConfirmedException(calc.getYear(), calc.getMonth());
        }
        return buildPayslipPdf(record, calc);
    }

    public List<PayslipResponse> getEmployeePayslips(UUID employeeId, Role role) {
        List<PayrollRecord> records = recordRepository.findByEmployeeId(employeeId);
        List<PayslipResponse> all = enrichAndSort(records);

        if (role == Role.HR_MANAGER) {
            return all.stream()
                    .filter(p -> p.calculationStatus() == PayrollStatus.CONFIRMED)
                    .collect(Collectors.toList());
        }
        return all;
    }

    private Employee resolveEmployeeByUserId(UUID userId) {
        return employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No employee record linked to the current user"));
    }

    private PayrollRecord findRecordOrThrow(UUID recordId) {
        return recordRepository.findById(recordId)
                .orElseThrow(() -> new EntityNotFoundException("Payslip not found: " + recordId));
    }

    private PayrollCalculation findCalculationOrThrow(UUID calcId) {
        return calculationRepository.findById(calcId)
                .orElseThrow(() -> new EntityNotFoundException("Payroll calculation not found: " + calcId));
    }

    private void assertOwnership(PayrollRecord record, UUID employeeId) {
        if (!record.getEmployeeId().equals(employeeId)) {
            throw new AccessDeniedException("Access denied: payslip does not belong to the current user");
        }
    }

    private List<PayslipResponse> enrichAndSort(List<PayrollRecord> records) {
        if (records.isEmpty()) return List.of();

        Set<UUID> calcIds = records.stream()
                .map(PayrollRecord::getCalculationId)
                .collect(Collectors.toSet());

        Map<UUID, PayrollCalculation> calcMap = calculationRepository.findAllById(calcIds)
                .stream()
                .collect(Collectors.toMap(PayrollCalculation::getId, c -> c));

        return records.stream()
                .map(r -> {
                    PayrollCalculation calc = calcMap.get(r.getCalculationId());
                    if (calc == null) {
                        log.warn("PayrollRecord {} references missing calculation {}", r.getId(), r.getCalculationId());
                        return null;
                    }
                    return toPayslipResponse(r, calc);
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(PayslipResponse::year).reversed()
                        .thenComparingInt(PayslipResponse::month).reversed())
                .collect(Collectors.toList());
    }

    private PayslipResponse toPayslipResponse(PayrollRecord r, PayrollCalculation c) {
        return new PayslipResponse(
                r.getId(), c.getId(), c.getYear(), c.getMonth(), c.getStatus(),
                r.getEmployeeNumber(), r.getFullName(), r.getDepartmentName(),
                r.getVacationDays(), r.getSickDays(),
                r.getGrossAmount(), r.getIncomeTax(), r.getMilitaryLevy(),
                r.getEsvEmployer(), r.getNetAmount()
        );
    }

    private byte[] buildPayslipPdf(PayrollRecord r, PayrollCalculation c) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            Font titleFont   = loadFont(14, Font.BOLD);
            Font headerFont  = loadFont(11, Font.BOLD);
            Font normalFont  = loadFont(10, Font.NORMAL);
            Font labelFont   = loadFont(10, Font.BOLD);

            Paragraph title = new Paragraph("РОЗРАХУНКОВИЙ ЛИСТОК", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10f);
            doc.add(title);

            String monthName = java.time.Month.of(c.getMonth())
                    .getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, new Locale("uk"));
            String period = monthName.substring(0, 1).toUpperCase() + monthName.substring(1) + " " + c.getYear();

            doc.add(infoLine("Співробітник: ", r.getFullName(), labelFont, normalFont));
            doc.add(infoLine("Табельний номер: ", r.getEmployeeNumber(), labelFont, normalFont));
            if (r.getDepartmentName() != null) {
                doc.add(infoLine("Відділ: ", r.getDepartmentName(), labelFont, normalFont));
            }
            doc.add(infoLine("Період: ", period, labelFont, normalFont));

            Paragraph statusLine = infoLine("Статус: ", "ВИПЛАЧЕНО", labelFont, normalFont);
            statusLine.setSpacingAfter(16f);
            doc.add(statusLine);

            if (r.getVacationDays() > 0 || r.getSickDays() > 0) {
                PdfPTable daysTable = new PdfPTable(3);
                daysTable.setWidthPercentage(60);
                daysTable.setHorizontalAlignment(Element.ALIGN_LEFT);
                daysTable.setSpacingAfter(12f);

                addHeaderCell(daysTable, "Робочі дні", headerFont);
                addHeaderCell(daysTable, "Відпустка", headerFont);
                addHeaderCell(daysTable, "Лікарняний", headerFont);

                addDataCell(daysTable, "—", normalFont);
                addDataCell(daysTable, String.valueOf(r.getVacationDays()), normalFont);
                addDataCell(daysTable, String.valueOf(r.getSickDays()), normalFont);

                doc.add(daysTable);
            }

            PdfPTable amtTable = new PdfPTable(5);
            amtTable.setWidthPercentage(100);
            amtTable.setSpacingAfter(20f);

            addHeaderCell(amtTable, "Нараховано", headerFont);
            addHeaderCell(amtTable, "ПДФО (18%)", headerFont);
            addHeaderCell(amtTable, "ВЗ (5%)", headerFont);
            addHeaderCell(amtTable, "ЄСВ роботодавець", headerFont);
            addHeaderCell(amtTable, "До виплати", headerFont);

            addDataCell(amtTable, fmt(r.getGrossAmount()), normalFont);
            addDataCell(amtTable, fmt(r.getIncomeTax()), normalFont);
            addDataCell(amtTable, fmt(r.getMilitaryLevy()), normalFont);
            addDataCell(amtTable, fmt(r.getEsvEmployer()), normalFont);

            PdfPCell netCell = new PdfPCell(new Phrase(fmt(r.getNetAmount()), loadFont(10, Font.BOLD)));
            netCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            netCell.setPadding(6f);
            netCell.setBackgroundColor(new Color(220, 255, 220));
            amtTable.addCell(netCell);

            doc.add(amtTable);

            Paragraph footer = new Paragraph(
                    "Сформовано автоматично. Документ має інформаційний характер.", normalFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("PDF generation failed", e);
        }
    }

    private Font loadFont(float size, int style) {
        try (InputStream is = getClass().getResourceAsStream("/fonts/DejaVuSans.ttf")) {
            if (is != null) {
                byte[] fontBytes = is.readAllBytes();
                BaseFont bf = BaseFont.createFont("DejaVuSans.ttf",
                        BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
                return new Font(bf, size, style);
            }
        } catch (Exception e) {
            log.warn("DejaVuSans font not available, falling back to Helvetica");
        }
        return new Font(Font.HELVETICA, size, style);
    }

    private Paragraph infoLine(String label, String value, Font labelFont, Font normalFont) {
        Paragraph p = new Paragraph();
        p.add(new Phrase(label, labelFont));
        p.add(new Phrase(value, normalFont));
        p.setSpacingAfter(4f);
        return p;
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(51, 102, 153));
        cell.getPhrase().getFont().setColor(Color.WHITE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private void addDataCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6f);
        table.addCell(cell);
    }

    private String fmt(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
