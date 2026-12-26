
/*
 * register.js
 *
 * Handles the registration page.
 */

import { register } from "./auth.js";


// Get the existing HTML elements.
const registerForm = document.getElementById("register-form");

const emailInput = document.getElementById("email");

const passwordInput = document.getElementById("password");

const confirmPasswordInput =
    document.getElementById("confirm-password");

const registerMessage =
    document.getElementById("register-message");

const registerButton =
    document.getElementById("register-submit");


// Disable automatic browser validation.
// We will perform validation ourselves using JavaScript.
registerForm.noValidate = true;


// Prevent multiple submissions at the same time.
let isSubmitting = false;


// Display a message on the registration page.
function showMessage(message) {

    registerMessage.textContent = message;
}


// Mark a field as invalid.
function markInvalid(input) {

    input.setAttribute("aria-invalid", "true");

    input.focus();
}


// Clear the invalid state of a field.
function clearInvalid(input) {

    input.removeAttribute("aria-invalid");
}


// Validate the registration form.
function validateRegistration(email, password, confirmPassword) {

    // Check whether email is empty.
    if (email.length === 0) {

        showMessage("Please enter your email address.");

        markInvalid(emailInput);

        return false;
    }


    // Check email format.
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!emailPattern.test(email)) {

        showMessage("Please enter a valid email address.");

        markInvalid(emailInput);

        return false;
    }


    // Check maximum email length.
    if (email.length > 150) {

        showMessage("Email must not exceed 150 characters.");

        markInvalid(emailInput);

        return false;
    }


    // Check whether password is empty or only whitespace.
    if (password.trim().length === 0) {

        showMessage("Please enter your password.");

        markInvalid(passwordInput);

        return false;
    }


    // Check minimum password length.
    if (password.length < 8) {

        showMessage("Password must contain at least 8 characters.");

        markInvalid(passwordInput);

        return false;
    }


    // Check maximum password length.
    if (password.length > 15) {

        showMessage("Password must not exceed 15 characters.");

        markInvalid(passwordInput);

        return false;
    }


    // Check whether confirmation is empty.
    if (confirmPassword.length === 0) {

        showMessage("Please confirm your password.");

        markInvalid(confirmPasswordInput);

        return false;
    }


    // Check whether both passwords match exactly.
    if (password !== confirmPassword) {

        showMessage("Passwords do not match.");

        markInvalid(confirmPasswordInput);

        return false;
    }


    // All validations passed.
    return true;
}


// Listen for form submission.
registerForm.addEventListener("submit", async function(event) {

    // Prevent the browser from submitting the form normally.
    event.preventDefault();

    // Stop another submission if one is already running.
    if (isSubmitting) {
        return;
    }


    // Read the form values.
    const email = emailInput.value.trim();

    const password = passwordInput.value;

    const confirmPassword = confirmPasswordInput.value;


    // Update the email field with its trimmed value.
    emailInput.value = email;


    // Clear previous invalid field indicators.
    clearInvalid(emailInput);

    clearInvalid(passwordInput);

    clearInvalid(confirmPasswordInput);


    // Validate before contacting the backend.
    if (!validateRegistration(email, password, confirmPassword)) {
        return;
    }


    // Start loading state.
    isSubmitting = true;

    registerButton.disabled = true;

    registerButton.textContent = "Creating account...";

    showMessage("");


    try {

        // Call the reusable registration function from auth.js.
        const result = await register(email, password);


        // Display the backend success message.
        showMessage(
            result.message || "Registration successful."
        );


        // Registration automatically creates the authentication cookie.
        // Public registration always creates a PATIENT account.
        window.setTimeout(function() {

            window.location.href = "../patient/dashboard.html";

        }, 1200);


    } catch (error) {

        // Handle duplicate email.
        if (error.status === 409) {

            showMessage(
                "An account with this email already exists."
            );

        }

        // Handle backend validation errors.
        else if (error.status === 400) {

            if (error.validationErrors) {

                const validationMessages =
                    Object.values(error.validationErrors);

                showMessage(validationMessages.join(". "));

            } else {

                showMessage(
                    "Please check your registration information."
                );
            }
        }

        // Handle unexpected server errors.
        else if (error.status >= 500) {

            showMessage(
                "The server encountered a problem. Please try again later."
            );

        }

        // Handle network, CSRF and other errors.
        else {

            showMessage(
                error.message ||
                "Registration failed. Please try again."
            );
        }


    } finally {

        // Restore the submit button.
        isSubmitting = false;

        registerButton.disabled = false;

        registerButton.textContent = "Register";
    }

});


// Clear previous messages when the user edits the form.
registerForm.addEventListener("input", function(event) {

    const input = event.target;

    if (input === emailInput ||
        input === passwordInput ||
        input === confirmPasswordInput) {

        clearInvalid(input);

        showMessage("");
    }

});
