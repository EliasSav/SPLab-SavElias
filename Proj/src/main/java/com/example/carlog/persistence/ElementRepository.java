package com.example.carlog.persistence;

import com.example.carlog.model.Element;
import com.example.carlog.model.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ElementRepository extends JpaRepository<Element, Long> {

    /** The parent link is not stored in the entity, so we find the node that has this child. */
    @Query("select n from Node n join n.children c where c.id = :childId")
    Optional<Node> findParentOf(@Param("childId") Long childId);
}
