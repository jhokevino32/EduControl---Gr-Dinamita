package pe.edu.certus.educontrol.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import pe.edu.certus.educontrol.model.Alumno;
import pe.edu.certus.educontrol.model.Asistencia;
import pe.edu.certus.educontrol.model.Curso;
import pe.edu.certus.educontrol.repository.AlumnoRepository;
import pe.edu.certus.educontrol.repository.AsistenciaRepository;
import pe.edu.certus.educontrol.repository.CursoRepository;

@Controller
public class ViewController {

    private final AlumnoRepository alumnoRepository;
    private final CursoRepository cursoRepository;
    private final AsistenciaRepository asistenciaRepository;

    public ViewController(AlumnoRepository alumnoRepository,
                          CursoRepository cursoRepository,
                          AsistenciaRepository asistenciaRepository) {
        this.alumnoRepository = alumnoRepository;
        this.cursoRepository = cursoRepository;
        this.asistenciaRepository = asistenciaRepository;
    }

    // ==========================================
    // VISTAS PRINCIPALES
    // ==========================================
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/panel")
    public String mostrarPanel() {
        return "panel";
    }

    @GetMapping("/alumnos")
    public String mostrarAlumnos(Model model) {
        model.addAttribute("alumnos", alumnoRepository.findAll());
        return "alumnos";
    }

    @GetMapping("/cursos")
    public String mostrarCursos(Model model) {
        model.addAttribute("cursos", cursoRepository.findAll());
        return "cursos";
    }

    @GetMapping("/asistencias")
    public String mostrarAsistencias(Model model) {
        model.addAttribute("asistencias", asistenciaRepository.findAll());
        model.addAttribute("alumnos", alumnoRepository.findAll());
        model.addAttribute("cursos", cursoRepository.findAll());
        return "asistencias";
    }

    // ==========================================
    // MÉTODOS PARA ALUMNOS
    // ==========================================
    @PostMapping("/alumnos/guardar")
    public String guardarAlumno(@RequestParam String dni,
                                @RequestParam String nombres,
                                @RequestParam String apellidos) {
        Alumno nuevoAlumno = new Alumno();
        nuevoAlumno.setDni(dni);
        nuevoAlumno.setNombres(nombres);
        nuevoAlumno.setApellidos(apellidos);
        alumnoRepository.save(nuevoAlumno);
        return "redirect:/alumnos";
    }

    @PostMapping("/alumnos/editar")
    public String editarAlumno(@RequestParam Long id,
                               @RequestParam String dni,
                               @RequestParam String nombres,
                               @RequestParam String apellidos) {
        Alumno alumno = alumnoRepository.findById(id).orElse(null);
        if (alumno != null) {
            alumno.setDni(dni);
            alumno.setNombres(nombres);
            alumno.setApellidos(apellidos);
            alumnoRepository.save(alumno);
        }
        return "redirect:/alumnos";
    }

    @GetMapping("/alumnos/eliminar/{id}")
    public String eliminarAlumno(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            alumnoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Alumno eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se puede eliminar: El alumno tiene asistencias o notas registradas.");
        }
        return "redirect:/alumnos";
    }

    // ==========================================
    // MÉTODOS PARA CURSOS
    // ==========================================
    @PostMapping("/cursos/guardar")
    public String guardarCurso(@RequestParam String nombre,
                               @RequestParam(required = false) String descripcion) {
        Curso nuevoCurso = new Curso();
        nuevoCurso.setNombre(nombre);
        nuevoCurso.setDescripcion(descripcion);
        cursoRepository.save(nuevoCurso);
        return "redirect:/cursos";
    }

    @PostMapping("/cursos/editar")
    public String editarCurso(@RequestParam Long id,
                              @RequestParam String nombre,
                              @RequestParam(required = false) String descripcion) {
        Curso curso = cursoRepository.findById(id).orElse(null);
        if (curso != null) {
            curso.setNombre(nombre);
            curso.setDescripcion(descripcion);
            cursoRepository.save(curso);
        }
        return "redirect:/cursos";
    }

    @GetMapping("/cursos/eliminar/{id}")
    public String eliminarCurso(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            cursoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Curso eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se puede eliminar: El curso tiene registros asociados.");
        }
        return "redirect:/cursos";
    }

    // ==========================================
    // MÉTODOS PARA ASISTENCIAS
    // ==========================================
    @PostMapping("/asistencias/guardar")
    public String guardarAsistencia(@RequestParam Long alumnoId,
                                    @RequestParam Long cursoId,
                                    @RequestParam String fecha,
                                    @RequestParam String estado) {
        Alumno alumno = alumnoRepository.findById(alumnoId).orElse(null);
        Curso curso = cursoRepository.findById(cursoId).orElse(null);

        if (alumno != null && curso != null) {
            Asistencia nuevaAsistencia = new Asistencia();
            nuevaAsistencia.setAlumno(alumno);
            nuevaAsistencia.setCurso(curso);
            nuevaAsistencia.setFecha(java.time.LocalDate.parse(fecha));
            nuevaAsistencia.setEstado(estado);
            asistenciaRepository.save(nuevaAsistencia);
        }
        return "redirect:/asistencias";
    }

    @GetMapping("/asistencias/eliminar/{id}")
    public String eliminarAsistencia(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            asistenciaRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Asistencia eliminada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar la asistencia.");
        }
        return "redirect:/asistencias";
    }
    
    // MÉTODO PARA EDITAR UNA ASISTENCIA
    @PostMapping("/asistencias/editar")
    public String editarAsistencia(@RequestParam Long id,
                                   @RequestParam Long alumnoId,
                                   @RequestParam Long cursoId,
                                   @RequestParam String fecha,
                                   @RequestParam String estado) {
        pe.edu.certus.educontrol.model.Asistencia asistencia = asistenciaRepository.findById(id).orElse(null);
        if (asistencia != null) {
            pe.edu.certus.educontrol.model.Alumno alumno = alumnoRepository.findById(alumnoId).orElse(null);
            pe.edu.certus.educontrol.model.Curso curso = cursoRepository.findById(cursoId).orElse(null);
            
            if (alumno != null && curso != null) {
                asistencia.setAlumno(alumno);
                asistencia.setCurso(curso);
                asistencia.setFecha(java.time.LocalDate.parse(fecha));
                asistencia.setEstado(estado);
                asistenciaRepository.save(asistencia);
            }
        }
        return "redirect:/asistencias";
    }
    
    // MÉTODO PARA CAMBIAR EL IDIOMA
    @GetMapping("/locale")
    public String cambiarIdioma(@RequestParam("lang") String lang,
                                jakarta.servlet.http.HttpServletRequest request,
                                jakarta.servlet.http.HttpServletResponse response) {
        
        org.springframework.web.servlet.LocaleResolver localeResolver = 
            org.springframework.web.servlet.support.RequestContextUtils.getLocaleResolver(request);
        
        if (localeResolver != null) {
            localeResolver.setLocale(request, response, new java.util.Locale(lang));
        }
        
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/panel");
    }
}