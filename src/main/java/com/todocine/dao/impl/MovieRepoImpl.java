package com.todocine.dao.impl;

import com.abeltran.repository.impl.BaseRepoImpl;
import com.todocine.dao.MovieRepo;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

@Repository
public class MovieRepoImpl extends BaseRepoImpl implements MovieRepo {

    @Override
    public EntityManager getEntityManager() {
        return entityManager;
    }
}
