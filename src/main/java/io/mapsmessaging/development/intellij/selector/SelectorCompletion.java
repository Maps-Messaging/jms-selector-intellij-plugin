/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.codeInsight.completion.*;
import com.intellij.codeInsight.lookup.LookupElementBuilder;
import com.intellij.patterns.PlatformPatterns;
import com.intellij.util.ProcessingContext;
import org.jetbrains.annotations.NotNull;

public final class SelectorCompletion extends CompletionContributor {
  public SelectorCompletion() {
    extend(CompletionType.BASIC, PlatformPatterns.psiElement().withLanguage(SelectorLanguage.INSTANCE),
        new CompletionProvider<CompletionParameters>() {
          @Override protected void addCompletions(@NotNull CompletionParameters parameters,
              @NotNull ProcessingContext context, @NotNull CompletionResultSet result) {
            if (parameters.getPosition().getNode().getElementType() == SelectorTypes.type(SelectorScanner.Kind.STRING)) return;
            for (String name : SelectorScanner.KEYWORDS)
              result.addElement(LookupElementBuilder.create(name).withCaseSensitivity(false).withTypeText("Keyword"));
            for (String name : SelectorRuntime.extensions().keySet())
              result.addElement(LookupElementBuilder.create("'" + name + "'").withCaseSensitivity(false).withTypeText("Extension name"));
            for (String name : SelectorScanner.ML_NAMES)
              result.addElement(LookupElementBuilder.create(name).withCaseSensitivity(false).withTypeText("ML (runtime unavailable)"));
          }
        });
  }
}
