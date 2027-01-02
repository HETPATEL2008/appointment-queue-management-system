
/*
 * auth.js
 *
 * Contains reusable authentication functions.
 *
 * All HTTP communication is handled by api.js.
 */

import { apiRequest } from "./api.js";


/*
 * REGISTER
 *
 * Accepts the complete registration information.
 * Sends a registration request to Spring Boot.
 */
export async function register(registrationData) {

    return await apiRequest("/auth/register", {

        method: "POST",

        body: {
            fullName: registrationData.fullName,
            email: registrationData.email,
            phoneNumber: registrationData.phoneNumber,
            password: registrationData.password
        }

    });
}


/*
 * LOGIN
 *
 * Accepts an email and password.
 * Sends a login request to Spring Boot.
 */
export async function login(email, password) {

    return await apiRequest("/auth/login", {

        method: "POST",

        body: {
            email: email,
            password: password
        }

    });
}


/*
 * LOGOUT
 *
 * Requests Spring Boot to clear the HttpOnly JWT cookie.
 */
export async function logout() {

    return await apiRequest("/auth/logout", {

        method: "POST"

    });
}
