package com.Spring.Aop.xml;

public interface UserService {

    void saveUser(String name);

    int deleteUser(String name);

    String findUser(String name);

    void riskyOperation();
}
