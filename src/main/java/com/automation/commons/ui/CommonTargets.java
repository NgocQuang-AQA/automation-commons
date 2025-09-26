package com.automation.commons.ui;

/**
 * Common UI targets for web automation
 */
public class CommonTargets {
    
    // Button targets
    public static final Target GENERIC_BUTTON = Target.createTarget("{0} button", "//button[contains(text(), '{0}')]");
    public static final Target BUTTON_BY_ID = Target.createTarget("{0} button by ID", "//button[@id='{0}']");
    public static final Target BUTTON_BY_CLASS = Target.createTarget("{0} button by class", "//button[contains(@class, '{0}')]");
    public static final Target SUBMIT_BUTTON = Target.createTarget("Submit button", "//button[@type='submit'] | //input[@type='submit']");
    public static final Target CANCEL_BUTTON = Target.createTarget("Cancel button", "//button[contains(text(), 'Cancel') or contains(text(), 'Hủy')]");
    public static final Target SAVE_BUTTON = Target.createTarget("Save button", "//button[contains(text(), 'Save') or contains(text(), 'Lưu')]");
    public static final Target DELETE_BUTTON = Target.createTarget("Delete button", "//button[contains(text(), 'Delete') or contains(text(), 'Xóa')]");
    
    // Input targets
    public static final Target INPUT_BY_NAME = Target.createTarget("{0} input by name", "//input[@name='{0}']");
    public static final Target INPUT_BY_ID = Target.createTarget("{0} input by ID", "//input[@id='{0}']");
    public static final Target INPUT_BY_PLACEHOLDER = Target.createTarget("{0} input by placeholder", "//input[@placeholder='{0}']");
    public static final Target TEXTAREA_BY_NAME = Target.createTarget("{0} textarea by name", "//textarea[@name='{0}']");
    
    // Link targets
    public static final Target LINK_BY_TEXT = Target.createTarget("{0} link", "//a[contains(text(), '{0}')]");
    public static final Target LINK_BY_HREF = Target.createTarget("{0} link by href", "//a[contains(@href, '{0}')]");
    
    // Dropdown/Select targets
    public static final Target SELECT_BY_NAME = Target.createTarget("{0} select by name", "//select[@name='{0}']");
    public static final Target SELECT_OPTION = Target.createTarget("{0} option in {1} select", "//select[@name='{1}']//option[contains(text(), '{0}')]");
    
    // Checkbox and Radio targets
    public static final Target CHECKBOX_BY_NAME = Target.createTarget("{0} checkbox", "//input[@type='checkbox' and @name='{0}']");
    public static final Target RADIO_BY_NAME = Target.createTarget("{0} radio button", "//input[@type='radio' and @name='{0}']");
    public static final Target RADIO_BY_VALUE = Target.createTarget("{0} radio by value", "//input[@type='radio' and @value='{0}']");
    
    // Table targets
    public static final Target TABLE_CELL = Target.createTarget("Cell at row {0} column {1}", "//table//tr[{0}]//td[{1}]");
    public static final Target TABLE_ROW_BY_TEXT = Target.createTarget("Row containing {0}", "//table//tr[contains(., '{0}')]");
    
    // Modal/Dialog targets
    public static final Target MODAL_DIALOG = Target.createTarget("Modal dialog", "//div[contains(@class, 'modal') or contains(@class, 'dialog')]");
    public static final Target MODAL_CLOSE_BUTTON = Target.createTarget("Modal close button", "//div[contains(@class, 'modal')]//button[contains(@class, 'close') or contains(text(), '×')]");
    
    // Navigation targets
    public static final Target NAV_MENU_ITEM = Target.createTarget("{0} menu item", "//nav//a[contains(text(), '{0}') or contains(@title, '{0}')]");
    public static final Target BREADCRUMB_ITEM = Target.createTarget("{0} breadcrumb", "//nav[contains(@class, 'breadcrumb')]//a[contains(text(), '{0}')]");
    
    // Form targets
    public static final Target FORM_BY_ID = Target.createTarget("{0} form", "//form[@id='{0}']");
    public static final Target FORM_ERROR_MESSAGE = Target.createTarget("Form error message", "//div[contains(@class, 'error') or contains(@class, 'alert-danger')]");
    public static final Target FORM_SUCCESS_MESSAGE = Target.createTarget("Form success message", "//div[contains(@class, 'success') or contains(@class, 'alert-success')]");
    
    // Loading and status targets
    public static final Target LOADING_SPINNER = Target.createTarget("Loading spinner", "//div[contains(@class, 'loading') or contains(@class, 'spinner')]");
    public static final Target PROGRESS_BAR = Target.createTarget("Progress bar", "//div[contains(@class, 'progress')]");
    
    // Generic targets
    public static final Target ELEMENT_BY_TEXT = Target.createTarget("Element containing {0}", "//*[contains(text(), '{0}')]");
    public static final Target ELEMENT_BY_ID = Target.createTarget("{0} element by ID", "//*[@id='{0}']");
    public static final Target ELEMENT_BY_CLASS = Target.createTarget("{0} element by class", "//*[contains(@class, '{0}')]");
    public static final Target ELEMENT_BY_ATTRIBUTE = Target.createTarget("{0} element by {1} attribute", "//*[@{1}='{0}']");
}