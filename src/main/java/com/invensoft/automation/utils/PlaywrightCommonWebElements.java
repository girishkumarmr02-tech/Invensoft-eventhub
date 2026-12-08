package com.invensoft.automation.utils;

import com.microsoft.playwright.Keyboard;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;


import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class PlaywrightCommonWebElements {

    private final Page page;

    public PlaywrightCommonWebElements(Page page) {
        this.page = Objects.requireNonNull(page, "page must not be null");
    }


    public void highlightElementred(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid red';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px red';
                }
                """);
    }

    public void highlightElementyellow(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid yellow';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px yellow';
                }
                """);
    }

    public void highlightElementlightblue(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid lightblue';
                    element.style.backgroundColor = '#d1ecff';
                    element.style.boxShadow = '0 0 10px lightblue';
                }
                """);
    }

    public void highlightElementgreen(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid green';
                    element.style.backgroundColor = '#d4edda';
                    element.style.boxShadow = '0 0 10px green';
                }
                """);
    }

    public void highlightElementshade(Locator locator) {
        locator.evaluate("""
                element => {
                    element.style.border = '3px solid red';
                    element.style.backgroundColor = '#fff3cd';
                    element.style.boxShadow = '0 0 10px yellow';
                }""");
    }

    public void verifySectionStepNumber(String sectionLabel, String stepNumber) {
        verifyText(sectionStepNumber(sectionLabel), stepNumber);
    }

    public void verifyMandatoryBadge(String stepNumber, String sectionLabel) {
        highlightElementred(sectionBadge(sectionLabel));
        verifySectionStepNumber(sectionLabel, stepNumber);
        verifyElementVisible(sectionBadge(sectionLabel));
    }

    public void clickOnNavigationToggle() {
        Locator toggle = page.locator("button.nav-toggle");
        toggle.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        toggle.click();
    }

    public Locator sectionButton(String sectionLabel) {
        return page.locator("button.nav-item").filter(new Locator.FilterOptions()
                .setHas(page.locator(".nav-label").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionLabel)))));
    }

    public Locator sectionStepNumber(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-no");
    }

    public Locator sectionBadge(String sectionLabel) {
        return sectionButton(sectionLabel).locator(".step-badge");
    }

    public void verifyText(Locator locator, String expected) {
        assertThat(locator).hasText(
                expected,
                new LocatorAssertions.HasTextOptions().setTimeout(15_000));
    }

    public void verifyElementVisible(Locator locator) {
        assertThat(locator).isVisible(
                new LocatorAssertions.IsVisibleOptions().setTimeout(15_000));
    }

    public void verifyHasClass(Locator locator, String cssClass) {
        assertThat(locator).hasClass(
                Pattern.compile("(^|\\s)" + jsEscape(cssClass) + "(\\s|$)"),
                new LocatorAssertions.HasClassOptions().setTimeout(15_000));
    }

    public void clickOnButton(String buttonName) {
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
        if (visibleButton.count() == 0) {
            throw new IllegalStateException("Button not visible: " + buttonName);
        }

        visibleButton.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleButton.click();
    }

    public static Pattern exactPattern(String text) {
        return Pattern.compile("^\\s*" + jsEscape(text) + "\\s*$");
    }

    public static String jsEscape(String text) {
        return text.replaceAll("[.*+?^${}()|\\[\\]\\\\/]", "\\\\$0");
    }

    public void selectCustomDropdownByText(Locator dropdown, String optionText) {
        dropdown.waitFor();
        dropdown.click();
        Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText).setExact(true));
        option.waitFor();
        option.click();
    }

    public String getDropdownDisplayedText(Locator dropdown) {
        return dropdown.innerText().trim();
    }

    public List<String> getDropdownOptions(Locator dropdown) {
        dropdown.click();
        Locator options = page.getByRole(AriaRole.OPTION);
        return options.allInnerTexts();
    }

    public void verifyDropdownOption(Locator dropdown, String optionText, boolean expected) {
        dropdown.click();
        Locator option = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(optionText).setExact(true));
        boolean actual = option.isVisible();
        if (actual != expected) {
            throw new AssertionError("Dropdown option validation failed: " + optionText);
        }
    }

    private String normalizeDropdownText(String text) {
        return text == null ? "" : text.trim()
                .replace('\u00A0', ' ')
                .replaceAll("\\s+", " ")
                .replaceAll("[–—-]+", "-")
                .trim()
                .toLowerCase();
    }

    private Locator findDropdownOption(String optionValue) {
        String expected = normalizeDropdownText(optionValue);
        Locator options = page.locator("[role='option'], li.p-dropdown-item, li.p-select-option, .p-dropdown-item, .p-select-option");

        for (int i = 0; i < 30; i++) {
            int count = options.count();
            for (int j = 0; j < count; j++) {
                Locator option = options.nth(j);
                if (!option.isVisible()) continue;
                String actual = normalizeDropdownText(option.innerText());
                if (actual.equals(expected)
                        || actual.startsWith(expected + " ")
                        || actual.contains(" " + expected)
                        || actual.contains(expected)) {
                    return option;
                }
            }
            page.waitForTimeout(100);
        }
        return null;
    }

    public void selectDropdownValue(String sectionName, String dropdownName, String optionValue) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        if (section.count() == 0) {
            section = page.locator("section").filter(new Locator.FilterOptions().setHasText(sectionName));
        }

        Locator host = section.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(dropdownName)).first();

        Locator dropdown = host.locator("[role='combobox']").first();

        if (dropdown.count() == 0) {
            dropdown = page.getByLabel(dropdownName,
                    new Page.GetByLabelOptions().setExact(false)).first();
        }

        if (dropdown.count() == 0) {
            dropdown = page.locator("xbs-dcloud-dropdown")
                    .filter(new Locator.FilterOptions().setHasText(dropdownName))
                    .locator("[role='combobox']").first();
        }

        if (dropdown.count() == 0) {
            throw new IllegalStateException("Dropdown not found: " + sectionName + " / " + dropdownName);
        }

        Locator visibleDropdown = dropdown.filter(new Locator.FilterOptions().setVisible(true)).last();
        visibleDropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(15000));
        visibleDropdown.click();

        Locator exactOption = page.getByRole(AriaRole.OPTION,
                        new Page.GetByRoleOptions().setName(optionValue).setExact(true))
                .filter(new Locator.FilterOptions().setVisible(true)).first();

        if (exactOption.count() == 0) {
            exactOption = findDropdownOption(optionValue);
        }

        if (exactOption == null || exactOption.count() == 0) {
            String[] words = optionValue.trim().split("\\s+");
            if (!"true".equals(visibleDropdown.getAttribute("aria-expanded"))) {
                visibleDropdown.click();
            }
            page.keyboard().press("Escape");
            visibleDropdown.click();
            page.keyboard().type(words[0], new Keyboard.TypeOptions().setDelay(20));
            page.waitForTimeout(150);
            page.keyboard().press("Enter");
            return;
        }
        exactOption.click();
    }

    private Locator dropdownSmallByLabel(String fieldName) {
        return page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("[role='combobox']")
                .first();
    }

    private Locator dropdownHost(String sectionName, String label) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        // Label text, optionally followed by the mandatory " *"
        Pattern labelText = Pattern.compile("^\\s*" + jsEscape(label) + "\\s*\\*?\\s*$");

        return section.locator("xbs-dcloud-dropdown").filter(new Locator.FilterOptions()
                .setHas(page.locator("label").filter(new Locator.FilterOptions().setHasText(labelText))));
    }

    public void verifyDropdownDisplays(String sectionName, String label, String expected) {
        Locator field = dropdownHost(sectionName, label).locator("[role='combobox']");
        assertThat(field).hasText(expected.trim(),
                new LocatorAssertions.HasTextOptions().setTimeout(10_000));
    }

    public void selectSmallDropdown(String sectionName, String fieldName, String optionValue) {
        Locator scope = page.locator("body");
        try {
            page.getByText(sectionName).first().waitFor(new Locator.WaitForOptions().setTimeout(2_000));
            scope = page.locator("xpath=//*[normalize-space(text())='" + sectionName + "']"
                    + "/ancestor::*[.//xbs-dcloud-dropdown][1]");
        } catch (PlaywrightException ignored) {
        }

        Locator host = scope.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName)).first();
        Locator dropdown = host.locator("[role='combobox']").first();
        dropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(2_000));
        dropdown.click();

        String[] words = optionValue.trim().split("[\\s\\-–—]+");
        String regex = String.join("[\\s\\-–—\\u00A0]+",
                Arrays.stream(words).map(PlaywrightCommonWebElements::jsEscape).toArray(String[]::new));
        Pattern p = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);

        // Options live in the open overlay, not inside the field itself
        Locator option = page.locator("[role='listbox'] [role='option'], [role='option'], li, "
                        + ".p-dropdown-item, .p-select-option")
                .filter(new Locator.FilterOptions().setHasText(optionValue))
                .locator("visible=true")
                .first();

        try {
            option.waitFor(new Locator.WaitForOptions().setTimeout(2_000));
            option.scrollIntoViewIfNeeded();
            option.click(new Locator.ClickOptions().setTimeout(2_000));
            return;
        } catch (PlaywrightException clickFailed) {
            System.out.println("Mouse selection failed: " + clickFailed.getMessage().split("\n")[0]);
        }

        // Fallback: keyboard, which doesn't depend on the option's DOM structure
        if (!"true".equals(dropdown.getAttribute("aria-expanded"))) dropdown.click();
        page.keyboard().type(words[0], new Keyboard.TypeOptions().setDelay(20));   // filters typeahead lists
        page.waitForTimeout(10);
        page.keyboard().press("ArrowDown");
        page.keyboard().press("Enter");
        page.waitForTimeout(10);

    }

    // Section = p-card whose header span (span.form-header) matches the section name.
    private Locator sectionTextField(String section, String label) {
        String normalizedLabel = label.replace(".", "").trim();
        return page.locator(String.format(
                "xpath=//p-card[.//span[contains(@class,'form-header')][normalize-space(.)='%s']]"
                        + "//xbs-dcloud-input-text[.//label//span[translate(normalize-space(.),'.','')='%s']]"
                        + "//input",
                section, normalizedLabel));
    }

    public void enterTextInSectionField(String section, String label, String value) {
        Locator input = sectionTextField(section, label);
        input.fill(value);                      // auto-waits, clears, types, fires Angular input event
        input.blur();                           // commits to the form control
        assertThat(input).hasValue(value);      // also catches the maxlength=15 truncation
    }

    public void clickOnSaveButton(String buttonName) {
        Locator button = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Yes").setExact(true));
        button.click();

        if (buttonName.equalsIgnoreCase("Save")) {
            handleSaveOutcome();
        }
    }

    private void handleSaveOutcome() {
        Locator yes = page.locator(".p-dialog, p-confirmdialog")
                .locator("button.p-button:has(.p-button-label:text-is('Yes')), button:text-is('Yes')")
                .first();
        Locator toast = page.locator(".p-toast-message");
        Locator invalid = page.locator(".p-error, .p-invalid, .ng-invalid.ng-touched");

        // Wait up to 10s for whichever outcome shows first
        long end = System.currentTimeMillis() + 10_000;
        while (System.currentTimeMillis() < end) {
            if (yes.isVisible()) {
                yes.click();
                return;
            }
            if (toast.count() > 0 && toast.first().isVisible()) {
                String msg = String.join(" | ", toast.allTextContents());
                // Success toast: nothing to confirm, continue. Error toast: fail with the real reason.
                if (msg.toLowerCase().matches(".*(error|fail|invalid|required|mandatory).*")) {
                    throw new AssertionError("Save failed. Toast: " + msg);
                }
                return;
            }
            page.waitForTimeout(250);
        }

        throw new AssertionError("Save: no confirm dialog and no toast within 10s. "
                + "Validation=" + invalid.allTextContents()
                + " | URL=" + page.url()
                + " | Dialogs=" + page.locator(".p-dialog").count());
    }

    private Locator dropdownByLabel(String fieldName) {
        return page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("[role='combobox']")
                .first();
    }

    public void selectDropdown(String fieldName, String optionValue) {
        Locator dropdown = dropdownByLabel(fieldName);
        dropdown.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(15_000));
        dropdown.click();

        page.getByRole(AriaRole.OPTION)
                .filter(new Locator.FilterOptions().setHasText(optionValue))
                .first()
                .click();
    }

    protected Locator combo(String label) {
        // Try the accessible name first; fall back to the label text inside the XBS dropdown wrapper
        Locator byName = page.getByRole(AriaRole.COMBOBOX,
                new Page.GetByRoleOptions().setName(label).setExact(true));
        Locator byLabelText = page.locator("xbs-dcloud-dropdown")
                .filter(new Locator.FilterOptions().setHasText(
                        Pattern.compile(".*\\b" + jsEscape(label) + "\\b.*", Pattern.CASE_INSENSITIVE)))
                .locator("[role='combobox']");

        Locator combo = byName.or(byLabelText).first();
        combo.waitFor(new Locator.WaitForOptions().setTimeout(10_000));   // waits instead of count()
        return combo;
    }

    private String readValue(Locator locator) {
        try {
            return locator.inputValue().trim();
        } catch (PlaywrightException ignored) {
            return locator.innerText().trim();
        }
    }

    /**
     * Waits until the field shows any text, then returns it.
     */
    public String fieldValue(String label) {
        Locator locator = combo(label);
        long end = System.currentTimeMillis() + 10_000;
        String value = readValue(locator);
        while (value.isEmpty() && System.currentTimeMillis() < end) {
            page.waitForTimeout(200);
            value = readValue(locator);
        }
        return value;
    }

    /**
     * Waits until the field shows the expected text (or 10 seconds pass), then returns what it shows.
     */
    public String fieldValueEventually(String label, String expected) {
        Locator locator = combo(label);
        long end = System.currentTimeMillis() + 10_000;
        String value = readValue(locator);
        while (!value.equals(expected.trim()) && System.currentTimeMillis() < end) {
            page.waitForTimeout(200);
            value = readValue(locator);
        }
        return value;
    }

    public void enterTextInLongTextArea(String sectionName, String fieldName, String value) {
        Locator section = page.locator("p-card").filter(new Locator.FilterOptions()
                .setHas(page.locator("span.form-header").filter(
                        new Locator.FilterOptions().setHasText(exactPattern(sectionName)))));

        Locator textArea = section.locator("xbs-dcloud-input-textarea")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("textarea")
                .first();

        textArea.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE).setTimeout(15_000));
        textArea.fill(value);
    }

    public void verifySectionStepOk(String stepNumber, String sectionName) {
        Locator sectionNav = page.locator("button.nav-item").filter(new Locator.FilterOptions().setHasText(sectionName));
        Locator stepOk = sectionNav.locator("i.step-ok");
        try {
            stepOk.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE).setTimeout(15_000));
        } catch (PlaywrightException e) {
            try {
                stepOk.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED).setTimeout(5_000));
            } catch (PlaywrightException e2) {
                page.screenshot(new Page.ScreenshotOptions()
                        .setPath(Paths.get("target/step-ok-" + sectionName.replaceAll("\\W+", "_") + ".png"))
                        .setFullPage(true));
                Object invalid = page.evaluate("() => Array.from(document.querySelectorAll('.ng-invalid.ng-touched, .p-invalid'))" +
                        ".filter(e => e.offsetParent !== null)" +
                        ".map(e => (e.getAttribute('formcontrolname') || e.getAttribute('aria-label') || e.id || e.tagName)" +
                        " + ' | label=' + ((e.closest('xbs-dcloud-dropdown, .field, div')?.innerText || '').split('\\n')[0])" +
                        " + ' | value=' + (e.value || e.innerText || '').slice(0, 40))");
                System.out.println("INVALID FIELDS: " + invalid);
                throw new IllegalStateException("Step " + stepNumber + " '" + sectionName + "' never turned OK."
                        + " Nav HTML: " + (sectionNav.count() > 0 ? sectionNav.first().innerHTML() : "nav item not found")
                        + " | Invalid fields: " + page.locator(".ng-invalid.ng-touched:visible, .p-invalid:visible").count()
                        + " | Errors/toasts: " + page.locator(".p-error:visible, .p-toast-message:visible").allInnerTexts(), e2);
            }
        }
        highlightElementgreen(stepOk);
    }

    public void clickOnPageButton(String buttonName) {
        page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(buttonName)).last().click();
    }

    public void selectDocuments(String sectionName, String documentName) {
        Locator selectDocument = page.getByLabel(documentName, new Page.GetByLabelOptions().setExact(true));
        selectDocument.check();
    }

    private Locator documentsCard() {
        return page.locator("xbs-dcloud-card[data-section='docs']");
    }

    public void clickDocumentsButton(String label) {
        documentsCard().getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(label).setExact(true)).click();
    }

    /**
     * Exact text, so "Certificate of Origin" never hits "ICO Certificate of Origin".
     */
    private Locator documentPill(String name) {
        return documentsCard().locator("label.doc-pill").filter(new Locator.FilterOptions()
                .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))));
    }

    private boolean pillHasClass(Locator pill, String cls) {
        String attr = pill.getAttribute("class");
        return attr != null && Arrays.asList(attr.split("\\s+")).contains(cls);
    }

    public void selectDocument(String name) {
        Locator pill = documentPill(name);
        assertThat(pill).hasCount(1);
        if (pillHasClass(pill, "lock") || pillHasClass(pill, "on")) return;   // mandatory or already selected
        pill.click();
        assertThat(pill).hasClass(Pattern.compile("\\bon\\b"));               // waits for the delayed update
    }

    public void deselectDocument(String name) {
        Locator pill = documentPill(name);
        assertThat(pill).hasCount(1);
        if (pillHasClass(pill, "lock")) {
            throw new AssertionError("'" + name + "' is mandatory (locked) and cannot be deselected");
        }
        if (pillHasClass(pill, "on")) pill.click();
        assertThat(pill).not().hasClass(Pattern.compile("\\bon\\b"));
    }

    public void verifyText(String value) {
        String expected = value.trim();
        Locator message = page.getByText(expected, new Page.GetByTextOptions().setExact(false)).first();
        assertThat(message).isVisible();
        highlightElementgreen(message.first());
    }

    public void verifyDisabled(String fieldName) {
        Locator element = page.locator("span.p-float-label")
                .filter(new Locator.FilterOptions().setHasText(fieldName))
                .locator("input");
        assertThat(element).isDisabled();
        highlightElementshade(element);
    }

    public String getLatestGridValue(String columnClass) {
        Locator header = page.locator("th.col-" + columnClass).first();
        assertThat(header).isVisible();

        // newest first: sort descending (PrimeNG cycles none -> ascending -> descending)
        for (int i = 0; i < 3; i++) {
            String sort = header.getAttribute("aria-sort");
            if ("descending".equals(sort)) break;
            String before = sort == null ? "none" : sort;
            header.click();
            assertThat(header).not().hasAttribute("aria-sort", before);   // wait for the sort state to change
        }
        assertThat(header).hasAttribute("aria-sort", "descending");

        Locator cell = page.locator("td.col-" + columnClass).first();
        assertThat(cell).hasText(Pattern.compile("\\S+"));                // JS-safe: non-blank
        return cell.innerText().trim();
    }

    public void verifyMenuItems(String number, String menuItems) {
        if (number == null || number.isBlank())
            throw new IllegalArgumentException("Contract number is null/blank");

        Locator row = contractRow(number);
        row.first().waitFor();                       // row is rendered
        Locator buttons = row.getByRole(AriaRole.BUTTON);
        buttons.last().waitFor();                    // actions are rendered
        buttons.last().click();

        for (String item : menuItems.split(","))
            verifyText(item.trim());
    }

    public Locator contractRow(String number) {
        return page.getByRole(AriaRole.ROW).filter(new Locator.FilterOptions().setHasText(number)).first();
    }

    private Locator searchBox() {
        return page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Search Contract No."));
    }

    private Locator bodyRows() {
        return page.locator("tbody tr");
    }                 // never the header row

    private Locator rowByNumber(String n) {
        return bodyRows().filter(new Locator.FilterOptions().setHasText(n)).first();
    }

    private int columnIndex(String header) {
        Locator ths = page.locator("thead th");
        ths.first().waitFor();
        for (int i = 0; i < ths.count(); i++)
            if (ths.nth(i).innerText().trim().equals(header.trim())) return i;
        throw new IllegalArgumentException("Column not found: " + header);
    }

    public void searchContract(String number) {
        searchBox().fill(number);
        searchBox().press("Enter");
        rowByNumber(number).waitFor();
    }

    public void selectRowCheckbox(String number) {
        Locator row = rowByNumber(number);
        Locator box = row.locator("td").first().locator(".p-checkbox").first();   // PrimeNG visible box
        box.click();
        assertThat(row.locator("td").first().locator(".p-checkbox-checked, .p-highlight").first()).isVisible();
    }


    public void selectPurchaseOrder(String number) {
        Locator row = contractRow(number);          // must be scoped to "tbody tr", not the header row
        row.waitFor();

        Locator box = page.locator("div.p-checkbox.p-component").locator("div").nth(1); // the visible PrimeNG box
        box.waitFor();

        if (box.locator("..").locator("input[type='checkbox']").isDisabled())
            throw new IllegalStateException("Checkbox is disabled for " + number + " (Approved rows are locked)");
        box.click();
    }

    public void openRowMenuOfFirstRecord(String field) {
        Locator firstRow = page.locator("tbody tr").first();
        firstRow.waitFor();
        Locator cell = firstRow.locator("td").nth(columnIndex(field));   // Contract No. column
        cell.getByRole(AriaRole.BUTTON).first().click();                 // chevron + SO-/PO- number
        page.getByRole(AriaRole.MENU).waitFor();                         // proves the menu is open
    }

    public void verifyMenuItems(String menuItems) {
        Locator menu = page.getByRole(AriaRole.MENU);
        for (String item : menuItems.split(",")) {
            Locator option = menu.getByRole(AriaRole.MENUITEM,
                    new Locator.GetByRoleOptions().setName(item.trim()));
            assertThat(option).isVisible();
            highlightElementlightblue(option);
        }
        page.keyboard().press("Escape");
    }
}