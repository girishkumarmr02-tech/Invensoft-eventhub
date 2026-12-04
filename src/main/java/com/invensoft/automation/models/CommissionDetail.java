package com.invensoft.automation.models;

/** One commission entry for a test-case row. */
public record CommissionDetail(String agentBroker, String refNo, String type,
                               String value, String valueUnit, Integer row) {
    public CommissionDetail(String agentBroker, String refNo, String type,
                            String value, String valueUnit) {
        this(agentBroker, refNo, type, value, valueUnit, null);
    }
}
