package com.leadgen.hunter.data.util

import android.content.Context
import androidx.core.content.FileProvider
import com.leadgen.hunter.domain.model.Lead
import java.io.File
import java.io.FileWriter

object CSVGenerator {
    fun generateLeadsCSV(context: Context, leads: List<Lead>): File? {
        val fileName = "LeadGen_Export_${System.currentTimeMillis()}.csv"
        val file = File(context.cacheDir, fileName)
        
        return try {
            val writer = FileWriter(file)
            // Header
            writer.append("ID,Name,Category,Address,Website,Phone,Email,Status\n")
            
            // Data
            leads.forEach { lead ->
                val status = if (lead.needsWebsite) "OPPORTUNITY" else "PROSPECT"
                writer.append("${lead.id},")
                writer.append("${lead.name.replace(",", " ")},")
                writer.append("${lead.category},")
                writer.append("${lead.address.replace(",", " ")},")
                writer.append("${lead.website ?: "N/A"},")
                writer.append("${lead.phone ?: "N/A"},")
                writer.append("${lead.email ?: "N/A"},")
                writer.append("$status\n")
            }
            
            writer.flush()
            writer.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    fun getUriForFile(context: Context, file: File) = 
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}