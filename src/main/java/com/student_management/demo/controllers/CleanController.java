package com.student_management.demo.controllers;

import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.EntityType;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CleanController {

    private final EntityManager entityManager;

    public CleanController(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @PostMapping("/clean")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void clean() {
        entityManager.createNativeQuery("SET REFERENTIAL_INTEGRITY FALSE").executeUpdate();
        try {
            entityManager.getMetamodel().getEntities()
                    .stream()
                    .map(EntityType::getName)
                    .forEach(name -> entityManager.createQuery("DELETE FROM " + name).executeUpdate());
        } finally {
            entityManager.createNativeQuery("SET REFERENTIAL_INTEGRITY TRUE").executeUpdate();
        }
    }

}
