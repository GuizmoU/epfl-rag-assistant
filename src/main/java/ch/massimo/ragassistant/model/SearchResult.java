package ch.massimo.ragassistant.model;

/**
 * A passage found by the semantic search
 * @param document : (String) file the passage comes from
 * @param page : (Integer) page number in the file
 * @param score : (double) similarity with the question, between 0 and 1
 * @param text : (String) content of the passage
 */
public record SearchResult(
        String document,
        Integer page,
        double score,
        String text
) {}
