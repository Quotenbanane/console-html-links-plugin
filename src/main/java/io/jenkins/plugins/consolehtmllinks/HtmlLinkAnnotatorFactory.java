package io.jenkins.plugins.consolehtmllinks;

import hudson.Extension;
import hudson.MarkupText;
import hudson.console.ConsoleAnnotator;
import hudson.console.ConsoleAnnotatorFactory;
import hudson.model.Run;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Extension
public class HtmlLinkAnnotatorFactory extends ConsoleAnnotatorFactory<Run<?, ?>> {

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Class<Run<?, ?>> type() {
        return (Class) Run.class;
    }

    @Override
    public ConsoleAnnotator<Run<?, ?>> newInstance(Run<?, ?> context) {
        return new HtmlLinkAnnotator();
    }

    private static class HtmlLinkAnnotator extends ConsoleAnnotator<Run<?, ?>> {

        private static final long serialVersionUID = 1L;

        private static final Pattern LINK_PATTERN =
                Pattern.compile("<a\\s+href\\s*=\\s*([\"'])(.*?)\\1\\s*>([^<>\\r\\n]*)</a>", Pattern.CASE_INSENSITIVE);

        @Override
        public ConsoleAnnotator<Run<?, ?>> annotate(Run<?, ?> context, MarkupText text) {
            String line = text.getText();
            // Skip lines without potential HTML anchor tags.
            if (line.indexOf("<a") < 0 && line.indexOf("<A") < 0) {
                return this;
            }

            Matcher matcher = LINK_PATTERN.matcher(text.getText());

            while (matcher.find()) {

                String url = matcher.group(2);

                if (!isValidUrl(url)) {
                    continue;
                }

                String escapedUrl = escapeHtmlAttribute(url);

                // Hide the original opening <a href="..."> tag.
                text.addMarkup(matcher.start(), matcher.start(3), "<span hidden=\"hidden\">", "</span>");

                // Turn the original label into a clickable link.
                text.addMarkup(
                        matcher.start(3),
                        matcher.end(3),
                        "<a href=\"" + escapedUrl + "\" target=\"_blank\" rel=\"noopener noreferrer\">",
                        "</a>");

                // Hide the original closing </a> tag.
                text.addMarkup(matcher.end(3), matcher.end(), "<span hidden=\"hidden\">", "</span>");
            }

            return this;
        }

        private static boolean isValidUrl(String url) {
            try {
                URI uri = new URI(url);

                String scheme = uri.getScheme();

                return scheme != null
                        && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                        && uri.getHost() != null
                        && uri.getRawUserInfo() == null
                        && !url.chars().anyMatch(Character::isISOControl);

            } catch (URISyntaxException e) {
                return false;
            }
        }

        private static String escapeHtmlAttribute(String value) {
            return value.replace("&", "&amp;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");
        }
    }
}
