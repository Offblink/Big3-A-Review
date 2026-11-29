package com.Spring.Ioc.Annotation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

@Configuration
@ComponentScan(basePackages = "com.Spring.Ioc.Annotation")
public class SpringAnnotationConfig {

    public SpringAnnotationConfig() {
        System.out.println("  [SpringAnnotationConfig] 构造器被调用");
    }

    @Bean(name = "wheelPrototype")
    @Scope("prototype")
    public Wheel wheelPrototype() {
        return new Wheel("固特异", 18);
    }

    @Bean(name = "carLifecycle")
    public Car carLifecycle() {
        return new Car("保时捷", "911", 1500000);
    }

    @Bean(name = "hobbies")
    public List<String> hobbies() {
        List<String> list = new ArrayList<>();
        list.add("游泳");
        list.add("编程");
        list.add("读书");
        return list;
    }

    @Bean(name = "skills")
    public Set<String> skills() {
        return new HashSet<>(Arrays.asList("Java", "Spring", "MyBatis"));
    }

    @Bean(name = "scores")
    public Map<String, Double> scores() {
        Map<String, Double> map = new HashMap<>();
        map.put("语文", 85.5);
        map.put("数学", 92.0);
        return map;
    }

    @Bean(name = "healthInfo")
    public Properties healthInfo() {
        Properties p = new Properties();
        p.setProperty("height", "175cm");
        p.setProperty("weight", "70kg");
        return p;
    }
}
