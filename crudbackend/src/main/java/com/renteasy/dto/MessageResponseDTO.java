package com.renteasy.dto;

/**
 * DTO para respuestas simples con mensaje
 */
public class MessageResponseDTO {
    private String message;

    public MessageResponseDTO() {
    }

    public MessageResponseDTO(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}




