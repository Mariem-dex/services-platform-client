package tn.services.client.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ContentModerationService {
    private final List<String> forbiddenTerms;

    public ContentModerationService(@Value("${app.moderation.forbidden-terms:}") String configuredTerms) {
        this.forbiddenTerms = Arrays.stream(configuredTerms.split(","))
                .map(String::trim)
                .filter(term -> !term.isEmpty())
                .map(ContentModerationService::normalize)
                .toList();
    }

    public String matchingTerm(String content) {
        String normalizedContent = normalize(content);
        return forbiddenTerms.stream()
                .filter(normalizedContent::contains)
                .findFirst()
                .orElse(null);
    }

    private static String normalize(String value) {
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return decomposed.toLowerCase(Locale.ROOT);
    }
}
