package com.chapter07.service;

/**
 * 账户服务接口 - 演示Spring事务管理
 */
public interface AccountService {

    /**
     * 转账操作
     *
     * @param fromUserId 转出用户ID
     * @param toUserId   转入用户ID
     * @param amount     转账金额
     */
    void transfer(Long fromUserId, Long toUserId, java.math.BigDecimal amount);

    /**
     * 存款
     *
     * @param userId 用户ID
     * @param amount 存款金额
     */
    void deposit(Long userId, java.math.BigDecimal amount);

    /**
     * 取款
     *
     * @param userId 用户ID
     * @param amount 取款金额
     */
    void withdraw(Long userId, java.math.BigDecimal amount);

    /**
     * 查询余额
     *
     * @param userId 用户ID
     * @return 账户余额
     */
    java.math.BigDecimal getBalance(Long userId);
}
