package com.chapter07.service.impl;

import com.chapter07.exception.InsufficientBalanceException;
import com.chapter07.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 账户服务实现类 - 演示Spring事务管理
 *
 * @Transactional 注解属性：
 * - propagation: 事务传播行为（默认 REQUIRED）
 * - isolation: 事务隔离级别（默认 DEFAULT）
 * - timeout: 事务超时时间（默认 -1，不超时）
 * - readOnly: 是否只读（默认 false）
 * - rollbackFor: 触发回滚的异常类型
 * - noRollbackFor: 不触发回滚的异常类型
 */
@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);

    // 模拟账户数据存储
    private final Map<Long, BigDecimal> accountStore = new HashMap<>();

    public AccountServiceImpl() {
        // 初始化两个测试账户
        accountStore.put(1L, new BigDecimal("10000.00"));
        accountStore.put(2L, new BigDecimal("5000.00"));
        logger.info("[AccountService] 账户初始化完成: 账户1=10000.00, 账户2=5000.00");
    }

    /**
     * 转账操作 - 演示事务生效场景
     * 整个方法在一个事务中执行
     */
    @Override
    @Transactional(timeout = 30, rollbackFor = Exception.class)
    public void transfer(Long fromUserId, Long toUserId, BigDecimal amount) {
        logger.info("[转账] 开始转账: from={}, to={}, amount={}", fromUserId, toUserId, amount);

        // 获取转出账户余额
        BigDecimal fromBalance = accountStore.get(fromUserId);
        if (fromBalance == null) {
            throw new IllegalArgumentException("转出账户不存在: " + fromUserId);
        }

        // 获取转入账户余额
        BigDecimal toBalance = accountStore.get(toUserId);
        if (toBalance == null) {
            throw new IllegalArgumentException("转入账户不存在: " + toUserId);
        }

        // 检查余额是否充足
        if (fromBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("余额不足，当前余额: " + fromBalance + ", 需要: " + amount);
        }

        // 执行扣款
        accountStore.put(fromUserId, fromBalance.subtract(amount));
        logger.info("[转账] 扣款完成: 账户{} 余额={}", fromUserId, accountStore.get(fromUserId));

        // 模拟业务处理时间
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 执行存款
        accountStore.put(toUserId, toBalance.add(amount));
        logger.info("[转账] 存款完成: 账户{} 余额={}", toUserId, accountStore.get(toUserId));

        logger.info("[转账] 转账成功完成!");
    }

    /**
     * 存款操作 - 演示事务生效场景
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deposit(Long userId, BigDecimal amount) {
        logger.info("[存款] 开始存款: userId={}, amount={}", userId, amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("存款金额必须大于0");
        }

        BigDecimal balance = accountStore.get(userId);
        if (balance == null) {
            throw new IllegalArgumentException("账户不存在: " + userId);
        }

        BigDecimal newBalance = balance.add(amount);
        accountStore.put(userId, newBalance);

        logger.info("[存款] 存款成功: userId={}, 新余额={}", userId, newBalance);
    }

    /**
     * 取款操作 - 演示事务生效场景
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long userId, BigDecimal amount) {
        logger.info("[取款] 开始取款: userId={}, amount={}", userId, amount);

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("取款金额必须大于0");
        }

        BigDecimal balance = accountStore.get(userId);
        if (balance == null) {
            throw new IllegalArgumentException("账户不存在: " + userId);
        }

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("余额不足，当前余额: " + balance);
        }

        BigDecimal newBalance = balance.subtract(amount);
        accountStore.put(userId, newBalance);

        logger.info("[取款] 取款成功: userId={}, 新余额={}", userId, newBalance);
    }

    /**
     * 查询余额 - 只读事务
     */
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long userId) {
        BigDecimal balance = accountStore.get(userId);
        return balance != null ? balance : BigDecimal.ZERO;
    }
}
