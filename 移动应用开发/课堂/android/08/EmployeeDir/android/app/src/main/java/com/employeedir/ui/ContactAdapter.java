package com.employeedir.ui;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.employeedir.R;
import com.employeedir.data.Employee;

import java.text.Collator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 通讯录列表适配器：扁平化成 [分组字母条, 员工行, 员工行, ...] 两种 viewType。
 *
 * 分组顺序 A→Z→#；组内按拼音序（Collator(CHINA)，服务端的二进制序不参与展示顺序）。
 * 同时维护「字母 → 该组首行 adapter position」的映射，供右侧索引条跳转。
 */
public class ContactAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface Listener {
        void onEmployeeClick(Employee employee);

        void onEmployeeLongClick(Employee employee);
    }

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_EMPLOYEE = 1;

    /** 一行：分组字母条 或 员工卡片 */
    public static class Row {
        public final int type;
        public final char letter;
        public final Employee employee;
        public final boolean firstInGroup;
        public final boolean lastInGroup;

        Row(int type, char letter, Employee employee, boolean firstInGroup, boolean lastInGroup) {
            this.type = type;
            this.letter = letter;
            this.employee = employee;
            this.firstInGroup = firstInGroup;
            this.lastInGroup = lastInGroup;
        }
    }

    private final List<Row> rows = new ArrayList<>();
    private final Map<Character, Integer> letterPosition = new HashMap<>();
    private final Set<Character> letters = new LinkedHashSet<>();
    private final LayoutInflater inflater;
    private Listener listener;

    public ContactAdapter(android.content.Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    // ================= 数据 =================

    public void setData(List<Employee> source) {
        rows.clear();
        letterPosition.clear();
        letters.clear();

        Map<Character, List<Employee>> byLetter = new HashMap<>();
        if (source != null) {
            for (Employee employee : source) {
                byLetter.computeIfAbsent(normalizeInitial(employee), k -> new ArrayList<>()).add(employee);
            }
        }

        final Collator collator = Collator.getInstance(Locale.CHINA);
        List<Character> order = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) order.add(c);
        order.add('#');

        for (char letter : order) {
            List<Employee> group = byLetter.get(letter);
            if (group == null || group.isEmpty()) continue;
            group.sort((a, b) -> collator.compare(safe(a.getName()), safe(b.getName())));

            letters.add(letter);
            letterPosition.put(letter, rows.size());
            rows.add(new Row(TYPE_HEADER, letter, null, false, false));
            for (int i = 0; i < group.size(); i++) {
                rows.add(new Row(TYPE_EMPLOYEE, letter, group.get(i), i == 0, i == group.size() - 1));
            }
        }
        notifyDataSetChanged();
    }

    /** 该字母分组的首行位置；没有该分组返回 null */
    public Integer positionOfLetter(char letter) {
        return letterPosition.get(letter);
    }

    public Set<Character> availableLetters() {
        return letters;
    }

    public int letterCount() {
        return letters.size();
    }

    public Row rowAt(int position) {
        return rows.get(position);
    }

    /** 该位置所属分组的字母（索引条滚动联动用） */
    public char letterAt(int position) {
        if (position < 0 || position >= rows.size()) return 0;
        return rows.get(position).letter;
    }

    /** 从 from 之后找下一个分组字母条的位置，没有返回 -1（吸顶头推挤用） */
    public int nextHeaderPosition(int from) {
        for (int i = from + 1; i < rows.size(); i++) {
            if (rows.get(i).type == TYPE_HEADER) return i;
        }
        return -1;
    }

    // ================= RecyclerView =================

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_contact_header, parent, false);
            return new HeaderHolder(view);
        }
        View view = inflater.inflate(R.layout.item_contact, parent, false);
        return new EmployeeHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        if (row.type == TYPE_HEADER && holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).section.setText(String.valueOf(row.letter));
            return;
        }
        if (!(holder instanceof EmployeeHolder)) return;

        EmployeeHolder h = (EmployeeHolder) holder;
        Employee employee = row.employee;
        String name = safe(employee.getName());
        h.name.setText(name);
        h.sub.setText(subtitle(employee));
        h.letter.setText(name.isEmpty() ? "?" : name.substring(0, 1));
        Ui.loadAvatar(h.avatar, employee.getAvatarUrl());

        // 组与组之间留 10dp 空隙；同组行紧贴，圆角卡片由 ContactDecoration 画
        RecyclerView.LayoutParams lp = (RecyclerView.LayoutParams) h.itemView.getLayoutParams();
        int topMargin = row.firstInGroup ? Ui.dp(h.itemView.getContext(), 10) : 0;
        if (lp.topMargin != topMargin) {
            lp.topMargin = topMargin;
            h.itemView.setLayoutParams(lp);
        }
    }

    private String subtitle(Employee employee) {
        String dept = safe(employee.getDept());
        String title = safe(employee.getTitle());
        if (TextUtils.isEmpty(dept)) return title;
        if (TextUtils.isEmpty(title)) return dept;
        return dept + " · " + title;
    }

    private static char normalizeInitial(Employee employee) {
        String initial = employee.getInitial();
        if (initial != null && !initial.isEmpty()) {
            char c = Character.toUpperCase(initial.charAt(0));
            if ((c >= 'A' && c <= 'Z') || c == '#') return c;
        }
        return '#';
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    // ================= ViewHolder =================

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView section;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            section = itemView.findViewById(R.id.tv_section);
        }
    }

    class EmployeeHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView sub;
        final TextView letter;
        final ImageView avatar;

        EmployeeHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_name);
            sub = itemView.findViewById(R.id.tv_sub);
            letter = itemView.findViewById(R.id.tv_letter);
            avatar = itemView.findViewById(R.id.iv_avatar);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position == RecyclerView.NO_POSITION || listener == null) return;
                Row row = rows.get(position);
                if (row.type == TYPE_EMPLOYEE) listener.onEmployeeClick(row.employee);
            });
            itemView.setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position == RecyclerView.NO_POSITION || listener == null) return false;
                Row row = rows.get(position);
                if (row.type != TYPE_EMPLOYEE) return false;
                listener.onEmployeeLongClick(row.employee);
                return true;
            });
        }
    }
}
