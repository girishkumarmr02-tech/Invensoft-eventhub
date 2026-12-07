@CCM_Create_basicDetails_Product @RegressionTesting
Feature: Commodity contract management

  Scenario Outline: Create commodity contract - mandatory validation, Basic Details and Product Details

    #### ── Setup and Login ─────────────────────────────────────────────

    Given CCM test data "<TestCaseId>" is loaded
    And open browser

    When enter the user name as "@login.username"
    When enter the user password as "@login.password"
    And click on the Sign in button

    Then the user should be navigated to the dashboard

    #### ── Navigation ──────────────────────────────────────────────────

    When user navigates to "Commercial" dashboard sidebar menu
    When user clicks on "Commodity Contract Management" section on the dashboard page

    When clicks on "Create" icon on the "Commodity Contract Management" dashboard

    And verifies that the "Basic Details" section is displayed
    And verifies that the "Product Details" section is displayed
    And verifies that the "Delivery Terms" section is displayed
    And verifies that the "Remarks and Instructions" section is displayed

    #### ── Mandatory Field Validation ──────────────────────────────────ci

    Then verify that "Amend No." field is "disabled" by default in the "Basic Details" section
    Then verify that "Amend Date" field is "disabled" by default in the "Basic Details" section

    And click on "Mandatory Only" radio button
    Then verify the mandatory validation indicator is displayed for fields "Contract No.,Class,Pricing,Billing Location,Shipping Location,Trader,Counterparty,Shipper,Invoice Currency,Price Currency / UOM,Tax Structure,Season,Product,Units,Packing,Qty.,UOM,Price,Target Date Range,Position Month,INCO Terms,Arbitration,Weight Terms"

    And Click on "Save" button
    Then Click on "Navigation" toggle button

    Then Verify step number "1" section "Basic Details" displays the mandatory red badge
    Then Verify step number "2" section "Product Details" displays the mandatory red badge
    Then Verify step number "3" section "Delivery Terms" displays the mandatory red badge

    And Click on "Close" and "yes" button

    #### ── Basic Details ───────────────────────────────────────────────ci

    When clicks on "Create" icon on the "Commodity Contract Management" dashboard

    When user selects "@basicDetails.class" from the "Class" dropdown in the "Basic Details" section
    When user selects "@basicDetails.pricing" from the "Pricing" dropdown in the "Basic Details" section
    When user selects "@basicDetails.billingLocation" from the "Billing Location" dropdown in the "Basic Details" section
    When user selects "@basicDetails.shippingLocation" from the "Shipping Location" dropdown in the "Basic Details" section

    When user selects "@basicDetails.counterparty" from the "Counterparty" dropdown in the "Basic Details" section
    When user selects "@basicDetails.shipper" from the "Shipper" dropdown in the "Basic Details" section

    When user enters "@basicDetails.cpRef1" in "CP Ref 1" text field in the "Basic Details" section
    When user enters "@basicDetails.cpRef2" in "CP Ref 2" text field in the "Basic Details" section

    When user selects "@basicDetails.exchangeLondonRobusta" from the "Exchange" dropdown in the "Basic Details" section
    When user selects "@basicDetails.fixationTerms" from the "Fixation Terms" dropdown in the "Basic Details" section

    Then verify that the "Price Currency / UOM" field is displayed as "@basicDetails.exchangeLondonPriceCurrencyUom"

    When user selects "@basicDetails.exchangeNewYork" from the "Exchange" dropdown in the "Basic Details" section
    Then verify that the "Price Currency / UOM" field is displayed as "@basicDetails.exchangeNewYorkPriceCurrencyUom"

    When user selects "@basicDetails.fixationBy" from the "Fixation By" dropdown in the "Basic Details" section
    When user selects "@basicDetails.invoiceCurrency" from the "Invoice Currency" dropdown in the "Basic Details" section
    When user selects "@basicDetails.season" from the "Season" dropdown in the "Basic Details" section

    When user selects "@basicDetails.paymentTerms" from the "Payment Terms" dropdown in the "Basic Details" section
    When user enters "@basicDetails.paymentTermsDescription" in "Payment Terms Description" long text area field in the "Basic Details" section
    When user selects "@basicDetails.taxStructure" from the "Tax Structure" dropdown in the "Basic Details" section
    When user selects "@basicDetails.withHoldingTaxStructure" from the "With Holding Tax Structure" dropdown in the "Basic Details" section

    Then Click on "Navigation" toggle button
    Then Verify step number "1" section "Basic Details" displays the green completed icon

    #### ── Product Details ──────────────────────────────────────────────

    Given user fills product details for test case "<TestCaseId>"
    When user fills sustainability details for test case "<TestCaseId>"
    Then Verify step number "2" section "Product Details" displays the green completed icon

    #### ── Delivery Terms ───────────────────────────────────────────────

    When the user selects Incoterms "EXW,CIP,CPT,DAF,DDP,DDU,FCA" one by one and verifies "Place" is mandatory

    When user selects "@validatedeliveryTerms.portOfLoading" from the "Port Of Loading" dropdown in the "Delivery Terms" section
    When user selects "@validatedeliveryTerms.portOfDischarge" from the "Port Of Discharge" dropdown in the "Delivery Terms" section
    Then verify the validation message "Port Of Loading And Port Of Discharge Cannot Be Same" is displayed

    When user selects "@deliveryTerms.incoTerms" from the "INCO Terms" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.place" in "Place" text field in the "Delivery Terms" section
    When user selects "@deliveryTerms.basisOfSale" from the "Basis Of Sale" dropdown in the "Delivery Terms" section
    When user selects "@modify.portOfLoading" from the "Port Of Loading" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.polDescription" in "POL Description" text field in the "Delivery Terms" section

    When user selects "@deliveryTerms.portOfDischargeupdated" from the "Port Of Discharge" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.podDescription" in "POD Description" text field in the "Delivery Terms" section
    When user selects "@deliveryTerms.finalDestination" from the "Final Destination" dropdown in the "Delivery Terms" section
    When user selects "@deliveryTerms.weightTerms" from the "Weight Terms" dropdown in the "Delivery Terms" section
    When user selects "@deliveryTerms.countryOfOrigin" from the "Country Of Origin" dropdown in the "Delivery Terms" section

    When user selects "@deliveryTerms.arbitration" from the "Arbitration" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.termsAndConditions" in "Terms And Conditions" long text area field in the "Delivery Terms" section
    Then Verify step number "3" section "Delivery Terms" displays the green completed icon

    #### ── Commission Details ──────────────────────────────────────────

    Given user fills multiple commission details for test case "<TestCaseId>"
    And verifies that the "Commission Details" section is displayed
    ##Then verify the commission details are saved for test case "<TestCaseId>"
    Then Verify step number "4" section "Commission Details" displays the green completed icon

    #### ── Documents ───────────────────────────────────────────────────

    When user click on "Add Documents " page button
    And verifies that the "Add Documents " section is displayed
    When user selects "@documents.documentSet" from the "Document Set" dropdown in the "Documents" section
    When the user selects the checkboxes listed in test data "documents.select" under "Document Set"
    When the user deselects the checkboxes listed in test data "documents.deselect" under "Document Set"

    #### ── Supplementary Terms ────────────────────────────────────────4─

    When user click on "Supplementary Terms" page button
    And verifies that the "Supplementary Terms" section is displayed
    When user enters "@supplementaryTerms.supplementaryTerms1" in "Supplementary Term 1" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms2" in "Supplementary Term 2" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms3" in "Supplementary Term 3" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms4" in "Supplementary Term 4" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms5" in "Supplementary Term 5" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms6" in "Supplementary Term 6" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms7" in "Supplementary Term 7" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms8" in "Supplementary Term 8" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms9" in "Supplementary Term 9" long text area field in the "Supplementary Terms" section
    When user enters "@supplementaryTerms.supplementaryTerms10" in "Supplementary Term 10" long text area field in the "Supplementary Terms" section

    #### ── Remarks and Instructions ──────────────────────────────────────9

    When user enters "@remarks.remarks" in "Remarks" long text area field in the "Remarks and Instructions" section
    When user enters "@remarks.instructions" in "Instructions" long text area field in the "Remarks and Instructions" section
    When user enters "@remarks.internalRemarks" in "Internal Remarks" long text area field in the "Remarks and Instructions" section

    #### ── Save and Verify Created Contract ─────────────────────────────

#
#    Then capture "CommercialCommodityPO" "Contract No."
#    Then user captures the created contract number
#
#    And verify "Contract No." is in "@contract.pendingStatus" status
#    Then verify the "@contract.pendingMenuItems" menu items is displayed for "Contract No."
#    Then search for the created "CommercialCommodityPO" by "ContractNumber"
#    When the user selects the "Purchase""checkbox" for the created Purchase Order

     ### ── End of Test Cases ─────────────────────────────

    Examples:

      | TestCaseId |
      | TC_CCM_001 |
