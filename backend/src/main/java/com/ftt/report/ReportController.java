package com.ftt.report;

import com.ftt.domain.Transaction;
import com.ftt.repo.TransactionRepository;
import com.ftt.tax.TaxEstimate;
import com.ftt.tax.TaxService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final TransactionRepository txRepo;
    private final TaxService taxService;

    @GetMapping("/transactions.csv")
    public ResponseEntity<byte[]> csv(@RequestParam UUID accountId,
                                      @RequestParam String from,
                                      @RequestParam String to) throws Exception {
        LocalDate f = LocalDate.parse(from);
        LocalDate t = LocalDate.parse(to);
        List<Transaction> txs = txRepo.findByAccount_IdAndTxDateBetween(accountId, f, t);
        TaxEstimate est = taxService.estimate(accountId, f, t);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (CSVPrinter csv = new CSVPrinter(new OutputStreamWriter(baos, StandardCharsets.UTF_8),
                CSVFormat.DEFAULT.withHeader("Date","Type","Category","Gross","VAT","Net","Note"))) {
            for (Transaction tx : txs) {
                csv.printRecord(
                        tx.getTxDate(),
                        tx.getType(),
                        tx.getCategory() != null ? tx.getCategory().getName() : "",
                        tx.getAmountGross(),
                        tx.getAmountVat(),
                        tx.getAmountNet(),
                        tx.getNote() == null ? "" : tx.getNote()
                );
            }
            csv.printComment("---- Summary ----");
            csv.printComment("IncomeNet=" + est.incomeNet()
                    + ", ExpenseNet=" + est.expenseNet()
                    + ", ProfitNet=" + est.profitNet()
                    + ", VAT Due=" + est.vatDue()
                    + ", Est Income Tax=" + est.estIncomeTax());
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(baos.toByteArray());
    }

    @GetMapping("/transactions.pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam UUID accountId,
                                      @RequestParam String from,
                                      @RequestParam String to) throws Exception {
        LocalDate f = LocalDate.parse(from);
        LocalDate t = LocalDate.parse(to);
        List<Transaction> txs = txRepo.findByAccount_IdAndTxDateBetween(accountId, f, t);
        TaxEstimate est = taxService.estimate(accountId, f, t);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        Font h = new Font(Font.HELVETICA, 14, Font.BOLD);
        doc.add(new Paragraph("Transactions Report", h));
        doc.add(new Paragraph("Period: " + f + " to " + t));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.addCell("Date");
        table.addCell("Type");
        table.addCell("Category");
        table.addCell("Gross");
        table.addCell("VAT");
        table.addCell("Net");

        for (Transaction tx : txs) {
            table.addCell(String.valueOf(tx.getTxDate()));
            table.addCell(tx.getType());
            table.addCell(tx.getCategory() != null ? tx.getCategory().getName() : "");
            table.addCell(tx.getAmountGross().toPlainString());
            table.addCell(tx.getAmountVat().toPlainString());
            table.addCell(tx.getAmountNet().toPlainString());
        }
        doc.add(table);

        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Summary", h));
        doc.add(new Paragraph("Income Net: €" + est.incomeNet()));
        doc.add(new Paragraph("Expense Net: €" + est.expenseNet()));
        doc.add(new Paragraph("Profit Net: €" + est.profitNet()));
        doc.add(new Paragraph("VAT Due (Out - In): €" + est.vatDue()));
        doc.add(new Paragraph("Estimated Income Tax: €" + est.estIncomeTax()));

        doc.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(baos.toByteArray());
    }
}
