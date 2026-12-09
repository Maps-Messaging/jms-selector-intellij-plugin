/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import org.junit.Test;
import static org.junit.Assert.*;

public class SelectorDiagnosticsTest {
  @Test public void standardSyntax() {
    assertNull(SelectorDiagnostics.validate("temperature > 35 AND humidity < 60"));
    assertNull(SelectorDiagnostics.validate("name IN ('a', 'b')"));
    assertNull(SelectorDiagnostics.validate("temperature IS NULL"));
    assertNotNull(SelectorDiagnostics.validate("temperature >"));
    assertNotNull(SelectorDiagnostics.validate("temperature @ 2"));
  }
  @Test public void mlIsNotExecuted() {
    SelectorDiagnostics.Diagnostic result = SelectorDiagnostics.validate("onnx(model, temperature) > 0");
    assertTrue(result.warning());
    assertEquals(0, result.start());
    assertEquals(4, result.end());
  }
}
