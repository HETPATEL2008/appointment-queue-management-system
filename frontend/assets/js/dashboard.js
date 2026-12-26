
/*
 * dashboard.js
 *
 * Initializes shared dashboard behaviour:
 * 1. Existing role-specific navigation.
 * 2. A clear indication that authentication cannot yet be verified.
 * 3. Logout using the existing auth.js function.
 */

import { logout } from "./auth.js";
import { initializeNavigation } from "./navigation.js";
import { checkAuthentication } from "./auth-guard.js";


// Initialize the navigation already present in this dashboard.
initializeNavigation();


// Ask auth-guard.js what the frontend can verify.
const authenticationState = checkAuthentication();


// This message is for developers in the browser console.
// It does not claim that the user is logged out.
if (!authenticationState.verified) {
    console.info(authenticationState.message);
}


// Find the existing logout button used by all four dashboards.
const logoutButton = document.getElementById("logout-button");


// Handle pages where a logout button is not present.
if (logoutButton) {

    // Prevent two logout requests from running at the same time.
    let isLoggingOut = false;

    // Remember the original button text.
    const originalButtonText =
        logoutButton.textContent.trim() || "Logout";

    // This message element is created only if logout fails.
    let logoutMessage = null;


    /*
     * Displays a useful logout error.
     */
    function showLogoutError(message) {

        // Create the message paragraph the first time it is needed.
        if (!logoutMessage) {

            logoutMessage = document.createElement("p");

            logoutMessage.setAttribute("role", "alert");

            logoutMessage.setAttribute("aria-live", "assertive");

            // Place it immediately after the existing button.
            logoutButton.insertAdjacentElement(
                "afterend",
                logoutMessage
            );
        }

        // Display text safely.
        logoutMessage.textContent = message;
    }


    /*
     * Send the logout request when the user clicks the button.
     */
    logoutButton.addEventListener("click", async function() {

        // Ignore another click while logout is running.
        if (isLoggingOut) {
            return;
        }

        isLoggingOut = true;

        // Show the loading state.
        logoutButton.disabled = true;

        logoutButton.textContent = "Logging out...";

        // Clear any previous error.
        if (logoutMessage) {
            logoutMessage.textContent = "";
        }


        try {

            // Reuse the existing logout function from auth.js.
            await logout();

            // Spring Boot clears the HttpOnly cookie.
            // JavaScript does not delete the cookie itself.
            window.location.href = "../auth/login.html";


        } catch (error) {

            // Keep the user on the dashboard if logout fails.
            showLogoutError(
                error.message ||
                "Logout failed. Please check your connection and try again."
            );

        } finally {

            // Restore the button after a failed request.
            if (logoutMessage && logoutMessage.textContent) {

                isLoggingOut = false;

                logoutButton.disabled = false;

                logoutButton.textContent = originalButtonText;
            }
        }

    });

}
