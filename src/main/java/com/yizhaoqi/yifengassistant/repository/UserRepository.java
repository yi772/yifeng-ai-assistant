package com.yizhaoqi.yifengassistant.repository;

import com.yizhaoqi.yifengassistant.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

//注意：方法名必须遵循Spring Data JPA的命名约定，这样Spring才能正确解析。如果方法名写错了，或者不符合约定，启动时会报错。
//
//常见的命名规则：
//findBy + 属性名：按照属性名进行查询
//findBy + 属性名 + And + 属性名：多条件查询
//findBy + 属性名 + Like：模糊查询
//等等。
//
//如果需要更复杂的查询，也可以使用@Query注解来自定义查询语句。
//
//总结：这是Spring Data JPA的特性，通过方法名自动生成查询，无需实现。
