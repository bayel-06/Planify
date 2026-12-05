package com.example.Planify.repository;

import com.example.Planify.model.UserModel;
import org.hibernate.sql.ast.tree.expression.JdbcParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserModel, Long > {
    Optional<UserModel> findByEmail(String email);
    boolean existsByEmail(String email);
}
