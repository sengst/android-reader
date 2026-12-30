package de.eknoes.inofficialgolem.updater

import de.eknoes.inofficialgolem.NewsSource
import org.xmlpull.v1.XmlPullParser
import java.util.regex.Pattern

/**
 * Gemeinsam RSS-2.0-/Atom-Parser für die ab Version 1.4 hinzugefügten Quellen.
 * Unterstützt Kategorien, Media/Enclosure-Bilder, HTML-Teaser und RSS-/ISO-Daten.
 */
class GenericFeedParser(private val source: NewsSource) : GolemRSSParser() {

    private val imgPattern = Pattern.compile(
        """<img[^>]+src=["']([^"']+)["']""",
        Pattern.CASE_INSENSITIVE
    )

    override fun parse(stream: String): List<GolemItem> {
        val parser = getParser(stream)
        return when (localName(parser)) {
            "rss" -> readRss(parser)
            "feed" -> readAtom(parser)
            else -> emptyList()
        }
    }

    private fun readRss(parser: XmlPullParser): List<GolemItem> {
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            if (localName(parser) == "channel") return readChannel(parser)
            skip(parser)
        }
        return emptyList()
    }

    private fun readChannel(parser: XmlPullParser): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            if (localName(parser) == "item") entries.add(readRssItem(parser)) else skip(parser)
        }
        return entries
    }

    private fun readAtom(parser: XmlPullParser): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            if (localName(parser) == "entry") entries.add(readAtomEntry(parser)) else skip(parser)
        }
        return entries
    }

    private fun readRssItem(parser: XmlPullParser): GolemItem {
        var title: String? = null
        var link: String? = null
        var description: String? = null
        var content: String? = null
        var pubDate: String? = null
        var imgUrl: String? = null
        var paidContent = false
        val categories = mutableListOf<String>()

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            val tag = parser.name
            when (localName(parser)) {
                "title" -> title = readTextElement(parser)
                "link" -> link = readRssLink(parser)
                "description", "summary" -> description = readTextElement(parser)
                "encoded" -> content = readTextElement(parser)
                "content" -> {
                    if (tag.startsWith("media:")) {
                        val url = readUrlAttribute(parser)
                        if (imgUrl == null) imgUrl = url
                    } else {
                        content = readTextElement(parser)
                    }
                }
                "pubDate", "published", "updated", "date" -> pubDate = readTextElement(parser)
                "enclosure", "thumbnail" -> {
                    val url = readUrlAttribute(parser)
                    if (imgUrl == null) imgUrl = url
                }
                "category" -> readCategory(parser)?.let { categories.add(it) }
                "paid-content" -> paidContent = readTextElement(parser)?.trim().equals("true", true)
                else -> skip(parser)
            }
        }
        return buildItem(title, link, description, content, pubDate, imgUrl, categories, paidContent)
    }

    private fun readAtomEntry(parser: XmlPullParser): GolemItem {
        var title: String? = null
        var link: String? = null
        var summary: String? = null
        var content: String? = null
        var pubDate: String? = null
        var imgUrl: String? = null
        val categories = mutableListOf<String>()

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) continue
            when (localName(parser)) {
                "title" -> title = readTextElement(parser)
                "link" -> {
                    val href = parser.getAttributeValue(null, "href")
                    val rel = parser.getAttributeValue(null, "rel")
                    skip(parser)
                    if (rel == "enclosure") {
                        if (imgUrl == null) imgUrl = href
                    } else if (link == null || rel == "alternate" || rel == null) {
                        link = href
                    }
                }
                "summary", "description" -> summary = readTextElement(parser)
                "content" -> content = readTextElement(parser)
                "published", "updated", "pubDate" -> pubDate = readTextElement(parser)
                "enclosure", "thumbnail" -> {
                    val url = readUrlAttribute(parser)
                    if (imgUrl == null) imgUrl = url
                }
                "category" -> readCategory(parser)?.let { categories.add(it) }
                else -> skip(parser)
            }
        }
        return buildItem(title, link, summary, content, pubDate, imgUrl, categories, false)
    }

    private fun buildItem(
        title: String?,
        link: String?,
        description: String?,
        content: String?,
        pubDate: String?,
        imgUrl: String?,
        categories: MutableList<String>,
        paidContent: Boolean
    ): GolemItem {
        val item = GolemItem()
        title?.let { item.setProp(GolemItem.ItemProperties.TITLE, decodeHTML(it)) }
        val teaser = description ?: content
        teaser?.let { item.setProp(GolemItem.ItemProperties.TEASER, decodeHTML(it)) }
        item.setProp(GolemItem.ItemProperties.DATE, parseFeedDate(pubDate))
        item.setProp(GolemItem.ItemProperties.SOURCE, source.id)

        if (source == NewsSource.FUTUREZONE && paidContent && categories.none { it.equals("Anzeige", true) }) {
            categories.add("Anzeige")
        }
        if (categories.isNotEmpty()) {
            item.setProp(GolemItem.ItemProperties.CATEGORIES, categories.joinToString(", "))
        }

        val normalizedLink = link?.trim()?.let {
            if (source == NewsSource.T3N) it.substringBefore('?') else it
        }
        val image = imgUrl ?: extractImage(content) ?: extractImage(description)
        val normalizedImage = FeedHtml.normalizeImageUrl(image, normalizedLink)
        if (normalizedImage != null) {
            item.setProp(GolemItem.ItemProperties.IMG_URL, normalizedImage)
        }
        item.url = normalizedLink
        return item
    }

    /** Liest Text, CDATA und verschachtelte XHTML-Elemente bis zum Ende des aktuellen Tags. */
    private fun readTextElement(parser: XmlPullParser): String? {
        val result = StringBuilder()
        var depth = 1
        while (depth > 0) {
            when (parser.next()) {
                XmlPullParser.START_TAG -> {
                    depth++
                    if (depth > 1) appendStartTag(parser, result)
                }
                XmlPullParser.END_TAG -> {
                    depth--
                    if (depth > 0) result.append("</").append(parser.name).append(">")
                }
                XmlPullParser.TEXT, XmlPullParser.CDSECT -> result.append(parser.text)
                XmlPullParser.END_DOCUMENT -> throw IllegalStateException("Unerwartetes Dateiende im Feed")
            }
        }
        return result.toString()
    }

    private fun appendStartTag(parser: XmlPullParser, result: StringBuilder) {
        result.append("<").append(parser.name)
        for (index in 0 until parser.attributeCount) {
            result.append(" ")
                .append(parser.getAttributeName(index))
                .append("=\"")
                .append(escapeAttribute(parser.getAttributeValue(index)))
                .append("\"")
        }
        result.append(">")
    }

    private fun escapeAttribute(value: String): String {
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace("\"", "&quot;")
    }

    private fun readRssLink(parser: XmlPullParser): String? {
        val href = parser.getAttributeValue(null, "href")
        val text = readTextElement(parser)
        return href ?: text
    }

    private fun readCategory(parser: XmlPullParser): String? {
        val term = parser.getAttributeValue(null, "term")
        val text = readTextElement(parser)?.trim()
        val category = term?.trim() ?: text
        return if (category.isNullOrEmpty()) null else category
    }

    private fun readUrlAttribute(parser: XmlPullParser): String? {
        val url = parser.getAttributeValue(null, "url") ?: parser.getAttributeValue(null, "href")
        skip(parser)
        return url
    }

    private fun localName(parser: XmlPullParser): String = parser.name.substringAfter(':')

    private fun extractImage(html: String?): String? {
        if (html == null) return null
        val matcher = imgPattern.matcher(html)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun parseFeedDate(value: String?): String? {
        if (value == null) return "0"
        val date = value.trim()
        val isIso = date.contains('T')
        val first = if (isIso) {
            parseDate(normalizeIsoDate(date), "yyyy-MM-dd'T'HH:mm:ssZ")
        } else {
            parseDate(date, "EEE, d MMM yyyy HH:mm:ss Z")
        }
        if (first != "0") return first
        return if (isIso) {
            parseDate(date, "EEE, d MMM yyyy HH:mm:ss Z")
        } else {
            parseDate(normalizeIsoDate(date), "yyyy-MM-dd'T'HH:mm:ssZ")
        }
    }

    private fun normalizeIsoDate(date: String): String {
        var result = date.trim()
        val zone = Regex("([+-][0-9]{2}):([0-9]{2})$").find(result)
        if (zone != null) {
            result = result.substring(0, zone.range.first) + zone.groupValues[1] + zone.groupValues[2]
        }
        if (result.endsWith("Z")) result = result.dropLast(1) + "+0000"
        val fraction = Regex("\\.[0-9]+(?=[+-][0-9]{4}$)").find(result)
        if (fraction != null) result = result.removeRange(fraction.range)
        return result
    }
}
