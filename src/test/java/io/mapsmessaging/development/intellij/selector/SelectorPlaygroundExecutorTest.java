/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;

public class SelectorPlaygroundExecutorTest {
  @Test public void batch() throws Exception {
    SelectorPlaygroundExecutor.Result result = SelectorPlaygroundExecutor.execute(
        "temperature > 35", "[{\"temperature\":38},{\"temperature\":24}]", "");
    assertEquals(List.of(true, false), result.matches());
    assertEquals(1, result.matched());
    assertEquals(1, result.rejected());
  }
  @Test public void payloadAndProperties() throws Exception {
    SelectorPlaygroundExecutor.Result result = SelectorPlaygroundExecutor.execute(
        "temperature > 35 AND EXTENSION('json', 'sensor') = 'A01'",
        "{\"temperature\":38}", "{\"sensor\":\"A01\"}");
    assertEquals(List.of(true), result.matches());
  }
  @Test public void nestedAndMissing() throws Exception {
    SelectorPlaygroundExecutor.Result result = SelectorPlaygroundExecutor.execute(
        "sensor.value > 2 AND missing IS NULL", "{\"sensor\":{\"value\":3}}", "");
    assertEquals(List.of(true), result.matches());
  }
}
