/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.formatting.*;
import com.intellij.lang.ASTNode;
import com.intellij.psi.TokenType;
import com.intellij.psi.formatter.common.AbstractBlock;
import com.intellij.psi.tree.IElementType;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import static io.mapsmessaging.development.intellij.selector.SelectorScanner.Kind.*;
import static io.mapsmessaging.development.intellij.selector.SelectorTypes.type;

public final class SelectorFormattingModelBuilder implements FormattingModelBuilder {
  @Override public @NotNull FormattingModel createModel(@NotNull FormattingContext context) {
    ASTNode root = context.getContainingFile().getNode();
    boolean valid = SelectorDiagnostics.validate(root.getText()) == null;
    return FormattingModelProvider.createFormattingModelForPsiFile(context.getContainingFile(),
        new SelectorBlock(root, valid), context.getCodeStyleSettings());
  }
  private static final class SelectorBlock extends AbstractBlock {
    private final boolean valid;
    SelectorBlock(ASTNode node, boolean valid) { super(node, null, null); this.valid = valid; }
    @Override protected @NotNull List<Block> buildChildren() {
      List<Block> children = new ArrayList<>();
      for (ASTNode child = myNode.getFirstChildNode(); child != null; child = child.getTreeNext())
        if (child.getElementType() != TokenType.WHITE_SPACE && child.getTextLength() > 0)
          children.add(new SelectorBlock(child, valid));
      return children;
    }
    @Override public @Nullable Indent getIndent() { return Indent.getNoneIndent(); }
    @Override public boolean isLeaf() { return myNode.getFirstChildNode() == null; }
    @Override public @Nullable Spacing getSpacing(@Nullable Block child1, @NotNull Block child2) {
      if (!valid || !(child1 instanceof SelectorBlock left) || !(child2 instanceof SelectorBlock right))
        return Spacing.getReadOnlySpacing();
      IElementType a = left.myNode.getElementType();
      IElementType b = right.myNode.getElementType();
      // Keep literal boundaries, including adjacent quoted literals, untouched.
      if (a == type(STRING) && b == type(STRING)) return Spacing.getReadOnlySpacing();
      int spaces = a == type(LPAREN) || b == type(RPAREN) || b == type(COMMA) ||
          b == type(SEMICOLON) ? 0 : 1;
      return Spacing.createSpacing(spaces, spaces, 0, true, 1);
    }
  }
}
