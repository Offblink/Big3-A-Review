# 教学知识点：MVVM 架构实战（LoginActivity + LoginViewModel + LoginRepository）

---

## 一、MVVM 是什么

**MVVM**（Model - View - ViewModel）是现代 Android 开发的主流架构模式，核心思想是**数据驱动 UI**。

### 1.1 三大角色

```
┌─────────────────────────────────────────────────────────────────────────┐
│                                                                         │
│  ┌─────────────────┐        ┌─────────────────┐        ┌───────────┐   │
│  │     View        │        │   ViewModel     │        │   Model   │   │
│  │                 │        │                 │        │           │   │
│  │  LoginActivity  │◄──────►│ LoginViewModel  │◄──────►│ Repository │   │
│  │  (UI 层)        │观察 LiveData│ (逻辑层)   │调用  │ (数据层)   │   │
│  │                 │        │                 │        │           │   │
│  │  • 显示 UI      │        │  • 持有状态数据 │        │  • 网络API │   │
│  │  • 处理用户操作 │        │  • 业务逻辑    │        │  • 本地DB │   │
│  │  • 订阅数据变化 │        │  • 暴露 LiveData│       │  • 内存缓存│   │
│  └─────────────────┘        └─────────────────┘        └───────────┘   │
│                                                                         │
│  数据流向：                                                              │
│                                                                         │
│  用户点击登录                                                           │
│       │                                                                 │
│       ▼                                                                 │
│  View → ViewModel.login(username, password)   ← 调用方法                │
│       │                                                                 │
│       ▼                                                                 │
│  ViewModel → Repository.login(username, password)  ← 获取数据           │
│       │                                                                 │
│       ▼                                                                 │
│  Repository（可能异步：网络/DB → 回调）                                 │
│       │                                                                 │
│       ▼                                                                 │
│  ViewModel 更新 LiveData                                                │
│       │                                                                 │
│       ▼                                                                 │
│  LiveData 通知 View（Activity 收到回调）                                 │
│       │                                                                 │
│       ▼                                                                 │
│  View → 更新 UI（显示成功/失败）                                        │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### 1.2 与传统 MVC/MVP 对比

| 对比项 | MVC | MVP | MVVM |
|---|---|---|---|
| View 职责 | 重（既显示又业务） | 轻（只显示） | 轻（只显示） |
| 数据绑定 | 无 | 手动回调 | **LiveData 自动绑定** |
| 耦合度 | 高（View 直接操作 Model） | 中（Presenter 中介） | **低（ViewModel 不依赖 View）** |
| 测试难度 | 高 | 中 | **低（ViewModel 可单独测）** |
| 代码量 | 少 | 多 | **适中** |

---

## 二、本项目 MVVM 三层详解

### 2.1 Model 层 —— LoginRepository

```java
// LoginRepository.java:20-45
public class LoginRepository {

    // 单例模式（简单起见）
    private static volatile LoginRepository instance;
    public static LoginRepository getInstance() {
        if (instance == null) {
            synchronized (LoginRepository.class) {
                if (instance == null) {
                    instance = new LoginRepository();
                }
            }
        }
        return instance;
    }

    // 模拟网络登录
    public LiveData<LoginResult> login(String username, String password) {
        MutableLiveData<LoginResult> resultLiveData = new MutableLiveData<>();

        // 模拟网络延迟 1.5 秒
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if ("admin".equals(username) && "123456".equals(password)) {
                resultLiveData.postValue(LoginResult.success("登录成功！"));
            } else {
                resultLiveData.postValue(LoginResult.error("用户名或密码错误"));
            }
        }, 1500);

        return resultLiveData;
    }
}
```

**Repository 的职责**

| 职责 | 说明 |
|---|---|
| 统一数据来源 | 把网络、数据库、内存缓存封装成统一接口 |
| 数据转换 | 把网络返回的 DTO 转成业务模型 |
| 提供 LiveData | 返回 LiveData 给 ViewModel 观察 |
| 处理线程切换 | 网络 IO 线程 → postValue 切回主线程 |

### 2.2 ViewModel 层 —— LoginViewModel

```java
// LoginViewModel.java:18-42
public class LoginViewModel extends ViewModel {

    private final LoginRepository repository;

    // 对外暴露的状态 LiveData
    private final MutableLiveData<LoginFormState> loginFormState = new MutableLiveData<>();
    private final MutableLiveData<LoginResult> loginResult = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public LoginViewModel(LoginRepository repository) {
        this.repository = repository;
    }

    // 输入数据变化（校验逻辑）
    public void loginDataChanged(String username, String password) {
        if (!isUserNameValid(username)) {
            loginFormState.setValue(new LoginFormState(R.string.invalid_username, null));
        } else if (!isPasswordValid(password)) {
            loginFormState.setValue(new LoginFormState(null, R.string.invalid_password));
        } else {
            loginFormState.setValue(new LoginFormState(true));  // 表单有效
        }
    }

    // 执行登录
    public void login(String username, String password) {
        isLoading.setValue(true);                                // 显示 loading
        repository.login(username, password).observeForever(result -> {
            isLoading.setValue(false);                           // 隐藏 loading
            loginResult.setValue(result);                        // 通知 View
        });
    }

    // 校验方法
    private boolean isUserNameValid(String username) {
        return username != null && !username.isEmpty();
    }
    private boolean isPasswordValid(String password) {
        return password != null && password.length() > 4;
    }
}
```

**ViewModel 的职责**

| 职责 | 说明 |
|---|---|
| 持有 UI 状态 | 所有会影响 UI 的数据都在这里 |
| 处理业务逻辑 | 表单校验、数据格式转换 |
| 调度 Repository | 调用 Repository 获取数据 |
| 暴露 LiveData | View 订阅 LiveData 自动更新 UI |
| 不持有 View 引用 | **ViewModel 绝不能 import Activity** |

### 2.3 View 层 —— LoginActivity

```java
// LoginActivity.java:34-96
public class LoginActivity extends AppCompatActivity {

    private LoginViewModel loginViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ① 创建 ViewModel（通过 Factory 传入 Repository）
        LoginViewModelFactory factory = new LoginViewModelFactory(
                LoginRepository.getInstance());
        loginViewModel = new ViewModelProvider(this, factory)
                .get(LoginViewModel.class);

        // ② 订阅 LiveData：表单校验
        loginViewModel.getLoginFormState().observe(this, loginFormState -> {
            if (loginFormState.getUsernameError() != null) {
                // 用户名错误 → 设置提示
                usernameInput.setError(getString(loginFormState.getUsernameError()));
            } else if (loginFormState.getPasswordError() != null) {
                // 密码错误 → 设置提示
                passwordInput.setError(getString(loginFormState.getPasswordError()));
            } else {
                // 表单有效 → 启用按钮
                btnLogin.setEnabled(true);
            }
        });

        // ③ 订阅 LiveData：登录结果
        loginViewModel.getLoginResult().observe(this, loginResult -> {
            if (loginResult.getError() != null) {
                showLoginFailed(loginResult.getError());
            } else if (loginResult.getSuccess() != null) {
                updateUiWithUser();
            }
        });

        // ④ 订阅 LiveData：loading 状态
        loginViewModel.getIsLoading().observe(this, isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!isLoading);
        });

        // ⑤ 用户输入变化 → 通知 ViewModel 校验
        TextWatcher afterTextChangedListener = new TextWatcher() {
            @Override public void afterTextChanged(Editable s) {
                loginViewModel.loginDataChanged(
                        usernameEditText.getText().toString(),
                        passwordEditText.getText().toString());
            }
            // beforeTextChanged / onTextChanged 留空
        };
        usernameEditText.addTextChangedListener(afterTextChangedListener);
        passwordEditText.addTextChangedListener(afterTextChangedListener);

        // ⑥ 用户点击登录 → 通知 ViewModel 执行
        btnLogin.setOnClickListener(v -> loginViewModel.login(
                usernameEditText.getText().toString(),
                passwordEditText.getText().toString()));
    }
}
```

**View 的职责**

| 职责 | 说明 |
|---|---|
| 只做 UI 渲染 | 把 ViewModel 的数据显示到界面 |
| 只做事件转发 | 用户操作 → 调用 ViewModel 方法 |
| 订阅 LiveData | observe 方法，收到变化自动更新 UI |
| 不写业务逻辑 | **View 里不要有 if-else 判断数据** |

---

## 三、LiveData 核心概念

### 3.1 LiveData vs MutableLiveData

| 类 | 可见性 | 说明 |
|---|---|---|
| `MutableLiveData<T>` | `public` | **可写可读**，ViewModel 内部用 |
| `LiveData<T>` | `public` | **只读**，ViewModel 对外暴露 |

```java
// ViewModel 内部：MutableLiveData 可以 setValue/postValue
private final MutableLiveData<LoginResult> loginResult = new MutableLiveData<>();

// ViewModel 对外：只暴露 LiveData，View 只能观察不能改
public LiveData<LoginResult> getLoginResult() {
    return loginResult;
}
```

**为什么要分开？** 防止 View 层意外修改数据，保证数据单向流动。

### 3.2 setValue vs postValue

| 方法 | 线程要求 | 说明 |
|---|---|---|
| `setValue(value)` | **主线程** | 在主线程中设置值 |
| `postValue(value)` | **任意线程** | 子线程也能设置（内部会切回主线程） |

```java
// 主线程中
loginResult.setValue(LoginResult.success());   // ✅

// 子线程中
new Thread(() -> {
    loginResult.setValue(LoginResult.success());   // ❌ 崩！
    loginResult.postValue(LoginResult.success());  // ✅ 正确
}).start();
```

### 3.3 observe 方法参数

```java
// observe(LifecycleOwner observer, Observer<T>)
loginViewModel.getLoginResult().observe(this, loginResult -> {
    // this 是 LifecycleOwner（Activity 实现了它）
    // LiveData 会自动感知 Activity 的生命周期
    // Activity 销毁时自动取消观察，防止内存泄漏
});
```

### LiveData 生命周期感知

```
Activity 状态       LiveData.observe 回调
═══════════════    ══════════════════════
onCreate            ❌ 不回调
onStart / onResume  ✅ 有数据变化就回调
onPause / onStop    ❌ 不回调（Activity 不在前台）
onDestroy           ❌ 自动移除观察（防泄漏）
```

---

## 四、ViewModel 生命周期

```
┌─────────────────────────────────────────────────────────────────────────┐
│              ViewModel 生命周期（与 Activity 分离）                     │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  Activity 创建 → ViewModel 创建（ViewModelProvider.get()）             │
│       │                                                                 │
│       │ Activity.onConfigurationChanged()（如屏幕旋转）               │
│       ▼                                                                 │
│  Activity 销毁 → 新 Activity 创建                                       │
│       │                                                                 │
│       ▼                                                                 │
│  ViewModelProvider.get() → **返回同一个 ViewModel 实例！**              │
│  // 因为 ViewModel 不受配置变化影响，数据不会丢！                       │
│       │                                                                 │
│       ▼                                                                 │
│  Activity 真正结束（finish + 进程销毁）                                 │
│       │                                                                 │
│       ▼                                                                 │
│  ViewModel.onCleared() → ViewModel 被销毁                              │
│                                                                         │
│  优势：                                                                 │
│  • 屏幕旋转时数据不丢失（不用 onSaveInstanceState）                    │
│  • ViewModel 可以持有大量数据而不用担心配置变化                         │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

### ViewModelProvider.Factory —— 带参数构造

```java
// LoginViewModelFactory.java:14-22
public class LoginViewModelFactory implements ViewModelProvider.Factory {

    private final LoginRepository repository;

    @Override
    public <T extends ViewModel> T create(Class<T> modelClass) {
        if (modelClass.isAssignableFrom(LoginViewModel.class)) {
            return (T) new LoginViewModel(repository);   // 手动传参
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}

// Activity 中使用
LoginViewModelFactory factory = new LoginViewModelFactory(LoginRepository.getInstance());
loginViewModel = new ViewModelProvider(this, factory).get(LoginViewModel.class);
```

**为什么需要 Factory？** ViewModelProvider 默认调用**无参构造器**。如果你的 ViewModel 构造器有参数（比如需要 Repository），就必须提供 Factory 告诉 Provider 怎么创建。

---

## 五、核心类清单

| 类 | 职责 | 所在层 |
|---|---|---|
| `LoginActivity` | UI 渲染 + 事件转发 | **View** |
| `LoginViewModel` | 状态持有 + 业务逻辑 | **ViewModel** |
| `LoginViewModelFactory` | 创建 ViewModel（带参数） | 辅助类 |
| `LoginRepository` | 数据获取 + 线程处理 | **Model** |
| `LoginResult` | 登录结果封装（成功/失败） | Model |
| `LoginFormState` | 表单校验状态（用户名/密码错误） | ViewModel 内部模型 |

---

## 六、完整流程图解

```
┌─────────────────────────────────────────────────────────────────────────┐
│              LoginActivity → LoginViewModel → LoginRepository          │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  用户输入 "admin" → EditText.addTextChangedListener                    │
│       │                                                                 │
│       ▼                                                                 │
│  loginViewModel.loginDataChanged("admin", "1234")                     │
│       │                                                                 │
│       ▼                                                                 │
│  LoginViewModel 校验密码长度 < 5                                        │
│       │                                                                 │
│       ▼                                                                 │
│  loginFormState.setValue(LoginFormState(passwordError="密码太短"))     │
│       │                                                                 │
│       ▼                                                                 │
│  LiveData 自动通知 LoginActivity（因为 observe 在 onStart 之后）         │
│       │                                                                 │
│       ▼                                                                 │
│  passwordInput.setError("密码太短")                                    │
│                                                                         │
│  ─── 密码改为 "123456" ───                                             │
│       │                                                                 │
│       ▼                                                                 │
│  loginFormState.setValue(LoginFormState(true))  ← 表单有效             │
│       │                                                                 │
│       ▼                                                                 │
│  btnLogin.setEnabled(true)                                              │
│                                                                         │
│  ─── 用户点击登录 ───                                                  │
│       │                                                                 │
│       ▼                                                                 │
│  loginViewModel.login("admin", "123456")                               │
│       │                                                                 │
│       ▼                                                                 │
│  isLoading.setValue(true) → progressBar 显示                           │
│       │                                                                 │
│       ▼                                                                 │
│  repository.login("admin", "123456")                                   │
│       │                                                                 │
│       │  (模拟 1.5s 延迟)                                              │
│       ▼                                                                 │
│  验证通过                                                               │
│       │                                                                 │
│       ▼                                                                 │
│  result.postValue(LoginResult.success("登录成功！"))                   │
│       │                                                                 │
│       ▼                                                                 │
│  loginViewModel 收到 → loginResult.setValue(result)                    │
│       │                                                                 │
│       ▼                                                                 │
│  isLoading.setValue(false) → progressBar 隐藏                          │
│                                                                         │
│  LiveData 通知 LoginActivity                                            │
│       │                                                                 │
│       ▼                                                                 │
│  showLoginSucceeded("欢迎 admin！")                                    │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 七、核心要点速查表

| 要点 | 说明 |
|---|---|
| MVVM 数据驱动 | LiveData 是核心，数据变了 UI 自动变 |
| ViewModel 不依赖 View | 绝不要 import Activity 或持 Context（除了 Application） |
| LiveData 生命周期感知 | Activity 销毁时自动 removeObserver，防泄漏 |
| MutableLiveData vs LiveData | ViewModel 内部 Mutable，对外只读 LiveData |
| setValue vs postValue | 主线程 setValue，子线程 postValue |
| ViewModel 配置安全 | 屏幕旋转不重建，数据不丢 |
| Factory 带参构造 | 构造器需要参数时必须写 Factory |
| Repository 统一数据 | 封装网络/DB/内存，ViewModel 只看接口 |
| View 只渲染不逻辑 | if-else 判断应该写在 ViewModel 里 |
| observeForever 慎用 | 不会自动 remove，容易泄漏 |

---

## 八、本项目 MVVM 相关 Gradle 依赖

```groovy
// Lifecycle + ViewModel
implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
implementation 'androidx.lifecycle:lifecycle-livedata:2.7.0'
implementation 'androidx.lifecycle:lifecycle-common-java8:2.7.0'
implementation 'androidx.activity:activity-ktx:1.8.0'   // ViewModelProvider 简化
```

---

## 九、chapter10 所有文件一览

| 文件 | 主题 |
|---|---|
| LoginActivity.java | MVVM 中的 View 层 |
| LoginViewModel.java | MVVM 中的 ViewModel 层 |
| LoginViewModelFactory.java | ViewModel 带参数构造的 Factory |
| LoginRepository.java | MVVM 中的 Model 层 |
| LoginResult.java | 登录结果数据模型 |
| LoginFormState.java | 表单校验状态模型 |
| MvvmNotes.md | 本文档 |