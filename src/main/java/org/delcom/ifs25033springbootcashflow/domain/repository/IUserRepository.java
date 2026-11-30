package org.delcom.ifs25033springbootcashflow.domain.repository;

import org.delcom.ifs25033springbootcashflow.domain.entity.User;

import java.util.Optional;

/**
 * Port penyimpanan pengguna.
 */
public interface IUserRepository extends IRepository<User, Integer> {
    Optional<User> findByUsername(String username);

    User saveNew(String username, String passwordHash, String fullName, org.delcom.ifs25033springbootcashflow.domain.entity.Role role);
}