
/*
 * profile.js
 *
 * Handles the patient profile page.
 *
 * Features:
 * 1. Loads the logged-in user's profile.
 * 2. Displays existing profile information.
 * 3. Sets the DOB maximum date dynamically.
 * 4. Validates profile information.
 * 5. Updates profile information.
 * 6. Handles logout.
 */

import { apiRequest } from "./api.js";
import { logout } from "./auth.js";


// Get the existing HTML elements.
const profileForm = document.getElementById("profile-form");

const profileMessage =
    document.getElementById("profile-message");

const updateProfileButton =
    document.getElementById("update-profile-button");

const logoutButton =
    document.getElementById("logout-button");


// Profile input fields.
const fullNameInput =
    document.getElementById("full-name");

const emailInput =
    document.getElementById("email");

const phoneNumberInput =
    document.getElementById("phone-number");

const dateOfBirthInput =
    document.getElementById("date-of-birth");

const genderInput =
    document.getElementById("gender");

const bloodGroupInput =
    document.getElementById("blood-group");

const addressInput =
    document.getElementById("address");

const roleInput =
    document.getElementById("role");

const createdAtInput =
    document.getElementById("created-at");

const updatedAtInput =
    document.getElementById("updated-at");


// Prevent multiple profile update requests.
let isUpdating = false;


// Prevent multiple logout requests.
let isLoggingOut = false;


// Store the original button text.
const originalUpdateButtonText =
    updateProfileButton.textContent.trim() || "Save Changes";


// Store the original logout button text.
const originalLogoutButtonText =
    logoutButton.textContent.trim() || "Logout";


// Display a message on the profile page.
function showMessage(message) {

    profileMessage.textContent = message;
}


// Clear the profile message.
function clearMessage() {

    profileMessage.textContent = "";
}


// Mark an input as invalid.
function markInvalid(input) {

    input.setAttribute("aria-invalid", "true");

    input.focus();
}


// Clear the invalid state of an input.
function clearInvalid(input) {

    input.removeAttribute("aria-invalid");
}


// Clear invalid states from all editable fields.
function clearAllInvalidStates() {

    clearInvalid(fullNameInput);

    clearInvalid(phoneNumberInput);

    clearInvalid(dateOfBirthInput);

    clearInvalid(genderInput);

    clearInvalid(bloodGroupInput);

    clearInvalid(addressInput);
}


// Set the maximum selectable date of birth dynamically.
function setDateOfBirthMaximum() {

    const today = new Date();

    // Use the local calendar date rather than UTC.
    const yesterday = new Date(
        today.getFullYear(),
        today.getMonth(),
        today.getDate() - 1
    );

    // Format the date as YYYY-MM-DD.
    const year = yesterday.getFullYear();

    const month = String(
        yesterday.getMonth() + 1
    ).padStart(2, "0");

    const day = String(
        yesterday.getDate()
    ).padStart(2, "0");

    const maximumDate = `${year}-${month}-${day}`;

    // Set the maximum selectable DOB.
    dateOfBirthInput.max = maximumDate;
}


// Format account timestamps for display.
function formatDateTime(dateTime) {

    if (!dateTime) {
        return "Not available";
    }

    const date = new Date(dateTime);

    // Check whether the supplied date is valid.
    if (Number.isNaN(date.getTime())) {
        return "Not available";
    }

    return date.toLocaleString("en-IN", {
        day: "2-digit",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
        hour12: true
    });
}


// Display the user's profile information.
function populateProfile(profile) {

    // Personal information.
    fullNameInput.value = profile.fullName || "";

    emailInput.value = profile.email || "";

    phoneNumberInput.value = profile.phoneNumber || "";

    dateOfBirthInput.value = profile.dateOfBirth || "";

    genderInput.value = profile.gender || "";

    bloodGroupInput.value = profile.bloodGroup || "";

    addressInput.value = profile.address || "";


    // Read-only account information.
    roleInput.value = profile.role || "";

    createdAtInput.textContent =
        formatDateTime(profile.createdAt);

    updatedAtInput.textContent =
        formatDateTime(profile.updatedAt);
}


// Validate profile information before updating.
function validateProfile() {

    const fullName = fullNameInput.value.trim();

    const phoneNumber = phoneNumberInput.value.trim();

    const dateOfBirth = dateOfBirthInput.value;


    // Check whether full name is empty.
    if (fullName.length === 0) {

        showMessage("Please enter your full name.");

        markInvalid(fullNameInput);

        return false;
    }


    // Check maximum full name length.
    if (fullName.length > 150) {

        showMessage(
            "Full name must not exceed 150 characters."
        );

        markInvalid(fullNameInput);

        return false;
    }


    // Check whether phone number is empty.
    if (phoneNumber.length === 0) {

        showMessage("Please enter your phone number.");

        markInvalid(phoneNumberInput);

        return false;
    }


    // Check that the phone number contains exactly 10 digits.
    const phonePattern = /^[0-9]{10}$/;

    if (!phonePattern.test(phoneNumber)) {

        showMessage(
            "Phone number must contain exactly 10 digits."
        );

        markInvalid(phoneNumberInput);

        return false;
    }


    // Check the date of birth if provided.
    if (dateOfBirth) {

        const maximumDate = dateOfBirthInput.max;

        if (dateOfBirth > maximumDate) {

            showMessage(
                "Date of birth must be earlier than today."
            );

            markInvalid(dateOfBirthInput);

            return false;
        }
    }


    // Check maximum address length.
    if (addressInput.value.length > 255) {

        showMessage(
            "Address must not exceed 255 characters."
        );

        markInvalid(addressInput);

        return false;
    }


    // All validations passed.
    return true;
}


// Load the logged-in user's profile.
async function loadProfile() {

    showMessage("Loading profile information...");

    updateProfileButton.disabled = true;


    try {

        // Request the current user's profile from Spring Boot.
        const response = await apiRequest("/users/me", {
            method: "GET"
        });


        // Extract profile information from ApiResponse.
        const profile = response.data;


        // Check whether profile information exists.
        if (!profile) {

            showMessage(
                "Profile information could not be retrieved."
            );

            return;
        }


        // Display profile information.
        populateProfile(profile);

        clearMessage();


    } catch (error) {

        // Handle unauthenticated requests.
        if (error.status === 401) {

            showMessage(
                "Your session is not authenticated. Please log in again."
            );

            window.location.href = "../auth/login.html";

            return;
        }


        // Handle missing profile information.
        if (error.status === 404) {

            showMessage(
                "Profile information was not found."
            );

            return;
        }


        // Handle unexpected errors.
        showMessage(
            error.message ||
            "Unable to load profile information. Please try again."
        );


    } finally {

        updateProfileButton.disabled = false;
    }

}


// Update the logged-in user's profile.
async function updateProfile() {

    // Prevent multiple update requests.
    if (isUpdating) {
        return;
    }


    // Clear previous validation indicators.
    clearAllInvalidStates();

    clearMessage();


    // Validate the profile information.
    if (!validateProfile()) {
        return;
    }


    // Prepare the profile update request.
    const profileData = {

        fullName: fullNameInput.value.trim(),

        phoneNumber: phoneNumberInput.value.trim(),

        dateOfBirth: dateOfBirthInput.value || null,

        gender: genderInput.value || null,

        bloodGroup: bloodGroupInput.value || null,

        address: addressInput.value.trim()

    };


    // Start loading state.
    isUpdating = true;

    updateProfileButton.disabled = true;

    updateProfileButton.textContent = "Saving Changes...";


    try {

        // Send the profile update request.
        const response = await apiRequest("/users/me", {

            method: "PATCH",

            body: profileData

        });


        // Extract updated profile information.
        const updatedProfile = response.data;


        // Update the displayed profile information.
        if (updatedProfile) {

            populateProfile(updatedProfile);
        }


        // Display success message.
        showMessage(
            response.message ||
            "Profile updated successfully."
        );


    } catch (error) {

        // Handle duplicate phone number.
        if (error.status === 409) {

            showMessage(
                "This phone number is already registered."
            );
        }

        // Handle validation errors from Spring Boot.
        else if (error.status === 400) {

            if (error.validationErrors) {

                const validationMessages =
                    Object.values(error.validationErrors);

                showMessage(
                    validationMessages.join(". ")
                );

            } else {

                showMessage(
                    error.message ||
                    "Please check your profile information."
                );
            }
        }

        // Handle unauthenticated requests.
        else if (error.status === 401) {

            showMessage(
                "Your session has expired. Please log in again."
            );

            window.location.href = "../auth/login.html";
        }

        // Handle unexpected server errors.
        else if (error.status >= 500) {

            showMessage(
                "The server encountered a problem. Please try again later."
            );
        }

        // Handle network and other errors.
        else {

            showMessage(
                error.message ||
                "Unable to update your profile. Please try again."
            );
        }


    } finally {

        // Restore the update button.
        isUpdating = false;

        updateProfileButton.disabled = false;

        updateProfileButton.textContent =
            originalUpdateButtonText;
    }

}


// Handle profile form submission.
profileForm.addEventListener("submit", async function(event) {

    // Prevent normal HTML form submission.
    event.preventDefault();

    await updateProfile();

});


// Handle changes in profile fields.
profileForm.addEventListener("input", function(event) {

    const input = event.target;

    // Clear the invalid state of the edited field.
    if (
        input === fullNameInput ||
        input === phoneNumberInput ||
        input === dateOfBirthInput ||
        input === genderInput ||
        input === bloodGroupInput ||
        input === addressInput
    ) {

        clearInvalid(input);

        clearMessage();
    }

});


// Handle logout.
logoutButton.addEventListener("click", async function() {

    // Prevent multiple logout requests.
    if (isLoggingOut) {
        return;
    }


    // Start loading state.
    isLoggingOut = true;

    logoutButton.disabled = true;

    logoutButton.textContent = "Logging out...";

    clearMessage();


    try {

        // Reuse the existing logout function from auth.js.
        await logout();


        // Backend clears the HttpOnly accessToken cookie.
        window.location.href = "../auth/login.html";


    } catch (error) {

        // Display logout failure.
        showMessage(
            error.message ||
            "Logout failed. Please try again."
        );


    } finally {

        // Restore button after failure.
        if (profileMessage.textContent) {

            isLoggingOut = false;

            logoutButton.disabled = false;

            logoutButton.textContent =
                originalLogoutButtonText;
        }

    }

});


// Initialize the profile page.
function initializeProfilePage() {

    // Set the DOB maximum date before loading the profile.
    setDateOfBirthMaximum();

    // Load the logged-in user's profile.
    loadProfile();

}


// Start the profile page.
initializeProfilePage();
