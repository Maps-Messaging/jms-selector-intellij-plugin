/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.openapi.fileTypes.LanguageFileType;
import javax.swing.Icon;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SelectorFileType extends LanguageFileType {
  public static final SelectorFileType INSTANCE = new SelectorFileType();

  private SelectorFileType() {
    super(SelectorLanguage.INSTANCE);
  }

  @Override
  public @NotNull String getName() {
    return "Selector";
  }

  @Override
  public @NotNull String getDescription() {
    return "Selector expression";
  }

  @Override
  public @NotNull String getDefaultExtension() {
    return "selector";
  }

  @Override
  public @Nullable Icon getIcon() {
    return null;
  }
}
