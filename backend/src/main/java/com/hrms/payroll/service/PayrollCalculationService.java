package com.hrms.payroll.service;

import com.hrms.auth.domain.model.Role;
import com.hrms.employee.domain.model.Employee;
import com.hrms.employee.repository.DepartmentRepository;
import com.hrms.employee.repository.EmployeeRepository;
import com.hrms.payroll.domain.model.PayrollCalculation;
import com.hrms.payroll.domain.model.PayrollRecord;
import com.hrms.payroll.domain.model.PayrollStatus;
import com.hrms.payroll.exception.PayrollAlreadyConfirmedException;
import com.hrms.payroll.exception.PayrollNotConfirmedException;
import com.hrms.payroll.repository.PayrollCalculationRepository;
import com.hrms.payroll.repository.PayrollRecordRepository;
import com.hrms.payroll.repository.SalaryRecordRepository;
import com.hrms.payroll.service.dto.CalculationSummaryResponse;
import com.hrms.payroll.service.dto.PayrollRecordResponse;
import com.hrms.payroll.service.dto.RunCalculationRequest;
import com.hrms.shared.exception.EntityNotFoundException;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayrollCalculationService {

    private static final BigDecimal INCOME_TAX_RATE   = new BigDecimal("0.18");
    private static final BigDecimal MILITARY_LEVY_RATE = new BigDecimal("0.05");
    private static final BigDecimal ESV_EMPLOYER_RATE  = new BigDecimal("0.22");

    private final PayrollCalculationRepository calculationRepository;
    private final PayrollRecordRepository recordRepository;
    private final EmployeeRepository employeeRepository;
    private final SalaryRecordRepository salaryRecordRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public CalculationSummaryResponse runCalculation(RunCalculationRequest request, UUID requestedBy) {
        Optional<PayrollCalculation> existing = calculationRepository.findByYearAndMonth(request.year(), request.month());

        if (existing.isPresent()) {
            PayrollCalculation calc = existing.get();
            if (calc.getStatus() == PayrollStatus.CONFIRMED) {
                throw new PayrollAlreadyConfirmedException(request.year(), request.month());
            }
            recordRepository.deleteByCalculationId(calc.getId());
            return recalculate(calc, request.year(), request.month(), requestedBy);
        }

        PayrollCalculation calc = PayrollCalculation.builder()
                .year(request.year())
                .month(request.month())
                .calculatedBy(requestedBy)
                .build();
        calc = calculationRepository.save(calc);
        return recalculate(calc, request.year(), request.month(), requestedBy);
    }

    private CalculationSummaryResponse recalculate(PayrollCalculation calc, int year, int month, UUID requestedBy) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate periodStart = ym.atDay(1);
        LocalDate periodEnd   = ym.atEndOfMonth();

        List<Employee> employees = employeeRepository.findEmployeesActiveInPeriod(periodStart, periodEnd);

        List<PayrollRecord> records = new ArrayList<>();
        int skipped = 0;
        BigDecimal totalGross = BigDecimal.ZERO;
        BigDecimal totalNet   = BigDecimal.ZERO;

        for (Employee emp : employees) {
            var salaryOpt = salaryRecordRepository.findCurrentSalaryRecord(emp.getId(), periodStart);
            if (salaryOpt.isEmpty()) {
                skipped++;
                continue;
            }

            BigDecimal gross        = salaryOpt.get().getAmount();
            BigDecimal incomeTax    = gross.multiply(INCOME_TAX_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal militaryLevy = gross.multiply(MILITARY_LEVY_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal esvEmployer  = gross.multiply(ESV_EMPLOYER_RATE).setScale(2, RoundingMode.HALF_UP);
            BigDecimal net          = gross.subtract(incomeTax).subtract(militaryLevy);

            String fullName = emp.getLastName() + " " + emp.getFirstName()
                    + (emp.getMiddleName() != null ? " " + emp.getMiddleName() : "");

            String deptName = departmentRepository.findById(emp.getDepartmentId())
                    .map(d -> d.getName())
                    .orElse(null);

            records.add(PayrollRecord.builder()
                    .calculationId(calc.getId())
                    .employeeId(emp.getId())
                    .employeeNumber(emp.getEmployeeNumber())
                    .fullName(fullName)
                    .departmentId(emp.getDepartmentId())
                    .departmentName(deptName)
                    .grossAmount(gross)
                    .incomeTax(incomeTax)
                    .militaryLevy(militaryLevy)
                    .esvEmployer(esvEmployer)
                    .netAmount(net)
                    .build());

            totalGross = totalGross.add(gross);
            totalNet   = totalNet.add(net);
        }

        recordRepository.saveAll(records);

        calc.setCalculatedBy(requestedBy);
        calc.setEmployeeCount(records.size());
        calc.setSkippedCount(skipped);
        calc.setTotalGross(totalGross);
        calc.setTotalNet(totalNet);
        calculationRepository.save(calc);

        return toSummary(calc);
    }

    @Transactional(readOnly = true)
    public List<CalculationSummaryResponse> listAll(Role requesterRole) {
        List<PayrollCalculation> all = calculationRepository.findAllByOrderByYearDescMonthDesc();

        return all.stream()
                .filter(c -> requesterRole != Role.HR_MANAGER || c.getStatus() == PayrollStatus.CONFIRMED)
                .map(this::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public CalculationSummaryResponse getById(UUID id, Role requesterRole) {
        PayrollCalculation calc = findCalculation(id);

        if (requesterRole == Role.HR_MANAGER && calc.getStatus() != PayrollStatus.CONFIRMED) {
            throw new EntityNotFoundException("Payroll calculation not found: " + id);
        }
        return toSummary(calc);
    }

    @Transactional(readOnly = true)
    public List<PayrollRecordResponse> getRecords(UUID id, UUID departmentId, Role requesterRole) {
        PayrollCalculation calc = findCalculation(id);
        if (requesterRole == Role.HR_MANAGER && calc.getStatus() != PayrollStatus.CONFIRMED) {
            throw new EntityNotFoundException("Payroll calculation not found: " + id);
        }
        List<PayrollRecord> records = (departmentId != null)
                ? recordRepository.findByCalculationIdAndDepartmentIdOrderByFullNameAsc(id, departmentId)
                : recordRepository.findByCalculationIdOrderByFullNameAsc(id);
        return records.stream().map(this::toRecord).toList();
    }

    @Transactional
    public CalculationSummaryResponse confirmPayment(UUID id) {
        PayrollCalculation calc = findCalculation(id);
        if (calc.getStatus() == PayrollStatus.CONFIRMED) {
            throw new PayrollAlreadyConfirmedException(calc.getYear(), calc.getMonth());
        }
        calc.setStatus(PayrollStatus.CONFIRMED);
        calculationRepository.save(calc);
        return toSummary(calc);
    }

    @Transactional(readOnly = true)
    public byte[] generatePdf(UUID id) {
        PayrollCalculation calc = findCalculation(id);
        if (calc.getStatus() != PayrollStatus.CONFIRMED) {
            throw new PayrollNotConfirmedException(calc.getYear(), calc.getMonth());
        }

        List<PayrollRecord> records = recordRepository.findByCalculationIdOrderByFullNameAsc(id);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 20, 20, 30, 20);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = loadFont(14, Font.BOLD);
            Font headerFont = loadFont(8, Font.BOLD);
            Font cellFont   = loadFont(8, Font.NORMAL);
            Font totalFont  = loadFont(8, Font.BOLD);

            String monthName = YearMonth.of(calc.getYear(), calc.getMonth())
                    .getMonth().getDisplayName(TextStyle.FULL_STANDALONE, new Locale("uk"));
            Paragraph title = new Paragraph(
                    "Зарплатна відомість — " + monthName + " " + calc.getYear(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(12);
            document.add(title);

            float[] colWidths = {4f, 6f, 10f, 4f, 4f, 4.5f, 4.5f, 4.5f, 4.5f, 4.5f};
            PdfPTable table = new PdfPTable(10);
            table.setWidthPercentage(100);
            table.setWidths(colWidths);

            String[] headers = {
                "Таб. №", "Відділ", "ПІБ",
                "Відпустка (дн)", "Лікарняний (дн)",
                "Нараховано", "ПДФО (18%)", "ВЗ (5%)", "ЄСВ роботод. (22%)", "До виплати"
            };
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(220, 220, 220));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(4);
                table.addCell(cell);
            }

            BigDecimal totGross = BigDecimal.ZERO;
            BigDecimal totIncomeTax = BigDecimal.ZERO;
            BigDecimal totMilLevy = BigDecimal.ZERO;
            BigDecimal totEsv = BigDecimal.ZERO;
            BigDecimal totNet = BigDecimal.ZERO;

            for (PayrollRecord r : records) {
                table.addCell(cell(r.getEmployeeNumber(), cellFont, Element.ALIGN_CENTER));
                table.addCell(cell(r.getDepartmentName() != null ? r.getDepartmentName() : "—", cellFont, Element.ALIGN_LEFT));
                table.addCell(cell(r.getFullName(), cellFont, Element.ALIGN_LEFT));
                table.addCell(cell(String.valueOf(r.getVacationDays()), cellFont, Element.ALIGN_CENTER));
                table.addCell(cell(String.valueOf(r.getSickDays()), cellFont, Element.ALIGN_CENTER));
                table.addCell(cell(fmt(r.getGrossAmount()), cellFont, Element.ALIGN_RIGHT));
                table.addCell(cell(fmt(r.getIncomeTax()), cellFont, Element.ALIGN_RIGHT));
                table.addCell(cell(fmt(r.getMilitaryLevy()), cellFont, Element.ALIGN_RIGHT));
                table.addCell(cell(fmt(r.getEsvEmployer()), cellFont, Element.ALIGN_RIGHT));
                table.addCell(cell(fmt(r.getNetAmount()), cellFont, Element.ALIGN_RIGHT));

                totGross     = totGross.add(r.getGrossAmount());
                totIncomeTax = totIncomeTax.add(r.getIncomeTax());
                totMilLevy   = totMilLevy.add(r.getMilitaryLevy());
                totEsv       = totEsv.add(r.getEsvEmployer());
                totNet       = totNet.add(r.getNetAmount());
            }

            PdfPCell totalLabel = new PdfPCell(new Phrase("Разом", totalFont));
            totalLabel.setColspan(5);
            totalLabel.setBackgroundColor(new Color(240, 240, 240));
            totalLabel.setPadding(4);
            table.addCell(totalLabel);
            table.addCell(totalCell(fmt(totGross),     totalFont));
            table.addCell(totalCell(fmt(totIncomeTax), totalFont));
            table.addCell(totalCell(fmt(totMilLevy),   totalFont));
            table.addCell(totalCell(fmt(totEsv),       totalFont));
            table.addCell(totalCell(fmt(totNet),       totalFont));

            document.add(table);
            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private Font loadFont(int size, int style) {
        try {
            InputStream is = getClass().getResourceAsStream("/fonts/DejaVuSans.ttf");
            if (is == null) {
                log.warn("DejaVuSans.ttf not found in classpath, falling back to Helvetica");
                return FontFactory.getFont(FontFactory.HELVETICA, size, style);
            }
            byte[] fontBytes = is.readAllBytes();
            BaseFont bf = BaseFont.createFont("DejaVuSans.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED, true, fontBytes, null);
            return new Font(bf, size, style);
        } catch (DocumentException | IOException e) {
            log.warn("Could not load DejaVuSans font, falling back to Helvetica", e);
            return FontFactory.getFont(FontFactory.HELVETICA, size, style);
        }
    }

    private PdfPCell cell(String text, Font font, int align) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setHorizontalAlignment(align);
        c.setPadding(3);
        return c;
    }

    private PdfPCell totalCell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(3);
        c.setBackgroundColor(new Color(240, 240, 240));
        return c;
    }

    private String fmt(BigDecimal value) {
        return value == null ? "0.00" : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private PayrollCalculation findCalculation(UUID id) {
        return calculationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payroll calculation not found: " + id));
    }

    private CalculationSummaryResponse toSummary(PayrollCalculation c) {
        return new CalculationSummaryResponse(
                c.getId(), c.getYear(), c.getMonth(), c.getStatus(),
                c.getCalculatedBy(), c.getCalculatedAt(),
                c.getEmployeeCount(), c.getSkippedCount(),
                c.getTotalGross(), c.getTotalNet()
        );
    }

    private PayrollRecordResponse toRecord(PayrollRecord r) {
        return new PayrollRecordResponse(
                r.getId(), r.getEmployeeId(), r.getEmployeeNumber(), r.getFullName(),
                r.getDepartmentId(), r.getDepartmentName(),
                r.getVacationDays(), r.getSickDays(),
                r.getGrossAmount(), r.getIncomeTax(), r.getMilitaryLevy(),
                r.getEsvEmployer(), r.getNetAmount()
        );
    }
}
