successfully downloaded text file (SHA: aeae2df130ef74444736e67a785a20b69f283aca)
package de.eknoes.inofficialgolem.updater

import de.eknoes.inofficialgolem.NewsSource
import org.xmlpull.v1.XmlPullParser
import java.util.regex.Pattern

/**
 * Parser fuer den PlanetFOSS-Feed (https://planetfoss.net/de/feed.xml).
 * RSS 2.0 und Atom werden unterstuetzt. PlanetFOSS wird ohne Werbefilter gefuehrt.
 */
class PlanetfossParser : GolemRSSParser() {

    private val imgPattern = Pattern.compile("<img[^>]+src=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE)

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
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (localName(parser) == "channel") {
                return readChannel(parser)
            }
            skip(parser)
        }
        return emptyList()
    }

    private fun readChannel(parser: XmlPullParser): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (localName(parser) == "item") {
                entries.add(readRssItem(parser))
            } else {
                skip(parser)
            }
        }
        return entries
    }

    private fun readAtom(parser: XmlPullParser): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (localName(parser) == "entry") {
                entries.add(readAtomEntry(parser))
            } else {
                skip(parser)
            }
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

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            val tag = parser.name
            when (localName(parser)) {
                "title" -> title = readTextElement(parser)
                "link" -> link = readRssLink(parser)
                "description", "summary" -> description = readTextElement(parser)
                "encoded" -> content = readTextElement(parser)
                "content" -> {
                    if (tag.startsWith("media:")) {
                        val url = readUrlAttribute(parser)
                        if (imgUrl == null) {
                            imgUrl = url
                        }
                    } else {
                        content = readTextElement(parser)
                    }
                }
                "pubDate", "published", "updated" -> pubDate = readTextElement(parser)
                "enclosure", "thumbnail" -> {
                    val url = readUrlAttribute(parser)
                    if (imgUrl == null) {
                        imgUrl = url
                    }
                }
                else -> skip(parser)
            }
        }
        return buildItem(title, link, description, content, pubDate, imgUrl)
    }

    private fun readAtomEntry(parser: XmlPullParser): GolemItem {
        var title: String? = null
        var link: String? = null
        var summary: String? = null
        var content: String? = null
        var pubDate: String? = null
        var imgUrl: String? = null

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            val tag = parser.name
            when (localName(parser)) {
                "title" -> title = readTextElement(parser)
                "link" -> {
                    val href = parser.getAttributeValue(null, "href")
                    val rel = parser.getAttributeValue(null, "rel")
                    skip(parser)
                    if (rel == "enclosure") {
                        if (imgUrl == null) {
                            imgUrl = href
                        }
                    } else if (link == null || rel == "alternate" || rel == null) {
                        link = href
                    }
                }
                "summary", "description" -> summary = readTextElement(parser)
                "content" -> content = readTextElement(parser)
                "published", "updated", "pubDate" -> pubDate = readTextElement(parser)
                "enclosure", "thumbnail" -> {
                    val url = readUrlAttribute(parser)
                    if (imgUrl == null) {
                        imgUrl = url
                    }
                }
                else -> skip(parser)
            }
        }
        return buildItem(title, link, summary, content, pubDate, imgUrl)
    }

    private fun buildItem(
            title: String?,
            link: String?,
            description: String?,
            content: String?,
            pubDate: String?,
            imgUrl: String?
    ): GolemItem {
        val item = GolemItem()
        if (title != null) {
            item.setProp(GolemItem.ItemProperties.TITLE, decodeHTML(title))
        }
        val teaser = description ?: content
        if (teaser != null) {
            item.setProp(GolemItem.ItemProperties.TEASER, decodeHTML(teaser))
        }
        item.setProp(GolemItem.ItemProperties.DATE, parseFeedDate(pubDate))
        item.setProp(GolemItem.ItemProperties.SOURCE, NewsSource.PLANETFOSS.id)
        val image = imgUrl ?: extractImage(content) ?: extractImage(description)
        if (image != null) {
            item.setProp(GolemItem.ItemProperties.IMG_URL, decodeHTML(image))
        }
        item.url = link?.trim()
        return item
    }

    private fun readTextElement(parser: XmlPullParser): String? {
        return parser.nextText()
    }

    private fun readRssLink(parser: XmlPullParser): String? {
        val href = parser.getAttributeValue(null, "href")
        val text = readTextElement(parser)
        return href ?: text
    }

    private fun readUrlAttribute(parser: XmlPullParser): String? {
        val url = parser.getAttributeValue(null, "url")
                ?: parser.getAttributeValue(null, "href")
        skip(parser)
        return url
    }

    private fun localName(parser: XmlPullParser): String {
        return parser.name.substringAfter(':')
    }

    private fun extractImage(html: String?): String? {
        if (html == null) {
            return null
        }
        val matcher = imgPattern.matcher(html)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun parseFeedDate(value: String?): String? {
        if (value == null) {
            return "0"
        }
        val date = value.trim()
        val isIso = date.contains('T')
        val first = if (isIso) {
            parseDate(normalizeIsoDate(date), "yyyy-MM-dd'T'HH:mm:ssZ")
        } else {
            parseDate(date, "EEE, d MMM yyyy HH:mm:ss Z")
        }
        if (first != "0") {
            return first
        }
        return if (isIso) {
            parseDate(date, "EEE, d MMM yyyy HH:mm:ss Z")
        } else {
            parseDate(normalizeIsoDate(date), "yyyy-MM-dd'T'HH:mm:ssZ")
        }
    }

    /** Wandelt ISO-Zeitzonen und optionale Bruchteile in das Muster 'Z' um. */
    private fun normalizeIsoDate(date: String): String {
        var result = date.trim()
        val zone = Regex("([+-][0-9]{2}):([0-9]{2})$").find(result)
        if (zone != null) {
            result = result.substring(0, zone.range.first) + zone.groupValues[1] + zone.groupValues[2]
        }
        if (result.endsWith("Z")) {
            result = result.dropLast(1) + "+0000"
        }
        val fraction = Regex("\\.[0-9]+(?=[+-][0-9]{4}$)").find(result)
        if (fraction != null) {
            result = result.removeRange(fraction.range)
        }
        return result
    }
}
