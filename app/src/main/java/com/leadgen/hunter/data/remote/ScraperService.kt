package com.leadgen.hunter.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScraperService @Inject constructor() {

    private val emailRegex = "[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}".toRegex()
    private val phoneRegex = "(\\+?\\d{1,3}[- ]?)?\\(?\\d{3,5}\\)?[- ]?\\d{3,5}[- ]?\\d{4}".toRegex()
    private val socialRegex = "https?:\\/\\/(www\\.)?(linkedin\\.com\\/school\\/|linkedin\\.com\\/company\\/|facebook\\.com\\/|instagram\\.com\\/|twitter\\.com\\/|x\\.com\\/)[a-zA-Z0-9._%+-]+".toRegex()

    suspend fun scrapeWebsite(url: String): ScrapeResult = withContext(Dispatchers.IO) {
        try {
            val doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .timeout(10000)
                .followRedirects(true)
                .get()

            var emails = emailRegex.findAll(doc.text()).map { it.value.lowercase() }.toSet()
            var phones = phoneRegex.findAll(doc.text()).map { it.value.trim() }.toSet()
            var socialLinks = socialRegex.findAll(doc.html()).map { it.value }.toSet()
            
            val description = doc.select("meta[name=description]").attr("content")
            val ogImage = doc.select("meta[property=og:image]").attr("content")
            val htmlContent = doc.html().lowercase()

            // Technology Detection (Elite Intelligence)
            val technologies = mutableListOf<String>()
            if (htmlContent.contains("wp-content") || htmlContent.contains("wordpress")) technologies.add("WordPress")
            if (htmlContent.contains("shopify")) technologies.add("Shopify")
            if (htmlContent.contains("wix.com")) technologies.add("Wix")
            if (htmlContent.contains("squarespace")) technologies.add("Squarespace")
            if (htmlContent.contains("googletagmanager.com")) technologies.add("GTM")
            if (htmlContent.contains("analytics.google.com")) technologies.add("Google Analytics")

            socialLinks = socialLinks.filter { 
                !it.contains("share") && !it.contains("intent") && !it.contains("plugins")
            }.toSet()

            if (emails.isEmpty() || phones.isEmpty()) {
                val subPages = doc.select("a[href~=(?i)contact|about|support|reach|location|connect]")
                for (link in subPages) {
                    val absUrl = link.attr("abs:href")
                    if (absUrl.isNotBlank() && absUrl.startsWith(url.removeSuffix("/"))) {
                        try {
                            val subDoc = Jsoup.connect(absUrl).timeout(5000).get()
                            emails = emails + emailRegex.findAll(subDoc.text()).map { it.value.lowercase() }.toSet()
                            phones = phones + phoneRegex.findAll(subDoc.text()).map { it.value.trim() }.toSet()
                            socialLinks = socialLinks + socialRegex.findAll(subDoc.html()).map { it.value }.toSet()
                            if (emails.isNotEmpty() && phones.isNotEmpty()) break
                        } catch (e: Exception) {}
                    }
                }
            }

            ScrapeResult(
                emails = emails.toList(),
                phones = phones.toList(),
                socialLinks = socialLinks.toList(),
                technologies = technologies,
                metaDescription = description.takeIf { it.isNotBlank() },
                previewImage = ogImage.takeIf { it.isNotBlank() }
            )
        } catch (e: Exception) {
            ScrapeResult(emptyList(), emptyList(), emptyList(), emptyList(), error = e.message)
        }
    }
}

data class ScrapeResult(
    val emails: List<String>,
    val phones: List<String>,
    val socialLinks: List<String>,
    val technologies: List<String>,
    val metaDescription: String? = null,
    val previewImage: String? = null,
    val error: String? = null
)
