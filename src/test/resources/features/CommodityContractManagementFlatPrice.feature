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

    #### ── Mandatory Field Validation ──────────────────────────────────cicd

    Then verify that "Amend No." field is "disabled" by default in the "Basic Details" section
    Then verify that "Amend Date" field is "disabled" by default in the "Basic Details" section

    And click on "Mandatory Only" radio button
    Then verify the mandatory validation indicator is displayed for fields "Contract No.,Class,Pricing,Billing Location,Shipping Location,Trader,Counterparty,Shipper,Invoice Currency,Price Currency / UOM,Tax Structure,Season,Product,Units,Packing,Qty.,UOM,Price,Target Date Range,Position Month,INCO Terms,Arbitration,Weight Terms"

    And Click on "Save" button
    Then Click on "Navigation" toggle button

    Then Verify step number "1" section "Basic Details" displays the mandatory red badge
    Then Verify step number "2" section "Product Details" displays the mandatory red badge
    Then Verify step number "3" section "Delivery Terms" displays the mandatory red badge

    And Click on "Close" and "Yes" button

    #### ── Basic Details ───────────────────────────────────────────────cicd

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

    #### ── Product Details ──────────────────────────────────────────────cicd

    Given user fills product details for test case "<TestCaseId>"
    When user fills sustainability details for test case "<TestCaseId>"
    Then Verify step number "2" section "Product Details" displays the green completed icon

    #### ── Delivery Terms ───────────────────────────────────────────────cicd

    When the user selects Incoterms "EXW,CIP,CPT,DAF,DDP,DDU,FCA" one by one and verifies "Place" is mandatory

    When user selects "@validatedeliveryTerms.portOfLoading" from the "Port Of Loading" dropdown in the "Delivery Terms" section
    When user selects "@validatedeliveryTerms.portOfDischarge" from the "Port Of Discharge" dropdown in the "Delivery Terms" section
    Then verify the validation message "Port Of Loading And Port Of Discharge Cannot Be Same" is displayed

    When user selects "@deliveryTerms.incoTerms" from the "INCO Terms" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.place" in "Place" text field in the "Delivery Terms" section
    When user selects "@deliveryTerms.basisOfSale" from the "Basis Of Sale" dropdown in the "Delivery Terms" section
    When user selects "@modify.portOfLoading" from the "Port Of Loading" dropdown in the "Delivery Terms" section
    When user enters "@deliveryTerms.polDescription" in "POL Description" text field in the "Delivery Terms" section

    When user selects "@deliveryTerms.portOfDischarge" from the "Port Of Discharge" dropdown in the "Delivery Terms" section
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
    And Click on "Save" button

    Then Verify the message "@contract.createdMessage" is displayed
    Then user captures the "@contract.createdContractNumber" for test case "<TestCaseId>"

    Then search for the created "CommercialCommodityPO" by "ContractNumber"

    And verify "Contract No." is in "@contract.pendingStatus" status
    Then verify the "@contract.pendingMenuItems" menu items is displayed for "Contract No."

    When the user selects the "Purchase""checkbox" for the created Purchase Order
    ## ═════════════════════════════════════════════════════════════════════════cicd
    ## 🔄  MODIFY FLOW
    ## ═════════════════════════════════════════════════════════════════════════
#    And select the "@modify.menuItem" menu item for the "Contract No."
#
#    When user selects "@modify.billingLocation" from the "Billing Location" modified dropdown in the "General" section
#    When user selects "@modify.shippingLocation" from the "Shipping Location" modified dropdown in the "General" section
#    When user selects "@modify.season" from the "Season" modified dropdown in the "General" section
#
#    When user selects "@modify.counterparty" from the "Counterparty" modified dropdown in the "General" section
#    When user selects "@modify.shipper" from the "Shipper" modified dropdown in the "General" section
#    When user selects "@amendment.fixationBy" from the "Fixation By" literal dropdown in the "General" section
#
#    When user selects "@modify.invoiceCurrency" from the "Invoice Currency" modified dropdown in the "General" section
#
#    When user selects "@modify.incoTerms" from the "INCO Terms" modified dropdown in the "Delivery Terms" section
#    When user selects "@modify.portOfLoading" from the "Port Of Loading" modified dropdown in the "Delivery Terms" section
#    When user selects "@modify.portOfDischarge" from the "Port Of Discharge" modified dropdown in the "Delivery Terms" section
#
#    When user enters "@modify.termsAndConditions" in "Terms And Conditions" long text area field in the "Delivery Terms" section
#    When user enters "@modify.polDescription" in "POL Description" text field in the "Delivery Terms" section
#
#    When user selects "@modify.weightTerms" from the "Weight Terms" modified dropdown in the "Delivery Terms" section
#    When user selects "@modify.arbitration" from the "Abritration" modified dropdown in the "Delivery Terms" section
#
#    When user enters "@modify.remarks" in "Remarks" long text area field in the "Remarks and Instructions" section
#    When user enters "@modify.instructions" in "Instructions" long text area field in the "Remarks and Instructions" section
#    When user enters "@modify.internalRemarks" in "Internal Remarks" long text area field in the "Remarks and Instructions" section
#
#    And click on "Update" button
#    And verify the message "@modify.modifiedMessage" is displayed
    ## ═════════════════════════════════════════════════════════════════════════
#    ## ✅  APPROVAL FLOW
#    ## ═════════════════════════════════════════════════════════════════════════
#    Then verify "@approval.approveButton""@approval.approveIcon" prime icons is displayed on the Commercial Commodity Contract Management dashboard
#    When the user clicks the "@approval.approveButton" button on the Commercial Commodity Contract Management page
#
#    Then verify "@approval.confirmationMessage" message is displayed with "@approval.yesButton" and "@approval.noButton" buttons
#    Then click on "@approval.yesButton" button
#
##    And verify the message "@approval.approvedMessage" is displayed
#    Then capture "ApprovedCommercialCommodityPO" "Contract No."
#
##    Then verify the "@approval.approvedMenuItems" menu items is displayed for "Contract No."
#    And verify "Contract No." is in "@approval.approvedStatus" status
#
#    ## ═════════════════════════════════════════════════════════════════════════
#    ## 🔄  AMENDMENT FLOW
#    ## ═════════════════════════════════════════════════════════════════════════
#    And select the "@amendment.menuItem" menu item for the "Contract No."
#
#    Then verify that the "Class" field in "General" section with value "@amendment.class" is "disabled" and displays "@amendment.class"
#    Then verify that the "Pricing" field in "General" section with value "@amendment.pricing" is "disabled" and displays "@amendment.pricing"
#    Then verify that the "Amend No." field is "@amendment.fieldState".
#
#    ## ── Amendment › General ──────────────────────────────────────────────────
#    When user selects "@amendment.billingLocation" from the "Billing Location" modified dropdown in the "General" section
#    When user selects "@amendment.shippingLocation" from the "Shipping Location" modified dropdown in the "General" section
#
#    Then verify that the "Trader" field is automatically populated based on the logged-in "@login.loggedInUser"
#    When user selects "@amendment.season" from the "Season" dropdown in the "General" section
#    When the user selects "General" "Amend Date" as "today"
#
#    When user selects "@amendment.counterparty" from the "Counterparty" modified dropdown in the "General" section
#    When user selects "@amendment.shipper" from the "Shipper" modified dropdown in the "General" section
#    When user enters "@amendment.cpRef1" in "CP Ref 1" text field in the "General" section
#    When user enters "@amendment.cpRef2" in "CP Ref 2" text field in the "General" section
#
#    When user selects "@amendment.exchange" from the "Exchange" modified dropdown in the "General" section
#    Then verify that the "amendment Currency / UOM" field is displayed as "@general.exchangePriceCurrencyUom"
#
#    When user selects "@amendment.changedExchange" from the "@general.exchange" modified dropdown in the "General" section
#    Then verify that the "amendment Currency / UOM" field is displayed as "@general.changedExchangePriceCurrencyUom"
#
#    When user selects "@amendment.fixationBy" from the "Fixation By" literal dropdown in the "General" section
#    When user selects "@amendment.fixationTerms" from the "Fixation Terms" modified dropdown in the "General" section
#
#    When user selects "@amendment.invoiceCurrency" from the "Invoice Currency" modified dropdown in the "General" section
#    When user selects "@amendment.paymentTerms" from the "Payment Terms" modified dropdown in the "General" section
#    When user enters "@amendment.paymentTermsDescription" in "Payment Terms Description" long text area field in the "General" section
#    When user selects "@amendment.taxStructure" from the "Tax Structure" modified dropdown in the "General" section
#    When user selects "@amendment.withHoldingTaxStructure" from the "With Holding Tax Structure" modified dropdown in the "General" section
#
#    ## ── Amendment › Product & Commission Details ─────────────────────────────
#    Given user fills multiple product details for test case "<TestCaseId>"
#    Given user fills multiple commission details for test case "<TestCaseId>"
#
#    ## ── Amendment › Delivery Terms ───────────────────────────────────────────
#    When user selects "@amendment.incoTerms" from the "INCO Terms" stale dropdown in the "Delivery Terms" section
#    When user enters "@amendment.place" in "Place" text field in the "Delivery Terms" section
#    When user selects "@amendment.basisOfSale" from the "Basis Of Sale" modified dropdown in the "Delivery Terms" section
#    When user selects "@amendment.portOfLoading" from the "Port Of Loading" modified dropdown in the "Delivery Terms" section
#    When user enters "@amendment.polDescription" in "POL Description" text field in the "Delivery Terms" section
#
#    When user selects "@amendment.portOfDischarge" from the "Port Of Discharge" modified dropdown in the "Delivery Terms" section
#    When user enters "@amendment.podDescription" in "POD Description" text field in the "Delivery Terms" section
#    When user selects "@amendment.finalDestination" from the "Final Destination" modified dropdown in the "Delivery Terms" section
#    When user selects "@amendment.weightTerms" from the "Weight Terms" modified dropdown in the "Delivery Terms" section
#    When user selects "@amendment.countryOfOrigin" from the "Country Of Origin" modified dropdown in the "Delivery Terms" section
#
#    When user selects "@amendment.arbitration" from the "Abritration" modified dropdown in the "Delivery Terms" section
#    When user enters "@amendment.termsAndConditions" in "Terms And Conditions" long text area field in the "Delivery Terms" section
#
#    ## ── Amendment › Documents ────────────────────────────────────────────────
#    When user selects "@amendment.documentSet" from the "Document Set" modified dropdown in the "Documents" section
#    When the user selects the checkboxes listed in test data "amendment.select" under "Document Set"
#
#    When the user deselects the checkboxes listed in test data "amendment.deselect" under "Document Set"
#
#    ## ── Amendment › Remarks & Instructions ───────────────────────────────────
#    When user enters "@amendment.remarks" in "Remarks" long text area field in the "Remarks and Instructions" section
#    When user enters "@amendment.instructions" in "Instructions" long text area field in the "Remarks and Instructions" section
#    When user enters "@amendment.internalRemarks" in "Internal Remarks" long text area field in the "Remarks and Instructions" section
#
#    ## ── Amendment › Submit & Verify ──────────────────────────────────────────
#    And click on "Amend" button
#    Then capture "CommercialCommodityAmendmentPO" "Contract No."
#
#    Then verify the message "@contractAmendment.amendedMessage" is displayed
#
#    And verify "Contract No." is in "@contractAmendment.pendingStatus" status
#    Then verify the "@contractAmendment.pendingMenuItems" menu items is displayed for "Contract No."
#    Then search for the created "CommercialCommodityPO" by "ContractNumber"
#
#    When the user selects the "Purchase""checkbox" for the created Purchase Order
#    Then apply a static wait for the web element for testing purposes only.
#
#    ## ── Amendment › Approval ─────────────────────────────────────────────────
#    Then verify "@approval.approveButton""@approval.approveIcon" prime icons is displayed on the Commercial Commodity Contract Management dashboard
#    When the user clicks the "@approval.approveButton" button on the Commercial Commodity Contract Management page
#
#    Then verify "@approval.confirmationMessage" message is displayed with "@approval.yesButton" and "@approval.noButton" buttons
#    Then click on "@approval.yesButton" button
#
#    And verify the message "@approval.approvedMessage" is displayed
#    Then capture "ApprovedCommercialCommodityAmmendmentPO" "Contract No."
#
#    Then verify the "@approval.approvedMenuItems" menu items is displayed for "Contract No."
#    And verify "Contract No." is in "@approval.approvedStatus" status
#
#    ## ═════════════════════════════════════════════════════════════════════════
#    ## 🔄  SECOND AMENDMENT FLOW
#    ## ═════════════════════════════════════════════════════════════════════════
#    And select the "@amendment.menuItem" menu item for the "Contract No."
#
#    Then verify that the "Class" field in "General" section with value "@amendment.class" is "disabled" and displays "@amendment.class"
#    Then verify that the "Pricing" field in "General" section with value "@amendment.pricing" is "disabled" and displays "@amendment.pricing"
#    Then verify that the "Amend No." field is "@amendment.fieldState".
#
#    When the user selects "General" "Amend Date" as "today"
#
#    When user selects "@secondAmendment.billingLocation" from the "Billing Location" modified dropdown in the "General" section
#    When user enters "@secondAmendment.remarks" in "Remarks" long text area field in the "Remarks and Instructions" section
#    When user enters "@secondAmendment.instructions" in "Instructions" long text area field in the "Remarks and Instructions" section
#    When user enters "@secondAmendment.internalRemarks" in "Internal Remarks" long text area field in the "Remarks and Instructions" section
#
#    And click on "Amend" button
#    Then capture "CommercialCommoditySecondAmendmentPO" "Contract No."
#
#    ## ═════════════════════════════════════════════════════════════════════════
#    ## ❌  CANCEL AMENDMENT FLOW
#    ## ═════════════════════════════════════════════════════════════════════════
#    And select the "@contractAmendment.amendmentcancelMenuItem" menu item for the "Contract No."
#
#    Then verify "@contractAmendment.cancelconfirmationMessage" message is displayed with "@contractAmendment.yesButton" and "@contractAmendment.noButton" buttons
#    Then click on "@contractAmendment.yesButton" button
#
#    Then verify "@contractAmendment.reasonconfirmationMessage" message is displayed with "@contractAmendment.confirmButton" and "" buttons
#
#    When user enters "@contractAmendment.reasonForCancel" in "Cancel" long text area pop up
#    Then click on "@contractAmendment.confirmButton" button
#    And verify the message "@contractAmendment.canceledMessage" is displayed
#
#    Then verify the "@contractAmendment.cancelledMenuItems" menu items is displayed for "Contract No."
#    And verify "Contract No." is in "@contractAmendment.approvedStatus" status
#
#    ## ═════════════════════════════════════════════════════════════════════════
#    ## 📋  COPY BY CONTRACT FLOW
#    ## ═════════════════════════════════════════════════════════════════════════
#    And select the "@copyByContract.menuItem" menu item for the "Contract No."
#
#    When user selects "@copyByContract.billingLocation" from the "Billing Location" modified dropdown in the "General" section
#    When user selects "@copyByContract.shippingLocation" from the "Shipping Location" modified dropdown in the "General" section
#    When user selects "@copyByContract.season" from the "Season" modified dropdown in the "General" section
#    When user selects "@copyByContract.class" from the "Class" modified dropdown in the "General" section
#
#    When user selects "@copyByContract.counterparty" from the "Counterparty" modified dropdown in the "General" section
#    When user selects "@copyByContract.shipper" from the "Shipper" modified dropdown in the "General" section
#    When user selects "@copyByContract.fixationBy" from the "Fixation By" literal dropdown in the "General" section
#
#    When user selects "@copyByContract.invoiceCurrency" from the "Invoice Currency" modified dropdown in the "General" section
#
#    Given user fills multiple product details for test case "<TestCaseId>"
#    Given user fills multiple commission details for test case "<TestCaseId>"
#
#    When user selects "@copyByContract.incoTerms" from the "INCO Terms" modified dropdown in the "Delivery Terms" section
#    When user selects "@copyByContract.portOfLoading" from the "Port Of Loading" modified dropdown in the "Delivery Terms" section
#    When user selects "@copyByContract.portOfDischarge" from the "Port Of Discharge" modified dropdown in the "Delivery Terms" section
#
#    When user enters "@copyByContract.termsAndConditions" in "Terms And Conditions" long text area field in the "Delivery Terms" section
#    When user enters "@copyByContract.polDescription" in "POL Description" text field in the "Delivery Terms" section
#
#    When user selects "@copyByContract.weightTerms" from the "Weight Terms" modified dropdown in the "Delivery Terms" section
#    When user selects "@copyByContract.arbitration" from the "Abritration" modified dropdown in the "Delivery Terms" section
#
#    When user enters "@copyByContract.remarks" in "Remarks" long text area field in the "Remarks and Instructions" section
#    When user enters "@copyByContract.instructions" in "Instructions" long text area field in the "Remarks and Instructions" section
#    When user enters "@copyByContract.internalRemarks" in "Internal Remarks" long text area field in the "Remarks and Instructions" section
#
#    And click on "Save" button
#    Then verify the message "@copyByContract.contractcreatedMessage" is displayed
#    Then capture "CommercialCommoditycopyByContractPO" "Contract No."
#    And Logout
#

    ## ═════════════════════════════════════════════════════════════════════════
    ##   TEST DATA  (one row per test case id in contractTestData.json)
    ## ═════════════════════════════════════════════════════════════════════════

     ### ── End of Test Cases ─────────────────────────────

    Examples:

      | TestCaseId |
      | TC_CCM_001 |
