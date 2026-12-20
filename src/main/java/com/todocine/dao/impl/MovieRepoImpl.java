package com.todocine.dao.impl;

import com.abeltran.repository.impl.BaseRepoImpl;
import com.todocine.dao.MovieRepo;
import jakarta.persistence.EntityManager;

public class MovieRepoImpl extends BaseRepoImpl implements MovieRepo {

    @Override
    public EntityManager getEntityManager() {
        return entityManager;
    }
}
