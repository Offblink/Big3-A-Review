package com.and01.chapter04;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

public class XmlDomActivity extends AppCompatActivity {
    //DOM是一个最为传统的XML解析方式，它将XML文档加载到内存中，然后通过DOM树来访问和修改文档。
    //缺点：占用内存多，解析速度慢。要求解析的XML文档大小不能太大。
    //优点：简单易用，支持所有XML功能。

    private static final String FILE_NAME = "students_dom.xml";

    private EditText etId, etName, etAge, etMajor;
    private Button btnAdd, btnClearInput, btnCreateXml, btnParseFile, btnParseAssets, btnClearResult;
    private TextView tvResult;

    private final List<Student> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xml_dom);

        //初始化控件--获取控件实例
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

        //设置按钮点击事件监听处理
        btnAdd.setOnClickListener(v -> addStudent());
        btnClearInput.setOnClickListener(v -> clearInput());
        btnCreateXml.setOnClickListener(v -> createXmlByDom());
        btnParseFile.setOnClickListener(v -> parseFileByDom());
        btnParseAssets.setOnClickListener(v -> parseAssetsByDom());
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

        studentList.add(new Student(id, name, age, major));
        Toast.makeText(this, "添加成功，当前共 " + studentList.size() + " 条", Toast.LENGTH_SHORT).show();
        clearInput();
    }

    private void clearInput() {
        etId.setText("");
        etName.setText("");
        etAge.setText("");
        etMajor.setText("");
    }

    private void createXmlByDom() {
        if (studentList.isEmpty()) { //判断要生成的文件的数据集合list是否为空
            Toast.makeText(this, "请先添加学生数据", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.newDocument();

            Element root = document.createElement("students"); //生成一个根节点students
            document.appendChild(root); //将根节点添加到文档中,创建xml文档

            for (Student s : studentList) { //遍历集合list，将每个Student对象转换为xml元素
                Element studentEl = document.createElement("student");
                studentEl.setAttribute("id", s.id);

                Element nameEl = document.createElement("name");
                nameEl.appendChild(document.createTextNode(s.name));
                studentEl.appendChild(nameEl);

                Element ageEl = document.createElement("age");
                ageEl.appendChild(document.createTextNode(s.age));
                studentEl.appendChild(ageEl);

                Element majorEl = document.createElement("major");
                majorEl.appendChild(document.createTextNode(s.major));
                studentEl.appendChild(majorEl);

                root.appendChild(studentEl);
            }

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer transformer = tf.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.VERSION, "1.0");

            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            transformer.transform(new DOMSource(document), new StreamResult(fos));
            fos.close();

            Toast.makeText(this, "DOM 创建 XML 成功！", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "创建失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseFileByDom() {
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            parseStreamByDom(fis, "DOM 解析【自建文件】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseAssetsByDom() {
        try {
            InputStream is = getAssets().open("students.xml");
            parseStreamByDom(is, "DOM 解析【assets 示例】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseStreamByDom(InputStream is, String title) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(is);
            is.close();

            NodeList nodeList = document.getElementsByTagName("student");
            List<Student> list = new ArrayList<>();

            for (int i = 0; i < nodeList.getLength(); i++) {
                Element element = (Element) nodeList.item(i);
                Student s = parseStudent(element); //每取到一个student元素，就解析出一个Student对象，添加到list中去
                list.add(s);
            }

            StringBuilder sb = new StringBuilder();
            sb.append(title).append("（共 ").append(list.size()).append(" 条）\n\n");

            for (int i = 0; i < list.size(); i++) {
                appendStudentInfo(sb, i + 1, list.get(i));
            }

            tvResult.setText(sb.toString());
            Toast.makeText(this, "DOM 解析完成！", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @NonNull
    private Student parseStudent(Element element) {
        String id = element.getAttribute("id");
        String name = element.getElementsByTagName("name").item(0).getTextContent();
        String age = element.getElementsByTagName("age").item(0).getTextContent();
        String major = element.getElementsByTagName("major").item(0).getTextContent();
        return new Student(id, name, age, major);
    }

    private void appendStudentInfo(StringBuilder sb, int index, Student s) {
        sb.append("【学生 ").append(index).append("】\n");
        sb.append("  ID：").append(s.id).append("\n");
        sb.append("  姓名：").append(s.name).append("\n");
        sb.append("  年龄：").append(s.age).append("\n");
        sb.append("  专业：").append(s.major).append("\n\n");
    }

    public static class Student { //对应xml文件 创建的模型封装类
        public String id;
        public String name;
        public String age;
        public String major;

        public Student(String id, String name, String age, String major) {
            this.id = id;
            this.name = name;
            this.age = age;
            this.major = major;
        }
    }
}