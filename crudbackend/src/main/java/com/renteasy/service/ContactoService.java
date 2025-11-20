package com.renteasy.service;

import com.renteasy.dto.ContactoDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ContactoService {

    // Crear un nuevo mensaje de contacto
    ContactoDTO crearContacto(ContactoDTO contactoDTO);

    // Obtener todos los mensajes
    List<ContactoDTO> listarTodos();

    // Obtener mensajes paginados
    Page<ContactoDTO> listarPaginado(int page, int size);

    // Obtener mensaje por ID
    ContactoDTO obtenerPorId(Long id);

    // Marcar como leído
    ContactoDTO marcarComoLeido(Long id);

    // Marcar como respondido
    ContactoDTO marcarComoRespondido(Long id);

    // Obtener mensajes no leídos
    List<ContactoDTO> obtenerNoLeidos();

    // Obtener mensajes no respondidos
    List<ContactoDTO> obtenerNoRespondidos();

    // Contar mensajes no leídos
    Long contarNoLeidos();

    // Contar mensajes no respondidos
    Long contarNoRespondidos();

    // Eliminar mensaje
    void eliminar(Long id);
}










