# 教学知识点：XML 三种解析方式（SAX / PULL / DOM）

---

## 一、为什么需要 XML 解析

Android 开发中经常需要处理 XML 格式的数据：
- 本地配置文件
- 网络接口返回的 XML
- AndroidManifest.xml 本身也是 XML

本项目演示三种主流的 XML 解析方式，通过同一个 XML 文件 `students.xml` 进行对比。

### 待解析的 XML 结构

```xml
<?xml version="1.0" encoding="UTF-8"?>
<students>
    <student id="001">
        <name>张三</name>
        <age>20</age>
        <major>软件工程</major>
    </student>
    <student id="002">
        <name>李四</name>
        <age>21</age>
        <major>计算机科学</major>
    </student>
</students>
```

---

## 二、三种方式对比总览

| 对比项 | SAX | PULL | DOM |
|---|---|---|---|
| **工作原理** | 事件驱动（观察者模式） | 事件驱动（主动轮询） | 一次性加载到内存成树 |
| **内存占用** | 低（逐行处理） | 低（逐行处理） | **高**（整个 XML 树在内存） |
| **解析速度** | 快 | 快 | 稍慢 |
| **代码复杂度** | 复杂（5 个事件方法） | 中等（while + switch） | **简单**（getElementsByTagName） |
| **能否修改 XML** | ❌ 不能 | ❌ 不能 | ✅ 可以 |
| **能否随机访问** | ❌ 只能从头遍历 | ❌ 只能从头遍历 | ✅ 任意节点 |
| **适合场景** | 大文件、只读解析 | 大文件、只读解析 | 小文件、需要修改 |
| **Android 中推荐** | - | ✅ **PULL**（内置） | - |
| **本项目案例** | XmlSaxActivity | XmlPullActivity | XmlDomActivity |

---

## 三、SAX 解析 —— 事件驱动（观察者模式）

### 3.1 SAX 工作原理

SAX（Simple API for XML）是**事件驱动型**解析器。解析器从头到尾逐行扫描 XML，遇到不同的元素/文本/文档开始/结束时，会**回调**对应方法。

```
SAX 解析过程：

  XML 文件：
  <student id="001">      ← startElement("student") + attributes.getValue("id")
      <name>张三</name>   ← startElement("name") → characters("张三") → endElement("name")
      <age>20</age>       ← startElement("age") → characters("20") → endElement("age")
  </student>              ← endElement("student") → 加入 List

SaxHandler（继承 DefaultHandler）重写 5 个事件方法：
  ├─ startDocument()    → 文档开始
  ├─ startElement()     → 开始标签
  ├─ characters()       → 文本内容（⚠️ 可能多次调用！要拼接）
  ├─ endElement()       → 结束标签
  └─ endDocument()      → 文档结束
```

### 3.2 XmlSaxActivity 核心代码

```java
// XmlSaxActivity.java:163-172
SAXParserFactory factory = SAXParserFactory.newInstance();
SAXParser saxParser = factory.newSAXParser();
XMLReader xmlReader = saxParser.getXMLReader();

SaxHandler handler = new SaxHandler();   // 自定义事件处理器
xmlReader.setContentHandler(handler);
xmlReader.parse(new InputSource(inputStream));

List<StudentBean> result = handler.getStudentList();
```

### 3.3 SaxHandler —— 五个事件方法

```java
// XmlSaxActivity.java:204-257
public static class SaxHandler extends DefaultHandler {

    private final List<StudentBean> studentList = new ArrayList<>();
    private StudentBean currentStudent;
    private StringBuilder currentValue;   // 拼接文本内容

    // 1. 文档开始
    @Override public void startDocument() {}

    // 2. 开始标签（<student>, <name> 等）
    @Override
    public void startElement(String uri, String localName, String qName, Attributes attributes) {
        currentValue = new StringBuilder();
        if ("student".equals(qName)) {
            currentStudent = new StudentBean();
            currentStudent.id = attributes.getValue("id");  // 属性取值
        }
    }

    // 3. 文本内容（⚠️ 可能被多次调用，所以要 append 拼接）
    @Override
    public void characters(char[] ch, int start, int length) {
        currentValue.append(ch, start, length);
    }

    // 4. 结束标签（</student>, </name> 等）
    @Override
    public void endElement(String uri, String localName, String qName) {
        if (currentStudent != null) {
            String value = currentValue.toString().trim();
            switch (qName) {
                case "name":   currentStudent.name = value;  break;
                case "age":    currentStudent.age = value;   break;
                case "major":  currentStudent.major = value; break;
                case "student":
                    studentList.add(currentStudent);  // 完整一条 → 加入集合
                    currentStudent = null;            // 清空准备下一条
                    break;
            }
        }
    }

    // 5. 文档结束
    @Override public void endDocument() {}
}
```

### SAX 注意点

| 坑 | 解决方案 |
|---|---|
| `characters()` 可能多次调用 | 必须用 StringBuilder **拼接** |
| 文本前后可能有空白 | 取值后调用 `.trim()` |
| 要自己维护状态 | 用 currentStudent + switch 管理 |
| 属性在 startElement 中取 | `attributes.getValue("id")` |

---

## 四、PULL 解析 —— 事件驱动（主动轮询）

### 4.1 PULL vs SAX 的核心区别

| 对比 | SAX（观察者） | PULL（主动轮询） |
|---|---|---|
| 控制权 | 解析器推事件给你 | **你主动问解析器当前是什么事件** |
| 代码流程 | 分散在多个回调方法中 | **集中在一个 while 循环里** |
| 停止时机 | 无法中途停止 | **可以在任意时刻 break** |
| Android 支持 | 需要引入额外库 | **Android 内置** |

```
PULL 解析过程：

  while (eventType != XmlPullParser.END_DOCUMENT) {
      switch (eventType) {
          case START_TAG:  // <student> <name> ...
          case TEXT:       // 文本内容
          case END_TAG:    // </student> </name> ...
      }
      eventType = pullParser.next();  // 主动取下一个事件
  }
```

### 4.2 XmlPullActivity 核心代码

```java
// XmlPullActivity.java:167-220
XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
XmlPullParser pullParser = factory.newPullParser();
pullParser.setInput(inputStream, "UTF-8");

List<PullStudent> list = new ArrayList<>();
PullStudent currentStudent = null;
StringBuilder textHolder = new StringBuilder();

int eventType = pullParser.getEventType();   // 获取第一个事件

while (eventType != XmlPullParser.END_DOCUMENT) {

    switch (eventType) {
        case XmlPullParser.START_TAG:
            if ("student".equals(pullParser.getName())) {
                currentStudent = new PullStudent();
                currentStudent.id = pullParser.getAttributeValue(null, "id");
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
                switch (pullParser.getName()) {
                    case "name":   currentStudent.name = value;   break;
                    case "age":    currentStudent.age = value;    break;
                    case "major":  currentStudent.major = value;  break;
                    case "student":
                        list.add(currentStudent);
                        currentStudent = null;
                        break;
                }
                textHolder.setLength(0);  // 清空 StringBuffer
            }
            break;
    }

    eventType = pullParser.next();   // 主动取下一个事件
}
```

### PULL 事件类型常量

| 常量 | 含义 |
|---|---|
| `START_DOCUMENT` (0) | 文档开始 |
| `END_DOCUMENT` (1) | 文档结束 |
| `START_TAG` (2) | 开始标签 |
| `END_TAG` (3) | 结束标签 |
| `TEXT` (4) | 文本内容 |

---

## 五、DOM 解析 —— 一次性加载成树

### 5.1 DOM 工作原理

DOM（Document Object Model）是将整个 XML 文档加载到内存中，构建成**树形结构**。你可以像操作 HTML DOM 一样，随意访问任意节点。

```
DOM 树结构：

        Document
           │
        students（根节点）
           │
     ┌─────┴─────┐
     │           │
  student      student
  (id=001)    (id=002)
     │           │
  ┌──┼──┐    ┌──┼──┐
  │  │  │    │  │  │
name age major name age major
 │  │  │    │  │  │
张 20 软件   李 21 计算机
三    工程   四    科学
```

### 5.2 XmlDomActivity 核心代码

```java
// XmlDomActivity.java:167-179
DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
DocumentBuilder builder = factory.newDocumentBuilder();
Document document = builder.parse(inputStream);

NodeList nodeList = document.getElementsByTagName("student");
List<Student> list = new ArrayList<>();

for (int i = 0; i < nodeList.getLength(); i++) {
    Element element = (Element) nodeList.item(i);
    Student s = parseStudent(element);  // 从 Element 中取值
    list.add(s);
}
```

### 5.3 从 Element 中取值

```java
// XmlDomActivity.java:198-204
private Student parseStudent(Element element) {
    String id = element.getAttribute("id");
    String name = element.getElementsByTagName("name")
                      .item(0).getTextContent();
    String age = element.getElementsByTagName("age")
                    .item(0).getTextContent();
    String major = element.getElementsByTagName("major")
                      .item(0).getTextContent();
    return new Student(id, name, age, major);
}
```

### DOM 的写操作（XML 生成）

DOM 不仅能解析，还能创建和修改 XML：

```java
// XmlDomActivity.java:102-136
DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
DocumentBuilder builder = factory.newDocumentBuilder();
Document document = builder.newDocument();

// 创建根节点
Element root = document.createElement("students");
document.appendChild(root);

// 为每个 Student 创建节点
Element studentEl = document.createElement("student");
studentEl.setAttribute("id", s.id);

Element nameEl = document.createElement("name");
nameEl.appendChild(document.createTextNode(s.name));
studentEl.appendChild(nameEl);

root.appendChild(studentEl);

// 用 Transformer 输出为文件
TransformerFactory tf = TransformerFactory.newInstance();
Transformer transformer = tf.newTransformer();
transformer.transform(new DOMSource(document), new StreamResult(fileOutputStream));
```

---

## 六、XML 写入的三种方式

本项目也演示了 XML 的**生成（写入）**，三种方式各有不同：

| 方式 | 写入 API | 优点 | 缺点 |
|---|---|---|---|
| **纯字符串拼接** | `StringBuilder.append()` | 简单直观 | 容易写错转义、格式难控制 |
| **XmlSerializer** | `XmlPullParserFactory.newSerializer()` | 事件驱动，内存低 | 结构比字符串复杂 |
| **DOM Transformer** | `Transformer.transform()` | 结构清晰、可修改 | 占用内存多 |

---

## 七、三种解析完整对比表

| 维度 | SAX | PULL | DOM |
|---|---|---|---|
| **内存** | 低 | 低 | 高（整棵树） |
| **速度** | 快 | 快 | 稍慢 |
| **代码复杂度** | 高（5事件） | 中（while+switch） | 低（getElementBy） |
| **Android 内置** | ❌ | ✅ | ✅ |
| **能否随机访问** | ❌ | ❌ | ✅ |
| **能否修改 XML** | ❌ | ❌ | ✅ |
| **代码位置** | XmlSaxActivity | XmlPullActivity | XmlDomActivity |
| **推荐程度** | 了解即可 | ⭐⭐⭐ 首选 | 小文件可用 |

---

## 八、三种方式统一的数据封装 Bean

```java
// SAX 的 StudentBean（XmlSaxActivity.java:197-202）
public static class StudentBean {
    public String id;
    public String name;
    public String age;
    public String major;
}

// PULL 的 PullStudent（XmlPullActivity.java:245-250）
public static class PullStudent {
    public String id;
    public String name;
    public String age;
    public String major;
}

// DOM 的 Student（XmlDomActivity.java:214-227）
public static class Student {
    public String id;
    public String name;
    public String age;
    public String major;
    // 多了构造方法
    public Student(String id, String name, String age, String major) { ... }
}
```

---

## 九、核心要点速查表

| 要点 | 说明 |
|---|---|
| PULL 是 Android 首选 | 内置支持、代码集中、低内存 |
| SAX 适合超大文件 | 无法随机访问，只能顺序扫 |
| DOM 适合小文件且要修改 | 内存占用是主要瓶颈 |
| characters 可能多次 | SAX/PULL 中必须拼接文本 |
| 用 switch 处理标签名 | 比 if-else 更清晰 |
| trim() 去空白 | XML 缩进空格会混入文本 |
| getAttribute("id") | 取 XML 属性的值 |
| getTextContent() | DOM 中取节点文本 |

---

## 十、chapter04 所有 XML 相关文件

| 文件 | 方式 | 类名 | Bean 类 |
|---|---|---|---|
| XmlSaxActivity.java | SAX | SaxHandler | StudentBean |
| XmlPullActivity.java | PULL | 内联 while 循环 | PullStudent |
| XmlDomActivity.java | DOM | 直接 Element 操作 | Student |
| XmlParseNotes.md | 本文档 | - | - |