
/*
 * dashboard.js
 *
 * Initializes shared dashboard behaviour:
 * 1. Verifies authentication with the backend.
 * 2. Initializes role-specific navigation.
 * 3. Handles logout.
 */

import { logout } from "./auth.js";
import { initializeNavigation } from "./navigation.js";
import { checkAuthentication } from "./auth-guard.js";


// Get the dashboard content.
const dashboardMain = document.querySelector("main");


// Keep the dashboard hidden until authentication is verified.
dashboardMain.hidden = true;


// Verify authentication before displaying the dashboard.
async function initializeDashboard() {

    const authenticationState = await checkAuthentication();


    // Redirect unauthenticated users to login.
    if (
        authenticationState.verified &&
        !authenticationState.authenticated
    ) {

        window.location.replace("../auth/login.html");

        return;
    }


    // Do not display protected content if authentication
    // could not be verified because of a network/server error.
    if (!authenticationState.verified) {

        document.body.innerHTML = `
            <main class="container">
                <h1>Unable to verify your session</h1>
                <p>
                    ${authenticationState.message ||
                    "Please check your backend connection and try again."}
                </p>
                <a href="../auth/login.html">Go to Login</a>
            </main>
        `;

        return;
    }


    // Authentication successful.
    dashboardMain.hidden = false;


    // Initialize the existing navigation.
    initializeNavigation();


    // Initialize logout functionality.
    initializeLogout();
}


// Handle logout.
function initializeLogout() {

    const logoutButton =
        document.getElementById("logout-button");


    if (!logoutButton) {
        return;
    }


    let isLoggingOut = false;

    const originalButtonText =
        logoutButton.textContent.trim() || "Logout";

    let logoutMessage = null;


    function showLogoutError(message) {

        if (!logoutMessage) {

            logoutMessage = document.createElement("p");

            logoutMessage.setAttribute("role", "alert");

            logoutMessage.setAttribute("aria-live", "assertive");

            logoutButton.insertAdjacentElement(
                "afterend",
                logoutMessage
            );
        }

        logoutMessage.textContent = message;
    }


    logoutButton.addEventListener("click", async function() {

        if (isLoggingOut) {
            return;
        }

        isLoggingOut = true;

        logoutButton.disabled = true;

        logoutButton.textContent = "Logging out...";


        if (logoutMessage) {
            logoutMessage.textContent = "";
        }


        try {

            await logout();

            window.location.replace("../auth/login.html");


        } catch (error) {

            showLogoutError(
                error.message ||
                "Logout failed. Please check your connection and try again."
            );

        } finally {

            if (logoutMessage && logoutMessage.textContent) {

                isLoggingOut = false;

                logoutButton.disabled = false;

                logoutButton.textContent = originalButtonText;
            }
        }

    });

}


// Start dashboard initialization.
initializeDashboard();
