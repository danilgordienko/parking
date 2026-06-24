package com.danilgordienko.parking_backend.dao;

import com.danilgordienko.parking_backend.model.Owner;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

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
        jdbcTemplate.update("INSERT INTO owners (full_name, phone, created_at) VALUES (?, ?, ?)",
                owner.getFullName(), owner.getPhone(), LocalDateTime.now());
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
