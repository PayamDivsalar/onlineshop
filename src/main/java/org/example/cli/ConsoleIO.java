package org.example.cli;

import java.math.BigDecimal;
import java.util.Scanner;
import org.example.model.exception.ValidationException;

/**
 * Thin console input and output adapter.
 */
public class ConsoleIO {

  private final Scanner scanner;

  /**
   * Creates console IO using the given scanner.
   *
   * @param scanner input scanner
   */
  public ConsoleIO(Scanner scanner) {
    if (scanner == null) {
      throw new ValidationException("Scanner must not be null");
    }
    this.scanner = scanner;
  }

  /**
   * Reads a line after printing a prompt.
   *
   * @param prompt prompt text
   * @return trimmed line
   */
  public String readLine(String prompt) {
    System.out.print(prompt);
    return scanner.nextLine().trim();
  }

  /**
   * Reads an integer after printing a prompt.
   *
   * @param prompt prompt text
   * @return integer value
   */
  public int readInt(String prompt) {
    while (true) {
      String raw = readLine(prompt);
      try {
        return Integer.parseInt(raw);
      } catch (NumberFormatException exception) {
        printError(CliMessages.INVALID_INTEGER);
      }
    }
  }

  /**
   * Reads a decimal after printing a prompt.
   *
   * @param prompt prompt text
   * @return decimal value
   */
  public BigDecimal readDecimal(String prompt) {
    while (true) {
      String raw = readLine(prompt);
      try {
        return new BigDecimal(raw);
      } catch (NumberFormatException exception) {
        printError(CliMessages.INVALID_DECIMAL);
      }
    }
  }

  /**
   * Reads a yes/no confirmation.
   *
   * @param prompt prompt text
   * @return true when confirmed
   */
  public boolean readConfirmation(String prompt) {
    while (true) {
      String raw = readLine(
          String.format(
              CliMessages.CONFIRM_PROMPT_FORMAT,
              prompt,
              CliMessages.YES,
              CliMessages.NO))
          .toLowerCase();
      if (CliMessages.YES.equals(raw)) {
        return true;
      }
      if (CliMessages.NO.equals(raw)) {
        return false;
      }
      printError(CliMessages.INVALID_CONFIRMATION);
    }
  }

  /**
   * Prints a normal message line.
   *
   * @param message message text
   */
  public void printLine(String message) {
    System.out.println(message);
  }

  /**
   * Prints an error message line.
   *
   * @param message error text
   */
  public void printError(String message) {
    System.out.println(CliMessages.ERROR_PREFIX + message);
  }

  /**
   * Prints a section header.
   *
   * @param title header title
   */
  public void printHeader(String title) {
    System.out.println();
    System.out.println(String.format(CliMessages.HEADER_FORMAT, title));
  }
}
