package com.chapter07;

import com.chapter07.config.TransactionConfig;
import com.chapter07.exception.InsufficientBalanceException;
import com.chapter07.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 事务测试类 - 演示Spring事务管理的生效与失效场景
 */
public class TransactionTest {

    private AccountService accountService;
    private DataSource dataSource;

    @BeforeEach
    void setUp() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(TransactionConfig.class);
        this.accountService = context.getBean(AccountService.class);
        this.dataSource = context.getBean(DataSource.class);
    }

    /**
     * 测试1: 正常转账 - 事务生效
     *
     * 预期：转账成功，双方余额正确变化
     */
    @Test
    public void testTransferSuccess() {
        System.out.println("\n========== 测试1: 正常转账（事务生效） ==========");

        BigDecimal fromBefore = accountService.getBalance(1L);
        BigDecimal toBefore = accountService.getBalance(2L);
        System.out.println("转账前 - 账户1: " + fromBefore + ", 账户2: " + toBefore);

        accountService.transfer(1L, 2L, new BigDecimal("1000.00"));

        BigDecimal fromAfter = accountService.getBalance(1L);
        BigDecimal toAfter = accountService.getBalance(2L);
        System.out.println("转账后 - 账户1: " + fromAfter + ", 账户2: " + toAfter);

        assertEquals(fromBefore.subtract(new BigDecimal("1000.00")), fromAfter);
        assertEquals(toBefore.add(new BigDecimal("1000.00")), toAfter);
        System.out.println("✓ 转账成功，事务正常提交");
    }

    /**
     * 测试2: 余额不足转账 - 事务回滚
     *
     * 预期：抛出异常，事务回滚，双方余额不变
     */
    @Test
    public void testTransferInsufficientBalance() {
        System.out.println("\n========== 测试2: 余额不足转账（事务回滚） ==========");

        BigDecimal fromBefore = accountService.getBalance(1L);
        BigDecimal toBefore = accountService.getBalance(2L);
        System.out.println("转账前 - 账户1: " + fromBefore + ", 账户2: " + toBefore);
        System.out.println("尝试转账: " + (fromBefore.add(new BigDecimal("10000.00"))));

        assertThrows(InsufficientBalanceException.class, () -> {
            accountService.transfer(1L, 2L, fromBefore.add(new BigDecimal("10000.00")));
        });

        BigDecimal fromAfter = accountService.getBalance(1L);
        BigDecimal toAfter = accountService.getBalance(2L);
        System.out.println("转账后 - 账户1: " + fromAfter + ", 账户2: " + toAfter);

        assertEquals(fromBefore, fromAfter);
        assertEquals(toBefore, toAfter);
        System.out.println("✓ 事务已回滚，余额未发生变化");
    }

    /**
     * 测试3: 存款操作 - 事务生效
     */
    @Test
    public void testDeposit() {
        System.out.println("\n========== 测试3: 存款操作（事务生效） ==========");

        Long userId = 1L;
        BigDecimal balanceBefore = accountService.getBalance(userId);
        System.out.println("存款前余额: " + balanceBefore);

        accountService.deposit(userId, new BigDecimal("5000.00"));

        BigDecimal balanceAfter = accountService.getBalance(userId);
        System.out.println("存款后余额: " + balanceAfter);

        assertEquals(balanceBefore.add(new BigDecimal("5000.00")), balanceAfter);
        System.out.println("✓ 存款成功");
    }

    /**
     * 测试4: 取款操作 - 事务生效
     */
    @Test
    public void testWithdraw() {
        System.out.println("\n========== 测试4: 取款操作（事务生效） ==========");

        Long userId = 2L;
        BigDecimal balanceBefore = accountService.getBalance(userId);
        System.out.println("取款前余额: " + balanceBefore);

        accountService.withdraw(userId, new BigDecimal("1000.00"));

        BigDecimal balanceAfter = accountService.getBalance(userId);
        System.out.println("取款后余额: " + balanceAfter);

        assertEquals(balanceBefore.subtract(new BigDecimal("1000.00")), balanceAfter);
        System.out.println("✓ 取款成功");
    }

    /**
     * 测试5: 取款余额不足 - 事务回滚
     */
    @Test
    public void testWithdrawInsufficientBalance() {
        System.out.println("\n========== 测试5: 取款余额不足（事务回滚） ==========");

        Long userId = 2L;
        BigDecimal balanceBefore = accountService.getBalance(userId);
        System.out.println("取款前余额: " + balanceBefore);

        BigDecimal overAmount = balanceBefore.add(new BigDecimal("10000.00"));
        assertThrows(InsufficientBalanceException.class, () -> {
            accountService.withdraw(userId, overAmount);
        });

        BigDecimal balanceAfter = accountService.getBalance(userId);
        System.out.println("取款后余额: " + balanceAfter);

        assertEquals(balanceBefore, balanceAfter);
        System.out.println("✓ 事务已回滚，余额未发生变化");
    }

    /**
     * 测试6: 查看数据源连接状态（调试用）
     */
    @Test
    public void testDataSourceConnection() throws SQLException {
        System.out.println("\n========== 测试6: 数据源连接状态 ==========");
        System.out.println("数据源: " + dataSource.getClass().getName());

        try (Connection conn = dataSource.getConnection()) {
            System.out.println("连接有效性: " + !conn.isClosed());
            System.out.println("自动提交: " + conn.getAutoCommit());
        }
    }
}