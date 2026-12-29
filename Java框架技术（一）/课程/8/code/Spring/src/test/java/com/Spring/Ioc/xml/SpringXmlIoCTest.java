package com.Spring.Ioc.xml;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class SpringXmlIoCTest {

    @Test
    @DisplayName("1. 无参构造 + Setter 注入值类型")
    void test01_setterValue() {
        System.out.println("==============================================");
        System.out.println("   Spring IoC - XML 配置方式  完整示例");
        System.out.println("==============================================\n");

        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("===== 1. 无参构造 + Setter 注入值类型 =====");
        System.out.println("  -> " + ctx.getBean("carBySetter"));

        ctx.close();
    }

    @Test
    @DisplayName("2. 构造器注入值类型")
    void test02_constructorValue() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 2. 构造器注入值类型 =====");
        System.out.println("  -> " + ctx.getBean("carByConstructor"));

        ctx.close();
    }

    @Test
    @DisplayName("3. Setter + ref 注入引用类型")
    void test03_setterRef() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 3. Setter + ref 注入引用类型 =====");
        System.out.println("  -> " + ctx.getBean("carWithWheelRef"));

        ctx.close();
    }

    @Test
    @DisplayName("4. 内部 Bean (inner bean)")
    void test04_innerBean() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 4. 内部 Bean (inner bean) =====");
        System.out.println("  -> " + ctx.getBean("carWithInnerWheel"));

        ctx.close();
    }

    @Test
    @DisplayName("5. 构造器 + index + ref")
    void test05_constructorIndexRef() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 5. 构造器 + index + ref =====");
        System.out.println("  -> " + ctx.getBean("carFullConstructor"));

        ctx.close();
    }

    @Test
    @DisplayName("6. 集合属性注入 (List / Set / Map / Properties)")
    void test06_collectionInjection() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 6. 集合属性注入 (List / Set / Map / Properties) =====");
        System.out.println("  -> " + ctx.getBean("personRich"));

        ctx.close();
    }

    @Test
    @DisplayName("7. Bean 作用域 scope")
    void test07_beanScope() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 7. Bean 作用域 scope =====");
        Object s1 = ctx.getBean("wheelSingleton");
        Object s2 = ctx.getBean("wheelSingleton");
        System.out.println("  singleton(默认): " + (s1 == s2));
        Object p1 = ctx.getBean("wheelPrototype");
        Object p2 = ctx.getBean("wheelPrototype");
        System.out.println("  prototype:       " + (p1 != p2));

        ctx.close();
    }

    @Test
    @DisplayName("8. Bean 生命周期 (init-method / destroy-method)")
    void test08_beanLifecycle() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 8. Bean 生命周期 (init-method / destroy-method) =====");
        System.out.println("  -> " + ctx.getBean("carLifecycle"));

        ctx.close();
    }

    @Test
    @DisplayName("9. 容器中所有 Bean")
    void test09_allBeans() {
        ClassPathXmlApplicationContext ctx = new ClassPathXmlApplicationContext("springioc/ioc-beans.xml");

        System.out.println("\n===== 9. 容器中所有 Bean =====");
        for (String name : ctx.getBeanDefinitionNames()) {
            BeanDefinition def = ctx.getBeanFactory().getBeanDefinition(name);
            System.out.println("  - " + name + "  scope=" + def.getScope());
        }

        System.out.println("\n==============================================");
        System.out.println("  关闭容器 - 触发 destroy-method");
        System.out.println("==============================================\n");

        ctx.close();
    }
}
