package com.apibridge.api.comparator;

import org.springframework.stereotype.Component;

@Component
public class RuleBasedChangeExplanationProvider implements ChangeExplanationProvider {
    @Override
    public Explanation explain(String changeType, String area, String oldValue, String newValue) {
        var location = "The " + area + " contract";
        return switch (changeType) {
            case "ENDPOINT_REMOVED" -> new Explanation(
                "The route has been removed; existing clients calling it will fail.",
                "Restore the route or add a compatibility endpoint.");
            case "METHOD_REMOVED" -> new Explanation(
                "The HTTP operation has been removed; existing calls will receive a 404 or 405.",
                "Keep a compatibility route for this operation.");
            case "FIELD_RENAMED" -> new Explanation(
                location + " renamed field '" + oldValue + "' to '" + newValue + "'; old clients still send the original key.",
                "Map " + oldValue + " to " + newValue + " before forwarding.");
            case "FIELD_REMOVED" -> new Explanation(
                location + " no longer defines '" + oldValue + "'; clients relying on the field may fail or lose data.",
                "Confirm the field is unused or handle it explicitly in a compatibility layer.");
            case "REQUIRED_FIELD_ADDED" -> new Explanation(
                "Older requests do not provide the newly required " + area + " field '" + newValue + "'.",
                "Determine a valid value with the API owner; automatic adaptation is unsafe without a default.");
            case "TYPE_CHANGED" -> new Explanation(
                "The " + area + " field type changed from " + oldValue + " to " + newValue + "; serialized values may be rejected or interpreted differently.",
                "Validate the source value and apply an explicit conversion before forwarding.");
            case "ENUM_VALUE_REMOVED" -> new Explanation(
                "The " + area + " field no longer accepts legacy value '" + oldValue + "'.",
                "Choose a semantically valid replacement with the API owner or reject the request clearly.");
            default -> new Explanation(
                location + " changed from '" + oldValue + "' to '" + newValue + "'; existing clients may no longer be compatible.",
                "Review this change with the API owner before forwarding legacy traffic.");
        };
    }
}
