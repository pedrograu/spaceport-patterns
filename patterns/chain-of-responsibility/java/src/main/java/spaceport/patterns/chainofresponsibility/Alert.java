package spaceport.patterns.chainofresponsibility;

public record Alert(String ship, String description, Severity severity) {
}
