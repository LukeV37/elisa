package atlas.tdaq.elisa.service;
import org.jsoup.Jsoup;
import org.jsoup.safety.Cleaner;
import org.jsoup.safety.Safelist;

public class InputSanitizer {
    public static String sanitize(String input) {
        return Jsoup.clean(input, Safelist.relaxed());
    }
}
