package com.leadgen.hunter.data.util

import android.content.Context
import com.leadgen.hunter.domain.model.Lead
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream

object ExcelGenerator {
    fun generateLeadsExcel(context: Context, leads: List<Lead>): File? {
        val fileName = "LeadGen_Elite_Export_${System.currentTimeMillis()}.xlsx"
        val file = File(context.cacheDir, fileName)
        
        return try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("Elite Target Leads")
            
            val headerFont = workbook.createFont().apply {
                bold = true
                color = IndexedColors.WHITE.getIndex()
                fontHeightInPoints = 12
            }
            val headerStyle = workbook.createCellStyle().apply {
                setFont(headerFont)
                fillForegroundColor = IndexedColors.GOLD.getIndex()
                fillPattern = FillPatternType.SOLID_FOREGROUND
            }
            
            val dataStyle = workbook.createCellStyle().apply {
                wrapText = true
            }
            
            val headerRow = sheet.createRow(0)
            val headers = listOf("Name", "Rating", "Reviews", "Elite Score", "Status", "Email", "Phone", "Website", "Strategy Intelligence")
            headers.forEachIndexed { index, title ->
                headerRow.createCell(index).apply {
                    setCellValue(title)
                    setCellStyle(headerStyle)
                }
            }
            
            leads.forEachIndexed { index, lead ->
                val row = sheet.createRow(index + 1)
                row.createCell(0).setCellValue(lead.name)
                row.createCell(1).setCellValue(lead.rating ?: 0.0)
                row.createCell(2).setCellValue((lead.userRatingsTotal ?: 0).toDouble())
                row.createCell(3).setCellValue(lead.priorityScore.toDouble())
                row.createCell(4).setCellValue(lead.status.name)
                row.createCell(5).setCellValue(lead.email ?: "EXTRACTION_PENDING")
                row.createCell(6).setCellValue(lead.phone ?: "EXTRACTION_PENDING")
                row.createCell(7).setCellValue(lead.website ?: "NONE")
                row.createCell(8).setCellValue(lead.intelligenceReport)
                
                for (i in 0 until headers.size) {
                    row.getCell(i)?.setCellStyle(dataStyle)
                }
            }
            
            headers.indices.forEach { 
                if (it == 8) sheet.setColumnWidth(it, 18000)
                else sheet.setColumnWidth(it, 6000)
            }
            
            val out = FileOutputStream(file)
            workbook.write(out)
            out.close()
            workbook.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}