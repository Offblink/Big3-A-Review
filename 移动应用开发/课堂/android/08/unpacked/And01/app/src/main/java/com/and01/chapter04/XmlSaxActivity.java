package com.and01.chapter04;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.and01.R;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;
import org.xml.sax.helpers.DefaultHandler;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

public class XmlSaxActivity extends AppCompatActivity {
    /*
    * SAX 解析 XML 文件 事件驱动解析 逐行的解析-读取xml ,根据读取的内容,调用对应的事件方法
    * 事件方法: startDocument() endDocument() startElement() endElement() characters()
    * startDocument() 读取到xml 文件的开始标签时调用
    * endDocument() 读取到xml 文件的结束标签时调用
    * startElement() 读取到xml 文件的开始标签时调用
    * endElement() 读取到xml 文件的结束标签时调用
    * characters() 读取到xml 文件的文本内容时调用
    * 注意: 文本内容可能会被多个characters() 方法调用,所以需要在characters() 方法中拼接文本内容
    * 优点: 事件驱动解析,可以逐行解析xml 文件,不会占用过多内存,适合解析大文件
    * 缺点: 事件驱动解析,需要手动实现事件方法,比较繁琐
       * */

    private static final String FILE_NAME = "students_sax.xml";

    private EditText etId, etName, etAge, etMajor;
    private Button btnAdd, btnClearInput, btnCreateXml, btnParseFile, btnParseAssets, btnClearResult;
    private TextView tvResult;

    private final List<StudentBean> studentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xml_sax);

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
        btnCreateXml.setOnClickListener(v -> createXmlByString());
        btnParseFile.setOnClickListener(v -> parseFileBySax());
        btnParseAssets.setOnClickListener(v -> parseAssetsBySax());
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

        StudentBean s = new StudentBean();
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

    private void createXmlByString() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "请先添加学生数据", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            StringBuilder sb = new StringBuilder();
            sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            sb.append("<students>\n");

            for (StudentBean s : studentList) {
                sb.append("    <student id=\"").append(s.id).append("\">\n");
                sb.append("        <name>").append(s.name).append("</name>\n");
                sb.append("        <age>").append(s.age).append("</age>\n");
                sb.append("        <major>").append(s.major).append("</major>\n");
                sb.append("    </student>\n");
            }

            sb.append("</students>");

            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            OutputStreamWriter writer = new OutputStreamWriter(fos, "UTF-8");
            writer.write(sb.toString());
            writer.flush();
            writer.close();
            fos.close();

            Toast.makeText(this, "XML 写入成功！\n已写入 " + studentList.size() + " 条数据", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "写入失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseFileBySax() {
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            parseStreamBySax(fis, "SAX 解析【自建文件】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseAssetsBySax() {
        try {
            InputStream is = getAssets().open("students.xml");
            parseStreamBySax(is, "SAX 解析【assets 示例】");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void parseStreamBySax(InputStream is, String title) {
        try {
            SAXParserFactory factory = SAXParserFactory.newInstance(); //创建 SAXParserFactory 实例
            SAXParser saxParser = factory.newSAXParser(); //创建 SAXParser 实例
            XMLReader xmlReader = saxParser.getXMLReader(); //获取 XMLReader 实例

            SaxHandler handler = new SaxHandler(); //创建 SaxHandler 实例  SaxHandler 是一个事件处理类,继承自 DefaultHandler 类 具体的解析的规则
            /*
            * SaxHandler 就是具体的解析操作的自定义事件处理类,需要实现 DefaultHandler 类的事件方法
            * */
            xmlReader.setContentHandler(handler);
            xmlReader.parse(new InputSource(is));
            is.close();

            List<StudentBean> list = handler.getStudentList();
            StringBuilder sb = new StringBuilder();
            sb.append(title).append("（共 ").append(list.size()).append(" 条）\n\n");

            for (int i = 0; i < list.size(); i++) {
                StudentBean s = list.get(i);
                sb.append("【学生 ").append(i + 1).append("】\n");
                sb.append("  ID：").append(s.id).append("\n");
                sb.append("  姓名：").append(s.name).append("\n");
                sb.append("  年龄：").append(s.age).append("\n");
                sb.append("  专业：").append(s.major).append("\n\n");
            }

            tvResult.setText(sb.toString());
            Toast.makeText(this, "SAX 解析完成！", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "解析失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public static class StudentBean {
        public String id;
        public String name;
        public String age;
        public String major;
    }

    public static class SaxHandler extends DefaultHandler {

        private final List<StudentBean> studentList = new ArrayList<>(); //存储解析后的学生数据
        private StudentBean currentStudent; //当前解析的学生数据 对单个元素的封装的对象
        private StringBuilder currentValue; //标记当前读取到的文本内容

        public List<StudentBean> getStudentList() {
            return studentList;
        }

        @Override
        public void startDocument() throws SAXException {
            super.startDocument();
        }

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            super.startElement(uri, localName, qName, attributes);
            currentValue = new StringBuilder();
            if ("student".equals(qName)) {
                currentStudent = new StudentBean();
                currentStudent.id = attributes.getValue("id");
            }
        }

        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            super.characters(ch, start, length);
            currentValue.append(ch, start, length);
        }

        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            super.endElement(uri, localName, qName);
            if (currentStudent != null) {
                String value = currentValue.toString().trim();
                switch (qName) {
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
                        studentList.add(currentStudent);
                        currentStudent = null;
                        break;
                }
            }
        }
    }
}