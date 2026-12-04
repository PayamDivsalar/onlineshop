package org.example.model;

import java.util.Objects;
import java.util.UUID;
import org.example.model.exception.ValidationException;

/**
 * Product category that can be activated or deactivated.
 */
public class Category {

  private final String id;
  private String name;
  private boolean active;

  /**
   * Creates an active category with the given name.
   *
   * @param name non-blank category name
   */
  public Category(String name) {
    if (name == null || name.isBlank()) {
      throw new ValidationException("Category name must not be blank");
    }
    this.id = UUID.randomUUID().toString();
    this.name = name.trim();
    this.active = true;
  }

  /**
   * Renames this category.
   *
   * @param newName non-blank new name
   */
  public void rename(String newName) {
    if (newName == null || newName.isBlank()) {
      throw new ValidationException("Category name must not be blank");
    }
    this.name = newName.trim();
  }

  /**
   * Activates this category.
   */
  public void activate() {
    this.active = true;
  }

  /**
   * Deactivates this category.
   */
  public void deactivate() {
    this.active = false;
  }

  /**
   * Checks whether this category is active.
   *
   * @return true when active
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Returns the category identifier.
   *
   * @return id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the category name.
   *
   * @return name
   */
  public String getName() {
    return name;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) {
      return true;
    }
    if (!(other instanceof Category category)) {
      return false;
    }
    return id.equals(category.id);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id);
  }
}
