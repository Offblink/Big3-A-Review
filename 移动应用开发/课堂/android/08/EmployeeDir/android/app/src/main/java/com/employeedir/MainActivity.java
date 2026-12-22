package com.employeedir;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.employeedir.data.Api;
import com.employeedir.data.Employee;
import com.employeedir.ui.ContactAdapter;
import com.employeedir.ui.ContactDecoration;
import com.employeedir.ui.LetterIndexBar;
import com.employeedir.ui.Ui;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * 通讯录列表页：
 * - RecyclerView 分组展示（A→Z→#），组内按拼音序
 * - 右侧字母索引条：点/拖跳分组，当前分组高亮，滚动时吸顶字母条跟着变
 * - 点卡片进详情；长按删除；右下 FAB 新增
 */
public class MainActivity extends AppCompatActivity implements ContactAdapter.Listener {

    private RecyclerView recyclerView;
    private LinearLayoutManager layoutManager;
    private ContactAdapter adapter;
    private ContactDecoration decoration;
    private LetterIndexBar indexBar;
    private TextView subtitle;
    private TextView emptyView;

    private final ActivityResultLauncher<Intent> detailLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) load();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.rv_contacts);
        indexBar = findViewById(R.id.index_bar);
        subtitle = findViewById(R.id.tv_subtitle);
        emptyView = findViewById(R.id.tv_empty);

        adapter = new ContactAdapter(this);
        adapter.setListener(this);

        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);

        // 索引条的高亮不自己算：由吸顶字母条（onDrawOver）在分组变化时回调，
        // 这样「顶部字母」和「右侧高亮」永远是同一个字母
        decoration = new ContactDecoration(this, adapter);
        decoration.setOnSectionChangedListener(indexBar::setActiveLetter);
        recyclerView.addItemDecoration(decoration);

        indexBar.setOnLetterSelectedListener(letter -> {
            Integer position = adapter.positionOfLetter(letter);
            if (position != null) {
                layoutManager.scrollToPositionWithOffset(position, 0);
                indexBar.setActiveLetter(letter);
            }
        });

        findViewById(R.id.fab_add).setOnClickListener(v -> openDetail(-1));

        load();
    }

    private void load() {
        subtitle.setText(R.string.subtitle_loading);
        Api.list(new Api.Cb<List<Employee>>() {
            @Override
            public void ok(List<Employee> data) {
                int count = data == null ? 0 : data.size();
                boolean firstLoad = adapter.getItemCount() == 0;
                adapter.setData(data);
                decoration.resetSection();          // 数据换了，重新让吸顶字母条回调一次
                indexBar.setAvailableLetters(adapter.availableLetters());
                emptyView.setVisibility(count == 0 ? View.VISIBLE : View.GONE);

                emptyView.setOnClickListener(null);
                if (count == 0) {
                    emptyView.setText(R.string.empty);
                    indexBar.setActiveLetter((char) 0);
                    subtitle.setText("0 位员工");
                } else {
                    subtitle.setText(count + " 位员工 · " + adapter.letterCount() + " 个分组");
                    // 从详情页回来时保留滚动位置，只有首次加载才回到顶部
                    if (firstLoad) recyclerView.scrollToPosition(0);
                }
            }

            @Override
            public void fail(String message) {
                subtitle.setText("加载失败");
                // 失败态必须能重试：服务端重启/没起时不至于只能杀进程
                emptyView.setText("加载失败：" + message + "\n点这里重试");
                emptyView.setVisibility(View.VISIBLE);
                emptyView.setOnClickListener(v -> load());
                Ui.snackbar(findViewById(android.R.id.content), message);
            }
        });
    }

    private void openDetail(int employeeId) {
        Intent intent = new Intent(this, EmployeeDetailActivity.class);
        intent.putExtra(EmployeeDetailActivity.EXTRA_ID, employeeId);
        detailLauncher.launch(intent);
    }

    @Override
    public void onEmployeeClick(Employee employee) {
        openDetail(employee.getId());
    }

    @Override
    public void onEmployeeLongClick(final Employee employee) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("删除员工")
                .setMessage("确定删除「" + employee.getName() + "」吗？该操作不可撤销。")
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        Api.delete(employee.getId(), new Api.Cb<Void>() {
                            @Override
                            public void ok(Void data) {
                                Ui.snackbar(findViewById(android.R.id.content), "已删除 " + employee.getName());
                                load();
                            }

                            @Override
                            public void fail(String message) {
                                Ui.snackbar(findViewById(android.R.id.content), "删除失败：" + message);
                            }
                        }))
                .show();
    }
}
