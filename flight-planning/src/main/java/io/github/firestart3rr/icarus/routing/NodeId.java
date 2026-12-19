package io.github.firestart3rr.icarus.routing;

public record NodeId(String value) {
    public NodeId {

        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("NodeId cannot be null or empty");
        }
        int firstCodePoint = value.codePointAt(0);
        int lastCodePoint = value.codePointBefore(value.length());
        if (isEdgeWhitespace(firstCodePoint) || isEdgeWhitespace(lastCodePoint)) {
            throw new IllegalArgumentException("NodeId cannot start or end with whitespace");
        }
    }

    private static boolean isEdgeWhitespace(int codePoint) {
        return Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint);
    }
}
