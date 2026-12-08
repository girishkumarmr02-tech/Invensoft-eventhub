package com.invensoft.automation.stepdefinitions;

import com.invensoft.automation.models.*;
import com.invensoft.automation.config.ConfigReader;
import com.invensoft.automation.context.ScenarioContext;
import com.invensoft.automation.data.TestDataRepository;
import com.invensoft.automation.driver.PlaywrightManager;
import com.invensoft.automation.pages.CommodityContractManagement;
import com.invensoft.automation.utils.DataPath;
import com.invensoft.automation.utils.JsonDataWriter;
import com.invensoft.automation.utils.PlaywrightCommonWebElements;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;
import com.invensoft.automation.models.CommissionDetail;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

import static com.invensoft.automation.utils.PlaywrightCommonWebElements.exactPattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Cucumber glue for every step in CommodityContractManagementFlatPrice.feature. */
public class CommodityContractManagementSteps {

    private String createdContractNumber;
    private static final String MODULE = "commodityContractManagementFlatPrice";
    private static final Path TEST_DATA_FILE = Paths.get(
            "src", "test", "resources", "testdata",
            "commodity-contract-management-flat-price",
            "commodityContractManagementFlatPriceData.json");

    private final ScenarioContext context;
    private CommodityContractManagement page;
    private PlaywrightCommonWebElements pcw;


    @Then("search for the created {string} by {string}")
    public void searchCreated(String entity, String searchBy) {
        if (!"ContractNumber".equalsIgnoreCase(searchBy.trim())) {
            throw new IllegalArgumentException("Unsupported search field '" + searchBy
                    + "'. Use ContractNumber.");
        }

        String value = context.resolve("@contract.createdContractNumber");
        if (value == null || value.isBlank() || value.equalsIgnoreCase("ContractNumber")) {
            throw new IllegalStateException("No captured contract number is available in context");
        }

        pcw().searchContract(value);
    }

    @When("the user selects the {string}{string} for the created Purchase Order")
    public void theUserSelectsTheForTheCreatedPurchaseOrder(String label, String control) {
        Assert.assertEquals(label, "Purchase");
        Assert.assertEquals(control, "checkbox");
        pcw().selectPurchaseOrder(createdContractNumber);              // control = "checkbox" (kept for readabilit
    }

    private static final class CaptureGuard {
        private static boolean isAllowed(String section) {
            String allowed = ConfigReader.instance().get("capture.allowedSections", "");
            return Arrays.stream(allowed.split(","))
                    .map(String::trim)
                    .filter(value -> !value.isBlank())
                    .anyMatch(section::equals);
        }

        private static void requireAllowed(String section) {
            if (!isAllowed(section)) {
                throw new IllegalArgumentException("Section '" + section
                        + "' is not in capture.allowedSections");
            }
        }
    }


    public CommodityContractManagementSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("CCM test data {string} is loaded")
    public void loadTestData(String testCaseId) {
        CommodityContractTestData testData = TestDataRepository
                .forModule(MODULE, CommodityContractTestData.class)
                .get(testCaseId);
        context.put(MODULE, testData);

        for (String section : List.of("basicDetails", "productDetails", "commissionDetails",
                "commissionTypeSwitch", "supplementaryTerms", "deliveryTerms", "validatedeliveryTerms", "documents", "remarks", "contract", "runtime", "modify",
                "commissionDetailsValidation","approval","modify","amendment","secondAmendment","productDetails","commissionDetails","commissionDetailsValidation","contractAmendment","copyByContract")) {
            context.put(section, testData.module(section));
        }

        Map<String, String> loginValues = new LinkedHashMap<>(testData.login() == null
                ? Map.of() : testData.login());
        ConfigReader config = ConfigReader.instance();
        loginValues.put("username", config.getRequired("username"));
        loginValues.put("password", config.getRequired("password"));
        context.put("login", new TestDataModule(testCaseId, loginValues));
        context.log("Test case ID: " + testData.testCaseId() + " - " + testData.description());
    }

    private CommodityContractManagement ccm() {
        if (page == null) page = new CommodityContractManagement(PlaywrightManager.page());
        return page;
    }

    private PlaywrightCommonWebElements pcw() {
        if (pcw == null) pcw = new PlaywrightCommonWebElements(PlaywrightManager.page());
        return pcw;
    }

    private CommodityContractTestData data(String id) {
        CommodityContractTestData data = context.get(MODULE, CommodityContractTestData.class);
        Assert.assertEquals(data.testCaseId(), id, "Loaded CCM data must match the scenario example");
        return data;
    }

    @When("user navigates to {string} dashboard sidebar menu")
    public void navigateSidebar(String menu) {
        Assert.assertEquals(menu, "Commercial");
        ccm().openCommercial();
    }

    @When("user clicks on {string} section on the dashboard page")
    public void openModule(String module) {
        Assert.assertEquals(module, "Commodity Contract Management");
        ccm().openModule();
    }

    @When("clicks on {string} {string} icon on the Commodity Contract Management dashboard")
    public void createContract(String caption, String icon) {
        Assert.assertEquals(caption, "Create");
        Assert.assertEquals(icon, "create-new");
        ccm().openCreateForm();
    }

    @When("clicks on {string} icon on the {string} dashboard")
    public void clicksOnIconOnTheDashboard(String caption, String dashboard) {
        ccm().openCreateForm();
    }

    @And("verifies that the {string} section is displayed")
    public void verifiesThatTheSectionIsDisplayed(String name) {
        ccm().sectionVisible(name);
    }

    @Then("verify the mandatory validation indicator is displayed for fields {string}")
    public void verifyTheMandatoryValidationIndicatorIsDisplayedForFields(String fields) {
        ccm().verifyRequiredMarkers(Arrays.stream(fields.split(",")).map(String::trim).distinct().toList());
    }

    @And("click on {string} radio button")
    public void clickOnRadioButton(String radio) {
//        Assert.assertEquals(radio, "Mandatory Only");
        ccm().clickMandatoryOnlyRadio();
    }

    @Then("Verify step number {string} section {string} displays the mandatory red badge")
    public void verifyStepNumberSectionDisplaysTheMandatoryRedBadge(String stepNumber, String sectionLabel) {
        pcw().verifyMandatoryBadge(stepNumber, sectionLabel);
    }

    @And("Click on {string} button")
    public void clickOnButton(String buttonName) {
        pcw().clickOnButton(buttonName);
    }

    @Then("Click on {string} toggle button")
    public void clickOnToggleButton(String arg0) {
        pcw().clickOnNavigationToggle();
    }

    @When("user selects {string} from the {string} dropdown in the {string} section")
    public void userSelectsFromTheDropdownInTheSection(String testDataKey, String dropdownName, String sectionName) {
        String optionValue = context.resolve(testDataKey);
        pcw().selectDropdownValue(sectionName, dropdownName, optionValue);
    }

    @When("User selects {string} from the {string} small dropdown in the {string} section")
    public void userSelectsFromSmallDropdown(String testDataKey, String field, String section) {
        String resolvedOption = context.resolve(testDataKey);   // your existing @basicDetails.exchange -> "LONDON - ROBUSTA" resolver
        pcw().selectSmallDropdown(section, field, resolvedOption);

    }

    @When("user enters {string} in {string} text field in the {string} section")
    public void userEntersInTextFieldInTheSection(String testDataKey, String fieldName, String sectionName) {
        String value = context.resolve(testDataKey);
        pcw().enterTextInSectionField(sectionName, fieldName, value);
    }
    @And("Click on {string} and {string} button")
    public void clickOnAndButton(String buttonName, String yesButtonName) {
        Page page = PlaywrightManager.page();

        Locator button;
        if (buttonName.equalsIgnoreCase("Close")) {
            Locator dialog = page.locator(".p-dialog:visible").last();
            button = dialog.getByRole(AriaRole.BUTTON,
                    new Locator.GetByRoleOptions().setName("Close").setExact(true));

            if (button.count() == 0) {
                button = dialog.locator("button").filter(
                        new Locator.FilterOptions().setHasText(exactPattern("Close")));
            }

            if (button.count() == 0) {
                button = page.getByRole(AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Close").setExact(true));
            }
        } else {
            button = page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName(buttonName).setExact(true));
        }

        Locator visibleButton = button.filter(new Locator.FilterOptions().setVisible(true)).last();
        visibleButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleButton.click();

// Confirm dialog: PrimeNG p-confirmdialog renders inside .xbs-confirm-mask
        Locator confirmMask = page.locator(".xbs-confirm-mask").last();
        confirmMask.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));

// Match by button role + exact accessible name, no regex needed
        Locator yes = confirmMask.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(yesButtonName).setExact(true));

        yes.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(10000));
        yes.click();

        confirmMask.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(15000));
    }

    private String stateSummary(Page page) {
        return "Dialogs=" + page.locator(".p-dialog:visible").allInnerTexts()
                + " | Toasts=" + page.locator(".p-toast-message:visible").allInnerTexts()
                + " | Buttons=" + page.getByRole(AriaRole.BUTTON).filter(new Locator.FilterOptions().setVisible(true)).allInnerTexts()
                + " | URL=" + page.url();
    }

    private void dumpState(Page page, String tag) {
        page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("target/" + tag + ".png")).setFullPage(true));
    }

    @When("user selects {string} from the {string} small dropdown in the {string} section")
    public void userSelectsFromTheSmallDropdownInTheSection(String testDataKey, String field, String section) {
        String resolvedOption = context.resolve(testDataKey);
        pcw().selectSmallDropdown(section, field, resolvedOption);
    }

    @Then("verify that the {string} field is displayed as {string}")
    public void verifyThatTheFieldIsDisplayedAs(String field, String expected) {
        pcw().verifyDropdownDisplays("Basic Details", field, context.resolve(expected));

    }

    @When("user enters {string} in {string} long text area field in the {string} section")
    public void userEntersInLongTextAreaFieldInTheSection(String testDataKey, String field, String section) {
        pcw().enterTextInLongTextArea(section, field, context.resolve(testDataKey));

    }

    @Given("user fills product details for test case {string}")
    public void userFillsProductDetailsForTestCase(String testCaseId) {
        List<ProductDetail> products = data(testCaseId).productDetails();
        for (int i = 0; i < products.size(); i++) {
            if (i > 0) {
                ccm().addProduct();
            }
            ccm().fillProduct(products.get(i), i);
        }
    }

    @When("user fills sustainability details for test case {string}")
    public void userFillsSustainabilityDetails(String testCaseId) {
        List<ProductDetail> products = data(testCaseId).productDetails();
        for (int i = 0; i < products.size(); i++) {
            SustainabilityDetail sustainability = products.get(i).sustainability();
            if (sustainability != null) {
                ccm().fillSustainabilityDetails(i, sustainability);
            }
        }
    }

    @Then("verify the sustainability details are saved for test case {string}")
    public void verifySustainabilitySaved(String testCaseId) {
        List<ProductDetail> products = data(testCaseId).productDetails();
        for (int i = 0; i < products.size(); i++) {
            SustainabilityDetail sustainability = products.get(i).sustainability();
            if (sustainability == null) continue;
            ccm().verifySustainabilityChip(i,
                    sustainability.certification() + " · " + format2(sustainability.certificationPremium()));
            ccm().verifySustainabilityChip(i,
                    sustainability.regulation() + " · " + format2(sustainability.regulationPremium()));
            ccm().verifySustainabilityChip(i,
                    sustainability.valueAddition() + " · " + format2(sustainability.valueAdditionPremium()));
        }
    }

    private String format2(String value) {
        if (value == null || value.isBlank()) return "0.00";
        return new java.math.BigDecimal(value)
                .setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }

    @Then("Verify step number {string} section {string} displays the green completed icon")
    public void verifyStepNumberSectionDisplaysTheGreenCompletedIcon(String arg0, String arg1) {
        pcw().verifySectionStepOk(arg0, arg1);
    }

    @Given("user fills multiple commission details for test case {string}")
    public void userFillsMultipleCommissionDetailsForTestCase(String testCaseId) {
        List<CommissionDetail> commissions = data(testCaseId).effectiveCommissionDetails();
        ccm().fillCommissionDetails(commissions);
    }

    @Then("verify the commission details are saved for test case {string}")
    public void verifyTheCommissionDetailsAreSavedForTestCase(String testCaseId) {
        List<CommissionDetail> commissions = data(testCaseId).effectiveCommissionDetails();
        for (CommissionDetail commission : commissions) {
            ccm().verifyCommissionDetail(commission.row() != null ? commission.row() : 0, commission);
        }
    }

    @When("user click on {string} page button")
    public void userClickOnPageButton(String buttonName) {
        pcw().clickOnPageButton(buttonName);
    }

    @When("the user selects the checkboxes listed in test data {string} under {string}")
    public void theUserSelectsTheCheckboxesListedInTestDataUnder(String testDataPath, String groupName) {
        pcw().clickDocumentsButton("Select All");
        pcw().clickDocumentsButton("Clear");

        CommodityContractTestData testData = context.get(MODULE, CommodityContractTestData.class);
        for (String name : testData.documentNames(testDataPath)) {
            pcw().selectDocument(name);
        }
    }

    @When("the user deselects the checkboxes listed in test data {string} under {string}")
    public void theUserDeselectsTheCheckboxesListedInTestDataUnder(String testDataPath, String groupName) {
        CommodityContractTestData testData = context.get(MODULE, CommodityContractTestData.class);
        for (String name : testData.documentNames(testDataPath)) {
            pcw().deselectDocument(name);
        }
    }

    @When("the user selects Incoterms {string} one by one and verifies {string} is mandatory")
    public void theUserSelectsIncotermsOneByOneAndVerifiesIsMandatory(String incoterms, String field) {
        for (String term : incoterms.split(",")) {
            pcw().selectDropdownValue("Delivery Terms", "INCO Terms", term.trim());
            ccm().verifyRequiredMarkers(List.of(field));
        }

    }

    @Then("verify the validation message {string} is displayed")
    public void verifyTheValidationMessageIsDisplayed(String message) {
        pcw().verifyText(context.resolve(message));
    }


    @Then("verify that {string} field is {string} by default in the {string} section")
    public void verifyThatFieldIsByDefaultInTheSection(String fieldName, String arg1, String arg2) {
        pcw().verifyDisabled(fieldName);
    }

    @Then("Verify the message {string} is displayed")
    public void verifyTheMessageIsDisplayed(String arg0) {
        pcw().verifyText(context.resolve(arg0));
    }

    @Then("user captures the {string} for test case {string}")
    public void userCapturesForTestCase(String target, String testCaseId) {
        String[] path = DataPath.parse(target);
        CaptureGuard.requireAllowed(path[0]);

        // Clear stale JSON first so an interrupted capture cannot leave the previous run's value.
        JsonDataWriter.writeValue(TEST_DATA_FILE, testCaseId, path, "");

        String value = pcw().getLatestGridValue("contractNo");
        Assert.assertNotNull(value, "Captured contract number must not be null");
        Assert.assertFalse(value.isBlank(), "Captured contract number must not be blank");

        context.set(path[0], path[1], value);
        JsonDataWriter.writeValue(TEST_DATA_FILE, testCaseId, path, value);
    }

    @And("verify {string} is in {string} status")
    public void verifyIsInStatus(String arg0, String arg1) {
        pcw().verifyText(context.resolve(arg1));

    }

    @Then("verify the {string} menu items is displayed for {string}")
    public void verifyRowMenu(String menuItems, String field) {
        pcw().openRowMenuOfFirstRecord(field);
        pcw().verifyMenuItems(context.resolve(menuItems));
    }
}
