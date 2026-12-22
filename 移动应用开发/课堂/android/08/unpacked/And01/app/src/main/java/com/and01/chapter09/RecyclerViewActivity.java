package com.and01.chapter09;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.and01.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 第九章案例：RecyclerView+CardView 联系人列表
 *
 * 功能说明：
 * 1. 使用RecyclerView展示联系人列表
 * 2. CardView实现卡片样式
 * 3. 自定义Adapter和ViewHolder
 * 4. 点击事件处理
 *
 * 知识点：
 * - RecyclerView三要素
 * - Adapter/ViewHolder
 * - LinearLayoutManager
 * - CardView卡片布局
 * - 点击事件回调
 */
public class RecyclerViewActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ContactAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recycler_view);

        recyclerView = findViewById(R.id.rv_contacts);

        // 准备数据
        List<Contact> contacts = new ArrayList<>();
        contacts.add(new Contact("张三", "13800138001", "软件1班"));
        contacts.add(new Contact("李四", "13800138002", "软件1班"));
        contacts.add(new Contact("王五", "13800138003", "软件2班"));
        contacts.add(new Contact("赵六", "13800138004", "软件2班"));
        contacts.add(new Contact("钱七", "13800138005", "软件3班"));
        contacts.add(new Contact("孙八", "13800138006", "软件3班"));

        // 设置LayoutManager
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 设置Adapter
        adapter = new ContactAdapter(contacts);
        adapter.setOnItemClickListener((position, contact) -> {
            // 点击事件
        });
        recyclerView.setAdapter(adapter);
    }

    // ============ 数据模型 ============
    public static class Contact {
        String name, phone, className;
        public Contact(String name, String phone, String className) {
            this.name = name; this.phone = phone; this.className = className;
        }
    }

    // ============ Adapter ============
    public static class ContactAdapter
            extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

        private List<Contact> data;
        private OnItemClickListener listener;

        public ContactAdapter(List<Contact> data) { this.data = data; }

        public void setOnItemClickListener(OnItemClickListener l) { listener = l; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_contact_card, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Contact contact = data.get(position);
            holder.tvName.setText(contact.name);
            holder.tvPhone.setText(contact.phone);
            holder.tvClass.setText(contact.className);

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(position, contact);
            });
        }

        @Override
        public int getItemCount() { return data.size(); }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPhone, tvClass;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.item_tv_name);
                tvPhone = itemView.findViewById(R.id.item_tv_phone);
                tvClass = itemView.findViewById(R.id.item_tv_class);
            }
        }

        public interface OnItemClickListener {
            void onItemClick(int position, Contact contact);
        }
    }
}
