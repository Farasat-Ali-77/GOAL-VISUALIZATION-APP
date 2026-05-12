package com.example.labprojectmad.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.labprojectmad.data.Goal
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfExporter {
    fun exportGoalsToPdf(context: Context, goals: List<Goal>) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        
        var pageNumber = 1
        var myPageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(myPageInfo)
        var canvas: Canvas = page.canvas
        val paint = Paint()
        val titlePaint = Paint().apply {
            textSize = 24f
            isFakeBoldText = true
            color = Color.BLACK
        }
        val textPaint = Paint().apply {
            textSize = 14f
            color = Color.BLACK
        }
        val boldTextPaint = Paint().apply {
            textSize = 14f
            isFakeBoldText = true
            color = Color.BLACK
        }

        var y = 50f
        
        // Header
        canvas.drawText("Goal Tracker - Progress Report", 50f, y, titlePaint)
        y += 40f
        
        canvas.drawText("Generated on: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}", 50f, y, textPaint)
        y += 40f

        if (goals.isEmpty()) {
            canvas.drawText("No goals found in your list.", 50f, y, textPaint)
        } else {
            goals.forEachIndexed { index, goal ->
                // Check if we need a new page
                if (y > pageHeight - 100f) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    myPageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(myPageInfo)
                    canvas = page.canvas
                    y = 50f
                }

                canvas.drawText("${index + 1}. ${goal.title}", 50f, y, boldTextPaint)
                y += 20f
                
                canvas.drawText("Category: ${goal.category}", 70f, y, textPaint)
                y += 18f
                
                val status = if (goal.isCompleted) "Completed" else "In Progress (${(goal.progress * 100).toInt()}%)"
                canvas.drawText("Status: $status", 70f, y, textPaint)
                y += 18f
                
                if (goal.description.isNotEmpty()) {
                    canvas.drawText("Description: ${goal.description}", 70f, y, textPaint)
                    y += 20f
                }
                
                y += 10f
                canvas.drawLine(50f, y, pageWidth - 50f, y, textPaint)
                y += 30f
            }
        }

        pdfDocument.finishPage(page)

        val fileName = "GoalReport_${System.currentTimeMillis()}.pdf"
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    val outputStream: OutputStream? = context.contentResolver.openOutputStream(it)
                    outputStream?.use { os ->
                        pdfDocument.writeTo(os)
                    }
                    Toast.makeText(context, "PDF saved to Downloads folder", Toast.LENGTH_LONG).show()
                }
            } else {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val file = File(downloadsDir, fileName)
                pdfDocument.writeTo(FileOutputStream(file))
                Toast.makeText(context, "PDF saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }
}
