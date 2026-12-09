/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recoverable editor scanner; JavaCC remains the authoritative validator. */
final class SelectorScanner {
  static final Set<String> KEYWORDS = Set.of("TRUE", "FALSE", "NULL", "AND", "NOT", "OR", "BETWEEN", "LIKE", "IN", "IS", "EXTENSION", "ESCAPE");
  static final Set<String> ML_NAMES = Set.of("k-means", "k-means_lloyd", "g-means", "x-means", "ridge", "ols", "linear_regression", "lasso", "decision_tree", "naive_bayes", "pca", "pca_fit", "pca_cor", "random_forest", "logistic_regression", "isolation_forest", "mlp", "qda", "lda", "knn", "tensorflow", "onnx", "model_exists");
  private static final Pattern NUMBER = Pattern.compile("(?:[0-9]+\\.[0-9]*|\\.[0-9]+)(?:[eE][+-]?[0-9]+|[fFdD])?|[0-9]+[fFdD]?");
  private SelectorScanner() {}

  static Token scan(CharSequence text, int start, int end) {
    char c = text.charAt(start);
    int i = start + 1;
    if (" \t\r\n".indexOf(c) >= 0) {
      while (i < end && " \t\r\n".indexOf(text.charAt(i)) >= 0) i++;
      return new Token(Kind.SPACE, i);
    }
    if (c == '\'' || c == 96) {
      while (i < end) {
        char next = text.charAt(i++);
        if (next == '\n' || next == '\r') return new Token(Kind.BAD, i - 1);
        if (next == c) {
          if (i < end && text.charAt(i) == c) { i++; continue; }
          return new Token(Kind.STRING, i);
        }
      }
      return new Token(Kind.BAD, i);
    }
    if (c == '{' && start + 6 <= end && text.subSequence(start, start + 6).toString().equalsIgnoreCase("{time}")) {
      return new Token(Kind.KEYWORD, start + 6);
    }
    if (digit(c) || c == '.' && i < end && digit(text.charAt(i))) {
      Matcher matcher = NUMBER.matcher(text).region(start, end);
      if (matcher.lookingAt()) return new Token(Kind.NUMBER, matcher.end());
    }
    if (letter(c)) {
      int mlEnd = start;
      for (String name : ML_NAMES) {
        int candidate = start + name.length();
        if (candidate <= end && candidate > mlEnd &&
            text.subSequence(start, candidate).toString().equalsIgnoreCase(name) &&
            (candidate == end || !letter(text.charAt(candidate)) && !digit(text.charAt(candidate)))) mlEnd = candidate;
      }
      if (mlEnd > start) {
        int next = mlEnd;
        while (next < end && " \t\r\n".indexOf(text.charAt(next)) >= 0) next++;
        if (next < end && text.charAt(next) == '(') return new Token(Kind.ML_FUNCTION, mlEnd);
      }
      while (i < end) {
        char next = text.charAt(i);
        if (letter(next) || digit(next)) { i++; continue; }
        if (next == '[') {
          int j = i + 1;
          while (j < end && digit(text.charAt(j))) j++;
          if (j < end && text.charAt(j) == ']') { i = j + 1; continue; }
        }
        break;
      }
      String name = text.subSequence(start, i).toString().toUpperCase(Locale.ROOT);
      return new Token(KEYWORDS.contains(name) ? Kind.KEYWORD : Kind.IDENTIFIER, i);
    }
    if (i < end && ((c == '<' && (text.charAt(i) == '>' || text.charAt(i) == '=')) ||
        (c == '>' && text.charAt(i) == '='))) return new Token(Kind.OPERATOR, i + 1);
    return new Token(switch (c) {
      case '(' -> Kind.LPAREN; case ')' -> Kind.RPAREN;
      case '[' -> Kind.LBRACKET; case ']' -> Kind.RBRACKET;
      case '{' -> Kind.LBRACE; case '}' -> Kind.RBRACE;
      case ',' -> Kind.COMMA; case ';' -> Kind.SEMICOLON;
      case '+', '-', '*', '/', '=', '<', '>' -> Kind.OPERATOR;
      default -> Kind.BAD;
    }, i);
  }

  private static boolean digit(char c) { return c >= '0' && c <= '9'; }
  private static boolean letter(char c) {
    return Character.isLetter(c) || "_.$#".indexOf(c) >= 0 ||
        c >= 0x0100 && c <= 0x1fff || c >= 0x2070 && c <= 0x209f ||
        c >= 0x3040 && c <= 0x318f || c >= 0x3300 && c <= 0x337f ||
        c >= 0x3400 && c <= 0x3d2d || c >= 0x4e00 && c <= 0x9fff ||
        c >= 0xf900 && c <= 0xfaff;
  }
  enum Kind { SPACE, IDENTIFIER, KEYWORD, PROPERTY, ML_FUNCTION, STRING, NUMBER, OPERATOR,
    LPAREN, RPAREN, LBRACKET, RBRACKET, LBRACE, RBRACE, COMMA, SEMICOLON, BAD }
  record Token(Kind kind, int end) {}
}
