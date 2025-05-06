package atlas.tdaq.elisa.service;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.owasp.html.PolicyFactory;
import org.owasp.html.Sanitizers;

public class InputSanitizer {
    private static final PolicyFactory POLICY = Sanitizers.FORMATTING.and(Sanitizers.LINKS);
    public static String sanitize(String input) {
        //This safelist allows a full range of text and structural body HTML: a, b, blockquote, br, caption, cite, code, col, colgroup,
        // dd, div, dl, dt, em, h1, h2, h3, h4, h5, h6, i, img, li, ol, p, pre, q, small, span, strike, strong, sub, sup, table, tbody, td, tfoot, th, thead, tr, u, ul
        return Jsoup.clean(input, Safelist.relaxed());
    }
    public static String sanitizeJSON (String input) {
        return (input != null) ? POLICY.sanitize(input) : null;
    }
    public static String sanitizeXML (String input) {
        return (input != null) ? POLICY.sanitize(input) : null;
    }
    public static String sanitizeXMLAPI (String input) {
        return (input != null) ? input.replaceAll("<script>","").replaceAll("</script>","") : null;
    }
}
