/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import org.junit.Test;
import static org.junit.Assert.*;
public class SelectorScannerTest {
  @Test public void tokens() {
    assertEquals(SelectorScanner.Kind.KEYWORD, scan("bEtWeEn").kind());
    assertEquals(SelectorScanner.Kind.IDENTIFIER, scan("温度.value[12]").kind());
    assertEquals(12, scan("温度.value[12]").end());
    assertEquals(SelectorScanner.Kind.STRING, scan("'it''s'").kind());
    assertEquals(7, scan("'it''s'").end());
    assertEquals(2, scan("<>").end());
    assertEquals(SelectorScanner.Kind.ML_FUNCTION, scan("k-means (distance, m)").kind());
    assertEquals(SelectorScanner.Kind.BAD, scan("'unfinished").kind());
    assertEquals(SelectorScanner.Kind.NUMBER, scan(".25e-2").kind());
  }
  private static SelectorScanner.Token scan(String text) { return SelectorScanner.scan(text, 0, text.length()); }
}
