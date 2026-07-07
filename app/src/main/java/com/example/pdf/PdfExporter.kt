package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.provider.MediaStore
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.ResumeEntity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object PdfExporter {

    fun exportToPdf(context: Context, resume: ResumeEntity) {
        val webView = WebView(context)
        webView.settings.javaScriptEnabled = false
        webView.settings.blockNetworkLoads = true
        webView.settings.defaultTextEncodingName = "utf-8"

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String?) {
                // Add a small delay to ensure rendering is complete
                CoroutineScope(Dispatchers.Main).launch {
                    delay(500)
                    savePdfDirectly(context, view, "CV_${resume.fullName.replace(" ", "_")}.pdf")
                }
            }
        }
        
        val htmlContent = generateHtml(resume)
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
    }

    private suspend fun savePdfDirectly(context: Context, webView: WebView, fileName: String) {
        withContext(Dispatchers.IO) {
            try {
                // Measure and layout the WebView
                val width = 1200 // reasonable width for A4
                withContext(Dispatchers.Main) {
                    webView.measure(
                        View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                    )
                    webView.layout(0, 0, webView.measuredWidth, webView.measuredHeight)
                }

                // Wait for layout
                delay(200)

                val height = webView.measuredHeight
                if (height <= 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Error: Content is empty", Toast.LENGTH_SHORT).show()
                    }
                    return@withContext
                }

                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
                val page = pdfDocument.startPage(pageInfo)

                withContext(Dispatchers.Main) {
                    val canvas: Canvas = page.canvas
                    webView.draw(canvas)
                }

                pdfDocument.finishPage(page)

                // Save to file
                val contentResolver = context.contentResolver
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                    }
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                    uri?.let {
                        contentResolver.openOutputStream(it)?.use { out ->
                            pdfDocument.writeTo(out)
                        }
                    }
                } else {
                    val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                    if (!downloadsDir.exists()) downloadsDir.mkdirs()
                    val file = File(downloadsDir, fileName)
                    FileOutputStream(file).use { out ->
                        pdfDocument.writeTo(out)
                    }
                }
                pdfDocument.close()

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "PDF saved successfully to Downloads", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Failed to save PDF", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun escapeHtml(text: String): String {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#039;")
    }

    private fun formatDescriptionHtml(desc: String): String {
        val lines = desc.split("\n")
        val builder = StringBuilder()
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isNotEmpty()) {
                val cleanLine = trimmed.removePrefix("•").removePrefix("-").trim()
                if (cleanLine.isNotEmpty()) {
                    builder.append("<li>").append(escapeHtml(cleanLine)).append("</li>")
                }
            }
        }
        return if (builder.isNotEmpty()) "<ul>$builder</ul>" else escapeHtml(desc)
    }

    private fun generateHtml(resume: ResumeEntity): String {
        val sb = StringBuilder()
        
        sb.append("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <style>
                    body {
                        font-family: 'Helvetica Neue', Arial, sans-serif;
                        color: #1e293b;
                        line-height: 1.5;
                        margin: 0;
                        padding: 40px;
                        font-size: 16px;
                    }
                    .header {
                        text-align: center;
                        margin-bottom: 24px;
                        border-bottom: 2px solid #2563eb;
                        padding-bottom: 16px;
                    }
                    .name {
                        font-size: 32px;
                        font-weight: bold;
                        margin: 0 0 8px 0;
                        color: #0f172a;
                    }
                    .contact-info {
                        font-size: 14px;
                        color: #475569;
                        margin-bottom: 4px;
                    }
                    .section {
                        margin-bottom: 20px;
                    }
                    .section-title {
                        font-size: 20px;
                        font-weight: bold;
                        color: #2563eb;
                        border-bottom: 1px solid #e2e8f0;
                        padding-bottom: 4px;
                        margin-bottom: 12px;
                        text-transform: uppercase;
                        letter-spacing: 0.5px;
                    }
                    .item-header {
                        display: flex;
                        justify-content: space-between;
                        align-items: baseline;
                        margin-bottom: 4px;
                    }
                    .item-title {
                        font-weight: bold;
                        font-size: 17px;
                        color: #0f172a;
                    }
                    .item-subtitle {
                        font-style: italic;
                        color: #475569;
                    }
                    .item-date {
                        color: #64748b;
                        font-size: 14px;
                    }
                    .item-desc {
                        margin-top: 8px;
                    }
                    ul {
                        margin-top: 4px;
                        margin-bottom: 8px;
                        padding-left: 20px;
                    }
                    li {
                        margin-bottom: 4px;
                    }
                    .skills-container {
                        display: flex;
                        flex-wrap: wrap;
                        gap: 8px;
                    }
                    .skill-item {
                        background: #f1f5f9;
                        padding: 4px 10px;
                        border-radius: 4px;
                        font-size: 14px;
                    }
                </style>
            </head>
            <body>
        """.trimIndent())

        // Header
        sb.append("<div class=\"header\">")
        sb.append("<h1 class=\"name\">${escapeHtml(resume.fullName)}</h1>")
        
        val contactParts = mutableListOf<String>()
        if (resume.email.isNotBlank()) contactParts.add(escapeHtml(resume.email))
        if (resume.phone.isNotBlank()) contactParts.add(escapeHtml(resume.phone))
        if (resume.location.isNotBlank()) contactParts.add(escapeHtml(resume.location))
        if (resume.linkedin.isNotBlank()) contactParts.add(escapeHtml(resume.linkedin))
        if (resume.website.isNotBlank()) contactParts.add(escapeHtml(resume.website))
        
        if (contactParts.isNotEmpty()) {
            sb.append("<div class=\"contact-info\">${contactParts.joinToString(" | ")}</div>")
        }
        sb.append("</div>")

        // Summary
        if (resume.summary.isNotBlank()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Professional Summary</div>")
            sb.append("<div>${escapeHtml(resume.summary)}</div>")
            sb.append("</div>")
        }

        // Experience
        val experiences = resume.getExperiences()
        if (experiences.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Work Experience</div>")
            for (exp in experiences) {
                sb.append("<div>")
                sb.append("<div class=\"item-header\">")
                sb.append("<div><span class=\"item-title\">${escapeHtml(exp.jobTitle)}</span> - <span class=\"item-subtitle\">${escapeHtml(exp.company)}</span></div>")
                val endDate = if (exp.endDate.isBlank()) "Present" else escapeHtml(exp.endDate)
                sb.append("<div class=\"item-date\">${escapeHtml(exp.startDate)} – $endDate</div>")
                sb.append("</div>")
                if (exp.description.isNotBlank()) {
                    sb.append("<div class=\"item-desc\">${formatDescriptionHtml(exp.description)}</div>")
                }
                sb.append("</div><br>")
            }
            sb.append("</div>")
        }

        // Education
        val educations = resume.getEducations()
        if (educations.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Education</div>")
            for (edu in educations) {
                sb.append("<div>")
                sb.append("<div class=\"item-header\">")
                sb.append("<div><span class=\"item-title\">${escapeHtml(edu.degree)}</span></div>")
                sb.append("<div class=\"item-date\">${escapeHtml(edu.startDate)} – ${escapeHtml(edu.endDate)}</div>")
                sb.append("</div>")
                sb.append("<div class=\"item-subtitle\">${escapeHtml(edu.school)}</div>")
                sb.append("</div><br>")
            }
            sb.append("</div>")
        }

        // Projects
        val projects = resume.getProjects()
        if (projects.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Projects</div>")
            for (proj in projects) {
                sb.append("<div>")
                sb.append("<div class=\"item-header\">")
                sb.append("<div><span class=\"item-title\">${escapeHtml(proj.title)}</span></div>")
                sb.append("</div>")
                if (proj.description.isNotBlank()) {
                    sb.append("<div class=\"item-desc\">${formatDescriptionHtml(proj.description)}</div>")
                }
                sb.append("</div><br>")
            }
            sb.append("</div>")
        }

        // Skills
        val skills = resume.getSkills()
        if (skills.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Skills</div>")
            sb.append("<div class=\"skills-container\">")
            for (skill in skills) {
                sb.append("<div class=\"skill-item\">${escapeHtml(skill.name)}</div>")
            }
            sb.append("</div>")
            sb.append("</div>")
        }
        
        // Certifications
        val certs = resume.getCertificationsList()
        if (certs.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Certifications</div>")
            sb.append("<ul>")
            for (cert in certs) {
                sb.append("<li>${escapeHtml(cert)}</li>")
            }
            sb.append("</ul>")
            sb.append("</div>")
        }
        
        // Languages
        val langs = resume.getLanguagesList()
        if (langs.isNotEmpty()) {
            sb.append("<div class=\"section\">")
            sb.append("<div class=\"section-title\">Languages</div>")
            sb.append("<ul>")
            for (lang in langs) {
                sb.append("<li>${escapeHtml(lang)}</li>")
            }
            sb.append("</ul>")
            sb.append("</div>")
        }

        sb.append("</body></html>")
        return sb.toString()
    }
}
