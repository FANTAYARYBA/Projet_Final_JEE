package sn.supdeco.tp10.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.supdeco.tp10.entity.Cours;

public interface CoursRepository extends JpaRepository<Cours, Long> {
}
