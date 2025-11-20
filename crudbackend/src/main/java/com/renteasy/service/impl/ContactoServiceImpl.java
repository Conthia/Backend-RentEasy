package com.renteasy.service.impl;

import com.renteasy.dto.ContactoDTO;
import com.renteasy.exception.ResourceNotFoundException;
import com.renteasy.model.Contacto;
import com.renteasy.repository.ContactoRepository;
import com.renteasy.service.ContactoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ContactoServiceImpl implements ContactoService {

    @Autowired
    private ContactoRepository contactoRepository;

    @Override
    @Transactional
    public ContactoDTO crearContacto(ContactoDTO contactoDTO) {
        Contacto contacto = new Contacto();
        contacto.setNombreCompleto(contactoDTO.getNombreCompleto());
        contacto.setEmail(contactoDTO.getEmail());
        contacto.setTelefono(contactoDTO.getTelefono());
        contacto.setAsunto(contactoDTO.getAsunto());
        contacto.setMensaje(contactoDTO.getMensaje());
        
        contacto = contactoRepository.save(contacto);
        return convertirADTO(contacto);
    }

    @Override
    public List<ContactoDTO> listarTodos() {
        return contactoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ContactoDTO> listarPaginado(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Contacto> contactos = contactoRepository.findAll(pageable);
        List<ContactoDTO> contactosDTO = contactos.getContent().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
        return new PageImpl<>(contactosDTO, pageable, contactos.getTotalElements());
    }

    @Override
    public ContactoDTO obtenerPorId(Long id) {
        Contacto contacto = contactoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contacto", "id", id));
        return convertirADTO(contacto);
    }

    @Override
    @Transactional
    public ContactoDTO marcarComoLeido(Long id) {
        Contacto contacto = contactoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contacto", "id", id));
        contacto.setLeido(true);
        contacto = contactoRepository.save(contacto);
        return convertirADTO(contacto);
    }

    @Override
    @Transactional
    public ContactoDTO marcarComoRespondido(Long id) {
        Contacto contacto = contactoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contacto", "id", id));
        contacto.setRespondido(true);
        contacto.setLeido(true); // Si está respondido, también está leído
        contacto = contactoRepository.save(contacto);
        return convertirADTO(contacto);
    }

    @Override
    public List<ContactoDTO> obtenerNoLeidos() {
        return contactoRepository.findByLeidoFalse().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ContactoDTO> obtenerNoRespondidos() {
        return contactoRepository.findByRespondidoFalse().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Override
    public Long contarNoLeidos() {
        return contactoRepository.countByLeidoFalse();
    }

    @Override
    public Long contarNoRespondidos() {
        return contactoRepository.countByRespondidoFalse();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Contacto contacto = contactoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contacto", "id", id));
        contactoRepository.delete(contacto);
    }

    // Método auxiliar para convertir Entity a DTO
    private ContactoDTO convertirADTO(Contacto contacto) {
        ContactoDTO dto = new ContactoDTO();
        dto.setId(contacto.getId());
        dto.setNombreCompleto(contacto.getNombreCompleto());
        dto.setEmail(contacto.getEmail());
        dto.setTelefono(contacto.getTelefono());
        dto.setAsunto(contacto.getAsunto());
        dto.setMensaje(contacto.getMensaje());
        dto.setFechaCreacion(contacto.getFechaCreacion());
        dto.setLeido(contacto.getLeido());
        dto.setRespondido(contacto.getRespondido());
        return dto;
    }
}










