successfully downloaded text file (SHA: bd9201e602299aaccf3719b2155d954921f43028)
package de.eknoes.inofficialgolem.updater

import de.eknoes.inofficialgolem.NewsSource
import org.xmlpull.v1.XmlPullParser
import java.util.regex.Pattern

/**
 * Parser fuer den heise online Atom-Feed (https://www.heise.de/newsticker/heise-atom.xml).
 * Plus-Artikel tragen den Praefix "heise+ | " im Titel, Eigenwerbung den Praefix
 * "heise-Angebot: " - beides wird ueber AdFilter beim Abruf und in der Ansicht gefiltert.
 */
class HeiseParser : GolemRSSParser() {

    private val imgPattern = Pattern.compile("<img[^>]+src=\"([^\"]+)\"")

    override fun parse(stream: String): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        val parser = getParser(stream)
        parser.require(XmlPullParser.START_TAG, null, "feed")
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (parser.name == "entry") {
                entries.add(readEntry(parser))
            } else {
                skip(parser)
            }
        }
        return entries
    }

    private fun readEntry(parser: XmlPullParser): GolemItem {
        parser.require(XmlPullParser.START_TAG, null, "entry")
        var title: String? = null
        var link: String? = null
        var pubDate: String? = null
        var summary: String? = null
        var content: String? = null

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            when (parser.name) {
                "title" -> title = readTitle(parser)
                "link" -> {
                    val href = readLinkHref(parser)
                    if (link == null && href != null) {
                        link = href
                    }
                }
                "published" -> pubDate = readTextTag(parser, "published")
                "summary" -> summary = readTextTag(parser, "summary")
                "content" -> content = readTextTag(parser, "content")
                else -> skip(parser)
            }
        }

        val item = GolemItem()
        title?.let { item.setProp(GolemItem.ItemProperties.TITLE, decodeHTML(it)) }
        summary?.let { item.setProp(GolemItem.ItemProperties.TEASER, decodeHTML(it)) }
        item.setProp(GolemItem.ItemProperties.DATE, parseDate(normalizeIsoDate(pubDate), "yyyy-MM-dd'T'HH:mm:ssZ"))
        item.setProp(GolemItem.ItemProperties.SOURCE, NewsSource.HEISE.id)
        // Tracking-Parameter (?wt_mc=...) entfernen
        item.url = link?.substringBefore('?')

        if (content != null) {
            val matcher = imgPattern.matcher(content)
            if (matcher.find()) {
                item.setProp(GolemItem.ItemProperties.IMG_URL, matcher.group(1))
            }
        }
        return item
    }

    /** Wandelt die Zeitzone "+01:00" in "+0100" um, damit SimpleDateFormat-Muster 'Z' greift. */
    private fun normalizeIsoDate(date: String?): String? {
        if (date == null) {
            return null
        }
        val match = Regex("([+-][0-9]{2}):([0-9]{2})$").find(date)
        return if (match != null) {
            date.substring(0, match.range.first) + match.groupValues[1] + match.groupValues[2]
        } else {
            date
        }
    }

    private fun readLinkHref(parser: XmlPullParser): String? {
        parser.require(XmlPullParser.START_TAG, null, "link")
        val href = parser.getAttributeValue(null, "href")
        while (parser.next() != XmlPullParser.END_TAG) {
            // link enthaelt keine Kindelemente
        }
        return href
    }
}
