package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Owner;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OwnerDao {

    private final JdbcTemplate jdbcTemplate;

    public List<Owner> getAllOwners(int page, int size) {
        int offset = page * size;
        return jdbcTemplate.query(
                "SELECT * FROM owners ORDER BY id LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(Owner.class),
                size, offset);
    }

    public long countOwners() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM owners", Long.class);
    }

    public Optional<Owner> getOwnerById(Long id) {
        return jdbcTemplate.query("SELECT * FROM owners WHERE id=?", new BeanPropertyRowMapper<>(Owner.class), id)
                .stream()
                .findFirst();
    }

    public Optional<Owner> getOwnerByName(String name) {
        return jdbcTemplate.query("SELECT * FROM owners WHERE full_name=?",
                        new BeanPropertyRowMapper<>(Owner.class), name)
                .stream()
                .findFirst();
    }

    public Owner createOwner(Owner owner) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime createdAt = LocalDateTime.now();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO owners (full_name, phone, created_at) VALUES (?, ?, ?)",
                    PreparedStatement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, owner.getFullName());
            ps.setString(2, owner.getPhone());
            ps.setObject(3, createdAt);
            return ps;
        }, keyHolder);

        Number generatedId = (Number) keyHolder.getKeys().get("id");
        owner.setId(generatedId.longValue());
        owner.setCreatedAt(createdAt);

        return owner;
    }

    public Owner updateOwner(Owner owner, Long id) {
        jdbcTemplate.update(
                "UPDATE owners SET full_name = ?, phone = ? WHERE id = ?",
                owner.getFullName(), owner.getPhone(), id);
        return owner;
    }

    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM owners WHERE id = ?", id);
    }
}
