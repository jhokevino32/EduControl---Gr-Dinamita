package pe.edu.certus.educontrol.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.certus.educontrol.model.Alumno;
import pe.edu.certus.educontrol.model.Asistencia;
import pe.edu.certus.educontrol.model.Curso;
import pe.edu.certus.educontrol.repository.AlumnoRepository;
import pe.edu.certus.educontrol.repository.AsistenciaRepository;
import pe.edu.certus.educontrol.repository.CursoRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/asistencias")
public class AsistenciaController {

    private final AsistenciaRepository asistenciaRepository;
    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;

    public AsistenciaController(
            AsistenciaRepository asistenciaRepository,
            AlumnoRepository alumnoRepository,
            CursoRepository cursoRepository) {
        this.asistenciaRepository = asistenciaRepository;
        this.alumnoRepository = alumnoRepository;
        this.cursoRepository = cursoRepository;
    }

    @GetMapping
    public List<Asistencia> listarTodas() {
        return asistenciaRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> registrarAsistencia(@RequestBody AsistenciaRequest request) {
        if (request.alumnoId() == null || request.cursoId() == null || request.fecha() == null || request.estado() == null) {
            return ResponseEntity.badRequest().body("Faltan campos obligatorios.");
        }

        Alumno alumno = alumnoRepository.findById(request.alumnoId()).orElse(null);
        Curso curso = cursoRepository.findById(request.cursoId()).orElse(null);

        if (alumno == null || curso == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Alumno o Curso no encontrado.");
        }

        Asistencia asistencia = new Asistencia(alumno, curso, request.fecha(), request.estado().toUpperCase());
        return ResponseEntity.status(HttpStatus.CREATED).body(asistenciaRepository.save(asistencia));
    }

    public record AsistenciaRequest(Long alumnoId, Long cursoId, LocalDate fecha, String estado) {}
}