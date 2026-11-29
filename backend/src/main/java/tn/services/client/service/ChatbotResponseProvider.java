package tn.services.client.service;

public interface ChatbotResponseProvider {
    String suggestCategory(String normalizedMessage, String locale);

    String reply(String normalizedMessage, String category, String locale);
}
