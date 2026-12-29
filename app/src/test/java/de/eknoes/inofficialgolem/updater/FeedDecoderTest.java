package de.eknoes.inofficialgolem.updater;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public class FeedDecoderTest {
    @Test
    public void decodesUtf8WithoutHttpCharset() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><title>für größere Übersicht</title>";

        String decoded = FeedDecoder.decode(xml.getBytes(StandardCharsets.UTF_8), "application/xml");

        assertEquals(xml, decoded);
    }

    @Test
    public void honorsLegacyXmlEncoding() {
        String xml = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?><title>für</title>";

        String decoded = FeedDecoder.decode(xml.getBytes(StandardCharsets.ISO_8859_1), null);

        assertEquals(xml, decoded);
    }

    @Test
    public void honorsHttpCharset() {
        String xml = "<title>Grüße</title>";

        String decoded = FeedDecoder.decode(
                xml.getBytes(StandardCharsets.ISO_8859_1), "text/xml; charset=ISO-8859-1");

        assertEquals(xml, decoded);
    }

    @Test
    public void removesUtf8Bom() throws Exception {
        byte[] content = "<title>für</title>".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
        bytes.write(content);

        String decoded = FeedDecoder.decode(bytes.toByteArray(), null);

        assertEquals("<title>für</title>", decoded);
    }

    @Test
    public void decodesUtf16WithBom() throws Exception {
        String xml = "<title>für</title>";
        byte[] content = xml.getBytes(StandardCharsets.UTF_16LE);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bytes.write(new byte[]{(byte) 0xFF, (byte) 0xFE});
        bytes.write(content);

        String decoded = FeedDecoder.decode(bytes.toByteArray(), null);

        assertEquals(xml, decoded);
    }
}
