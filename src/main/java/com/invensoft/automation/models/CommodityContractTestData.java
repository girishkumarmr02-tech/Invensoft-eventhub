package com.invensoft.automation.models;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.invensoft.automation.exceptions.TestDataException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Scenario data for the Commodity Contract Management flat-price workflow. */
public record CommodityContractTestData(
        String testCaseId,
        String description,
        Map<String, String> login,
        Map<String, String> basicDetails,
        Map<String, String> deliveryTerms,
        Map<String, String> validatedeliveryTerms,
        Map<String, Object> documents,
        List<Map<String, String>> supplementaryTerms,
        Map<String, String> remarks,
        Map<String, String> contract,
        Map<String, String> runtime,
        Map<String, String> modify,
        Map<String, String> approval,
        Map<String, String> amendment,
        Map<String, String> remarksupdated,
        Map<String, String> secondAmendment,
        Map<String, String> contractAmendment,
        Map<String, String> copyByContract,
        List<Map<String, Object>> commissionTypeSwitch,
        List<Map<String, Object>> commissionTypeSwitchValidation,
        List<ProductDetail> productDetails,
        List<CommissionDetail> commissionDetails,
        Map<String, String> commissionDetailsValidation) implements TestData {

    @Override
    public List<String> validate() {
        List<String> problems = new ArrayList<>();
        if (blank(description)) problems.add("description is missing or blank");
        require(basicDetails, problems,
                "class", "pricing", "billingLocation", "shippingLocation", "season",
                "counterparty", "shipper", "exchangeLondonRobusta", "exchangeLondonPriceCurrencyUom",
                "exchangeNewYork", "exchangeNewYorkPriceCurrencyUom", "invoiceCurrency", "taxStructure");
        if (productDetails == null || productDetails.isEmpty()) problems.add("at least one productDetails row is required");
        if (blank(contract == null ? null : contract.get("createdMessage"))) problems.add("contract.createdMessage is required");
        return problems;
    }

    public List<String> documentNames(String key) {
        if (key == null || key.isBlank()) throw new TestDataException("Document test-data key is missing");
        String normalizedKey = key.trim();
        int dot = normalizedKey.lastIndexOf('.');
        if (dot >= 0) normalizedKey = normalizedKey.substring(dot + 1);

        Object value = documents == null ? null : documents.get(normalizedKey);
        if (value == null) throw new TestDataException("Missing documents." + normalizedKey + " test-data list");
        if (value instanceof List<?> items) return items.stream().map(String::valueOf).toList();
        throw new TestDataException("documents." + normalizedKey + " must be a JSON array");
    }

    public TestDataModule module(String name) {
        Map<String, String> values = switch (name) {
            case "login" -> login;
            case "basicDetails", "basicdetails" -> basicDetails;
            case "deliveryTerms" -> deliveryTerms;
            case "validatedeliveryTerms" -> validatedeliveryTerms;
            case "remarks" -> remarks;
            case "contract" -> contract;
            case "runtime" -> runtime;
            case "modify" -> modify;
            case "commissionTypeSwitch" -> commissionTypeSwitchValues();
            case "commissionDetailsValidation" -> commissionDetailsValidation;
            case "supplementaryTerms" -> supplementaryTermsValues();
            case "productDetails" -> firstProductValues();
            case "commissionDetails" -> firstCommissionValues();
            case "approval" -> approval;
            case "amendment" -> amendment;
            case "secondAmendment" -> secondAmendment;
            case "contractAmendment" -> contractAmendment;
            case "copyByContract" -> copyByContract;
            case "remarksupdated" -> remarksupdated;
            case "amendmentProductDetails" -> firstProductValues();
            case "documents" -> documents == null || documents.get("documentSet") == null
                    ? Map.of() : Map.of("documentSet", String.valueOf(documents.get("documentSet")));
            default -> throw new TestDataException("Unknown CCM data section: " + name);
        };
        return new TestDataModule(testCaseId, values == null ? Map.of() : values);
    }

    private Map<String, String> firstProductValues() {
        if (productDetails == null || productDetails.isEmpty()) return Map.of();
        ProductDetail product = productDetails.get(0);
        Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("product", product.product());
        values.put("units", product.units());
        values.put("packing", product.packing());
        values.put("qty", product.qty());
        values.put("uom", product.uom());
        values.put("noOfLots", product.noOfLots());
        values.put("differential", product.differential());
        values.put("price", product.price());
        values.put("targetType", product.targetType());
        values.put("targetDateRange", product.targetDateRange());
        values.put("tradeMonth", product.tradeMonth());
        values.put("positionMonth", product.positionMonth());
        values.put("quality", product.quality());
        values.put("certificationPremium", product.certificationPremium());
        values.put("sustainability", product.sustainability() == null ? "" : "configured");
        return values;
    }

    private Map<String, String> firstCommissionValues() {
        if (commissionDetails == null || commissionDetails.isEmpty()) return Map.of();
        CommissionDetail commission = commissionDetails.get(0);
        Map<String, String> values = new java.util.LinkedHashMap<>();
        values.put("agentBroker", commission.agentBroker());
        values.put("refNo", commission.refNo());
        values.put("type", commission.type());
        values.put("value", commission.value());
        values.put("valueUnit", commission.valueUnit());
        return values;
    }

    private Map<String, String> commissionTypeSwitchValues() {
        if (commissionTypeSwitch == null || commissionTypeSwitch.isEmpty()) return Map.of();
        Map<String, String> values = new java.util.LinkedHashMap<>();
        Map<String, Object> first = commissionTypeSwitch.get(0);
        first.forEach((key, value) -> {
            if (value instanceof Map<?, ?> nested) {
                nested.forEach((nestedKey, nestedValue) ->
                        values.put(key + "." + nestedKey, String.valueOf(nestedValue)));
            } else {
                values.put(key, String.valueOf(value));
            }
        });
        return values;
    }

    private Map<String, String> supplementaryTermsValues() {
        if (supplementaryTerms == null || supplementaryTerms.isEmpty()) return Map.of();
        Map<String, String> values = new java.util.LinkedHashMap<>();
        Map<String, String> first = supplementaryTerms.get(0);
        first.forEach((key, value) -> {
            values.put(key, value);
            if (key.startsWith("supplementaryTerm") && !key.startsWith("supplementaryTerms")) {
                values.put("supplementaryTerms" + key.substring("supplementaryTerm".length()), value);
            }
        });
        return values;
    }

    private static void require(Map<String, String> values, List<String> problems, String... keys) {
        for (String key : keys) {
            if (values == null || blank(values.get(key))) {
                problems.add("basicDetails." + key + " is missing or blank");
            }
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank(); 
    }

    public List<CommissionDetail> effectiveCommissionDetails() {
        if (commissionDetails != null && !commissionDetails.isEmpty()) return commissionDetails;
        if (commissionTypeSwitch == null || commissionTypeSwitch.isEmpty()) return List.of();

        List<CommissionDetail> rows = new ArrayList<>();
        for (int row = 0; row < commissionTypeSwitch.size(); row++) {
            Map<String, Object> item = commissionTypeSwitch.get(row);
            String agent = value(item, "commissionAgentBroker");
            String refNo = value(item, "refNo");

            Map<?, ?> flatAmount = nested(item, "flatAmount");
            if (!flatAmount.isEmpty()) {
                rows.add(new CommissionDetail(agent, refNo, "Flat Amount",
                        value(flatAmount, "value"), value(flatAmount, "currency"), row));
            }

            Map<?, ?> percentage = nested(item, "percentage");
            if (!percentage.isEmpty()) {
                rows.add(new CommissionDetail(agent, refNo, "Percentage",
                        value(percentage, "value"), null, row));
            }

            Map<?, ?> amountValue = nested(item, "value");
            if (!amountValue.isEmpty()) {
                rows.add(new CommissionDetail(agent, refNo, "Value",
                        value(amountValue, "value"), value(amountValue, "valueUnit"), row));
            }
        }
        return rows;
    }

    private static Map<?, ?> nested(Map<String, Object> item, String key) {
        Object value = item.get(key);
        return value instanceof Map<?, ?> map ? map : Map.of();
    }

    private static String value(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

}
