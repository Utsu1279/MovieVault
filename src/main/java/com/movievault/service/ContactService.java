package com.movievault.service;

/**
 * ContactService - handles submissions from the public Contact page.
 *
 * The coursework brief lists the Contact page as an additional feature
 * for user engagement but does not mandate a database table, so we
 * simply log the inquiry to the server console. If a real mail server
 * were available this is where the outbound email would go.
 */
public class ContactService {

    public void save(String name, String email, String subject, String message) {
        // Log the inquiry so it appears in the Eclipse / Tomcat console.
        // In production this method would dispatch the message to a
        // helpdesk inbox instead.
        System.out.println("[Contact] " + email + " (" + name + ")  -  "
            + subject + "\n" + message + "\n----");
    }
}
