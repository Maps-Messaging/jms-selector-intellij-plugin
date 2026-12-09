/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.ExternalAnnotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SelectorAnnotator extends ExternalAnnotator<String, SelectorAnnotator.Result> {
  record Result(String source, SelectorDiagnostics.Diagnostic diagnostic) {}
  @Override public @Nullable String collectInformation(@NotNull PsiFile file) { return file.getText(); }
  @Override public @Nullable Result doAnnotate(String source) {
    if (source == null) return null;
    SelectorDiagnostics.Diagnostic diagnostic = SelectorDiagnostics.validate(source);
    return diagnostic == null ? null : new Result(source, diagnostic);
  }
  @Override public void apply(@NotNull PsiFile file, Result result, @NotNull AnnotationHolder holder) {
    if (result == null || !file.getText().equals(result.source())) return;
    SelectorDiagnostics.Diagnostic d = result.diagnostic();
    HighlightSeverity severity = d.warning() ? HighlightSeverity.WARNING : HighlightSeverity.ERROR;
    String message = d.message() == null ? "Invalid selector" : d.message();
    if (d.start() < 0) holder.newAnnotation(severity, message).fileLevel().create();
    else if (d.start() == d.end()) holder.newAnnotation(severity, message)
        .range(new TextRange(d.start(), d.end())).afterEndOfLine().create();
    else holder.newAnnotation(severity, message).range(new TextRange(d.start(), d.end())).create();
  }
}
