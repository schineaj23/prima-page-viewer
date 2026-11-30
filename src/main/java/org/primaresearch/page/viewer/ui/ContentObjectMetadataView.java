/*
 * Copyright 2019 PRImA Research Lab, University of Salford, United Kingdom
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.primaresearch.page.viewer.ui;

import java.util.List;
import java.util.Map;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.primaresearch.dla.page.layout.physical.ContentObject;
import org.primaresearch.dla.page.layout.physical.text.TextContent;
import org.primaresearch.dla.page.layout.physical.text.TextObject;
import org.primaresearch.labels.LabelGroup;
import org.primaresearch.labels.Labels;
import org.primaresearch.maths.geometry.Polygon;
import org.primaresearch.maths.geometry.Rect;
import org.primaresearch.shared.variable.VariableMap;
import org.primaresearch.shared.variable.VariableValue;

/**
 * Persistent, non-modal panel that shows all metadata of a single page content object (region,
 * text line, word or glyph). It is populated when the user clicks a content object in the document
 * view and stays open (updating its contents on each new click) until the user closes it.
 *
 * <p>Unlike {@link PageElementTooltip}, which disappears as soon as the mouse moves, this view
 * keeps the metadata visible and makes every value selectable so it can be copied.
 *
 * <p>All colours are taken from the system palette (via {@code SWT.COLOR_LIST_*}) so the panel
 * honours the OS light/dark theme.
 *
 * @author Claude
 */
public class ContentObjectMetadataView {

  private final Shell shell;
  private final ScrolledComposite scroll;
  private final Composite content;
  private final Font headlineFont;
  private final Font sectionFont;

  /**
   * Creates the (initially hidden) metadata view.
   *
   * @param parent the parent shell (the main window)
   */
  public ContentObjectMetadataView(Shell parent) {
    Display display = parent.getDisplay();

    shell = new Shell(parent, SWT.SHELL_TRIM | SWT.TOOL | SWT.ON_TOP);
    shell.setText("Element Metadata");
    shell.setSize(360, 480);
    shell.setLayout(new GridLayout(1, false));

    headlineFont = new Font(display, "Arial", 13, SWT.BOLD);
    sectionFont = new Font(display, "Arial", 10, SWT.BOLD);

    scroll = new ScrolledComposite(shell, SWT.V_SCROLL | SWT.H_SCROLL);
    scroll.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
    scroll.setExpandHorizontal(true);
    scroll.setExpandVertical(true);
    // Use system palette colours so the panel honours the OS theme (light/dark).
    scroll.setBackground(display.getSystemColor(SWT.COLOR_LIST_BACKGROUND));

    content = new Composite(scroll, SWT.NONE);
    content.setBackground(display.getSystemColor(SWT.COLOR_LIST_BACKGROUND));
    content.setForeground(display.getSystemColor(SWT.COLOR_LIST_FOREGROUND));
    GridLayout layout = new GridLayout(2, false);
    layout.marginWidth = 8;
    layout.marginHeight = 8;
    content.setLayout(layout);
    scroll.setContent(content);

    // Hide instead of dispose when the user closes the window, so it can be reused.
    shell.addListener(
        SWT.Close,
        event -> {
          event.doit = false;
          shell.setVisible(false);
        });
  }

  /** Releases the resources owned by this view. */
  public void dispose() {
    if (!headlineFont.isDisposed()) {
      headlineFont.dispose();
    }
    if (!sectionFont.isDisposed()) {
      sectionFont.dispose();
    }
    if (!shell.isDisposed()) {
      shell.dispose();
    }
  }

  /**
   * Populates the view with the metadata of the given content object and brings it to the front.
   *
   * @param obj the content object that was clicked; ignored if {@code null}
   */
  public void show(ContentObject obj) {
    if (obj == null || shell.isDisposed()) {
      return;
    }

    // Clear the content from the previously shown object.
    for (Control child : content.getChildren()) {
      child.dispose();
    }

    String typeName = obj.getType() != null ? obj.getType().getName() : "Element";
    String id = obj.getId() != null ? obj.getId().toString() : "[no id]";

    addHeadline(typeName + "  " + id);

    addSectionHeader("General");
    addRow("Type", typeName);
    addRow("ID", id);
    if (obj.isTemporary()) {
      addRow("Temporary", "yes");
    }
    addGeometry(obj.getCoords());

    addAttributes(obj.getAttributes());

    if (obj instanceof TextObject) {
      addTextContent((TextObject) obj);
    }

    addLabels(obj.getLabels());

    // Re-layout and make visible.
    content.layout();
    scroll.setMinSize(content.computeSize(SWT.DEFAULT, SWT.DEFAULT));

    shell.setText("Element Metadata – " + typeName + " " + id);
    if (!shell.getVisible()) {
      shell.setVisible(true);
    }
    shell.setActive();
  }

  /** Shows or hides the view. */
  public void setVisible(boolean visible) {
    if (!shell.isDisposed()) {
      shell.setVisible(visible);
    }
  }

  /** Returns whether the view is currently visible. */
  public boolean isVisible() {
    return !shell.isDisposed() && shell.getVisible();
  }

  private void addGeometry(Polygon coords) {
    if (coords == null) {
      return;
    }
    Rect box = coords.getBoundingBox();
    if (box != null) {
      addRow("Position", box.left + ", " + box.top);
      addRow("Size", box.getWidth() + " × " + box.getHeight() + " px");
    }
    addRow("Outline points", Integer.toString(coords.getSize()));
  }

  private void addAttributes(VariableMap attrs) {
    if (attrs == null || attrs.getSize() == 0) {
      return;
    }
    addSectionHeader("Attributes");
    for (int i = 0; i < attrs.getSize(); i++) {
      VariableValue value = attrs.get(i).getValue();
      addRow(attrs.get(i).getName(), value != null ? value.toString() : "[not set]");
    }
  }

  private void addTextContent(TextObject textObject) {
    int variantCount = textObject.getTextContentVariantCount();
    for (int v = 0; v < variantCount; v++) {
      TextContent variant = textObject.getTextContentVariant(v);
      if (variant == null) {
        continue;
      }

      addSectionHeader(
          variantCount > 1 ? "Text content (variant " + (v + 1) + ")" : "Text content");

      addMultilineRow("Text", variant.getText());
      if (variant.getPlainText() != null && !variant.getPlainText().equals(variant.getText())) {
        addMultilineRow("Plain text", variant.getPlainText());
      }
      if (variant.getConfidence() != null) {
        addRow("Confidence", variant.getConfidence().toString());
      }
      if (!isNullOrEmpty(variant.getDataType())) {
        addRow("Data type", variant.getDataType());
      }
      if (!isNullOrEmpty(variant.getDataTypeDetails())) {
        addRow("Data type details", variant.getDataTypeDetails());
      }
      if (!isNullOrEmpty(variant.getComments())) {
        addMultilineRow("Comments", variant.getComments());
      }
    }
  }

  private void addLabels(Labels labels) {
    if (labels == null || labels.getGroupCount() == 0) {
      return;
    }
    Map<String, LabelGroup> groups = labels.getGroups();
    if (groups == null || groups.isEmpty()) {
      return;
    }

    addSectionHeader("Labels");
    for (LabelGroup group : groups.values()) {
      if (group == null) {
        continue;
      }
      List<org.primaresearch.labels.Label> groupLabels = group.getLabels();
      if (groupLabels == null) {
        continue;
      }
      for (org.primaresearch.labels.Label label : groupLabels) {
        if (label == null) {
          continue;
        }
        String name = !isNullOrEmpty(label.getType()) ? label.getType() : "Label";
        String value = label.getValue() != null ? label.getValue() : "";
        if (!isNullOrEmpty(group.getExternalModel())) {
          value += "  (" + group.getExternalModel() + ")";
        }
        addRow(name, value);
      }
    }
  }

  private void addHeadline(String text) {
    Label label = new Label(content, SWT.WRAP);
    label.setText(text != null ? text : "");
    label.setFont(headlineFont);
    styleLabel(label);
    label.setLayoutData(new GridData(SWT.FILL, SWT.TOP, true, false, 2, 1));
  }

  private void addSectionHeader(String text) {
    Label label = new Label(content, SWT.NONE);
    label.setText(text);
    label.setFont(sectionFont);
    styleLabel(label);
    GridData layoutData = new GridData(SWT.FILL, SWT.TOP, true, false, 2, 1);
    layoutData.verticalIndent = 10;
    label.setLayoutData(layoutData);
  }

  private void addRow(String name, String value) {
    Label nameLabel = new Label(content, SWT.NONE);
    nameLabel.setText(name != null ? name + ":" : "");
    styleLabel(nameLabel);
    nameLabel.setLayoutData(new GridData(SWT.LEFT, SWT.TOP, false, false));

    Text valueText = new Text(content, SWT.READ_ONLY | SWT.SINGLE);
    valueText.setText(value != null ? value : "");
    styleValue(valueText);
    valueText.setLayoutData(new GridData(SWT.FILL, SWT.TOP, true, false));
  }

  private void addMultilineRow(String name, String value) {
    Label nameLabel = new Label(content, SWT.NONE);
    nameLabel.setText(name != null ? name + ":" : "");
    styleLabel(nameLabel);
    nameLabel.setLayoutData(new GridData(SWT.LEFT, SWT.TOP, false, false, 2, 1));

    Text valueText =
        new Text(content, SWT.READ_ONLY | SWT.MULTI | SWT.WRAP | SWT.BORDER | SWT.V_SCROLL);
    valueText.setText(value != null ? value : "");
    styleValue(valueText);
    GridData layoutData = new GridData(SWT.FILL, SWT.TOP, true, false, 2, 1);
    layoutData.heightHint = 54;
    valueText.setLayoutData(layoutData);
  }

  /** Applies theme-aware palette colours to a label (name, section header or headline). */
  private void styleLabel(Label label) {
    Display display = content.getDisplay();
    label.setBackground(display.getSystemColor(SWT.COLOR_LIST_BACKGROUND));
    label.setForeground(display.getSystemColor(SWT.COLOR_LIST_FOREGROUND));
  }

  /** Applies theme-aware palette colours to a read-only value field. */
  private void styleValue(Text text) {
    Display display = content.getDisplay();
    text.setBackground(display.getSystemColor(SWT.COLOR_LIST_BACKGROUND));
    text.setForeground(display.getSystemColor(SWT.COLOR_LIST_FOREGROUND));
  }

  private static boolean isNullOrEmpty(String value) {
    return value == null || value.isEmpty();
  }
}
