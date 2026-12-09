/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import io.mapsmessaging.selector.ParseException;
import io.mapsmessaging.selector.Token;
import io.mapsmessaging.selector.TokenMgrError;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SelectorDiagnostics {
  private static final Pattern POSITION = Pattern.compile("line (\\d+), column (\\d+)", Pattern.CASE_INSENSITIVE);
  private SelectorDiagnostics() {}
  record Diagnostic(String message, int start, int end, boolean warning) {}

  static Diagnostic validate(String source) {
    if (source.isBlank()) return null;
    for (int i = 0; i < source.length();) {
      SelectorScanner.Token token = SelectorScanner.scan(source, i, source.length());
      if (token.kind() == SelectorScanner.Kind.ML_FUNCTION) {
        return new Diagnostic("ML validation is not available in the standard runtime", i, token.end(), true);
      }
      i = token.end();
    }
    try {
      SelectorRuntime.compile(source);
      return null;
    } catch (ParseException exception) {
      Token token = exception.currentToken == null ? null : exception.currentToken.next;
      if (token != null) {
        int start = offset(source, token.beginLine, token.beginColumn);
        int end = token.image.isEmpty() ? start : Math.min(source.length(), start + token.image.length());
        return new Diagnostic(exception.getMessage(), start, end, false);
      }
      return fromMessage(source, exception.getMessage());
    } catch (TokenMgrError | RuntimeException exception) {
      return fromMessage(source, exception.getMessage());
    }
  }

  private static Diagnostic fromMessage(String source, String message) {
    if (message == null) message = "Invalid selector";
    Matcher matcher = POSITION.matcher(message);
    if (matcher.find()) {
      int start = offset(source, Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
      return new Diagnostic(message, start, Math.min(source.length(), start + 1), false);
    }
    return new Diagnostic(message, -1, -1, false);
  }

  static int offset(String source, int line, int column) {
    int row = 1;
    int col = 1;
    for (int i = 0; i < source.length(); i++) {
      if (row == line && col >= column) return i;
      char c = source.charAt(i);
      if (c == '\r') {
        if (i + 1 < source.length() && source.charAt(i + 1) == '\n') i++;
        row++; col = 1;
      } else if (c == '\n') { row++; col = 1; }
      else if (c == '\t') col += 8 - (col - 1) % 8;
      else col++;
    }
    return source.length();
  }
}
