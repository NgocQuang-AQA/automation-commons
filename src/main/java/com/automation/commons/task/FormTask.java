package com.automation.commons.task;

import com.automation.commons.ui.CommonTargets;
import com.automation.commons.ui.Target;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.Map;

/**
 * Task for handling form operations
 */
public class FormTask extends BaseTask {
    
    public FormTask(WebDriver driver) {
        super(driver);
    }
    
    /**
     * Fill a text input field by name
     * @param fieldName The name attribute of the input field
     * @param value The value to enter
     */
    public void fillInputByName(String fieldName, String value) {
        logger.info("Filling input field '{}' with value: {}", fieldName, value);
        type(CommonTargets.INPUT_BY_NAME, value, fieldName);
    }
    
    /**
     * Fill a text input field by ID
     * @param fieldId The ID of the input field
     * @param value The value to enter
     */
    public void fillInputById(String fieldId, String value) {
        logger.info("Filling input field with ID '{}' with value: {}", fieldId, value);
        type(CommonTargets.INPUT_BY_ID, value, fieldId);
    }
    
    /**
     * Fill a textarea by name
     * @param textareaName The name attribute of the textarea
     * @param value The value to enter
     */
    public void fillTextarea(String textareaName, String value) {
        logger.info("Filling textarea '{}' with value: {}", textareaName, value);
        type(CommonTargets.TEXTAREA_BY_NAME, value, textareaName);
    }
    
    /**
     * Select dropdown option by text
     * @param selectName The name attribute of the select element
     * @param optionText The visible text of the option to select
     */
    public void selectDropdownByText(String selectName, String optionText) {
        logger.info("Selecting option '{}' from dropdown '{}'", optionText, selectName);
        selectByText(CommonTargets.SELECT_BY_NAME, optionText, selectName);
    }
    
    /**
     * Select dropdown option by value
     * @param selectName The name attribute of the select element
     * @param optionValue The value of the option to select
     */
    public void selectDropdownByValue(String selectName, String optionValue) {
        logger.info("Selecting option with value '{}' from dropdown '{}'", optionValue, selectName);
        selectByValue(CommonTargets.SELECT_BY_NAME, optionValue, selectName);
    }
    
    /**
     * Check a checkbox by name
     * @param checkboxName The name attribute of the checkbox
     */
    public void checkCheckbox(String checkboxName) {
        logger.info("Checking checkbox: {}", checkboxName);
        WebElement checkbox = CommonTargets.CHECKBOX_BY_NAME.of(checkboxName).findElement(driver);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }
    
    /**
     * Uncheck a checkbox by name
     * @param checkboxName The name attribute of the checkbox
     */
    public void uncheckCheckbox(String checkboxName) {
        logger.info("Unchecking checkbox: {}", checkboxName);
        WebElement checkbox = CommonTargets.CHECKBOX_BY_NAME.of(checkboxName).findElement(driver);
        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }
    
    /**
     * Select a radio button by name and value
     * @param radioName The name attribute of the radio button group
     * @param radioValue The value of the radio button to select
     */
    public void selectRadioButton(String radioName, String radioValue) {
        logger.info("Selecting radio button '{}' with value: {}", radioName, radioValue);
        Target radioTarget = Target.createTarget("Radio button", "//input[@type='radio' and @name='" + radioName + "' and @value='" + radioValue + "']");
        click(radioTarget);
    }
    
    /**
     * Submit a form by clicking submit button
     */
    public void submitForm() {
        logger.info("Submitting form");
        click(CommonTargets.SUBMIT_BUTTON);
    }
    
    /**
     * Click save button
     */
    public void clickSave() {
        logger.info("Clicking save button");
        click(CommonTargets.SAVE_BUTTON);
    }
    
    /**
     * Click cancel button
     */
    public void clickCancel() {
        logger.info("Clicking cancel button");
        click(CommonTargets.CANCEL_BUTTON);
    }
    
    /**
     * Click delete button
     */
    public void clickDelete() {
        logger.info("Clicking delete button");
        click(CommonTargets.DELETE_BUTTON);
    }
    
    /**
     * Fill multiple form fields at once
     * @param fieldValues Map of field names to values
     */
    public void fillForm(Map<String, String> fieldValues) {
        logger.info("Filling form with {} fields", fieldValues.size());
        for (Map.Entry<String, String> entry : fieldValues.entrySet()) {
            fillInputByName(entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * Get form error message
     * @return The error message text, or null if no error
     */
    public String getErrorMessage() {
        if (isPresent(CommonTargets.FORM_ERROR_MESSAGE)) {
            return getText(CommonTargets.FORM_ERROR_MESSAGE);
        }
        return null;
    }
    
    /**
     * Get form success message
     * @return The success message text, or null if no success message
     */
    public String getSuccessMessage() {
        if (isPresent(CommonTargets.FORM_SUCCESS_MESSAGE)) {
            return getText(CommonTargets.FORM_SUCCESS_MESSAGE);
        }
        return null;
    }
    
    /**
     * Check if form has validation errors
     * @return true if error message is present, false otherwise
     */
    public boolean hasErrors() {
        return isPresent(CommonTargets.FORM_ERROR_MESSAGE);
    }
    
    /**
     * Check if form submission was successful
     * @return true if success message is present, false otherwise
     */
    public boolean isSubmissionSuccessful() {
        return isPresent(CommonTargets.FORM_SUCCESS_MESSAGE);
    }
    
    /**
     * Clear all form fields in a form
     * @param formId The ID of the form
     */
    public void clearForm(String formId) {
        logger.info("Clearing all fields in form: {}", formId);
        // This would require more complex logic to find all input elements within the form
        // and clear them individually
    }
}