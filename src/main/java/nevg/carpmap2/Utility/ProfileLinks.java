package nevg.carpmap2.Utility;

import java.net.URI;
import java.util.Locale;

public final class ProfileLinks {
    private ProfileLinks() {}

    public static String normalize(String value, String domain) {
        if (value == null || value.isBlank()) return null;
        String link = value.strip();
        if (link.matches("@?[a-zA-Z0-9._-]+") && !link.endsWith(domain)) {
            link = domain + "/" + (domain.equals("linkedin.com") ? "in/" : "") + link.replaceFirst("^@", "");
        }
        try {
            URI uri = URI.create(link.contains("://") ? link : "https://" + link);
            if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getPort() != -1
                    || !uri.getScheme().matches("(?i)https?")) return null;
            String host = uri.getHost().toLowerCase(Locale.ROOT);
            if (!host.equals(domain) && !host.endsWith("." + domain)
                    && !(domain.equals("twitter.com") && (host.equals("x.com") || host.equals("www.x.com")))) return null;
            return "https://" + uri.toASCIIString().substring(uri.getScheme().length() + 3);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
