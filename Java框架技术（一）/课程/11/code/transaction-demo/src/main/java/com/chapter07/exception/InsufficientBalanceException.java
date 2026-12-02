package com.chapter07.exception;

/**
 * 余额不足异常 - 自定义业务异常
 *
 * 自定义异常的好处：
 * 1. 更明确的业务含义
 * 2. 便于异常分类处理
 * 3. 可以携带更多业务相关信息
 */
public class InsufficientBalanceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String accountId;

    public InsufficientBalanceException(String message) {
        super(message);
        this.accountId = null;
    }

    public InsufficientBalanceException(String message, String accountId) {
        super(message);
        this.accountId = accountId;
    }

    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
        this.accountId = null;
    }

    public String getAccountId() {
        return accountId;
    }
}
