package io.jenkins.plugins.consolehtmllinks;

import static org.junit.jupiter.api.Assertions.*;

import hudson.MarkupText;
import hudson.console.ConsoleAnnotator;
import hudson.model.Run;
import org.junit.jupiter.api.Test;

class HtmlLinkAnnotatorFactoryTest {

    private String render(String input) {
        MarkupText text = new MarkupText(input);

        HtmlLinkAnnotatorFactory factory = new HtmlLinkAnnotatorFactory();
        ConsoleAnnotator<Run<?, ?>> annotator = factory.newInstance(null);

        annotator.annotate(null, text);

        return text.toString(true);
    }

    private void assertClickableLink(String input, String url, String label) {
        String result = render(input);

        assertTrue(result.contains("href=\"" + url + "\""), "Expected clickable URL: " + url);

        assertTrue(result.contains(">" + label + "</a>"), "Expected clickable label: " + label);
    }

    private void assertNotClickable(String input) {
        String result = render(input);

        assertFalse(result.contains("<a href="), "Unexpected clickable link");
    }

    // ---------------------------------------------------------
    // Valid links
    // ---------------------------------------------------------

    @Test
    void shouldRenderHttpsLink() {
        assertClickableLink("<a href=\"https://example.com\">Example</a>", "https://example.com", "Example");
    }

    @Test
    void shouldRenderHttpLink() {
        assertClickableLink("<a href=\"http://example.com\">Example</a>", "http://example.com", "Example");
    }

    @Test
    void shouldRenderUppercaseAnchor() {
        assertClickableLink("<A HREF=\"https://example.com\">Example</A>", "https://example.com", "Example");
    }

    @Test
    void shouldRenderSingleQuotedHref() {
        assertClickableLink("<a href='https://example.com'>Example</a>", "https://example.com", "Example");
    }

    @Test
    void shouldRenderLinkWithPath() {
        assertClickableLink(
                "<a href=\"https://example.com/job/test/123/\">View Build</a>",
                "https://example.com/job/test/123/",
                "View Build");
    }

    @Test
    void shouldRenderLinkWithFragment() {
        assertClickableLink(
                "<a href=\"https://example.com/page#section\">Section</a>",
                "https://example.com/page#section",
                "Section");
    }

    @Test
    void shouldRenderLinkWithQueryParameters() {
        String result = render("<a href=\"https://example.com/?a=1&b=2\">Example</a>");

        assertTrue(result.contains("href=\"https://example.com/?a=1&amp;b=2\""));
    }

    // ---------------------------------------------------------
    // Multiple links
    // ---------------------------------------------------------

    @Test
    void shouldRenderMultipleLinks() {
        String result =
                render("<a href=\"https://example.com\">First</a> and " + "<a href=\"https://jenkins.io\">Second</a>");

        assertTrue(result.contains("href=\"https://example.com\""));
        assertTrue(result.contains("href=\"https://jenkins.io\""));

        assertTrue(result.contains(">First</a>"));
        assertTrue(result.contains(">Second</a>"));
    }

    @Test
    void shouldRenderLinkSurroundedByText() {
        String result = render("Build started: <a href=\"https://example.com\">View Build</a> Done");

        assertTrue(result.contains("Build started:"));
        assertTrue(result.contains("href=\"https://example.com\""));
        assertTrue(result.contains("Done"));
    }

    // ---------------------------------------------------------
    // Plain text
    // ---------------------------------------------------------

    @Test
    void shouldIgnorePlainText() {
        String input = "Hello World";

        assertEquals(input, render(input));
    }

    @Test
    void shouldIgnoreEmptyLine() {
        assertEquals("", render(""));
    }

    @Test
    void shouldIgnoreOrdinaryUrl() {
        String input = "https://example.com";

        assertEquals(input, render(input));
    }

    @Test
    void shouldNotRenderOtherHtmlTags() {
        String result = render("<b>Bold</b>");

        assertFalse(result.contains("<b>"));
        assertTrue(result.contains("&lt;b&gt;"));
    }

    // ---------------------------------------------------------
    // Invalid URLs
    // ---------------------------------------------------------

    @Test
    void shouldRejectJavascriptUrl() {
        assertNotClickable("<a href=\"javascript:alert(1)\">Danger</a>");
    }

    @Test
    void shouldRejectDataUrl() {
        assertNotClickable("<a href=\"data:text/html,test\">Danger</a>");
    }

    @Test
    void shouldRejectFileUrl() {
        assertNotClickable("<a href=\"file:///C:/Windows/test.txt\">File</a>");
    }

    @Test
    void shouldRejectFtpUrl() {
        assertNotClickable("<a href=\"ftp://example.com\">FTP</a>");
    }

    @Test
    void shouldRejectRelativeUrl() {
        assertNotClickable("<a href=\"/job/test/123\">Build</a>");
    }

    @Test
    void shouldRejectMissingHost() {
        assertNotClickable("<a href=\"https:///test\">Invalid</a>");
    }

    @Test
    void shouldRejectEmptyHref() {
        assertNotClickable("<a href=\"\">Empty</a>");
    }

    @Test
    void shouldRejectUserInfo() {
        assertNotClickable("<a href=\"https://user:password@example.com\">Secret</a>");
    }

    @Test
    void shouldRejectMalformedUrl() {
        assertNotClickable("<a href=\"https://example.com/invalid url\">Invalid</a>");
    }

    // ---------------------------------------------------------
    // Malformed HTML
    // ---------------------------------------------------------

    @Test
    void shouldIgnoreMissingClosingTag() {
        assertNotClickable("<a href=\"https://example.com\">Example");
    }

    @Test
    void shouldIgnoreMissingOpeningTag() {
        assertNotClickable("Example</a>");
    }

    @Test
    void shouldIgnoreUnquotedHref() {
        assertNotClickable("<a href=https://example.com>Example</a>");
    }

    @Test
    void shouldIgnoreNestedHtml() {
        assertNotClickable("<a href=\"https://example.com\"><b>Example</b></a>");
    }

    @Test
    void shouldIgnoreUnsupportedAttributes() {
        assertNotClickable("<a href=\"https://example.com\" onclick=\"alert(1)\">Example</a>");
    }

    // ---------------------------------------------------------
    // Security
    // ---------------------------------------------------------

    @Test
    void shouldEscapeHtmlInLabel() {
        String result = render("<a href=\"https://example.com\">Tom & Jerry</a>");

        assertTrue(result.contains("Tom &amp; Jerry"));
    }

    @Test
    void shouldNotExecuteScriptTags() {
        String result = render("<script>alert('XSS')</script>");

        assertFalse(result.contains("<script>"));
        assertTrue(result.contains("&lt;script&gt;"));
    }

    @Test
    void shouldNotInjectHtmlThroughLabel() {
        String result = render("<a href=\"https://example.com\">" + "<img src=x onerror=alert(1)>" + "</a>");

        assertFalse(result.contains("<img"));
    }

    @Test
    void shouldEscapeAmpersandInUrl() {
        String result = render("<a href=\"https://example.com/?x=1&y=2\">Example</a>");

        assertTrue(result.contains("&amp;y=2"));
        assertFalse(result.contains("href=\"https://example.com/?x=1&y=2\""));
    }

    // ---------------------------------------------------------
    // Edge cases
    // ---------------------------------------------------------

    @Test
    void shouldHandleEmptyLabel() {
        String result = render("<a href=\"https://example.com\"></a>");

        assertNotNull(result);
    }

    @Test
    void shouldHandleLongPlainText() {
        String input = "Normal console output ".repeat(10000);

        assertEquals(input, render(input));
    }

    @Test
    void shouldHandleMultipleInvalidLinks() {
        String input = "<a href=\"javascript:alert(1)\">First</a> " + "<a href=\"file:///test\">Second</a>";

        assertNotClickable(input);
    }

    @Test
    void shouldPreserveTextAroundInvalidLink() {
        String input = "Before <a href=\"javascript:alert(1)\">Invalid</a> After";

        String result = render(input);

        assertTrue(result.contains("Before"));
        assertTrue(result.contains("After"));
        assertNotClickable(input);
    }

    @Test
    void shouldHideOriginalHtmlTags() {
        String result = render("<a href=\"https://example.com\">Visit Example</a>");

        // Original opening tag should be hidden.
        assertTrue(result.contains("<span hidden=\"hidden\">"));

        // Both original tags should be wrapped in hidden spans.
        assertEquals(2, result.split("<span hidden=\"hidden\">", -1).length - 1);

        // The actual clickable link should exist.
        assertTrue(result.contains(
                "<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener noreferrer\">Visit Example</a>"));
    }

    @Test
    void shouldKeepLinkLabelVisible() {
        String result = render("<a href=\"https://example.com\">Visit Example</a>");

        assertTrue(result.contains(">Visit Example</a>"));
    }
}
