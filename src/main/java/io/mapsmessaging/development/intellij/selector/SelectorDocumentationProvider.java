/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.lang.documentation.AbstractDocumentationProvider;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SelectorDocumentationProvider extends AbstractDocumentationProvider {
  @Override public @Nullable PsiElement getCustomDocumentationElement(@NotNull Editor editor,
      @NotNull PsiFile file, @Nullable PsiElement context, int offset) {
    return file.findElementAt(offset);
  }
  @Override public @Nullable String generateDoc(PsiElement element, @Nullable PsiElement originalElement) {
    if (element == null) return null;
    String name = element.getText();
    String description = SelectorMetadata.describe(name);
    if (description == null) return null;
    return "<div class='definition'><pre>" + StringUtil.escapeXmlEntities(name)
        + "</pre></div><div class='content'>" + StringUtil.escapeXmlEntities(description) + "</div>";
  }
  @Override public @Nullable String generateHoverDoc(PsiElement element, @Nullable PsiElement originalElement) {
    return generateDoc(element, originalElement);
  }
}
