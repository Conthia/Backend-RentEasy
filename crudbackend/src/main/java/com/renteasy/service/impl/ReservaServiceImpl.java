package com.renteasy.service.impl;

import com.renteasy.dto.ReservaCreateDTO;
import com.renteasy.dto.ReservaDTO;
import com.renteasy.exception.BusinessException;
import com.renteasy.exception.ResourceNotFoundException;
import com.renteasy.exception.ValidationException;
import com.renteasy.mapper.ReservaMapper;
import com.renteasy.model.*;
import com.renteasy.repository.PropiedadRepository;
import com.renteasy.repository.ReservaRepository;
import com.renteasy.repository.UsuarioRepository;
import com.renteasy.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservaServiceImpl implements ReservaService {

    @Autowired
    private ReservaRepository reservaRepo;

    @Autowired
    private UsuarioRepository usuarioRepo;

    @Autowired
    private PropiedadRepository propiedadRepo;

    @Autowired
    private ReservaMapper mapper;

    @Override
    public List<ReservaDTO> listarTodas() {
        return reservaRepo.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservaDTO> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reservaRepo.findAll(pageable).map(mapper::toDto);
    }

    @Override
    public ReservaDTO obtenerPorId(Long id) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        return mapper.toDto(reserva);
    }

    @Override
    @Transactional
    public ReservaDTO crearReserva(ReservaCreateDTO dto) {
        // Validar fechas
        if (!esFechaValida(dto.getFechaInicio(), dto.getFechaFin())) {
            throw new ValidationException("Las fechas no son válidas");
        }

        // Validar que el usuario existe
        Usuario usuario = usuarioRepo.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", dto.getUsuarioId()));

        // Validar que la propiedad existe
        Propiedad propiedad = propiedadRepo.findById(dto.getPropiedadId())
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", dto.getPropiedadId()));

        // Validar que la propiedad está disponible
        if (!propiedad.getDisponible()) {
            throw new BusinessException("La propiedad no está disponible");
        }

        // Validar que no hay conflictos de fechas
        if (!verificarDisponibilidad(dto.getPropiedadId(), dto.getFechaInicio(), dto.getFechaFin())) {
            throw new BusinessException("La propiedad no está disponible en las fechas seleccionadas");
        }

        // Crear reserva
        Reserva reserva = mapper.toEntity(dto);
        reserva.setUsuario(usuario);
        reserva.setPropiedad(propiedad);
        reserva.setEstado(EstadoReserva.PENDIENTE);

        // Calcular monto total
        Double montoTotal = calcularMontoTotal(dto.getPropiedadId(), dto.getFechaInicio(), dto.getFechaFin());
        reserva.setMontoTotal(montoTotal);

        Reserva guardada = reservaRepo.save(reserva);
        return mapper.toDto(guardada);
    }

    @Override
    @Transactional
    public ReservaDTO actualizarReserva(Long id, ReservaCreateDTO dto) {
        Reserva existente = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));

        // Solo permitir actualización si está pendiente
        if (existente.getEstado() != EstadoReserva.PENDIENTE) {
            throw new BusinessException("Solo se pueden actualizar reservas pendientes");
        }

        // Validar fechas
        if (!esFechaValida(dto.getFechaInicio(), dto.getFechaFin())) {
            throw new ValidationException("Las fechas no son válidas");
        }

        // Validar disponibilidad con las nuevas fechas
        if (!verificarDisponibilidad(dto.getPropiedadId(), dto.getFechaInicio(), dto.getFechaFin(), id)) {
            throw new BusinessException("La propiedad no está disponible en las fechas seleccionadas");
        }

        // Actualizar campos
        mapper.updateEntity(existente, dto);

        // Recalcular monto total
        Double montoTotal = calcularMontoTotal(dto.getPropiedadId(), dto.getFechaInicio(), dto.getFechaFin());
        existente.setMontoTotal(montoTotal);

        Reserva actualizada = reservaRepo.save(existente);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public void eliminarReserva(Long id) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));

        // Solo permitir eliminación si está pendiente
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new BusinessException("Solo se pueden eliminar reservas pendientes");
        }

        reservaRepo.deleteById(id);
    }

    @Override
    public List<ReservaDTO> buscarPorUsuario(Long usuarioId) {
        List<ReservaDTO> reservas = reservaRepo.findByUsuarioId(usuarioId).stream()
                .sorted((r1, r2) -> {
                    // Ordenar por fecha de creación (más antigua primero)
                    if (r1.getFechaCreacion() == null || r2.getFechaCreacion() == null) {
                        return 0;
                    }
                    return r1.getFechaCreacion().compareTo(r2.getFechaCreacion());
                })
                .map(mapper::toDto)
                .collect(Collectors.toList());
        
        // Asignar número de orden secuencial (1, 2, 3...)
        for (int i = 0; i < reservas.size(); i++) {
            reservas.get(i).setNumeroOrdenUsuario(i + 1);
        }
        
        return reservas;
    }

    @Override
    public Page<ReservaDTO> buscarPorUsuarioPaginado(Long usuarioId, int page, int size) {
        // Primero obtener todas las reservas del usuario para calcular el orden
        List<Reserva> todasReservas = reservaRepo.findByUsuarioId(usuarioId);
        
        // Ordenar por fecha de creación
        todasReservas.sort((r1, r2) -> {
            if (r1.getFechaCreacion() == null || r2.getFechaCreacion() == null) {
                return 0;
            }
            return r1.getFechaCreacion().compareTo(r2.getFechaCreacion());
        });
        
        // Crear un mapa de ID -> número de orden
        java.util.Map<Long, Integer> ordenMap = new java.util.HashMap<>();
        for (int i = 0; i < todasReservas.size(); i++) {
            ordenMap.put(todasReservas.get(i).getId(), i + 1);
        }
        
        // Aplicar paginación
        Pageable pageable = PageRequest.of(page, size);
        Page<Reserva> pagina = reservaRepo.findByUsuarioId(usuarioId, pageable);
        
        // Mapear y asignar número de orden
        Page<ReservaDTO> paginaDTO = pagina.map(reserva -> {
            ReservaDTO dto = mapper.toDto(reserva);
            dto.setNumeroOrdenUsuario(ordenMap.get(reserva.getId()));
            return dto;
        });
        
        return paginaDTO;
    }

    @Override
    public List<ReservaDTO> buscarPorPropiedad(Long propiedadId) {
        return reservaRepo.findByPropiedadId(propiedadId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservaDTO> buscarPorPropiedadPaginado(Long propiedadId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reservaRepo.findByPropiedadId(propiedadId, pageable).map(mapper::toDto);
    }

    @Override
    @Transactional
    public ReservaDTO confirmarReserva(Long id) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));

        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new BusinessException("Solo se pueden confirmar reservas pendientes");
        }

        reserva.setEstado(EstadoReserva.CONFIRMADA);
        Reserva actualizada = reservaRepo.save(reserva);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public ReservaDTO cancelarReserva(Long id, String motivo) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new BusinessException("La reserva ya está cancelada");
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        reserva.setMotivoCancelacion(motivo);
        Reserva actualizada = reservaRepo.save(reserva);
        return mapper.toDto(actualizada);
    }

    @Override
    @Transactional
    public ReservaDTO actualizarEstadoReserva(Long id, EstadoReserva nuevoEstado) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));

        reserva.setEstado(nuevoEstado);
        Reserva actualizada = reservaRepo.save(reserva);
        return mapper.toDto(actualizada);
    }

    @Override
    public List<ReservaDTO> buscarPorEstado(EstadoReserva estado) {
        return reservaRepo.findByEstado(estado).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservaDTO> buscarPorEstadoPaginado(EstadoReserva estado, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reservaRepo.findByEstado(estado, pageable).map(mapper::toDto);
    }

    @Override
    public List<ReservaDTO> buscarPorFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        return reservaRepo.findByFechaInicioBetween(fechaInicio, fechaFin).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservaDTO> buscarPorFechaCreacion(LocalDate fechaInicio, LocalDate fechaFin) {
        return reservaRepo.findByFechaCreacionBetween(fechaInicio, fechaFin).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservaDTO> buscarReservasActivasPorFecha(LocalDate fecha) {
        return reservaRepo.findActiveReservationsByDate(fecha, EstadoReserva.CONFIRMADA).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean verificarDisponibilidad(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin) {
        return verificarDisponibilidad(propiedadId, fechaInicio, fechaFin, null);
    }

    private boolean verificarDisponibilidad(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin, Long reservaIdExcluir) {
        List<EstadoReserva> estadosActivos = Arrays.asList(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);
        List<Reserva> conflictos = reservaRepo.findConflictingReservations(propiedadId, fechaInicio, fechaFin, estadosActivos);
        
        if (reservaIdExcluir != null) {
            conflictos = conflictos.stream()
                    .filter(r -> !r.getId().equals(reservaIdExcluir))
                    .collect(Collectors.toList());
        }
        
        return conflictos.isEmpty();
    }

    @Override
    public List<ReservaDTO> buscarConflictos(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin) {
        List<EstadoReserva> estadosActivos = Arrays.asList(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA);
        return reservaRepo.findConflictingReservations(propiedadId, fechaInicio, fechaFin, estadosActivos).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public boolean esFechaValida(LocalDate fechaInicio, LocalDate fechaFin) {
        if (fechaInicio == null || fechaFin == null) {
            return false;
        }
        
        if (fechaInicio.isAfter(fechaFin)) {
            return false;
        }
        
        if (fechaInicio.isBefore(LocalDate.now())) {
            return false;
        }
        
        return true;
    }

    @Override
    public Double calcularMontoTotal(Long propiedadId, LocalDate fechaInicio, LocalDate fechaFin) {
        Propiedad propiedad = propiedadRepo.findById(propiedadId)
                .orElseThrow(() -> new ResourceNotFoundException("Propiedad", "id", propiedadId));

        long dias = calcularDiasEstadia(fechaInicio, fechaFin);
        return (propiedad.getPrecioMensual() / 30.0) * dias;
    }

    @Override
    public Long calcularDiasEstadia(LocalDate fechaInicio, LocalDate fechaFin) {
        return ChronoUnit.DAYS.between(fechaInicio, fechaFin) + 1;
    }

    @Override
    public Long contarTotal() {
        return reservaRepo.count();
    }

    @Override
    public Long contarPorUsuario(Long usuarioId) {
        return reservaRepo.countByUsuarioId(usuarioId);
    }

    @Override
    public Long contarPorPropiedad(Long propiedadId) {
        return reservaRepo.countByPropiedadId(propiedadId);
    }

    @Override
    public Long contarPorEstado(EstadoReserva estado) {
        return reservaRepo.countByEstado(estado);
    }

    @Override
    public Double sumarMontoTotalPorPropiedad(Long propiedadId, EstadoReserva estado) {
        return reservaRepo.sumMontoTotalByPropiedadIdAndEstado(propiedadId, estado);
    }

    @Override
    public Double sumarMontoTotalPorUsuario(Long usuarioId, EstadoReserva estado) {
        return reservaRepo.sumMontoTotalByUsuarioIdAndEstado(usuarioId, estado);
    }

    @Override
    public boolean existe(Long id) {
        return reservaRepo.existsById(id);
    }

    @Override
    public boolean puedeCancelar(Long id, Long usuarioId) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        
        return reserva.getUsuario().getId().equals(usuarioId) && 
               reserva.getEstado() == EstadoReserva.PENDIENTE;
    }

    @Override
    public boolean puedeConfirmar(Long id, Long usuarioId) {
        Reserva reserva = reservaRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", id));
        
        return reserva.getPropiedad().getPropietario().getId().equals(usuarioId) && 
               reserva.getEstado() == EstadoReserva.PENDIENTE;
    }

    // Historial de reservas
    @Override
    public List<ReservaDTO> buscarHistorial() {
        LocalDate fechaActual = LocalDate.now();
        return reservaRepo.findHistorialReservas(EstadoReserva.CANCELADA, fechaActual).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservaDTO> buscarHistorialPaginado(int page, int size) {
        LocalDate fechaActual = LocalDate.now();
        List<ReservaDTO> historial = reservaRepo.findHistorialReservas(EstadoReserva.CANCELADA, fechaActual).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        
        // Convertir a Page manualmente
        Pageable pageable = PageRequest.of(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), historial.size());
        List<ReservaDTO> pageContent = historial.subList(start, end);
        return new PageImpl<>(pageContent, pageable, historial.size());
    }

    @Override
    public List<ReservaDTO> buscarHistorialPorUsuario(Long usuarioId) {
        LocalDate fechaActual = LocalDate.now();
        return reservaRepo.findHistorialReservasByUsuario(usuarioId, EstadoReserva.CANCELADA, fechaActual).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ReservaDTO> buscarHistorialPorUsuarioPaginado(Long usuarioId, int page, int size) {
        LocalDate fechaActual = LocalDate.now();
        List<ReservaDTO> historial = reservaRepo.findHistorialReservasByUsuario(usuarioId, EstadoReserva.CANCELADA, fechaActual).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
        
        Pageable pageable = PageRequest.of(page, size);
        int start = (int) pageable.getOffset();
        int end = Math.min((start + pageable.getPageSize()), historial.size());
        List<ReservaDTO> pageContent = historial.subList(start, end);
        return new PageImpl<>(pageContent, pageable, historial.size());
    }

    @Override
    public Long contarHistorial() {
        LocalDate fechaActual = LocalDate.now();
        return reservaRepo.countHistorialReservas(EstadoReserva.CANCELADA, fechaActual);
    }

    @Override
    public Long contarHistorialPorUsuario(Long usuarioId) {
        LocalDate fechaActual = LocalDate.now();
        return reservaRepo.countHistorialReservasByUsuario(usuarioId, EstadoReserva.CANCELADA, fechaActual);
    }

    @Override
    public byte[] generarContratoReservaPdf(Long reservaId) {
        Reserva reserva = reservaRepo.findById(reservaId)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva", "id", reservaId));
        Propiedad propiedad = reserva.getPropiedad();
        Usuario inquilino = reserva.getUsuario();
        Usuario propietario = propiedad.getPropietario();

        try (java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream()) {
            // Crear documento con márgenes apropiados
            com.lowagie.text.Document document = new com.lowagie.text.Document(
                    com.lowagie.text.PageSize.A4, 40, 40, 60, 40);
            com.lowagie.text.pdf.PdfWriter writer = com.lowagie.text.pdf.PdfWriter.getInstance(document, baos);
            document.open();

            // Colores personalizados (RGB) - Paleta más colorida
            java.awt.Color colorAzul = new java.awt.Color(33, 150, 243); // Azul principal
            java.awt.Color colorAzulOscuro = new java.awt.Color(25, 118, 210); // Azul oscuro
            java.awt.Color colorAzulClaro = new java.awt.Color(187, 222, 251); // Azul claro
            java.awt.Color colorGrisClaro = new java.awt.Color(245, 245, 245); // Gris claro
            java.awt.Color colorGris = new java.awt.Color(224, 224, 224); // Gris
            java.awt.Color colorVerde = new java.awt.Color(76, 175, 80); // Verde
            java.awt.Color colorVerdeClaro = new java.awt.Color(200, 230, 201); // Verde claro
            java.awt.Color colorNaranja = new java.awt.Color(255, 152, 0); // Naranja
            java.awt.Color colorNaranjaClaro = new java.awt.Color(255, 224, 178); // Naranja claro
            java.awt.Color colorPurpura = new java.awt.Color(156, 39, 176); // Púrpura
            java.awt.Color colorPurpuraClaro = new java.awt.Color(225, 190, 231); // Púrpura claro
            java.awt.Color colorAmarillo = new java.awt.Color(255, 235, 59); // Amarillo
            java.awt.Color colorRojo = new java.awt.Color(244, 67, 54); // Rojo
            java.awt.Color colorBlanco = new java.awt.Color(255, 255, 255); // Blanco
            java.awt.Color colorNegro = new java.awt.Color(33, 33, 33); // Negro suave

            // Fuentes personalizadas con colores
            com.lowagie.text.Font titleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 20, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.Font subtitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorAzulOscuro);
            com.lowagie.text.Font boldFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 11, com.lowagie.text.Font.BOLD, colorNegro);
            com.lowagie.text.Font normalFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.NORMAL, colorNegro);
            com.lowagie.text.Font smallFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 9, com.lowagie.text.Font.NORMAL, new java.awt.Color(117, 117, 117));
            com.lowagie.text.Font labelFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.BOLD, colorNegro);
            com.lowagie.text.Font valueFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.NORMAL, colorNegro);

            // ENCABEZADO CON LOGO Y COLORES - Diseño simplificado
            com.lowagie.text.pdf.PdfPTable headerTable = new com.lowagie.text.pdf.PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setSpacingAfter(20);
            headerTable.setWidths(new float[]{25, 75});
            
            // Celda izquierda - Logo (si existe)
            com.lowagie.text.pdf.PdfPCell logoCell = new com.lowagie.text.pdf.PdfPCell();
            logoCell.setBackgroundColor(colorAzul);
            logoCell.setBorder(com.lowagie.text.pdf.PdfPCell.NO_BORDER);
            logoCell.setPadding(15);
            logoCell.setVerticalAlignment(com.lowagie.text.Element.ALIGN_MIDDLE);
            logoCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            
            // Intentar cargar el logo desde recursos
            boolean tieneLogo = false;
            java.io.InputStream logoStream = null;
            
            try {
                // Intentar diferentes rutas para el logo
                String[] rutasLogo = {
                    "static/logo.png",
                    "static/logo.jpg",
                    "static/logo.jpeg",
                    "logo.png",
                    "logo.jpg",
                    "logo.jpeg",
                    "images/logo.png",
                    "images/logo.jpg",
                    "images/logo.jpeg"
                };
                
                for (String ruta : rutasLogo) {
                    logoStream = getClass().getClassLoader().getResourceAsStream(ruta);
                    if (logoStream != null) {
                        break;
                    }
                }
                
                if (logoStream != null) {
                    // Leer bytes del logo usando un método compatible
                    java.io.ByteArrayOutputStream baosLogo = new java.io.ByteArrayOutputStream();
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = logoStream.read(buffer)) != -1) {
                        baosLogo.write(buffer, 0, bytesRead);
                    }
                    byte[] logoBytes = baosLogo.toByteArray();
                    logoStream.close();
                    baosLogo.close();
                    
                    // Crear imagen desde bytes
                    com.lowagie.text.Image logo = com.lowagie.text.Image.getInstance(logoBytes);
                    logo.scaleToFit(70, 70);
                    logo.setAlignment(com.lowagie.text.Image.MIDDLE);
                    
                    // Agregar el logo al párrafo
                    com.lowagie.text.Paragraph logoPara = new com.lowagie.text.Paragraph();
                    logoPara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
                    logoPara.add(logo);
                    logoCell.addElement(logoPara);
                    tieneLogo = true;
                }
            } catch (Exception e) {
                // Si hay error al cargar el logo, se mostrará el texto "RENTEASY"
                tieneLogo = false;
            } finally {
                if (logoStream != null) {
                    try {
                        logoStream.close();
                    } catch (Exception e) {
                        // Ignorar error al cerrar
                    }
                }
            }
            
            // Si no hay logo, mostrar nombre RentEasy
            if (!tieneLogo) {
                com.lowagie.text.Font rentEasyFont = new com.lowagie.text.Font(
                        com.lowagie.text.Font.HELVETICA, 18, com.lowagie.text.Font.BOLD, colorBlanco);
                logoCell.addElement(new com.lowagie.text.Paragraph("RENTEASY", rentEasyFont));
            }
            headerTable.addCell(logoCell);
            
            // Celda derecha - Título principal
            com.lowagie.text.pdf.PdfPCell titleCell = new com.lowagie.text.pdf.PdfPCell();
            titleCell.setBackgroundColor(colorAzulOscuro);
            titleCell.setBorder(com.lowagie.text.pdf.PdfPCell.NO_BORDER);
            titleCell.setPadding(25);
            titleCell.setVerticalAlignment(com.lowagie.text.Element.ALIGN_MIDDLE);
            titleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            
            // Título con mejor formato
            com.lowagie.text.Paragraph titlePara = new com.lowagie.text.Paragraph();
            titlePara.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            titlePara.add(new com.lowagie.text.Chunk("CONTRATO DE", titleFont));
            titlePara.add(new com.lowagie.text.Chunk("\n", titleFont));
            titlePara.add(new com.lowagie.text.Chunk("ARRENDAMIENTO TEMPORAL", titleFont));
            titleCell.addElement(titlePara);
            headerTable.addCell(titleCell);
            
            document.add(headerTable);

            // Fecha de generación
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd 'de' MMMM 'de' yyyy");
            String fechaGeneracion = dateFormat.format(
                    java.util.Date.from(java.time.LocalDate.now().atStartOfDay(
                            java.time.ZoneId.systemDefault()).toInstant()));
            com.lowagie.text.Paragraph fecha = new com.lowagie.text.Paragraph(
                    "Fecha de generación: " + fechaGeneracion, smallFont);
            fecha.setAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            fecha.setSpacingAfter(20);
            document.add(fecha);

            // Formateador de moneda
            java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols();
            symbols.setGroupingSeparator(',');
            symbols.setDecimalSeparator('.');
            java.text.DecimalFormat formatter = new java.text.DecimalFormat("#,##0.00", symbols);
            long diasEstadia = reserva.getDiasEstadia();
            String montoTotalFormateado = "$" + formatter.format(reserva.getMontoTotal());

            // DATOS DE LA RESERVA - TABLA CON DISEÑO
            document.add(new com.lowagie.text.Paragraph(" "));
            com.lowagie.text.pdf.PdfPTable reservaTable = new com.lowagie.text.pdf.PdfPTable(2);
            reservaTable.setWidthPercentage(100);
            reservaTable.setSpacingAfter(15);
            reservaTable.setWidths(new float[]{35, 65});

            // Título de sección con fondo colorido
            com.lowagie.text.Font reservaTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell reservaTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("📋 DATOS DE LA RESERVA", reservaTitleFont));
            reservaTitleCell.setColspan(2);
            reservaTitleCell.setBackgroundColor(colorAzul);
            reservaTitleCell.setPadding(12);
            reservaTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            reservaTitleCell.setBorderColor(colorAzulOscuro);
            reservaTitleCell.setBorderWidth(2);
            reservaTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            reservaTable.addCell(reservaTitleCell);

            // Datos en formato tabla
            agregarFilaTabla(reservaTable, "Número de Reserva:", String.valueOf(reserva.getId()), labelFont, valueFont, colorGrisClaro);
            agregarFilaTabla(reservaTable, "Estado:", reserva.getEstado().name(), labelFont, 
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.BOLD, colorVerde), colorBlanco);
            agregarFilaTabla(reservaTable, "Fecha Inicio:", reserva.getFechaInicio().toString(), labelFont, valueFont, colorGrisClaro);
            agregarFilaTabla(reservaTable, "Fecha Fin:", reserva.getFechaFin().toString(), labelFont, valueFont, colorBlanco);
            agregarFilaTabla(reservaTable, "Duración:", diasEstadia + " día(s)", labelFont, valueFont, colorGrisClaro);
            agregarFilaTabla(reservaTable, "Monto Total:", montoTotalFormateado, labelFont, 
                    new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 11, com.lowagie.text.Font.BOLD, colorAzulOscuro), colorBlanco);
            if (reserva.getComentarios() != null && !reserva.getComentarios().trim().isEmpty()) {
                agregarFilaTabla(reservaTable, "Comentarios:", reserva.getComentarios(), labelFont, valueFont, colorGrisClaro);
            }
            
            document.add(reservaTable);

            // DATOS DEL INQUILINO - TABLA CON DISEÑO
            com.lowagie.text.pdf.PdfPTable inquilinoTable = new com.lowagie.text.pdf.PdfPTable(2);
            inquilinoTable.setWidthPercentage(100);
            inquilinoTable.setSpacingAfter(15);
            inquilinoTable.setWidths(new float[]{35, 65});

            com.lowagie.text.Font inquilinoTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell inquilinoTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("👤 DATOS DEL INQUILINO (ARRENDATARIO)", inquilinoTitleFont));
            inquilinoTitleCell.setColspan(2);
            inquilinoTitleCell.setBackgroundColor(colorVerde);
            inquilinoTitleCell.setPadding(12);
            inquilinoTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            inquilinoTitleCell.setBorderColor(new java.awt.Color(56, 142, 60));
            inquilinoTitleCell.setBorderWidth(2);
            inquilinoTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            inquilinoTable.addCell(inquilinoTitleCell);

            agregarFilaTabla(inquilinoTable, "Nombre:", inquilino.getNombre(), labelFont, valueFont, colorBlanco);
            agregarFilaTabla(inquilinoTable, "Email:", inquilino.getEmail(), labelFont, valueFont, colorGrisClaro);
            if (inquilino.getTelefono() != null && !inquilino.getTelefono().trim().isEmpty()) {
                agregarFilaTabla(inquilinoTable, "Teléfono:", inquilino.getTelefono(), labelFont, valueFont, colorBlanco);
            }
            document.add(inquilinoTable);

            // DATOS DEL PROPIETARIO - TABLA CON DISEÑO
            com.lowagie.text.pdf.PdfPTable propietarioTable = new com.lowagie.text.pdf.PdfPTable(2);
            propietarioTable.setWidthPercentage(100);
            propietarioTable.setSpacingAfter(15);
            propietarioTable.setWidths(new float[]{35, 65});

            com.lowagie.text.Font propietarioTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell propietarioTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("🏢 DATOS DEL PROPIETARIO (ARRENDADOR)", propietarioTitleFont));
            propietarioTitleCell.setColspan(2);
            propietarioTitleCell.setBackgroundColor(colorNaranja);
            propietarioTitleCell.setPadding(12);
            propietarioTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            propietarioTitleCell.setBorderColor(new java.awt.Color(230, 126, 34));
            propietarioTitleCell.setBorderWidth(2);
            propietarioTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            propietarioTable.addCell(propietarioTitleCell);

            agregarFilaTabla(propietarioTable, "Nombre:", propietario.getNombre(), labelFont, valueFont, colorBlanco);
            agregarFilaTabla(propietarioTable, "Email:", propietario.getEmail(), labelFont, valueFont, colorGrisClaro);
            if (propietario.getTelefono() != null && !propietario.getTelefono().trim().isEmpty()) {
                agregarFilaTabla(propietarioTable, "Teléfono:", propietario.getTelefono(), labelFont, valueFont, colorBlanco);
            }
            document.add(propietarioTable);

            // INFORMACIÓN DE LA PROPIEDAD - TABLA CON DISEÑO
            com.lowagie.text.pdf.PdfPTable propiedadTable = new com.lowagie.text.pdf.PdfPTable(2);
            propiedadTable.setWidthPercentage(100);
            propiedadTable.setSpacingAfter(15);
            propiedadTable.setWidths(new float[]{35, 65});

            com.lowagie.text.Font propiedadTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell propiedadTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("🏠 INFORMACIÓN DE LA PROPIEDAD", propiedadTitleFont));
            propiedadTitleCell.setColspan(2);
            propiedadTitleCell.setBackgroundColor(colorPurpura);
            propiedadTitleCell.setPadding(12);
            propiedadTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            propiedadTitleCell.setBorderColor(new java.awt.Color(123, 31, 162));
            propiedadTitleCell.setBorderWidth(2);
            propiedadTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            propiedadTable.addCell(propiedadTitleCell);

            agregarFilaTabla(propiedadTable, "Título:", propiedad.getTitulo(), labelFont, valueFont, colorBlanco);
            agregarFilaTabla(propiedadTable, "Dirección:", propiedad.getDireccion(), labelFont, valueFont, colorGrisClaro);
            agregarFilaTabla(propiedadTable, "Ciudad:", propiedad.getCiudad(), labelFont, valueFont, colorBlanco);
            agregarFilaTabla(propiedadTable, "Tipo:", 
                    propiedad.getTipoPropiedad() != null ? propiedad.getTipoPropiedad().name() : "N/A", 
                    labelFont, valueFont, colorGrisClaro);
            if (propiedad.getNumHabitaciones() != null) {
                agregarFilaTabla(propiedadTable, "Habitaciones:", String.valueOf(propiedad.getNumHabitaciones()), 
                        labelFont, valueFont, colorBlanco);
            }
            if (propiedad.getNumBanos() != null) {
                agregarFilaTabla(propiedadTable, "Baños:", String.valueOf(propiedad.getNumBanos()), 
                        labelFont, valueFont, colorGrisClaro);
            }
            if (propiedad.getMetrosCuadrados() != null) {
                agregarFilaTabla(propiedadTable, "Metros Cuadrados:", propiedad.getMetrosCuadrados() + " m²", 
                        labelFont, valueFont, colorBlanco);
            }
            agregarFilaTabla(propiedadTable, "Precio Mensual:", "$" + formatter.format(propiedad.getPrecioMensual()), 
                    labelFont, new com.lowagie.text.Font(com.lowagie.text.Font.HELVETICA, 10, com.lowagie.text.Font.BOLD, colorAzulOscuro), 
                    colorGrisClaro);
            document.add(propiedadTable);

            // CONDICIONES GENERALES - CON DISEÑO
            document.add(new com.lowagie.text.Paragraph(" "));
            com.lowagie.text.pdf.PdfPTable condicionesTable = new com.lowagie.text.pdf.PdfPTable(1);
            condicionesTable.setWidthPercentage(100);
            condicionesTable.setSpacingAfter(15);

            com.lowagie.text.Font condicionesTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell condicionesTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("📜 CONDICIONES GENERALES", condicionesTitleFont));
            condicionesTitleCell.setBackgroundColor(colorAzulOscuro);
            condicionesTitleCell.setPadding(12);
            condicionesTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            condicionesTitleCell.setBorderColor(colorAzul);
            condicionesTitleCell.setBorderWidth(2);
            condicionesTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            condicionesTable.addCell(condicionesTitleCell);

            String[] condiciones = {
                    "1. Ambas partes declaran aceptar los términos y condiciones presentes en la plataforma RentEasy.",
                    "2. El inquilino se compromete a devolver la propiedad en las mismas condiciones en las que fue recibida.",
                    "3. El monto total acordado debe ser cancelado según los términos establecidos en la plataforma.",
                    "4. Cualquier incumplimiento de los términos acordados será sujeto a las políticas de la plataforma."
            };

            // Colores alternados para condiciones
            java.awt.Color[] coloresCondiciones = {
                    colorBlanco,
                    colorAzulClaro,
                    colorVerdeClaro,
                    colorNaranjaClaro
            };
            
            for (int i = 0; i < condiciones.length; i++) {
                com.lowagie.text.pdf.PdfPCell condicionCell = new com.lowagie.text.pdf.PdfPCell(
                        new com.lowagie.text.Paragraph(condiciones[i], normalFont));
                condicionCell.setBackgroundColor(coloresCondiciones[i % coloresCondiciones.length]);
                condicionCell.setPadding(12);
                condicionCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
                condicionCell.setBorderColor(colorGris);
                condicionCell.setBorderWidth(0.5f);
                condicionesTable.addCell(condicionCell);
            }
            document.add(condicionesTable);

            // FIRMAS - CON DISEÑO
            document.add(new com.lowagie.text.Paragraph(" "));
            com.lowagie.text.pdf.PdfPTable firmasTable = new com.lowagie.text.pdf.PdfPTable(2);
            firmasTable.setWidthPercentage(100);
            firmasTable.setWidths(new float[]{1, 1});
            firmasTable.setSpacingAfter(15);
            firmasTable.setSpacingBefore(10);

            // Título de sección con color
            com.lowagie.text.Font firmasTitleFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 14, com.lowagie.text.Font.BOLD, colorBlanco);
            com.lowagie.text.pdf.PdfPCell firmasTitleCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("✍️ FIRMAS", firmasTitleFont));
            firmasTitleCell.setColspan(2);
            firmasTitleCell.setBackgroundColor(colorNaranja);
            firmasTitleCell.setPadding(12);
            firmasTitleCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            firmasTitleCell.setBorderColor(new java.awt.Color(230, 126, 34));
            firmasTitleCell.setBorderWidth(2);
            firmasTitleCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            firmasTable.addCell(firmasTitleCell);

            // Espacio para firmas del Inquilino
            com.lowagie.text.pdf.PdfPCell cellInquilino = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph(" ", new com.lowagie.text.Font(
                            com.lowagie.text.Font.HELVETICA, 12, com.lowagie.text.Font.NORMAL)));
            cellInquilino.setBackgroundColor(colorBlanco);
            cellInquilino.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            cellInquilino.setBorderColor(colorGris);
            cellInquilino.setBorderWidth(1);
            cellInquilino.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            cellInquilino.setVerticalAlignment(com.lowagie.text.Element.ALIGN_MIDDLE);
            cellInquilino.setPadding(20);
            cellInquilino.setFixedHeight(80);
            firmasTable.addCell(cellInquilino);

            // Espacio para firmas del Propietario
            com.lowagie.text.pdf.PdfPCell cellPropietario = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph(" ", new com.lowagie.text.Font(
                            com.lowagie.text.Font.HELVETICA, 12, com.lowagie.text.Font.NORMAL)));
            cellPropietario.setBackgroundColor(colorBlanco);
            cellPropietario.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            cellPropietario.setBorderColor(colorGris);
            cellPropietario.setBorderWidth(1);
            cellPropietario.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            cellPropietario.setVerticalAlignment(com.lowagie.text.Element.ALIGN_MIDDLE);
            cellPropietario.setPadding(20);
            cellPropietario.setFixedHeight(80);
            firmasTable.addCell(cellPropietario);

            // Líneas de firma y nombres
            com.lowagie.text.pdf.PdfPCell firmaInquilino = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("______________________\n" + inquilino.getNombre(), normalFont));
            firmaInquilino.setBackgroundColor(colorGrisClaro);
            firmaInquilino.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            firmaInquilino.setBorderColor(colorGris);
            firmaInquilino.setBorderWidth(1);
            firmaInquilino.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            firmaInquilino.setPadding(10);
            firmasTable.addCell(firmaInquilino);

            com.lowagie.text.pdf.PdfPCell firmaPropietario = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph("______________________\n" + propietario.getNombre(), normalFont));
            firmaPropietario.setBackgroundColor(colorGrisClaro);
            firmaPropietario.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            firmaPropietario.setBorderColor(colorGris);
            firmaPropietario.setBorderWidth(1);
            firmaPropietario.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            firmaPropietario.setPadding(10);
            firmasTable.addCell(firmaPropietario);

            document.add(firmasTable);

            // Pie de página con diseño colorido
            document.add(new com.lowagie.text.Paragraph(" "));
            com.lowagie.text.pdf.PdfPTable footerTable = new com.lowagie.text.pdf.PdfPTable(1);
            footerTable.setWidthPercentage(100);
            
            com.lowagie.text.Font footerFont = new com.lowagie.text.Font(
                    com.lowagie.text.Font.HELVETICA, 9, com.lowagie.text.Font.ITALIC, colorBlanco);
            com.lowagie.text.pdf.PdfPCell footerCell = new com.lowagie.text.pdf.PdfPCell(
                    new com.lowagie.text.Paragraph(
                            "✨ Este documento ha sido generado automáticamente por RentEasy.\n" +
                            "📧 Para cualquier consulta, contacte a través de la plataforma.",
                            footerFont));
            footerCell.setBackgroundColor(colorAzulOscuro);
            footerCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
            footerCell.setBorderColor(colorAzul);
            footerCell.setBorderWidth(2);
            footerCell.setHorizontalAlignment(com.lowagie.text.Element.ALIGN_CENTER);
            footerCell.setVerticalAlignment(com.lowagie.text.Element.ALIGN_MIDDLE);
            footerCell.setPadding(15);
            footerTable.addCell(footerCell);
            document.add(footerTable);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("Error al generar el PDF del contrato: " + e.getMessage());
        }
    }

    // Método auxiliar para agregar filas a las tablas con diseño
    private void agregarFilaTabla(com.lowagie.text.pdf.PdfPTable table, String label, String value, 
                                   com.lowagie.text.Font labelFont, com.lowagie.text.Font valueFont,
                                   java.awt.Color backgroundColor) {
        com.lowagie.text.pdf.PdfPCell labelCell = new com.lowagie.text.pdf.PdfPCell(
                new com.lowagie.text.Paragraph(label, labelFont));
        labelCell.setBackgroundColor(backgroundColor);
        labelCell.setPadding(8);
        labelCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
        labelCell.setBorderColor(java.awt.Color.WHITE);
        labelCell.setBorderWidth(0.5f);
        table.addCell(labelCell);

        com.lowagie.text.pdf.PdfPCell valueCell = new com.lowagie.text.pdf.PdfPCell(
                new com.lowagie.text.Paragraph(value, valueFont));
        valueCell.setBackgroundColor(backgroundColor);
        valueCell.setPadding(8);
        valueCell.setBorder(com.lowagie.text.pdf.PdfPCell.BOX);
        valueCell.setBorderColor(java.awt.Color.WHITE);
        valueCell.setBorderWidth(0.5f);
        table.addCell(valueCell);
    }
}
