package com.employeedir;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TableLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.employeedir.data.Api;
import com.employeedir.data.Employee;
import com.employeedir.data.InitialUtil;
import com.employeedir.ui.InfoTableBinder;
import com.employeedir.ui.Ui;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Map;

/**
 * 详情页 / 新增页（同一个布局，两种模式）：
 * - 编辑模式（EXTRA_ID > 0）：表格失焦或回车 → PUT 回写，成功用服务端返回的整行回填
 * - 新增模式（EXTRA_ID = -1）：顶栏出现「保存」，校验姓名后 POST
 * 头像：Glide 圆裁；没有 avatarUrl 时露出底下的姓氏首字。
 */
public class EmployeeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_employee_id";

    private int employeeId = -1;
    private boolean isNew;
    private Employee current;
    private InfoTableBinder binder;

    private TextView topTitle;
    private TextView saveButton;
    private ImageButton deleteButton;
    private TextView nameView;
    private TextView subView;
    private TextView avatarLetter;
    private ImageView avatarImage;

    private boolean inFlight;
    private Runnable pendingAfter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_employee_detail);

        employeeId = getIntent().getIntExtra(EXTRA_ID, -1);
        isNew = employeeId <= 0;

        topTitle = findViewById(R.id.tv_top_title);
        saveButton = findViewById(R.id.btn_save);
        deleteButton = findViewById(R.id.btn_delete);
        nameView = findViewById(R.id.tv_name);
        subView = findViewById(R.id.tv_sub);
        avatarLetter = findViewById(R.id.tv_avatar_letter);
        avatarImage = findViewById(R.id.iv_avatar_big);

        binder = new InfoTableBinder(this, (TableLayout) findViewById(R.id.tl_info));
        binder.setListener(new InfoTableBinder.Listener() {
            @Override
            public void onCommitRequested() {
                commit(null);
            }

            @Override
            public void onNameEdited(String name) {
                updateHeader(name.isEmpty() ? "新员工" : name, binder.values().get("dept"), binder.values().get("title"));
                avatarLetter.setText(name.isEmpty() ? "?" : name.substring(0, 1));
            }
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> handleBack());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleBack();
            }
        });

        if (isNew) {
            topTitle.setText(R.string.title_new);
            saveButton.setVisibility(View.VISIBLE);
            deleteButton.setVisibility(View.GONE);
            binder.clearAll();
            updateHeader("新员工", "", "");
            avatarLetter.setText("?");
            avatarImage.setImageDrawable(null);
            saveButton.setOnClickListener(v -> saveNew());
        } else {
            topTitle.setText(R.string.title_detail);
            deleteButton.setOnClickListener(v -> confirmDelete());
            loadEmployee();
        }
    }

    private void loadEmployee() {
        Api.get(employeeId, new Api.Cb<Employee>() {
            @Override
            public void ok(Employee data) {
                bindEmployee(data);
            }

            @Override
            public void fail(String message) {
                Ui.snackbar(findViewById(android.R.id.content), "读取失败：" + message);
            }
        });
    }

    private void bindEmployee(Employee employee) {
        current = employee;
        binder.renderEmployee(employee);
        updateHeader(employee.getName(), employee.getDept(), employee.getTitle());
        avatarLetter.setText(nullToEmpty(employee.getName()).isEmpty()
                ? "?" : employee.getName().substring(0, 1));
        Ui.loadAvatar(avatarImage, employee.getAvatarUrl());
    }

    private void updateHeader(String name, String dept, String title) {
        nameView.setText(name);
        String d = nullToEmpty(dept);
        String t = nullToEmpty(title);
        String sub = d.isEmpty() ? t : (t.isEmpty() ? d : d + " · " + t);
        subView.setText(sub);
    }

    // ================= 保存（编辑模式：失焦/回车即提交） =================

    private void commit(final Runnable after) {
        if (isNew || binder == null) {
            runSafely(after);
            return;
        }
        if (!binder.isDirty()) {
            runSafely(after);
            return;
        }
        if (binder.isNameEmpty()) {
            binder.revert();
            Ui.snackbar(findViewById(android.R.id.content), "姓名不能为空，已还原");
            return;
        }
        if (inFlight) {
            pendingAfter = after;
            return;
        }

        final Map<String, String> values = binder.values();
        inFlight = true;
        Api.update(toEmployee(values), new Api.Cb<Employee>() {
            @Override
            public void ok(Employee saved) {
                inFlight = false;
                setResult(RESULT_OK);
                bindEmployee(saved);
                Ui.snackbar(findViewById(android.R.id.content), "已保存");
                Runnable next = pendingAfter;
                pendingAfter = null;
                if (next != null) {
                    commit(next);
                } else {
                    runSafely(after);
                }
            }

            @Override
            public void fail(String message) {
                inFlight = false;
                pendingAfter = null;
                binder.revert();
                Ui.snackbar(findViewById(android.R.id.content), "保存失败：" + message);
            }
        });
    }

    // ================= 新增 =================

    private void saveNew() {
        if (inFlight) return;
        if (binder.isNameEmpty()) {
            Ui.snackbar(findViewById(android.R.id.content), "请先填写姓名");
            return;
        }
        inFlight = true;
        Api.create(toEmployee(binder.values()), new Api.Cb<Employee>() {
            @Override
            public void ok(Employee data) {
                inFlight = false;
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void fail(String message) {
                inFlight = false;
                Ui.snackbar(findViewById(android.R.id.content), "新增失败：" + message);
            }
        });
    }

    private Employee toEmployee(Map<String, String> values) {
        Employee employee = new Employee();
        employee.setId(current == null ? 0 : current.getId());
        employee.setName(values.get("name"));
        employee.setEmpNo(values.get("empNo"));
        employee.setDept(values.get("dept"));
        employee.setTitle(values.get("title"));
        employee.setPhone(values.get("phone"));
        employee.setEmail(values.get("email"));
        employee.setHireDate(values.get("hireDate"));

        // 只有真改了姓名才重算分组字母：否则音译失败会把员工挪到别的分组
        String name = values.get("name");
        String initial = current != null && name.equals(nullToEmpty(current.getName()))
                ? nullToEmpty(current.getInitial())
                : "";
        if (initial.isEmpty()) initial = String.valueOf(InitialUtil.of(name));
        employee.setInitial(initial);
        employee.setAvatarUrl(current == null ? "" : nullToEmpty(current.getAvatarUrl()));
        return employee;
    }

    // ================= 删除 =================

    private void confirmDelete() {
        if (current == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除员工")
                .setMessage("确定删除「" + current.getName() + "」吗？该操作不可撤销。")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        Api.delete(current.getId(), new Api.Cb<Void>() {
                            @Override
                            public void ok(Void data) {
                                setResult(RESULT_OK);
                                finish();
                            }

                            @Override
                            public void fail(String message) {
                                Ui.snackbar(findViewById(android.R.id.content), "删除失败：" + message);
                            }
                        }))
                .show();
    }

    // ================= 退出 =================

    private void handleBack() {
        if (isNew || binder == null) {
            finish();
            return;
        }
        // 正停在某个格子上时先把它提交掉，成功了再关页，避免列表看到旧值
        commit(this::finish);
    }

    private static void runSafely(Runnable runnable) {
        if (runnable == null) {
            return;
        }
        runnable.run();
    }

    /**
     * 点表格外的空白区域主动清焦点 —— Android 不会自动让 EditText 失焦，
     * 「点空白处回写」全靠这里兜住。
     */
    @Override
    public boolean dispatchTouchEvent(@NonNull MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_DOWN) {
            View focused = getCurrentFocus();
            if (focused instanceof EditText) {
                Rect rect = new Rect();
                focused.getGlobalVisibleRect(rect);
                if (!rect.contains((int) ev.getRawX(), (int) ev.getRawY())) {
                    focused.clearFocus();
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
