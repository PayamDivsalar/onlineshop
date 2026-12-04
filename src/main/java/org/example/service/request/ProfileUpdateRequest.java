package org.example.service.request;

/**
 * Request payload for updating a user profile.
 *
 * @param fullName display name
 * @param email email text
 * @param phone phone text
 */
public record ProfileUpdateRequest(String fullName, String email, String phone) {
}
