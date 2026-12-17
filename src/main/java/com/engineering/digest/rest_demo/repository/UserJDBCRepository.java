package com.engineering.digest.rest_demo.repository;

import com.engineering.digest.rest_demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserJDBCRepository {
    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public UserJDBCRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public User saveUser(User user) {
        // (?) are known as placeholders, it prevents sql injection
        String sql = "INSERT INTO users (name,age) VALUES (?,?)";
        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update((con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setInt(2, user.getAge());
            return ps;
        }), keyHolder);
        Number key = keyHolder.getKey();
        assert key != null;
        user.setId(key.intValue());
        return user;
    }

    RowMapper rowMapper = (rs, _) -> {
        User user = new User();
        user.setName(rs.getString("name"));
        user.setAge(rs.getInt("age"));
        user.setId(rs.getInt("id"));
        return user;
    };

    public List<User> findAllUsers(){
        String sql = "SELECT * FROM users";
        return jdbcTemplate.query(sql,rowMapper);
    }

    public User findUserById(int id){
        String sql = "Select * from users where id = ?";
        List<User> query = jdbcTemplate.query(sql, rowMapper, id);

        return query.isEmpty() ? null : query.getFirst();
    }

    public void updateUser(User user){
        String sql = "UPDATE users SET name = ?, age = ? WHERE id = ?";
        jdbcTemplate.update(sql, user.getName(), user.getAge(), user.getId());
    }

    public void deleteUserById(int id){
        String sql = "DELETE from users where id = ?";
        jdbcTemplate.update(sql, id);
    }

}
