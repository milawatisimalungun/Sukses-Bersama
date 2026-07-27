package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.MonthlyCashFlow
import com.example.data.model.NasabahEntity
import java.io.File
import java.io.FileOutputStream

object PdfReportExporter {

    fun generateAndOpenPdf(
        context: Context,
        totalSimpanan: Double,
        totalPinjaman: Double,
        totalCicilan: Double,
        sisaPinjaman: Double,
        activeNasabahCount: Int,
        allNasabahList: List<NasabahEntity>,
        monthlyRecapList: List<MonthlyCashFlow>
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size (595 x 842 pt)
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint()
        val headerPaint = Paint()
        val textPaint = Paint()
        val boldPaint = Paint()
        val linePaint = Paint()

        // Styles
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 18f
        titlePaint.color = Color.parseColor("#43691B") // Natural Green Primary

        headerPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        headerPaint.textSize = 11f
        headerPaint.color = Color.parseColor("#1A1C18")

        textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        textPaint.textSize = 10f
        textPaint.color = Color.parseColor("#1A1C18")

        boldPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        boldPaint.textSize = 10f
        boldPaint.color = Color.parseColor("#1A1C18")

        linePaint.color = Color.parseColor("#C5D19A")
        linePaint.strokeWidth = 1.5f

        var y = 40f

        // Title Header
        canvas.drawText("KOPERASI SIMPAN PINJAM SUKSES BERSAMA", 40f, y, titlePaint)
        y += 18f
        canvas.drawText("Laporan Keuangan Resmi & Rekapitulasi Alur Kas Monthly", 40f, y, textPaint)
        y += 14f
        canvas.drawText("Tanggal Cetak: ${CurrencyUtils.getCurrentDateFormatted()}", 40f, y, textPaint)
        y += 15f

        // Divider Line
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 25f

        // Section 1: Ringkasan Kas Keuangan
        canvas.drawText("I. RINGKASAN NERACA KEUANGAN", 40f, y, headerPaint)
        y += 18f

        // Table Box for Summary
        val boxPaint = Paint()
        boxPaint.color = Color.parseColor("#F0F2E7")
        boxPaint.style = Paint.Style.FILL
        canvas.drawRect(40f, y, 555f, y + 85f, boxPaint)

        y += 20f
        canvas.drawText("Total Kas Simpanan Terkumpul:", 55f, y, textPaint)
        canvas.drawText(CurrencyUtils.formatRupiah(totalSimpanan), 350f, y, boldPaint)
        y += 18f

        canvas.drawText("Total Pinjaman Disalurkan:", 55f, y, textPaint)
        canvas.drawText(CurrencyUtils.formatRupiah(totalPinjaman), 350f, y, boldPaint)
        y += 18f

        canvas.drawText("Total Cicilan Angsuran Diterima:", 55f, y, textPaint)
        canvas.drawText(CurrencyUtils.formatRupiah(totalCicilan), 350f, y, boldPaint)
        y += 18f

        canvas.drawText("Sisa Tagihan Pinjaman Berjalan:", 55f, y, textPaint)
        canvas.drawText(CurrencyUtils.formatRupiah(sisaPinjaman), 350f, y, boldPaint)
        y += 30f

        // Section 2: Rekapitulasi Alur Kas Per Bulan
        canvas.drawText("II. REKAPITULASI ALUR KAS PER BULAN", 40f, y, headerPaint)
        y += 18f

        // Table Header
        val tableHeaderPaint = Paint()
        tableHeaderPaint.color = Color.parseColor("#E1EBBF")
        canvas.drawRect(40f, y, 555f, y + 22f, tableHeaderPaint)

        val thPaint = Paint()
        thPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        thPaint.textSize = 9f
        thPaint.color = Color.parseColor("#1A1C18")

        y += 15f
        canvas.drawText("Bulan/Tahun", 48f, y, thPaint)
        canvas.drawText("Kas Masuk (+)", 160f, y, thPaint)
        canvas.drawText("Kas Keluar (-)", 290f, y, thPaint)
        canvas.drawText("Net Cash Flow", 420f, y, thPaint)
        y += 12f

        // Table Rows
        if (monthlyRecapList.isEmpty()) {
            canvas.drawText("Belum ada data rekapitulasi alur kas.", 48f, y + 15f, textPaint)
            y += 25f
        } else {
            monthlyRecapList.take(8).forEach { item ->
                val bgPaint = Paint()
                bgPaint.color = Color.parseColor("#FFFFFF")
                canvas.drawRect(40f, y - 2f, 555f, y + 18f, bgPaint)

                canvas.drawText(item.monthYear, 48f, y + 12f, textPaint)
                canvas.drawText(CurrencyUtils.formatRupiah(item.totalKasMasuk), 160f, y + 12f, textPaint)
                canvas.drawText(CurrencyUtils.formatRupiah(item.totalKasKeluar), 290f, y + 12f, textPaint)

                val netPaint = Paint()
                netPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                netPaint.textSize = 9f
                netPaint.color = if (item.netCashFlow >= 0) Color.parseColor("#43691B") else Color.parseColor("#BA1A1A")
                canvas.drawText(CurrencyUtils.formatRupiah(item.netCashFlow), 420f, y + 12f, netPaint)

                canvas.drawLine(40f, y + 18f, 555f, y + 18f, linePaint)
                y += 20f
            }
        }

        y += 20f
        // Section 3: Data Anggota
        canvas.drawText("III. STATISTIK ANGGOTA KOPERASI", 40f, y, headerPaint)
        y += 18f
        canvas.drawText("• Total Anggota Terdaftar: ${allNasabahList.size} Orang", 50f, y, textPaint)
        y += 15f
        canvas.drawText("• Status Anggota Aktif: $activeNasabahCount Orang", 50f, y, textPaint)
        y += 40f

        // Signature section
        canvas.drawText("Pengurus Koperasi SUKSES BERSAMA,", 350f, y, textPaint)
        y += 45f
        canvas.drawText("( ________________________ )", 350f, y, boldPaint)
        y += 14f
        canvas.drawText("Ketua Koperasi / Bendahara", 350f, y, textPaint)

        pdfDocument.finishPage(page)

        // Save PDF file
        val pdfFile = File(context.getExternalFilesDir(null), "Laporan_Koperasi_${System.currentTimeMillis()}.pdf")
        try {
            val fos = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            // Open via Intent
            openPdfFile(context, pdfFile)
            return pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
    }

    private fun openPdfFile(context: Context, file: File) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka File PDF Laporan"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
