/*
 * login.js
 *
 * Handles the login page.
 */

import { login } from "./auth.js";


// Get the existing HTML elements.
const loginForm = document.getElementById("login-form");

const emailInput = document.getElementById("email");

const passwordInput = document.getElementById("password");

const loginMessage =
    document.getElementById("login-message");

const loginButton =
    document.getElementById("login-submit");


// Set up the Show/Hide Password buttons used on this page.
function setupPasswordToggles() {

    const toggleButtons =
        document.querySelectorAll("[data-password-toggle]");

    toggleButtons.forEach(function(button) {

        const targetId = button.dataset.target;

        const targetInput = document.getElementById(targetId);

        // Skip the toggle if its target input does not exist.
        if (!targetInput) {
            return;
        }

        button.addEventListener("click", function() {

            const isPasswordVisible =
                targetInput.type === "text";

            // Switch between hidden and visible password.
            targetInput.type = isPasswordVisible ? "password" : "text";

            // Update the button's visible text and accessibility state.
            button.textContent = isPasswordVisible ? "Show" : "Hide";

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


// The backend accepts login passwords up to 72 characters.
// Remove the old HTML minimum of 8 and maximum of 15.
passwordInput.removeAttribute("minlength");

passwordInput.maxLength = 72;


// Perform our own form validation.
loginForm.noValidate = true;


// Prevent multiple simultaneous login requests.
let isSubmitting = false;


// Display a message on the login page.
function showMessage(message) {

    loginMessage.textContent = message;
}


// Mark an input as invalid.
function markInvalid(input) {

    input.setAttribute("aria-invalid", "true");

    input.focus();
}


// Clear the invalid state.
function clearInvalid(input) {

    input.removeAttribute("aria-invalid");
}


// Validate login information.
function validateLogin(email, password) {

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


    // Check whether password is empty.
    if (password.trim().length === 0) {

        showMessage("Please enter your password.");

        markInvalid(passwordInput);

        return false;
    }


    // Check maximum password length.
    if (password.length > 72) {

        showMessage("Password must not exceed 72 characters.");

        markInvalid(passwordInput);

        return false;
    }


    // All validations passed.
    return true;
}


// Redirect users according to their backend-provided role.
function redirectByRole(role) {

    const dashboardPaths = {

        PATIENT: "../patient/dashboard.html",

        DOCTOR: "../doctor/dashboard.html",

        RECEPTIONIST: "../receptionist/receptionist.html",

        ADMIN: "../admin/dashboard.html"

    };


    // Find the dashboard belonging to this role.
    const destination = dashboardPaths[role];


    // Do not redirect if the backend returns an unknown role.
    if (!destination) {

        showMessage(
            "Login successful, but the dashboard could not be identified."
        );

        return;
    }


    // Navigate to the appropriate dashboard.
    window.location.href = destination;
}


// Listen for login form submission.
loginForm.addEventListener("submit", async function(event) {

    // Prevent normal HTML form submission.
    event.preventDefault();


    // Prevent another request while login is processing.
    if (isSubmitting) {
        return;
    }


    // Read the values entered by the user.
    const email = emailInput.value.trim();

    const password = passwordInput.value;


    // Update the email field with its trimmed value.
    emailInput.value = email;


    // Clear previous invalid indicators.
    clearInvalid(emailInput);

    clearInvalid(passwordInput);


    // Validate before sending a request.
    if (!validateLogin(email, password)) {
        return;
    }


    // Start loading state.
    isSubmitting = true;

    loginButton.disabled = true;

    loginButton.textContent = "Logging in...";

    showMessage("");


    try {

        // Call the login function from auth.js.
        const result = await login(email, password);


        // Get the authenticated user's information.
        const user = result.data;


        // Check whether user information exists.
        if (!user || !user.role) {

            showMessage(
                "Login response was incomplete. Please contact support."
            );

            return;
        }


        // Redirect using the role returned by Spring Boot.
        redirectByRole(user.role);


    } catch (error) {

        // Handle incorrect email or password.
        if (error.status === 401) {

            showMessage(
                "Incorrect email or password. Please try again."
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
                    "Please check your email and password."
                );
            }
        }

        // Handle unexpected backend errors.
        else if (error.status >= 500) {

            showMessage(
                "The server encountered a problem. Please try again later."
            );
        }

        // Handle network, CSRF and other errors.
        else {

            showMessage(
                error.message ||
                "Login failed. Please try again."
            );
        }


    } finally {

        // Restore the login button.
        isSubmitting = false;

        loginButton.disabled = false;

        loginButton.textContent = "Login";
    }

});


// Clear previous errors when the user edits the form.
loginForm.addEventListener("input", function(event) {

    const input = event.target;

    if (input === emailInput || input === passwordInput) {

        clearInvalid(input);

        showMessage("");
    }

});
