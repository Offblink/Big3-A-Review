package com.employeedir.ui;

import android.app.Activity;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import com.employeedir.R;
import com.employeedir.data.Employee;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 员工信息表格（7 行 × 2 列：字段名只读 + 值可编辑）。
 *
 * 网格线的做法：TableLayout 底色 = 线色，每个格子只留「右 + 下」1dp 外边距，
 * 第一列补左、第一行补上 —— 这样外框和内线恒为 1dp，不会出现「有粗有细」；
 * 单元格高度用 MATCH_PARENT，TableRow 会按行高重测，不会出现行间灰带。
 *
 * 提交时机交给宿主 Activity：失焦 / 回车 / 点空白 → onCommitRequested()。
 * 本类只管「值 → Map」与「快照去重」，不碰网络。
 */
public class InfoTableBinder {

    public interface Listener {
        /** 某一格改完（失焦/回车/点空白），宿主去提交 */
        void onCommitRequested();

        /** 姓名实时变化（同步详情页头部） */
        void onNameEdited(String name);
    }

    private static final String[] KEYS = {"name", "empNo", "dept", "title", "phone", "email", "hireDate"};
    private static final String[] LABELS = {"姓名", "工号", "部门", "职位", "手机", "邮箱", "入职日期"};

    private final Activity host;
    private final Map<String, EditText> cells = new LinkedHashMap<>();
    private final Map<String, String> saved = new LinkedHashMap<>();

    private Listener listener;
    /** 程序回填期间为 true：别把 setText 当成用户输入 */
    private boolean silent;

    public InfoTableBinder(Activity host, TableLayout table) {
        this.host = host;
        build(table);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    // ================= 构建 =================

    private void build(TableLayout table) {
        table.removeAllViews();
        table.setBackgroundColor(Ui.color(host, Ui.ATTR_OUTLINE_VARIANT));

        int one = Ui.dp(host, 1);
        int labelWidth = Ui.dp(host, 88);

        for (int i = 0; i < KEYS.length; i++) {
            TableRow row = new TableRow(host);
            int topMargin = i == 0 ? one : 0;

            TextView label = new TextView(host);
            label.setText(LABELS[i]);
            label.setTextSize(13);
            label.setTextColor(Ui.color(host, Ui.ATTR_ON_SURFACE_VARIANT));
            label.setGravity(Gravity.CENTER);
            label.setBackgroundResource(R.drawable.bg_cell_label);

            EditText cell = new EditText(host);
            cell.setTextSize(13);
            cell.setSingleLine(true);
            // NO_SUGGESTIONS：否则邮箱/工号会被拼写检查画红波浪线
            cell.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            cell.setImeOptions(EditorInfo.IME_ACTION_DONE);
            cell.setGravity(Gravity.CENTER_VERTICAL);
            cell.setTextColor(Ui.color(host, Ui.ATTR_ON_SURFACE));
            cell.setBackgroundResource(R.drawable.bg_cell_value);
            cell.setPadding(Ui.dp(host, 10), 0, Ui.dp(host, 6), 0);
            cell.setMinHeight(Ui.dp(host, 44));

            TableRow.LayoutParams labelParams =
                    new TableRow.LayoutParams(labelWidth, ViewGroup.LayoutParams.MATCH_PARENT);
            labelParams.setMargins(one, topMargin, one, one);

            TableRow.LayoutParams cellParams =
                    new TableRow.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            cellParams.setMargins(0, topMargin, one, one);

            row.addView(label, labelParams);
            row.addView(cell, cellParams);
            table.addView(row, new TableLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            cells.put(KEYS[i], cell);
            wire(cell, KEYS[i]);
        }
    }

    private void wire(final EditText cell, final String key) {
        cell.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus || silent) return;
            if ("name".equals(key) && listener != null) {
                listener.onNameEdited(cell.getText().toString().trim());
            }
            if (listener != null) listener.onCommitRequested();
        });

        cell.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard();
                view.clearFocus();   // 清焦点会触发上面的失焦提交
                return true;
            }
            return false;
        });

        if ("name".equals(key)) {
            cell.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (silent || listener == null) return;
                    listener.onNameEdited(s.toString().trim());
                }
            });
        }
    }

    // ================= 对外 =================

    /** 用服务端返回的整行回填，并把它记为「已保存快照」 */
    public void renderEmployee(Employee employee) {
        silent = true;
        cells.get("name").setText(safe(employee.getName()));
        cells.get("empNo").setText(safe(employee.getEmpNo()));
        cells.get("dept").setText(safe(employee.getDept()));
        cells.get("title").setText(safe(employee.getTitle()));
        cells.get("phone").setText(safe(employee.getPhone()));
        cells.get("email").setText(safe(employee.getEmail()));
        cells.get("hireDate").setText(safe(employee.getHireDate()));
        silent = false;
        markSaved();
    }

    public void clearAll() {
        silent = true;
        for (EditText cell : cells.values()) cell.setText("");
        silent = false;
        saved.clear();
    }

    /** 当前 7 个格子的值（trim 过） */
    public Map<String, String> values() {
        Map<String, String> now = new LinkedHashMap<>();
        for (String key : KEYS) {
            now.put(key, cells.get(key).getText().toString().trim());
        }
        return now;
    }

    /** 与上次保存的快照比较，没改就不发请求 */
    public boolean isDirty() {
        return !values().equals(saved);
    }

    public boolean isNameEmpty() {
        return cells.get("name").getText().toString().trim().isEmpty();
    }

    /** 回滚到上次保存的值（保存失败 / 非法输入时用） */
    public void revert() {
        silent = true;
        for (String key : KEYS) {
            cells.get(key).setText(saved.containsKey(key) ? saved.get(key) : "");
        }
        silent = false;
    }

    /** 把当前值记为新的已保存快照 */
    public void markSaved() {
        saved.clear();
        saved.putAll(values());
    }

    public void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) host.getSystemService(Activity.INPUT_METHOD_SERVICE);
        View focused = host.getCurrentFocus();
        if (imm != null && focused != null) {
            imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
