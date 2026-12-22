package com.and01.chapter04;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;
import org.xmlpull.v1.XmlSerializer;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class XmlPullActivity extends AppCompatActivity {
    /*
    * pull的解析解析xml文件
    * pull对比Dom解析xml文件的效率高 使用的方式是事件驱动 操作的难度要低于SAX的事件驱动
    * pull的解析xml文件的步骤
    * 1. 创建XmlPullParserFactory对象
    * 2. 创建XmlPullParser对象
    * 3. 解析xml文件
    * 4. 关闭XmlPullParser对象
    * */

    private static final String FILE_NAME = "students_pull.xml";

    private EditText etId, etName, etAge, etMajor;
    private Button btnAdd, btnClearInput, btnCreateXml, btnParseFile, btnParseAssets, btnClearResult;
    private TextView tvResult;

    private final List<PullStudent> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xml_pull);

        etId = findViewById(R.id.et_id);
        etName = findViewById(R.id.et_name);
        etAge = findViewById(R.id.et_age);
        etMajor = findViewById(R.id.et_major);
        btnAdd = findViewById(R.id.btn_add);
        btnClearInput = findViewById(R.id.btn_clear_input);
        btnCreateXml = findViewById(R.id.btn_create_xml);
        btnParseFile = findViewById(R.id.btn_parse_file);
        btnParseAssets = findViewById(R.id.btn_parse_assets);
        btnClearResult = findViewById(R.id.btn_clear_result);
        tvResult = findViewById(R.id.tv_result);

        btnAdd.setOnClickListener(v -> addStudent());
        btnClearInput.setOnClickListener(v -> clearInput());
        btnCreateXml.setOnClickListener(v -> createXmlBySerializer());
        btnParseFile.setOnClickListener(v -> parseFileByPull());
        btnParseAssets.setOnClickListener(v -> parseAssetsByPull());
        btnClearResult.setOnClickListener(v -> tvResult.setText(""));
    }

    private void addStudent() {
        String id = etId.getText().toString().trim();
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String major = etMajor.getText().toString().trim();

        if (id.isEmpty() || name.isEmpty()) {
            Toast.makeText(this, "ID 和姓名不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        PullStudent s = new PullStudent();
        s.id = id;
        s.name = name;
        s.age = age;
        s.major = major;
        studentList.add(s);
        Toast.makeText(this, "添加成功，当前共 " + studentList.size() + " 条", Toast.LENGTH_SHORT).show();
        clearInput();
    }

    private void clearInput() {
        etId.setText("");
        etName.setText("");
        etAge.setText("");
        etMajor.setText("");
    }

    private void createXmlBySerializer() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "请先添加学生数据", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlSerializer serializer = factory.newSerializer();

            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            OutputStreamWriter writer = new OutputStreamWriter(fos, "UTF-8");
            serializer.setOutput(writer);

            serializer.startDocument("UTF-8", true);
            serializer.startTag(null, "students"); //创建一个根节点

            for (PullStudent s : studentList) {
                serializer.startTag(null, "student");
                serializer.attribute(null, "id", s.id);

                serializer.startTag(null, "name");
                serializer.text(s.name);
                serializer.endTag(null, "name");

                serializer.startTag(null, "age");
                serializer.text(s.age);
                serializer.endTag(null, "age");

                serializer.startTag(null, "major");
                serializer.text(s.major);
                serializer.endTag(null, "major");

                serializer.endTag(null, "student");
            }

            serializer.endTag(null, "students");
            serializer.endDocument();

            writer.flush();
            writer.close();
            fos.close();

            Toast.makeText(this, "XmlSerializer 创建 XML 成功！\n已写入 " + studentList.size() + " 条", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "创建失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseFileByPull() {
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            parseStreamByPull(fis, "PULL 解析【自建文件】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseAssetsByPull() {
        try {
            InputStream is = getAssets().open("students.xml");
            parseStreamByPull(is, "PULL 解析【assets 示例】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseStreamByPull(InputStream is, String title) {
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser pullParser = factory.newPullParser();
            pullParser.setInput(is, "UTF-8");

            List<PullStudent> list = new ArrayList<>();
            PullStudent currentStudent = null;
            StringBuilder textHolder = new StringBuilder();

            int eventType = pullParser.getEventType(); // 获取当前事件类型的状态 0 表示文档开始

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = pullParser.getName(); // 获取当前标签名

                switch (eventType) {
                    case XmlPullParser.START_TAG:
                        if ("student".equals(tagName)) {
                            currentStudent = new PullStudent();
                            currentStudent.id = pullParser.getAttributeValue(null, "id");
                            textHolder.setLength(0);
                        }
                        break;

                    case XmlPullParser.TEXT:
                        if (currentStudent != null) {
                            textHolder.append(pullParser.getText());
                        }
                        break;

                    case XmlPullParser.END_TAG:
                        if (currentStudent != null) {
                            String value = textHolder.toString().trim();
                            switch (tagName) {
                                case "name":
                                    currentStudent.name = value;
                                    break;
                                case "age":
                                    currentStudent.age = value;
                                    break;
                                case "major":
                                    currentStudent.major = value;
                                    break;
                                case "student":
                                    list.add(currentStudent);
                                    currentStudent = null;
                                    break;
                            }
                            textHolder.setLength(0);
                        }
                        break;
                }

                eventType = pullParser.next();
            }

            is.close();

            StringBuilder sb = new StringBuilder();
            sb.append(title).append("（共 ").append(list.size()).append(" 条）\n\n");

            for (int i = 0; i < list.size(); i++) {
                PullStudent s = list.get(i);
                sb.append("【学生 ").append(i + 1).append("】\n");
                sb.append("  ID：").append(s.id).append("\n");
                sb.append("  姓名：").append(s.name).append("\n");
                sb.append("  年龄：").append(s.age).append("\n");
                sb.append("  专业：").append(s.major).append("\n\n");
            }

            tvResult.setText(sb.toString());
            Toast.makeText(this, "PULL 解析完成！", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static class PullStudent {
        public String id;
        public String name;
        public String age;
        public String major;
    }
}