package com.todocine.dao;

import jakarta.persistence.EntityManager;

public interface MovieRepo {

    EntityManager getEntityManager();
}
