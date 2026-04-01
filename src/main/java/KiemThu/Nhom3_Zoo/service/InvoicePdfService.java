package KiemThu.Nhom3_Zoo.service;

import KiemThu.Nhom3_Zoo.dto.InvoiceDTO;
import com.lowagie.text.*;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.draw.LineSeparator;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;


@Service
public class InvoicePdfService {

    // ──────────────────────── Palette ────────────────────────
    private static final Color COLOR_PRIMARY      = new Color(0x1A, 0x56, 0xDB); // xanh navy đậm
    private static final Color COLOR_PRIMARY_DARK = new Color(0x10, 0x3A, 0x9B);
    private static final Color COLOR_ACCENT       = new Color(0xF5, 0xA6, 0x23); // vàng gold
    private static final Color COLOR_HEADER_BG    = new Color(0x1A, 0x56, 0xDB); // header table
    private static final Color COLOR_ROW_ODD      = new Color(0xF0, 0xF4, 0xFF); // hàng chẵn
    private static final Color COLOR_ROW_EVEN     = Color.WHITE;
    private static final Color COLOR_TOTAL_BG     = new Color(0xE8, 0xF1, 0xFF);
    private static final Color COLOR_BORDER       = new Color(0xCC, 0xD6, 0xEF);
    private static final Color COLOR_MUTED        = new Color(0x6B, 0x72, 0x80);

    // ──────────────────────── Main API ───────────────────────

    /**
     * Tạo PDF từ InvoiceDTO.
     *
     * @param invoice dữ liệu hóa đơn
     * @return stream PDF sẵn sàng để gửi về client
     */
    public ByteArrayInputStream exportInvoicePdf(InvoiceDTO invoice) {
        Document document = new Document(PageSize.A4, 45, 45, 55, 55);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // ── Font ─────────────────────────────────────────────
            BaseFont bf = loadVietnameseFont();
            Font fontTitle     = new Font(bf, 20, Font.BOLD,   Color.WHITE);
            Font fontSubtitle  = new Font(bf, 10, Font.NORMAL, new Color(0xBD, 0xD7, 0xFF));
            Font fontLabel     = new Font(bf, 11, Font.NORMAL, COLOR_MUTED);
            Font fontValue     = new Font(bf, 11, Font.BOLD,   Color.BLACK);
            Font fontNormal    = new Font(bf, 10, Font.NORMAL, Color.BLACK);
            Font fontBold      = new Font(bf, 10, Font.BOLD,   Color.BLACK);
            Font fontTableHdr  = new Font(bf, 10, Font.BOLD,   Color.WHITE);
            Font fontTotalLbl  = new Font(bf, 13, Font.BOLD,   COLOR_PRIMARY_DARK);
            Font fontTotalVal  = new Font(bf, 14, Font.BOLD,   COLOR_PRIMARY_DARK);
            Font fontFooter    = new Font(bf, 9,  Font.ITALIC, COLOR_MUTED);
            Font fontSig       = new Font(bf, 10, Font.BOLD,   Color.BLACK);
            Font fontSigSub    = new Font(bf, 9,  Font.ITALIC, COLOR_MUTED);

            // ── Header banner ─────────────────────────────────────
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);
            headerTable.setSpacingAfter(18);

            PdfPCell headerCell = new PdfPCell();
            headerCell.setBackgroundColor(COLOR_PRIMARY);
            headerCell.setPadding(22);
            headerCell.setBorder(Rectangle.NO_BORDER);

            Paragraph titlePar = new Paragraph();
            titlePar.add(new Chunk("HÓA ĐƠN DỊCH VỤ\n", fontTitle));
            Chunk brandChunk = new Chunk("LUXURY HOME", new Font(bf, 26, Font.BOLD, COLOR_ACCENT));
            titlePar.add(brandChunk);
            titlePar.setAlignment(Element.ALIGN_CENTER);
            titlePar.setSpacingAfter(4);

            Paragraph subtitlePar = new Paragraph("Hệ thống quản lý chung cư hiện đại", fontSubtitle);
            subtitlePar.setAlignment(Element.ALIGN_CENTER);

            headerCell.addElement(titlePar);
            headerCell.addElement(subtitlePar);
            headerTable.addCell(headerCell);
            document.add(headerTable);

            // ── Thông tin hóa đơn (2 cột) ────────────────────────
            PdfPTable infoTable = new PdfPTable(new float[]{1f, 1f});
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(16);

            // Cột trái: thông tin cư dân
            PdfPCell leftInfo = new PdfPCell();
            leftInfo.setBorder(Rectangle.BOX);
            leftInfo.setBorderColor(COLOR_BORDER);
            leftInfo.setPadding(12);
            leftInfo.setBackgroundColor(new Color(0xF8, 0xFA, 0xFF));

            Paragraph infoTitle = new Paragraph("THÔNG TIN CƯ DÂN", new Font(bf, 9, Font.BOLD, COLOR_MUTED));
            infoTitle.setSpacingAfter(6);
            leftInfo.addElement(infoTitle);
            leftInfo.addElement(infoRow("Họ tên:", invoice.getResidentName(), fontLabel, fontValue, bf));
            leftInfo.addElement(infoRow("Mã căn hộ:", invoice.getApartmentCode(), fontLabel, fontValue, bf));
            infoTable.addCell(leftInfo);

            // Cột phải: kỳ hóa đơn & trạng thái
            PdfPCell rightInfo = new PdfPCell();
            rightInfo.setBorder(Rectangle.BOX);
            rightInfo.setBorderColor(COLOR_BORDER);
            rightInfo.setPadding(12);
            rightInfo.setBackgroundColor(new Color(0xF8, 0xFA, 0xFF));

            Paragraph invoiceTitle = new Paragraph("THÔNG TIN HÓA ĐƠN", new Font(bf, 9, Font.BOLD, COLOR_MUTED));
            invoiceTitle.setSpacingAfter(6);
            rightInfo.addElement(invoiceTitle);
            rightInfo.addElement(infoRow("Kỳ thanh toán:", invoice.getMonthYear(), fontLabel, fontValue, bf));
            rightInfo.addElement(infoRow("Ghi chú:", "Vui lòng thanh toán đúng hạn", fontLabel, fontNormal, bf));
            infoTable.addCell(rightInfo);

            document.add(infoTable);

            // ── Tiêu đề bảng ─────────────────────────────────────
            Paragraph tableTitlePar = new Paragraph("CHI TIẾT TIÊU THỤ", new Font(bf, 11, Font.BOLD, COLOR_PRIMARY));
            tableTitlePar.setSpacingAfter(6);
            document.add(tableTitlePar);

            // ── Bảng chi tiết 4 cột ──────────────────────────────
            // Cột: Hạng mục | Chỉ số (cũ→mới / số dùng) | Đơn giá | Thành tiền
            PdfPTable detailTable = new PdfPTable(new float[]{2.8f, 3f, 2.2f, 2.5f});
            detailTable.setWidthPercentage(100);
            detailTable.setSpacingAfter(6);

            // Header row
            String[] headers = {"Hạng mục", "Chỉ số (Cũ → Mới / Số dùng)", "Đơn giá", "Thành tiền"};
            for (String h : headers) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTableHdr));
                hCell.setBackgroundColor(COLOR_HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hCell.setPadding(9);
                hCell.setBorderColor(COLOR_PRIMARY_DARK);
                detailTable.addCell(hCell);
            }

            NumberFormat vnd = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            int rowIndex = 0;

            // Hàng điện
            int elecUsage = calcUsage(invoice.getElectricityOld(), invoice.getElectricityNew());
            BigDecimal elecCost = calcCost(elecUsage, invoice.getElectricityPrice());
            addDetailRow(detailTable, rowIndex++,
                "⚡ Tiền điện",
                formatIndex(invoice.getElectricityOld(), invoice.getElectricityNew(), "kWh"),
                invoice.getElectricityPrice() != null ? vnd.format(invoice.getElectricityPrice()) + "/kWh" : "—",
                vnd.format(elecCost),
                fontNormal, fontBold);

            // Hàng nước
            int waterUsage = calcUsage(invoice.getWaterOld(), invoice.getWaterNew());
            BigDecimal waterCost = calcCost(waterUsage, invoice.getWaterPrice());
            addDetailRow(detailTable, rowIndex++,
                "💧 Tiền nước",
                formatIndex(invoice.getWaterOld(), invoice.getWaterNew(), "m³"),
                invoice.getWaterPrice() != null ? vnd.format(invoice.getWaterPrice()) + "/m³" : "—",
                vnd.format(waterCost),
                fontNormal, fontBold);

            // Hàng phí dịch vụ
            BigDecimal svcFee = invoice.getServiceFee() != null ? invoice.getServiceFee() : BigDecimal.ZERO;
            addDetailRow(detailTable, rowIndex,
                "🏢 Phí dịch vụ",
                "Phí cố định hàng tháng",
                "Cố định",
                vnd.format(svcFee),
                fontNormal, fontBold);

            document.add(detailTable);

            // ── Đường kẻ phân cách ───────────────────────────────
            LineSeparator separator = new LineSeparator(1.5f, 100, COLOR_BORDER, Element.ALIGN_CENTER, -4);
            document.add(new Chunk(separator));
            document.add(new Paragraph(" "));

            // ── Tổng cộng ────────────────────────────────────────
            BigDecimal total = invoice.getTotalAmount() != null
                    ? invoice.getTotalAmount()
                    : elecCost.add(waterCost).add(svcFee);

            PdfPTable totalTable = new PdfPTable(new float[]{3f, 2f});
            totalTable.setWidthPercentage(60);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setSpacingAfter(20);

            PdfPCell totalLblCell = new PdfPCell(new Phrase("TỔNG CỘNG:", fontTotalLbl));
            totalLblCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalLblCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            totalLblCell.setBackgroundColor(COLOR_TOTAL_BG);
            totalLblCell.setBorder(Rectangle.BOX);
            totalLblCell.setBorderColor(COLOR_PRIMARY);
            totalLblCell.setPadding(12);
            totalTable.addCell(totalLblCell);

            PdfPCell totalValCell = new PdfPCell(new Phrase(vnd.format(total), fontTotalVal));
            totalValCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalValCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            totalValCell.setBackgroundColor(COLOR_TOTAL_BG);
            totalValCell.setBorder(Rectangle.BOX);
            totalValCell.setBorderColor(COLOR_PRIMARY);
            totalValCell.setPadding(12);
            totalTable.addCell(totalValCell);

            document.add(totalTable);

            // ── Ghi chú cuối ─────────────────────────────────────
            Paragraph note = new Paragraph(
                "* Hóa đơn này được xuất tự động từ hệ thống Luxury Home. "
                + "Mọi thắc mắc vui lòng liên hệ Ban Quản Lý.",
                fontFooter);
            note.setSpacingBefore(4);
            note.setSpacingAfter(20);
            document.add(note);

            // ── Chữ ký ───────────────────────────────────────────
            LineSeparator sep2 = new LineSeparator(0.5f, 100, COLOR_BORDER, Element.ALIGN_CENTER, -2);
            document.add(new Chunk(sep2));

            PdfPTable sigTable = new PdfPTable(new float[]{1f, 1f});
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(12);

            PdfPCell residentSigCell = new PdfPCell();
            residentSigCell.setBorder(Rectangle.NO_BORDER);
            residentSigCell.setPaddingTop(8);
            residentSigCell.addElement(new Paragraph("Chữ ký cư dân", fontSig));
            residentSigCell.addElement(new Paragraph("(Ký và ghi rõ họ tên)", fontSigSub));
            sigTable.addCell(residentSigCell);

            PdfPCell adminSigCell = new PdfPCell();
            adminSigCell.setBorder(Rectangle.NO_BORDER);
            adminSigCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            adminSigCell.setPaddingTop(8);
            Paragraph adminSig = new Paragraph("Ban Quản Lý Luxury Home", fontSig);
            adminSig.setAlignment(Element.ALIGN_RIGHT);
            Paragraph adminSigSub = new Paragraph("(Ký tên, đóng dấu)", fontSigSub);
            adminSigSub.setAlignment(Element.ALIGN_RIGHT);
            adminSigCell.addElement(adminSig);
            adminSigCell.addElement(adminSigSub);
            sigTable.addCell(adminSigCell);

            document.add(sigTable);

            document.close();

        } catch (DocumentException e) {
            throw new RuntimeException("Lỗi khi xuất PDF hóa đơn: " + e.getMessage(), e);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    // ──────────────────────── Helpers ────────────────────────

    /** Tải font hỗ trợ tiếng Việt theo thứ tự ưu tiên */
    private BaseFont loadVietnameseFont() throws DocumentException {
        String[] fontPaths = {
            "c:/windows/fonts/arial.ttf",
            "c:/windows/fonts/times.ttf",
            "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",   // Linux
            "/System/Library/Fonts/Helvetica.ttc"                // macOS
        };
        for (String path : fontPaths) {
            try {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception ignored) { /* thử font tiếp theo */ }
        }
        // Fallback không dấu (chỉ dùng khi không có font nào ở trên)
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new DocumentException("Không thể tải font: " + e.getMessage());
        }
    }

    /** Tạo dòng thông tin label: value */
    private Paragraph infoRow(String label, String value, Font labelFont, Font valueFont, BaseFont bf) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label + " ", labelFont));
        p.add(new Chunk(value != null ? value : "—", valueFont));
        p.setSpacingAfter(3);
        return p;
    }

    /** Thêm một hàng dữ liệu vào bảng chi tiết */
    private void addDetailRow(PdfPTable table, int rowIndex,
                               String item, String index, String unitPrice, String amount,
                               Font normalFont, Font boldFont) {
        Color bg = (rowIndex % 2 == 0) ? COLOR_ROW_EVEN : COLOR_ROW_ODD;

        table.addCell(styledCell(item,      normalFont, Element.ALIGN_LEFT,   bg, true));
        table.addCell(styledCell(index,     normalFont, Element.ALIGN_CENTER,  bg, false));
        table.addCell(styledCell(unitPrice, normalFont, Element.ALIGN_CENTER,  bg, false));
        table.addCell(styledCell(amount,    boldFont,   Element.ALIGN_RIGHT,  bg, false));
    }

    private PdfPCell styledCell(String text, Font font, int hAlign, Color bg, boolean isFirst) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(hAlign);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(bg);
        cell.setPadding(8);
        cell.setPaddingLeft(isFirst ? 12 : 8);
        cell.setBorderColor(COLOR_BORDER);
        return cell;
    }

    /** Tính số kWh/m³ đã tiêu thụ */
    private int calcUsage(Integer oldIdx, Integer newIdx) {
        if (oldIdx != null && newIdx != null && newIdx >= oldIdx) {
            return newIdx - oldIdx;
        }
        return 0;
    }

    /** Tính thành tiền = đơn giá × số tiêu thụ */
    private BigDecimal calcCost(int usage, BigDecimal unitPrice) {
        if (unitPrice == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(usage));
    }

    /** Định dạng chỉ số: "100 → 250 (150 kWh)" */
    private String formatIndex(Integer oldIdx, Integer newIdx, String unit) {
        if (oldIdx == null && newIdx == null) return "—";
        int usage = calcUsage(oldIdx, newIdx);
        return String.format("%d → %d  (%d %s)",
                oldIdx != null ? oldIdx : 0,
                newIdx != null ? newIdx : 0,
                usage, unit);
    }
}
