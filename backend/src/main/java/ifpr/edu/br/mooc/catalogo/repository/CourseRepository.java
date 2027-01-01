package ifpr.edu.br.mooc.catalogo.repository;

import ifpr.edu.br.mooc.catalogo.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long>, JpaSpecificationExecutor<Course> {

    @Query("SELECT c FROM Course c LEFT JOIN FETCH c.lessons WHERE c.id = :id")
    Optional<Course> findByIdWithLessons(@Param("id") Long id);

    List<Course> findByOwnerIdOrderByIdAsc(Long ownerId);

    @Modifying
    @Query("UPDATE Course c SET c.professorName = :name WHERE c.ownerId = :ownerId")
    void renameProfessor(@Param("ownerId") Long ownerId, @Param("name") String name);
}
