package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.FileOutputStream
import java.io.IOException

object PdfPrintEngine {

    fun printReceipt(
        context: Context,
        title: String,
        transactionId: String,
        date: String,
        partyName: String,
        amount: String,
        paymentMode: String,
        isGujarati: Boolean
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val jobName = "Receipt_$transactionId"

        printManager.print(jobName, object : PrintDocumentAdapter() {
            private var pdfDocument: PdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                pdfDocument = PdfDocument()
                val info = PrintDocumentInfo.Builder(jobName)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                pdfDocument?.let { doc ->
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
                    val page = doc.startPage(pageInfo)
                    drawReceiptContent(context, page.canvas, title, transactionId, date, partyName, amount, paymentMode, isGujarati)
                    doc.finishPage(page)

                    try {
                        destination?.fileDescriptor?.let { fd ->
                            doc.writeTo(FileOutputStream(fd))
                        }
                    } catch (e: IOException) {
                        e.printStackTrace()
                    }
                    doc.close()
                    pdfDocument = null
                }
                callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            }
        }, null)
    }

    private fun drawReceiptContent(
        context: Context,
        canvas: Canvas,
        title: String,
        transactionId: String,
        date: String,
        partyName: String,
        amount: String,
        paymentMode: String,
        isGujarati: Boolean
    ) {
        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        
        var y = 50f
        val margin = 50f

        // Draw Logo
        val drawable = androidx.core.content.ContextCompat.getDrawable(context, com.example.R.drawable.adrino_logo)
        drawable?.let {
            it.setBounds(margin.toInt(), y.toInt(), margin.toInt() + 100, y.toInt() + 100)
            it.draw(canvas)
            y += 120f
        }

        val companyName = if (isGujarati) "અદ્રિનો કન્સ્ટ્રક્શન - માસ્ટર મશીનરી" else "ADRINO CONSTRUCTION - MASTER MACHINERY"
        val gstinText = if (isGujarati) "GSTIN: 24AAACC1206D1Z0" else "GSTIN: 24AAACC1206D1Z0"

        canvas.drawText(companyName, margin, y, paint)
        y += 30f
        
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(gstinText, margin, y, paint)
        y += 60f

        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(title, margin, y, paint)
        y += 40f

        paint.textSize = 16f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        
        val txIdLabel = if (isGujarati) "ટ્રાન્ઝેક્શન આઈડી:" else "Transaction ID:"
        val dateLabel = if (isGujarati) "તારીખ:" else "Date:"
        val partyLabel = if (isGujarati) "પાર્ટીનું નામ:" else "Party Name:"
        val modeLabel = if (isGujarati) "ચુકવણી પ્રકાર:" else "Payment Mode:"
        val amountLabel = if (isGujarati) "રકમ:" else "Amount:"
        
        canvas.drawText("$txIdLabel $transactionId", margin, y, paint)
        y += 30f
        canvas.drawText("$dateLabel $date", margin, y, paint)
        y += 30f
        canvas.drawText("$partyLabel $partyName", margin, y, paint)
        y += 30f
        canvas.drawText("$modeLabel $paymentMode", margin, y, paint)
        y += 40f
        
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("$amountLabel $amount", margin, y, paint)
        
        y += 100f
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val authSign = if (isGujarati) "અધિકૃત હસ્તાક્ષર" else "Authorized Signature"
        canvas.drawText("_______________________", margin, y, paint)
        y += 20f
        canvas.drawText(authSign, margin, y, paint)
    }
}
