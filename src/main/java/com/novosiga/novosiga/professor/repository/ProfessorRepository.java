package com.novosiga.novosiga.professor.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.novosiga.novosiga.professor.entity.Professor;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Integer> {

}
