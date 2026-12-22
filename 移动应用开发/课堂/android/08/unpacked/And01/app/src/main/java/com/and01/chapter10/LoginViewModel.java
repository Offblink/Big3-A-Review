package com.and01.chapter10;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * 第十章案例：LoginViewModel
 *
 * 功能说明：
 * 1. 管理登录状态的UI数据
 * 2. 与Repository层交互
 * 3. 通过LiveData通知UI更新
 *
 * 知识点：
 * - ViewModel职责
 * - LiveData使用
 * - 数据驱动UI
 */
public class LoginViewModel extends ViewModel {

    private final MutableLiveData<LoginResult> loginResult = new MutableLiveData<>();
    private final LoginRepository repository = new LoginRepository();

    public LiveData<LoginResult> getLoginResult() {
        return loginResult;
    }

    /**
     * 执行登录
     * 实际项目中使用协程或RxJava处理异步
     */
    public void login(String username, String password) {
        // 模拟异步请求
        new Thread(() -> {
            try {
                Thread.sleep(1500); // 模拟网络延迟

                // 调用Repository进行登录
                LoginResult result = repository.doLogin(username, password);

                // 切换到主线程更新
                loginResult.postValue(result);

            } catch (InterruptedException e) {
                loginResult.postValue(new LoginResult(false, null, "请求失败"));
            }
        }).start();
    }

    // ============ 数据类 ============

    public static class LoginResult {
        private final boolean success;
        private final String user;
        private final String error;

        public LoginResult(boolean success, String user, String error) {
            this.success = success;
            this.user = user;
            this.error = error;
        }

        public boolean isSuccess() { return success; }
        public String getUser() { return user; }
        public String getError() { return error; }
    }
}
