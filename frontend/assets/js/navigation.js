
/*
 * navigation.js
 *
 * Initializes the navigation already present in each dashboard page.
 *
 * Each dashboard HTML file already contains its own role-specific
 * navigation. This file does not invent or add links.
 */

// The real dashboard paths, relative to a dashboard page.
const DASHBOARD_PATHS = {
    PATIENT: "../../pages/patient/dashboard.html",
    DOCTOR: "../../pages/doctor/dashboard.html",
    RECEPTIONIST: "../../pages/receptionist/receptionist.html",
    ADMIN: "../../pages/admin/dashboard.html"
};


// These labels already exist in the supplied HTML files.
const NAVIGATION_LABELS = {
    "Patient navigation": "PATIENT",
    "Doctor navigation": "DOCTOR",
    "Receptionist navigation": "RECEPTIONIST",
    "Admin navigation": "ADMIN"
};


/*
 * Returns the dashboard path for a known role.
 *
 * Returns null if the role is not supported.
 */
export function getDashboardPath(role) {

    return DASHBOARD_PATHS[role] || null;
}


/*
 * Initializes the navigation already written in the HTML.
 */
export function initializeNavigation() {

    // Find the existing navigation element.
    const navigation = document.querySelector(
        "header nav[aria-label]"
    );

    // Do nothing if the page has no navigation element.
    if (!navigation) {
        return null;
    }

    // Read the existing navigation label.
    const navigationLabel =
        navigation.getAttribute("aria-label");

    // Identify the page's presentation role.
    const pageRole = NAVIGATION_LABELS[navigationLabel];

    // Do not guess if the label is unknown.
    if (!pageRole) {
        return null;
    }

    // Find the existing Dashboard link.
    const dashboardLink =
        navigation.querySelector('a[href="#welcome"]');

    // Mark the Dashboard link as the current page.
    if (dashboardLink) {
        dashboardLink.setAttribute("aria-current", "page");
    }

    // This is the page's presentation role,
    // not proof of the visitor's authenticated identity.
    return pageRole;
}
