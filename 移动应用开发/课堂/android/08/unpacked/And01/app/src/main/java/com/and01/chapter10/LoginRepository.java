package com.and01.chapter10;

/**
 * 第十章案例：登录仓库层
 *
 * 功能说明：
 * 1. Repository作为数据层入口
 * 2. 封装网络请求/本地缓存逻辑
 * 3. 对外提供干净的数据接口
 *
 * 知识点：
 * - Repository模式
 * - 数据源抽象
 * - 单一职责
 */
public class LoginRepository {

    /**
     * 执行登录操作（模拟）
     * 实际项目中这里调用Retrofit API或OkHttp
     *
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    public LoginViewModel.LoginResult doLogin(String username, String password) {
        // 模拟网络请求和验证
        if ("admin".equals(username) && "123456".equals(password)) {
            return new LoginViewModel.LoginResult(true, "管理员", null);
        } else if ("user".equals(username) && "pass".equals(password)) {
            return new LoginViewModel.LoginResult(true, "普通用户", null);
        } else {
            return new LoginViewModel.LoginResult(false, null, "账号或密码错误");
        }
    }
}
