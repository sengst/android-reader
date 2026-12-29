successfully downloaded text file (SHA: 95edb168dea24954545a6a9be75bf7690267fbcf)
package de.eknoes.inofficialgolem.updater

import de.eknoes.inofficialgolem.NewsSource
import org.xmlpull.v1.XmlPullParser

/**
 * Parser fuer den Notebookcheck RSS-2.0-Newsfeed
 * (https://www.notebookcheck.com/News.37.100.html).
 * Das Titelbild steht im enclosure- bzw. media:content-Element.
 */
class NotebookcheckParser : GolemRSSParser() {

    override fun parse(stream: String): List<GolemItem> {
        val parser = getParser(stream)
        parser.require(XmlPullParser.START_TAG, null, "rss")
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (parser.name == "channel") {
                return readChannel(parser)
            } else {
                skip(parser)
            }
        }
        return emptyList()
    }

    private fun readChannel(parser: XmlPullParser): List<GolemItem> {
        val entries = mutableListOf<GolemItem>()
        parser.require(XmlPullParser.START_TAG, null, "channel")
        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            if (parser.name == "item") {
                entries.add(readItem(parser))
            } else {
                skip(parser)
            }
        }
        return entries
    }

    private fun readItem(parser: XmlPullParser): GolemItem {
        parser.require(XmlPullParser.START_TAG, null, "item")
        var title: String? = null
        var link: String? = null
        var desc: String? = null
        var pubDate: String? = null
        var imgUrl: String? = null

        while (parser.next() != XmlPullParser.END_TAG) {
            if (parser.eventType != XmlPullParser.START_TAG) {
                continue
            }
            when (parser.name) {
                "title" -> title = readTitle(parser)
                "link" -> link = readLink(parser)
                "description" -> desc = readTextTag(parser, "description")
                "pubDate" -> pubDate = readTextTag(parser, "pubDate")
                "enclosure" -> imgUrl = readUrlAttribute(parser, "enclosure")
                "media:content" -> {
                    val url = readUrlAttribute(parser, "media:content")
                    if (imgUrl == null) {
                        imgUrl = url
                    }
                }
                else -> skip(parser)
            }
        }

        val item = GolemItem()
        title?.let { item.setProp(GolemItem.ItemProperties.TITLE, decodeHTML(it)) }
        desc?.let { item.setProp(GolemItem.ItemProperties.TEASER, decodeHTML(it)) }
        item.setProp(GolemItem.ItemProperties.DATE, parseDate(pubDate, "EEE, d MMM yyyy HH:mm:ss Z"))
        item.setProp(GolemItem.ItemProperties.SOURCE, NewsSource.NOTEBOOKCHECK.id)
        if (imgUrl != null) {
            item.setProp(GolemItem.ItemProperties.IMG_URL, imgUrl)
        }
        item.url = link
        return item
    }

    private fun readUrlAttribute(parser: XmlPullParser, tag: String): String? {
        parser.require(XmlPullParser.START_TAG, null, tag)
        val url = parser.getAttributeValue(null, "url")
        while (parser.next() != XmlPullParser.END_TAG) {
            // enclosure/media:content enthalten keine Kindelemente
        }
        return url
    }
}
