package com.alura.forohub.controller;

import com.alura.forohub.domain.topico.*;
import com.alura.forohub.infra.exception.ValidacionException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    // POST /topicos - Registrar nuevo tópico
    @PostMapping
    @Transactional
    public ResponseEntity<DatosRespuestaTopico> registrar(
            @RequestBody @Valid DatosRegistroTopico datos,
            UriComponentsBuilder uriBuilder) {

        if (topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())) {
            throw new ValidacionException("Ya existe un tópico con el mismo título y mensaje.");
        }

        var topico = new Topico(datos);
        topicoRepository.save(topico);

        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
        return ResponseEntity.created(uri).body(new DatosRespuestaTopico(topico));
    }

    // GET /topicos - Listar todos los tópicos (paginado, ordenado por fecha ASC)
    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listar(
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) Integer anio,
            @PageableDefault(size = 10, sort = "fechaCreacion", direction = Sort.Direction.ASC) Pageable pageable) {

        Page<DatosListadoTopico> pagina;

        if (curso != null && anio != null) {
            pagina = topicoRepository
                    .findByCursoAndAnio(curso, anio, pageable)
                    .map(DatosListadoTopico::new);
        } else {
            pagina = topicoRepository
                    .findAllByOrderByFechaCreacionAsc(pageable)
                    .map(DatosListadoTopico::new);
        }

        return ResponseEntity.ok(pagina);
    }

    // GET /topicos/{id} - Detalle de un tópico
    @GetMapping("/{id}")
    public ResponseEntity<DatosRespuestaTopico> detallar(@PathVariable Long id) {
        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Tópico no encontrado con id: " + id));
        return ResponseEntity.ok(new DatosRespuestaTopico(topico));
    }

    // PUT /topicos/{id} - Actualizar tópico
    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DatosRespuestaTopico> actualizar(
            @PathVariable Long id,
            @RequestBody DatosActualizarTopico datos) {

        var optionalTopico = topicoRepository.findById(id);
        if (!optionalTopico.isPresent()) {
            throw new jakarta.persistence.EntityNotFoundException(
                    "Tópico no encontrado con id: " + id);
        }

        // Validar duplicados si se cambia título o mensaje
        if (datos.titulo() != null && datos.mensaje() != null) {
            var titulo = datos.titulo();
            var mensaje = datos.mensaje();
            if (topicoRepository.existsByTituloAndMensaje(titulo, mensaje)) {
                throw new ValidacionException("Ya existe un tópico con el mismo título y mensaje.");
            }
        }

        var topico = optionalTopico.get();
        topico.actualizar(datos);
        return ResponseEntity.ok(new DatosRespuestaTopico(topico));
    }

    // DELETE /topicos/{id} - Eliminar tópico
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!topicoRepository.findById(id).isPresent()) {
            throw new jakarta.persistence.EntityNotFoundException(
                    "Tópico no encontrado con id: " + id);
        }
        topicoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

