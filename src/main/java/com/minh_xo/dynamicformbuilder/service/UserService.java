package com.minh_xo.dynamicformbuilder.service;

import com.minh_xo.dynamicformbuilder.domain.entity.User;

import java.util.Optional;

public interface UserService {

    User requireById(Long id);

    User requireByUsername(String username);

    Optional<User> findByUsername(String username);
}

