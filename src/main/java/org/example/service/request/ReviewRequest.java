package org.example.service.request;

/**
 * Request payload for submitting a product review.
 *
 * @param rating rating value
 * @param comment review comment
 */
public record ReviewRequest(int rating, String comment) {
}
