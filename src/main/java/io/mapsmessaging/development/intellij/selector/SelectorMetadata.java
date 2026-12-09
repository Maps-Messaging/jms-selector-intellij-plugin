/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import java.util.Locale;
import java.util.Map;

final class SelectorMetadata {
  static final Map<String, String> OPERATORS = Map.ofEntries(
      Map.entry("AND", "Logical conjunction: both conditions must match."),
      Map.entry("OR", "Logical disjunction: either condition may match."),
      Map.entry("NOT", "Negates a condition."),
      Map.entry("BETWEEN", "Inclusive range comparison: value BETWEEN lower AND upper."),
      Map.entry("IN", "String membership: property IN ('one', 'two')."),
      Map.entry("LIKE", "String pattern comparison using % and _."),
      Map.entry("ESCAPE", "Specify an escape character for a LIKE pattern."),
      Map.entry("IS", "Null test: property IS NULL or property IS NOT NULL."),
      Map.entry("NULL", "Null or missing property in IS NULL tests."),
      Map.entry("TRUE", "Boolean true."),
      Map.entry("FALSE", "Boolean false."),
      Map.entry("EXTENSION", "Invoke a registered extension. A quoted name is literal; an identifier resolves dynamically."),
      Map.entry("{TIME}", "MapsMessaging extension: current epoch milliseconds at parse time."),
      Map.entry("=", "Equality comparison."), Map.entry("<>", "Inequality comparison."),
      Map.entry("<", "Less than."), Map.entry(">", "Greater than."),
      Map.entry("<=", "Less than or equal."), Map.entry(">=", "Greater than or equal."),
      Map.entry("+", "Addition or unary plus."), Map.entry("-", "Subtraction or unary negation."),
      Map.entry("*", "Multiplication."), Map.entry("/", "Division."));
  private SelectorMetadata() {}
  static String describe(String name) {
    String key = name.toUpperCase(Locale.ROOT);
    String description = OPERATORS.get(key);
    if (description != null) return description;
    if (SelectorScanner.ML_NAMES.contains(name.toLowerCase(Locale.ROOT)))
      return "ML selector function. Execution is not available in the standard runtime.";
    if (name.length() >= 2 && (name.charAt(0) == 39 || name.charAt(0) == 96))
      name = name.substring(1, name.length() - 1);
    for (Map.Entry<String, String> extension : SelectorRuntime.extensions().entrySet())
      if (extension.getKey().equalsIgnoreCase(name)) return extension.getValue();
    return null;
  }
}
