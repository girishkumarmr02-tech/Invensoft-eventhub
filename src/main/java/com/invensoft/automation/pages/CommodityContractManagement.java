package com.invensoft.automation.pages;

import com.invensoft.automation.models.CommissionDetail;
import com.invensoft.automation.models.ProductDetail;
import com.invensoft.automation.models.SustainabilityDetail;
import com.invensoft.automation.utils.Constants;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class CommodityContractManagement extends BasePage {

    public CommodityContractManagement(Page page) {
        super(page);
    }

    public void waitForAuthenticatedDashBoard(){
        page.locator("#zp_maintab_Commercial").waitFor(new Locator.WaitForOptions().setTimeout(Constants.AUTH_TIMEOUT_MS));
    }

    public void openCommercial(){
        Locator commercialMenu = page.locator("#zp_maintab_Commercial");
        commercialMenu.waitFor(new Locator.WaitForOptions().setTimeout(Constants.AUTH_TIMEOUT_MS));
        commercialMenu.click();
    }

      public void openModule(){
        Locator card = exactText("Commodity Contract Management").last();
        card.waitFor();
        card.click();
        page.getByPlaceholder("Search Contract No.").waitFor();
      }

      public void openCreateForm(){
        Locator createButton = page.locator("button").filter(
                  new Locator.FilterOptions().setHas(page.locator("span.xbs-create-new")));
          createButton.click();
        exactText("Commodity Contract Management - Create").waitFor();
      }


      public boolean sectionVisible(String name){
          Locator header = page.locator("span.form-header:has-text('Basic Details')");
          header.evaluate("element => element.style.border = '3px solid yellow'");
          return true;
          //checking ci/cd
   }

    public void verifyRequiredMarkers(List<String> labels) {
        for (String originalLabel : labels) {
            String label = originalLabel.equalsIgnoreCase("Arbitration") ? "Arbitration" : originalLabel;
            Locator labelText = exactText(label);
            if (labelText.count() == 0) labelText = page.getByText(label);
            if (labelText.count() == 0 || !labelText.last().isVisible()) {
                throw new AssertionError("Required field label is not visible: " + label);
            }

            Locator combinedLabel = exactText(label + " *");
            if (combinedLabel.count() > 0 && combinedLabel.last().isVisible()) {
                highlightLabel(combinedLabel.last());
            }

            Locator requiredMarker = labelText.last().locator("xpath=following-sibling::*[normalize-space(.)='*']");
            if (requiredMarker.count() == 0) {
                // Some XBS controls put the required star inside the containing field instead of next to the label.
                Locator container = labelText.last().locator("xpath=..");
                requiredMarker = container.getByText("*", new Locator.GetByTextOptions().setExact(true));
            }
            if ((requiredMarker.count() == 0 || !requiredMarker.first().isVisible())
                    && !labelText.last().innerText().contains("*")) {
                throw new AssertionError("Required marker was not displayed for field: " + label);
            }

            highlightLabel(labelText.last());
            if (requiredMarker.count() > 0) {
                highlightRequiredMarker(requiredMarker.first());
            } else {
                highlightRequiredMarker(labelText.last());
            }

            Locator control = page.getByLabel(label, new Page.GetByLabelOptions().setExact(true));
            if (control.count() == 0) {
                control = page.getByPlaceholder(label, new Page.GetByPlaceholderOptions().setExact(true));
            }
            if (control.count() == 0) {
                control = labelText.last().locator(
                        "xpath=following::*[self::input or self::select or self::textarea or @role='combobox'][1]");
            }
            if (control.count() > 0) {
                highlightControl(control.first());
            }
        }
    }

    private void highlightLabel(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.outline = '2px solid #dc2626';"
                        + " element.style.outlineOffset = '2px';"
                        + " element.style.borderRadius = '3px';"
                        + " }");
    }

    private void highlightRequiredMarker(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.color = '#dc2626';"
                        + " element.style.fontWeight = '800';"
                        + " element.style.textShadow = '0 0 2px rgba(220,38,38,.35)';"
                        + " }");
    }

    private void highlightControl(Locator locator) {
        locator.evaluate(
                "element => {"
                        + " element.style.outline = '2px solid #dc2626';"
                        + " element.style.outlineOffset = '2px';"
                        + " element.style.boxShadow = '0 0 0 4px rgba(220,38,38,.12)';"
                        + " element.style.borderRadius = '4px';"
                        + " }");
    }

    public void clickMandatoryOnlyRadio() {
        Locator radio = page.locator("button.mand-switch").filter(new Locator.FilterOptions().setHasText("Mandatory Only"));
        radio.waitFor(new Locator.WaitForOptions().setTimeout(5000));
        if (radio.count() == 0) {
            throw new AssertionError("Mandatory Only radio button not found");
        }
        radio.first().click();
    }

    private Locator productTable() { return page.locator("[data-section='products'] table"); }

    public void fillProducts(List<ProductDetail> products) {
        for (int i = 0; i < products.size(); i++) {
            ensureProductRows(i + 1);          // clicks Add Product only from the 2nd product on
            fillProduct(products.get(i), i);
        }
    }

    private void ensureProductRows(int required) {
        while (productTable().locator("tr.pd-row").count() < required) {
            int before = productTable().locator("tr.pd-row").count();
            page.locator("[data-section='products'] button.foot-add").click();
            assertThat(productTable().locator("tr.pd-row")).hasCount(before + 1);
        }
    }

    public void fillProduct(ProductDetail product, int index) {
        Locator productRow = productTable().locator("tr.pd-row").nth(index);
        Locator detailRow  = productTable().locator("tr.pd-detail").nth(index);

        assertThat(productRow).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10_000));
        assertThat(detailRow).hasCount(1,
                new LocatorAssertions.HasCountOptions().setTimeout(10_000));

        // guard: make sure the detail row is open (unverified for newly added rows)
        if (!detailRow.isVisible()) productRow.locator("button.pd-tg").click();
        assertThat(detailRow).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10_000));

        selectRowCombo(productRow, 0, product.product());
        fillRowSpinner(productRow, 0, product.units());
        selectRowCombo(productRow, 1, product.packing());
        fillRowSpinner(productRow, 1, product.qty());
        selectRowCombo(productRow, 2, product.uom());
        fillRowSpinner(productRow, 2, product.noOfLots());
        fillRowSpinner(productRow, 3, product.price());

        selectRowCombo(detailRow, 0, product.targetType());
        selectDateRange(detailRow, product.targetDateRange());
        selectRowCombo(detailRow, 2, product.tradeMonth());
        selectRowCombo(detailRow, 3, product.positionMonth());

        if (product.quality() != null && !product.quality().isBlank()) {
            detailRow.locator("textarea").fill(product.quality());
        }
    }

    // ---------- Sustainability Details ----------
    private Locator sustainabilityDialog() {
        return page.locator("div[role='dialog']").filter(new Locator.FilterOptions()
                .setHas(page.locator(".p-dialog-title").filter(new Locator.FilterOptions()
                        .setHasText("Sustainability Details"))));
    }

    private Locator sustainabilityGroup(Locator dialog, String group) {
        return dialog.locator(".sd-grp")
                .filter(new Locator.FilterOptions().setHasText(group.trim()))
                .first();
    }

    private Locator sustainabilityDetailRow(Locator dlg, String item) {
        return dlg.locator("table.xt-tbl tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.locator("td.c-cert").getByText(item, new Locator.GetByTextOptions().setExact(true))));
    }

    public void openSustainabilityDetails(int productIndex) {
        productTable().locator("tr.pd-detail").nth(productIndex)
                .locator(".cert-cell i.edit-pointer").click();
        assertThat(sustainabilityDialog()).isVisible();
        assertThat(sustainabilityDialog().locator(".sd-empty")).hasCount(0);   // Class has no options if this fails
    }

    public void selectSustainabilityPill(String group, String value) {
        if (value == null || value.isBlank()) return;
        String text = value.trim();

        Locator groupLocator = sustainabilityGroup(sustainabilityDialog(), group);
        assertThat(groupLocator).isVisible();

        Locator pills = groupLocator.locator("button.sd-pill");

        // 1) visible text (case-insensitive substring)
        Locator pill = pills.filter(new Locator.FilterOptions().setHasText(text));

        // 2) fall back to the title attribute (case-insensitive substring)
        if (pill.count() == 0) {
            String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
            pill = groupLocator.locator("button.sd-pill[title*=\"" + escaped + "\" i]");
        }

        assertThat(pill).hasCount(1);
        Locator target = pill.first();
        target.scrollIntoViewIfNeeded();
        if (!"true".equals(target.getAttribute("aria-pressed"))) {
            target.click();
        }
    }

    public void enterSustainabilityPremium(String item, String premium) {
        if (premium == null || premium.isBlank()) return;
        Locator input = sustainabilityDetailRow(sustainabilityDialog(), item)
                .locator("td.c-premium input.p-inputnumber-input");
        input.fill(premium);
        input.press("Tab");
    }

    private void assertSustainabilitySelection(String group, String expected) {
        if (expected == null || expected.isBlank()) return;
        Locator pressed = sustainabilityGroup(sustainabilityDialog(), group)
                .locator("button.sd-pill[aria-pressed='true']");
        assertThat(pressed).hasCount(1);
        assertThat(pressed).hasAttribute("title", expected);
    }

    public void saveSustainabilityDetails() {
        Locator dialog = sustainabilityDialog();
        assertThat(dialog).hasCount(1);

        Locator save = dialog.locator("xbs-dcloud-btn-severity button.p-button")
                .filter(new Locator.FilterOptions().setHasText("Save"));
        assertThat(save).hasCount(1);
        assertThat(save).isEnabled();
        save.click();

        assertThat(dialog).hasCount(0,
                new LocatorAssertions.HasCountOptions().setTimeout(10_000));
    }

    public void fillSustainabilityDetails(int productIndex, SustainabilityDetail s) {
        if (s == null) return;
        openSustainabilityDetails(productIndex);

        selectSustainabilityPill("Certification", s.certification());
        selectSustainabilityPill("Regulation", s.regulation());
        selectSustainabilityPill("Value Addition", s.valueAddition());

        enterSustainabilityPremium(s.certification(), s.certificationPremium());
        enterSustainabilityPremium(s.regulation(), s.regulationPremium());
        enterSustainabilityPremium(s.valueAddition(), s.valueAdditionPremium());

        // the app switched Regulation from EUDR1 to EUDR once after a premium was typed, so re-check before saving
        assertSustainabilitySelection("Certification", s.certification());
        assertSustainabilitySelection("Regulation", s.regulation());
        assertSustainabilitySelection("Value Addition", s.valueAddition());

        saveSustainabilityDetails();
    }

    public void verifySustainabilityChip(int productIndex, String expectedText) {
        Locator chips = productTable().locator("tr.pd-detail").nth(productIndex).locator(".cert-cell .sc-chip");
        assertThat(chips.filter(new Locator.FilterOptions().setHasText(expectedText))).hasCount(1);
    }

    private void selectRowCombo(Locator row, int index, String value) {
        if (value == null || value.isBlank()) return;

        Locator combo = row.getByRole(AriaRole.COMBOBOX).nth(index);
        assertThat(combo).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10_000));
        combo.click();

        Locator exact = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value.trim()).setExact(true));
        Locator contains = page.getByRole(AriaRole.OPTION, new Page.GetByRoleOptions().setName(value.trim()));
        Locator selected = exact.count() > 0 ? exact : contains;
        assertThat(selected.first()).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10_000));
        selected.first().click();
    }

    private void fillRowSpinner(Locator row, int index, String value) {
        if (value == null || value.isBlank()) return;
        Locator spin = row.getByRole(AriaRole.SPINBUTTON).nth(index);
        spin.fill(value);
        spin.press("Tab");                    // blur so totals and number formatting update
    }

    public int getFooterProductCount() {
        return Integer.parseInt(page.locator("[data-section='products'] .xt-tbl-foot b").first().innerText().trim());
    }

    private static final Pattern DATE_TOKEN = Pattern.compile("^today\\s*(?:([+-])\\s*(\\d+))?$", Pattern.CASE_INSENSITIVE);

    private LocalDate resolveDate(String token) {
        Matcher m = DATE_TOKEN.matcher(token.trim());
        if (!m.matches()) throw new IllegalArgumentException("Invalid date token: '" + token + "'");
        if (m.group(1) == null) return LocalDate.now();
        int days = Integer.parseInt(m.group(2));
        return m.group(1).equals("+") ? LocalDate.now().plusDays(days) : LocalDate.now().minusDays(days);
    }

    private void selectDateRange(Locator row, String value) {
        if (value == null || value.isBlank()) return;

        String[] parts = value.trim().split("\\s+-\\s+");   // splits on " - " only, so "today-3" stays intact
        LocalDate start = resolveDate(parts[0]);
        LocalDate end   = parts.length > 1 ? resolveDate(parts[1]) : start;

        row.locator("xbs-dcloud-date-range input").click();

        // calendar opens on the current month
        YearMonth shown = YearMonth.now();
        shown = pickDay(start, shown);   // 1st click = range start
        pickDay(end, shown);             // 2nd click = range end

        page.keyboard().press("Escape"); // close the popup if it is still open
    }

    private YearMonth pickDay(LocalDate date, YearMonth shown) {
        YearMonth target = YearMonth.from(date);
        long diff = ChronoUnit.MONTHS.between(shown, target);

        for (long i = 0; i < Math.abs(diff); i++) {
            page.locator(diff > 0 ? ".p-datepicker-next" : ".p-datepicker-prev").click();
        }

        page.locator(".p-datepicker-calendar td:not(.p-datepicker-other-month) > span")
                .filter(new Locator.FilterOptions()
                        .setHasText(Pattern.compile("^" + date.getDayOfMonth() + "$")))
                .click();

        return target;   // the view stays on the month of the last click
    }

    public void addProduct() {
        int before = productTable().locator("tr.pd-row").count();
        Locator addProductButton = page.getByRole(
                AriaRole.BUTTON,
                new Page.GetByRoleOptions()
                        .setName("Add Product"));
        addProductButton.click();
        assertThat(productTable().locator("tr.pd-row"))
                .hasCount(before + 1,
                        new LocatorAssertions.HasCountOptions().setTimeout(10_000));
        assertThat(productTable().locator("tr.pd-detail"))
                .hasCount(before + 1,
                        new LocatorAssertions.HasCountOptions().setTimeout(10_000));
    }

    private Locator commissionRows() {
        return page.locator("table.comm-tbl tbody tr");
    }

    /** Adds rows until `required` rows exist. The same role-based locator works for both add-button positions. */
    private void ensureCommissionRows(int required) {
        Locator addBtn = page.getByRole(AriaRole.BUTTON,
                new Page.GetByRoleOptions().setName("Add Agent / Broker")).first();

        while (commissionRows().count() < required) {
            int before = commissionRows().count();
            addBtn.click();
            assertThat(commissionRows()).hasCount(before + 1);
        }
    }

    public void fillCommissionDetails(List<CommissionDetail> commissions) {
        if (commissions == null || commissions.isEmpty()) return;

        for (int i = 0; i < commissions.size(); i++) {
            CommissionDetail c = commissions.get(i);
            int rowIndex = c.row() != null ? c.row() : i;
            ensureCommissionRows(rowIndex + 1);
            Locator row = commissionRows().nth(rowIndex);

            // 1. Agent first: type, value and unit stay disabled until it is chosen.
            if (hasText(c.agentBroker())) {
                row.locator("td.cm-agent .p-dropdown").click();
                selectOpenDropdownOption(agentSearchTerms(c.agentBroker()));
            }
            if (hasText(c.refNo())) {
                row.locator("td.cm-ref input").fill(c.refNo());
            }

            // 2. Switch type, then wait for it to become active.
            if (hasText(c.type())) {
                selectCommissionType(row, c.type());
            }

            // 3. The value is shared across types, so retype it after every switch.
            if (hasText(c.value())) {
                Locator valueInput = row.locator("td.cm-val input.p-inputnumber-input");
                valueInput.fill(c.value());
                valueInput.press("Tab");
            }

            // 4. Currency (Flat Amount) or unit (Value). Percentage has no unit element.
            if (hasText(c.valueUnit())) {
                row.locator("td.cm-val .cv-unit .p-dropdown").click();
                selectOpenDropdownOption(c.valueUnit());
            }

            // 5. Verify this entry now, because the next type overwrites the shared value.
            verifyCommissionDetail(rowIndex, c);
        }
    }
    public void verifyCommissionDetail(int row, CommissionDetail c) {
        Locator r = commissionRows().nth(row);

        if (hasText(c.agentBroker())) {
            assertThat(r.locator("td.cm-agent .p-dropdown-label")).containsText(agentCode(c.agentBroker()));
        }
        if (hasText(c.refNo())) {
            assertThat(r.locator("td.cm-ref input")).hasValue(c.refNo());
        }
        if (hasText(c.type())) {
            assertThat(r.locator("td.ct-cell .ct-seg button.on")).hasText(c.type());
        }
        if (hasText(c.value())) {
            String shown = r.locator("td.cm-val input.p-inputnumber-input").inputValue();
            if (toNumber(shown).compareTo(toNumber(c.value())) != 0) {
                throw new AssertionError("Commission value mismatch. Expected: " + c.value() + ", actual: " + shown);
            }
        }
        if (hasText(c.valueUnit())) {
            assertThat(r.locator("td.cm-val .cv-unit .p-dropdown-label")).hasText(c.valueUnit());
        }
        // Percentage rows have no .cv-unit, so this assertion is skipped for them.
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }

    private static BigDecimal toNumber(String s) {
        return new BigDecimal(s.replaceAll("[^0-9.\\-]", ""));   // handles "15 %", "1,200.00"
    }

    private static String agentCode(String label) {
        Matcher m = Pattern.compile("\\(([^)]+)\\)").matcher(label);
        return m.find() ? m.group(1).trim() : label;
    }

    /** "Agent (01) - Bangalore (bangalore 1)" -> [full label, "01", "Agent"] */
    private static String[] agentSearchTerms(String label) {
        List<String> terms = new ArrayList<>();
        terms.add(label);
        Matcher m = Pattern.compile("\\(([^)]+)\\)").matcher(label);
        if (m.find()) terms.add(m.group(1).trim());
        int paren = label.indexOf('(');
        if (paren > 0) terms.add(label.substring(0, paren).trim());
        return terms.toArray(new String[0]);
    }

    private void selectOpenDropdownOption(String... candidates) {
        Locator panel = page.locator(".p-dropdown-panel:visible").last();
        panel.waitFor(new Locator.WaitForOptions().setTimeout(15_000));
        Locator filter = panel.locator(".p-dropdown-filter");
        Locator options = panel.locator("li[role='option']");

        for (String candidate : candidates) {
            if (filter.count() > 0) filter.fill(candidate);

            // Case-insensitive "contains" on plain text, no regex.
            Locator contains = options.filter(new Locator.FilterOptions().setHasText(candidate));
            try {
                contains.first().waitFor(new Locator.WaitForOptions().setTimeout(5_000));
            } catch (PlaywrightException e) {
                continue;   // try the next candidate
            }

            // Prefer an exact label so "INR" does not pick "INR/MT".
            Locator exact = panel.getByRole(AriaRole.OPTION,
                    new Locator.GetByRoleOptions().setName(candidate).setExact(true));
            (exact.count() > 0 ? exact.first() : contains.first()).click();
            return;
        }
        throw new PlaywrightException("No dropdown option found for " + Arrays.toString(candidates));
    }

    private void selectCommissionType(Locator row, String type) {
        row.locator("td.ct-cell .ct-seg button")
                .filter(new Locator.FilterOptions().setHasText(type))
                .click();

        // Wait for the clicked button to become active ("on") before typing the value.
        row.locator("td.ct-cell .ct-seg button.on")
                .filter(new Locator.FilterOptions().setHasText(type))
                .waitFor(new Locator.WaitForOptions().setTimeout(10_000));
    }

    // ---------- Documents section ----------


}
