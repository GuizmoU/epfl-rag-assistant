package ch.massimo.ragassistant.model;

/**
 * Represents a source
 * @param document : (String) which document the AI used
 * @param page : (int) at which page is located the information that the AI used
 */
public record Source(
    String document, int page
) {}
