
/*
 * register.js
 *
 * Handles the registration page.
 */

import { register } from "./auth.js";


// Get the existing HTML elements.
const registerForm = document.getElementById("register-form");

const fullNameInput = document.getElementById("full-name");

const emailInput = document.getElementById("email");

const phoneNumberInput = document.getElementById("phone-number");

const passwordInput = document.getElementById("password");

const confirmPasswordInput =
    document.getElementById("confirm-password");

const registerMessage =
    document.getElementById("register-message");

const registerButton =
    document.getElementById("register-submit");


// Set up the Show/Hide Password buttons used on this page.
function setupPasswordToggles() {

    const toggleButtons =
        document.querySelectorAll("[data-password-toggle]");

    toggleButtons.forEach(function(button) {

        const targetId = button.dataset.target;

        const targetInput = document.getElementById(targetId);

        if (!targetInput) {
            return;
        }

        button.addEventListener("click", function() {

            const isPasswordVisible =
                targetInput.type === "text";

            targetInput.type =
                isPasswordVisible ? "password" : "text";

            button.textContent =
                isPasswordVisible ? "Show" : "Hide";

            button.setAttribute(
                "aria-label",
                isPasswordVisible ? "Show password" : "Hide password"
            );

            button.setAttribute(
                "aria-pressed",
                String(!isPasswordVisible)
            );

        });

    });

}


// Initialize password visibility controls.
setupPasswordToggles();


// Disable automatic browser validation.
// We will perform validation ourselves using JavaScript.
registerForm.noValidate = true;


// Match the backend password limit (8 to 72 characters).
passwordInput.maxLength = 72;
confirmPasswordInput.maxLength = 72;


// Prevent multiple submissions at the same time.
let isSubmitting = false;


// Display a message on the registration page.
function showMessage(message) {

    registerMessage.textContent = message;
}


// Display an error below the relevant input.
function showFieldError(input, message) {

    const errorElement =
        document.getElementById(input.id + "-error");

    errorElement.textContent = message;

    input.setAttribute("aria-invalid", "true");
}


// Clear the field-specific error.
function clearInvalid(input) {

    const errorElement =
        document.getElementById(input.id + "-error");

    errorElement.textContent = "";

    input.removeAttribute("aria-invalid");
}


// Clear all field errors.
function clearAllFieldErrors() {

    clearInvalid(fullNameInput);
    clearInvalid(emailInput);
    clearInvalid(phoneNumberInput);
    clearInvalid(passwordInput);
    clearInvalid(confirmPasswordInput);
}


// Validate the registration form.
function validateRegistration(
    fullName,
    email,
    phoneNumber,
    password,
    confirmPassword
) {

    let isValid = true;


    // Check whether full name is empty.
    if (fullName.length === 0) {

        showFieldError(
            fullNameInput,
            "Please enter your full name."
        );

        isValid = false;

    } else if (fullName.length > 150) {

        showFieldError(
            fullNameInput,
            "Full name must not exceed 150 characters."
        );

        isValid = false;
    }


    // Check whether email is empty.
    if (email.length === 0) {

        showFieldError(
            emailInput,
            "Please enter your email address."
        );

        isValid = false;

    } else {

        // Check email format.
        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(email)) {

            showFieldError(
                emailInput,
                "Please enter a valid email address."
            );

            isValid = false;

        } else if (email.length > 150) {

            showFieldError(
                emailInput,
                "Email must not exceed 150 characters."
            );

            isValid = false;
        }
    }


    // Check phone number format.
    if (!/^[0-9]{10}$/.test(phoneNumber)) {

        showFieldError(
            phoneNumberInput,
            "Phone number must contain exactly 10 digits."
        );

        isValid = false;
    }


    // Check whether password is empty or only whitespace.
    if (password.trim().length === 0) {

        showFieldError(
            passwordInput,
            "Please enter your password."
        );

        isValid = false;

    } else if (password.length < 8) {

        showFieldError(
            passwordInput,
            "Password must contain at least 8 characters."
        );

        isValid = false;

    } else if (password.length > 72) {

        showFieldError(
            passwordInput,
            "Password must not exceed 72 characters."
        );

        isValid = false;
    }


    // Check whether confirmation is empty.
    if (confirmPassword.length === 0) {

        showFieldError(
            confirmPasswordInput,
            "Please confirm your password."
        );

        isValid = false;

    } else if (password !== confirmPassword) {

        // Check whether both passwords match exactly.
        showFieldError(
            confirmPasswordInput,
            "Passwords do not match."
        );

        isValid = false;
    }


    return isValid;
}


// Listen for form submission.
registerForm.addEventListener("submit", async function(event) {

    event.preventDefault();

    if (isSubmitting) {
        return;
    }


    // Read the form values.
    const fullName = fullNameInput.value.trim();

    const email = emailInput.value.trim();

    const phoneNumber = phoneNumberInput.value.trim();

    const password = passwordInput.value;

    const confirmPassword = confirmPasswordInput.value;


    // Update trimmed values.
    fullNameInput.value = fullName;
    emailInput.value = email;
    phoneNumberInput.value = phoneNumber;


    // Clear previous errors.
    clearAllFieldErrors();

    showMessage("");


    // Validate before contacting the backend.
    if (!validateRegistration(
        fullName,
        email,
        phoneNumber,
        password,
        confirmPassword
    )) {
        return;
    }


    // Start loading state.
    isSubmitting = true;

    registerButton.disabled = true;

    registerButton.textContent = "Creating account...";

    showMessage("");


    try {

        // Send the complete registration information.
        const result = await register({
            fullName: fullName,
            email: email,
            phoneNumber: phoneNumber,
            password: password
        });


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

        // Handle duplicate email or phone number.
        if (error.status === 409) {

            showMessage(
                "An account with this email or phone number already exists."
            );

        }

        // Handle backend validation errors.
        else if (error.status === 400) {

            if (error.validationErrors) {

                const validationErrors = error.validationErrors;

                if (validationErrors.fullName) {
                    showFieldError(
                        fullNameInput,
                        validationErrors.fullName
                    );
                }

                if (validationErrors.email) {
                    showFieldError(
                        emailInput,
                        validationErrors.email
                    );
                }

                if (validationErrors.phoneNumber) {
                    showFieldError(
                        phoneNumberInput,
                        validationErrors.phoneNumber
                    );
                }

                if (validationErrors.password) {
                    showFieldError(
                        passwordInput,
                        validationErrors.password
                    );
                }

                if (Object.keys(validationErrors).length === 0) {
                    showMessage(
                        "Please check your registration information."
                    );
                }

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


// Clear previous field errors when the user edits the form.
registerForm.addEventListener("input", function(event) {

    const input = event.target;

    if (
        input === fullNameInput ||
        input === emailInput ||
        input === phoneNumberInput ||
        input === passwordInput ||
        input === confirmPasswordInput
    ) {

        clearInvalid(input);

        showMessage("");
    }

});
