package ch.massimo.ragassistant.model;

import java.util.List;

/**
 * class representing a response for the AI
 * @param answer : (String) answer of the AI
 * @param sources : (List<Source>) sources used by the AI to answer
 */
public record ChatResponse(
        String answer, List<Source> sources
) {}
