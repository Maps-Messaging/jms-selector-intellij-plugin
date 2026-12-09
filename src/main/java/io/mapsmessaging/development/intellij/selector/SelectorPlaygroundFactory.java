/*
 * Copyright [2026] MapsMessaging B.V.
 * Licensed under the Apache License, Version 2.0 with the Commons Clause.
 * See LICENSE for details.
 */

package io.mapsmessaging.development.intellij.selector;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.wm.ToolWindow;
import com.intellij.openapi.wm.ToolWindowFactory;
import com.intellij.ui.EditorTextField;
import com.intellij.ui.content.Content;
import com.intellij.ui.content.ContentFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Locale;
import java.util.concurrent.Future;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import org.jetbrains.annotations.NotNull;

public final class SelectorPlaygroundFactory implements ToolWindowFactory, DumbAware {
  @Override public void createToolWindowContent(@NotNull Project project, @NotNull ToolWindow toolWindow) {
    Playground panel = new Playground(project);
    Content content = ContentFactory.getInstance().createContent(panel, "Playground", false);
    content.setDisposer(panel);
    toolWindow.getContentManager().addContent(content);
  }

  private static final class Playground extends JPanel implements Disposable {
    private final Project project;
    private final EditorTextField properties;
    private final EditorTextField payload;
    private final EditorTextField schema;
    private final EditorTextField selector;
    private final EditorTextField output;
    private final JButton run = new JButton("Evaluate");
    private final JButton useContext = new JButton("Use properties/schema for completion");
    private final JLabel status = new JLabel("Ready");
    private Future<?> task;
    private boolean disposed;

    Playground(Project project) {
      super(new BorderLayout(4, 4));
      this.project = project;
      FileType json = FileTypeManager.getInstance().getFileTypeByExtension("json");
      properties = editor(project, json, "[{\"temperature\":38,\"humidity\":45}, {\"temperature\":24,\"humidity\":50}]", false);
      payload = editor(project, json, "{\"sensor\":\"A01\"}", false);
      schema = editor(project, json, "", false);
      selector = editor(project, SelectorFileType.INSTANCE, "temperature > 35 AND humidity < 60", false);
      output = editor(project, json, "", true);
      JTabbedPane tabs = new JTabbedPane();
      tabs.addTab("Message properties", properties);
      tabs.addTab("Shared payload", payload);
      tabs.addTab("JSON Schema", schema);
      JSplitPane left = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tabs, titled("JMS Selector", selector));
      left.setResizeWeight(0.5);
      JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, titled("Results", output));
      split.setResizeWeight(0.5);
      add(split, BorderLayout.CENTER);
      JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
      actions.add(run);
      actions.add(useContext);
      actions.add(status);
      add(actions, BorderLayout.NORTH);
      run.addActionListener(event -> execute(true));
      useContext.addActionListener(event -> execute(false));
    }

    private void execute(boolean evaluate) {
      String inputText = properties.getText();
      String payloadText = payload.getText();
      String schemaText = schema.getText();
      String expression = selector.getText();
      SelectorPropertyContext context = project.getService(SelectorPropertyContext.class);
      run.setEnabled(false);
      useContext.setEnabled(false);
      status.setText(evaluate ? "Evaluating…" : "Updating context…");
      if (evaluate) output.setText("");
      task = ApplicationManager.getApplication().executeOnPooledThread(() -> {
        String resultText = null;
        String message;
        try {
          context.setInput(inputText, schemaText);
          if (evaluate) {
            SelectorPlaygroundExecutor.Result result = SelectorPlaygroundExecutor.execute(expression, inputText, payloadText);
            com.google.gson.JsonArray rows = new com.google.gson.JsonArray();
            for (int i = 0; i < result.matches().size(); i++) {
              com.google.gson.JsonObject row = new com.google.gson.JsonObject();
              row.addProperty("index", i);
              row.addProperty("matched", result.matches().get(i));
              rows.add(row);
            }
            resultText = new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(rows);
            message = String.format(Locale.ROOT, "%d total, %d matched, %d rejected | compile %.3f ms | evaluate %.3f ms",
                result.matches().size(), result.matched(), result.rejected(), result.compileMillis(), result.evaluateMillis());
          } else message = "Completion context updated";
        } catch (Exception | io.mapsmessaging.selector.TokenMgrError exception) {
          message = "Error: " + (exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage());
        }
        String finalResult = resultText;
        String finalMessage = message;
        ApplicationManager.getApplication().invokeLater(() -> {
          if (disposed || project.isDisposed()) return;
          if (finalResult != null) output.setText(finalResult);
          status.setText(finalMessage);
          run.setEnabled(true);
          useContext.setEnabled(true);
        });
      });
    }

    @Override public void dispose() {
      disposed = true;
      if (task != null) task.cancel(true);
    }

    private static EditorTextField editor(Project project, FileType type, String text, boolean viewer) {
      EditorTextField editor = new EditorTextField(text, project, type);
      editor.setOneLineMode(false);
      editor.setViewer(viewer);
      editor.setPreferredSize(new Dimension(300, 150));
      return editor;
    }
    private static JPanel titled(String title, EditorTextField editor) {
      JPanel panel = new JPanel(new BorderLayout());
      panel.add(new JLabel(title), BorderLayout.NORTH);
      panel.add(editor, BorderLayout.CENTER);
      return panel;
    }
  }
}
