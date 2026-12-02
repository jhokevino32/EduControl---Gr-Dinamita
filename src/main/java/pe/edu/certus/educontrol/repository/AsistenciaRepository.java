package pe.edu.certus.educontrol.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.certus.educontrol.model.Asistencia;

@Repository
public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    // Aquí luego podríamos agregar búsquedas personalizadas si se requiere
}