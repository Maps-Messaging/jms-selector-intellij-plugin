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
            String source = parameters.getOriginalFile().getText();
            int offset = Math.min(parameters.getOffset(), source.length());
            int start = offset;
            while (start > 0 && (Character.isLetterOrDigit(source.charAt(start - 1)) ||
                "_$#.".indexOf(source.charAt(start - 1)) >= 0)) start--;
            String path = source.substring(start, offset);
            int dot = path.lastIndexOf('.');
            java.util.List<String> parents = dot < 0 ? java.util.List.of() :
                java.util.Arrays.asList(path.substring(0, dot).split("\\."));
            SelectorPropertyContext properties = parameters.getOriginalFile().getProject().getService(SelectorPropertyContext.class);
            for (String field : properties.fields(parents)) {
              String name = dot < 0 ? field : path.substring(0, dot + 1) + field;
              result.addElement(LookupElementBuilder.create(name).withTypeText("Message property"));
            }
            if (dot >= 0) return;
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
