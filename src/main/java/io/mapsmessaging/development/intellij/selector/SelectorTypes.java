/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.IFileElementType;
import java.util.EnumMap;
import java.util.Map;

final class SelectorTypes {
  static final IFileElementType FILE = new IFileElementType(SelectorLanguage.INSTANCE);
  static final IElementType GROUP = new IElementType("GROUP", SelectorLanguage.INSTANCE);
  static final IElementType OBJECT = new IElementType("OBJECT", SelectorLanguage.INSTANCE);
  static final IElementType ARRAY = new IElementType("ARRAY", SelectorLanguage.INSTANCE);
  private static final Map<SelectorScanner.Kind, IElementType> TYPES =
      new EnumMap<>(SelectorScanner.Kind.class);

  static {
    for (SelectorScanner.Kind kind : SelectorScanner.Kind.values()) {
      TYPES.put(
          kind,
          switch (kind) {
            case SPACE -> TokenType.WHITE_SPACE;
            case BAD -> TokenType.BAD_CHARACTER;
            default -> new IElementType(kind.name(), SelectorLanguage.INSTANCE);
          });
    }
  }

  static IElementType type(SelectorScanner.Kind kind) {
    return TYPES.get(kind);
  }

  private SelectorTypes() {}
}
