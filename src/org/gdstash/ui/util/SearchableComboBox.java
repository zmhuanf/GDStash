package org.gdstash.ui.util;

import java.awt.Component;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.util.Vector;
import javax.swing.ComboBoxEditor;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.ComboPopup;

public class SearchableComboBox<E> extends WideComboBox<E> {
    private final JTextField textField = new JTextField();
    private boolean programmatic;
    private int filteredCount = -1;

    public SearchableComboBox() {
        super();
        init();
    }

    public SearchableComboBox(E[] items) {
        super(items);
        init();
    }

    public SearchableComboBox(Vector<E> items) {
        super(items);
        init();
    }

    public SearchableComboBox(ComboBoxModel<E> aModel) {
        super(aModel);
        init();
    }

    private void init() {
        setEditable(true);
        setEditor(new FilterEditor());
        textField.getDocument().addDocumentListener(new FilterDocumentListener());
        textField.addKeyListener(new FilterKeyListener());
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                settleAfterPopupClose();
            }
        });
        addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                refilter();
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                // 点击外部关闭时兜底处理，延迟等选中链稳定
                SwingUtilities.invokeLater(() -> settleAfterPopupClose());
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreEditorText();
            }
        });
    }

    @Override
    public void setSelectedIndex(int index) {
        // JDK 8 点击弹出列表时传入的是过滤后位置，需映射回全量索引
        if (filteredCount >= 0 && index >= 0 && index < filteredCount) {
            JList<Object> list = getPopupList();
            if (list != null && index < list.getModel().getSize()) {
                Object item = list.getModel().getElementAt(index);
                int full = fullIndexOf(item);
                if (full >= 0) {
                    super.setSelectedIndex(full);
                    setTextQuietly(displayText(item));
                    return;
                }
            }
        }
        super.setSelectedIndex(index);
    }

    private int fullIndexOf(Object item) {
        ComboBoxModel<E> model = getModel();
        for (int i = 0; i < model.getSize(); ++i) {
            Object candidate = model.getElementAt(i);
            if (candidate == item || item != null && item.equals(candidate)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void setSelectedItem(Object anObject) {
        super.setSelectedItem(anObject);
        // 点击 popup 项时 popup 先关闭, UI 不再刷新 editor, 手动同步文本
        setTextQuietly(displayText(anObject));
    }

    @Override
    public int getItemCount() {
        return filteredCount < 0 ? super.getItemCount() : filteredCount;
    }

    @Override
    public void setPopupVisible(boolean v) {
        super.setPopupVisible(v);
        // popup.show 内部按全量索引重置高亮，这里修正为过滤结果首项
        if (v) {
            JList<Object> list = getPopupList();
            if (list != null && list.getModel().getSize() > 0) {
                list.setSelectedIndex(0);
            }
        }
    }

    private int refilter() {
        JList<Object> list = getPopupList();
        if (list == null) {
            return 0;
        }
        String text = textField.getText().trim().toLowerCase();
        DefaultListModel<Object> filtered = new DefaultListModel<>();
        ComboBoxModel<E> model = getModel();
        // 输入完整匹配某选项时展示全部，便于重新浏览选择
        boolean exactMatch = !text.isEmpty() && hasExactMatch(model, text);
        for (int i = 0; i < model.getSize(); ++i) {
            E item = model.getElementAt(i);
            // 无输入时保留 null 空选项，输入时 null 不匹配任何文字被滤掉
            if (exactMatch || text.isEmpty() || item != null && stripTags(item.toString()).toLowerCase().contains(text)) {
                filtered.addElement(item);
            }
        }
        list.setModel(filtered);
        filteredCount = filtered.size();
        if (filtered.size() > 0) {
            list.setSelectedIndex(0);
        }
        return filtered.size();
    }

    // 判断输入是否与某个选项去标签后完全相等
    private static boolean hasExactMatch(ComboBoxModel<?> model, String text) {
        for (int i = 0; i < model.getSize(); ++i) {
            Object item = model.getElementAt(i);
            if (item != null && stripTags(item.toString()).toLowerCase().equals(text)) {
                return true;
            }
        }
        return false;
    }

    private void settleAfterPopupClose() {
        if (isPopupVisible()) {
            return;
        }
        if (textField.getText().trim().isEmpty()) {
            // 用户删光文字表示想清空选择
            setSelectedItem(null);
        } else if (!textField.hasFocus()) {
            // 输入未完成且已离开，放弃输入还原为选中值
            restoreEditorText();
        }
    }

    private void restoreEditorText() {
        filteredCount = -1;
        setTextQuietly(displayText(getSelectedItem()));
    }

    private void setTextQuietly(String text) {
        programmatic = true;
        try {
            textField.setText(text);
        }
        finally {
            programmatic = false;
        }
    }

    private static String displayText(Object item) {
        return item == null ? "" : stripTags(item.toString());
    }

    private static String stripTags(String s) {
        StringBuilder sb = new StringBuilder();
        String remainder = s;
        int pos = remainder.indexOf("<");
        while (pos != -1) {
            sb.append(remainder, 0, pos);
            pos = remainder.indexOf(">", pos);
            if (pos == -1) {
                break;
            }
            remainder = remainder.substring(pos + 1);
            pos = remainder.indexOf("<");
        }
        return sb.append(remainder).toString();
    }

    @SuppressWarnings("unchecked")
    private JList<Object> getPopupList() {
        try {
            Field f = BasicComboBoxUI.class.getDeclaredField("popup");
            f.setAccessible(true);
            Object popup = f.get(getUI());
            return popup instanceof ComboPopup ? (JList<Object>)((ComboPopup)popup).getList() : null;
        }
        catch (Exception ex) {
            return null;
        }
    }

    private class FilterDocumentListener
    implements DocumentListener {
        private FilterDocumentListener() {
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            filterTyped();
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            filterTyped();
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            filterTyped();
        }

        private void filterTyped() {
            if (programmatic) {
                return;
            }
            // 空结果时关闭 popup，当前处于文档通知链，延迟避免重入写锁
            if (refilter() > 0) {
                setPopupVisible(true);
            } else {
                SwingUtilities.invokeLater(() -> setPopupVisible(false));
            }
        }
    }

    private class FilterKeyListener
    extends KeyAdapter {
        private FilterKeyListener() {
        }

        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_UP) {
                e.consume();
                JList<Object> list = getPopupList();
                if (!isPopupVisible()) {
                    setPopupVisible(true);
                    return;
                }
                if (list == null || list.getModel().getSize() == 0) {
                    return;
                }
                int sel = list.getSelectedIndex();
                int size = list.getModel().getSize();
                int next = key == KeyEvent.VK_DOWN ? Math.min(sel + 1, size - 1) : Math.max(sel - 1, 0);
                list.setSelectedIndex(next);
                list.ensureIndexIsVisible(next);
                return;
            }
            if (key == KeyEvent.VK_ENTER && isPopupVisible()) {
                JList<Object> list = getPopupList();
                if (list != null && list.getSelectedValue() != null) {
                    e.consume();
                    setSelectedItem(list.getSelectedValue());
                    setPopupVisible(false);
                }
                return;
            }
            if (key == KeyEvent.VK_ESCAPE) {
                e.consume();
                setPopupVisible(false);
                restoreEditorText();
            }
        }
    }

    private class FilterEditor
    implements ComboBoxEditor {
        private Object oldValue;

        private FilterEditor() {
        }

        @Override
        public Component getEditorComponent() {
            return textField;
        }

        @Override
        public void setItem(Object anObject) {
            oldValue = anObject;
            setTextQuietly(displayText(anObject));
        }

        @Override
        public Object getItem() {
            return oldValue;
        }

        @Override
        public void selectAll() {
            textField.selectAll();
        }

        @Override
        public void addActionListener(ActionListener l) {
            textField.addActionListener(l);
        }

        @Override
        public void removeActionListener(ActionListener l) {
            textField.removeActionListener(l);
        }
    }
}
