package com.apibridge.api.comparator;

public interface ChangeExplanationProvider {
    Explanation explain(String changeType, String area, String oldValue, String newValue);

    record Explanation(String why, String recommendation) {}
}
