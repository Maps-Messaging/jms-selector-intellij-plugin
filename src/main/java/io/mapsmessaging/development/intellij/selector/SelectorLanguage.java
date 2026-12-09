/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.lang.Language;

public final class SelectorLanguage extends Language {
  public static final SelectorLanguage INSTANCE = new SelectorLanguage();

  private SelectorLanguage() {
    super("Selector");
  }
}
