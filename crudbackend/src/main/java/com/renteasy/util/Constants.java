package com.renteasy.util;

public class Constants {
    
    // Roles de usuario
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_PROPIETARIO = "PROPIETARIO";
    public static final String ROLE_INQUILINO = "INQUILINO";
    
    // Estados de reserva
    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_CONFIRMADA = "CONFIRMADA";
    public static final String ESTADO_CANCELADA = "CANCELADA";
    
    // Tipos de propiedad
    public static final String TIPO_APARTAMENTO = "APARTAMENTO";
    public static final String TIPO_CASA = "CASA";
    public static final String TIPO_LOFT = "LOFT";
    public static final String TIPO_ESTUDIO = "ESTUDIO";
    public static final String TIPO_PENTHOUSE = "PENTHOUSE";
    public static final String TIPO_DUPLEX = "DUPLEX";
    public static final String TIPO_VILLA = "VILLA";
    public static final String TIPO_CHALET = "CHALET";
    
    // Configuración de paginación
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 100;
    
    // Configuración de validación
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 100;
    public static final int MIN_PUNTUACION = 1;
    public static final int MAX_PUNTUACION = 5;
    
    // Configuración de propiedades
    public static final int MIN_HABITACIONES = 0;
    public static final int MAX_HABITACIONES = 20;
    public static final int MIN_BANOS = 0;
    public static final int MAX_BANOS = 10;
    public static final double MIN_PRECIO = 0.01;
    public static final double MAX_PRECIO = 999999.99;
    
    // Configuración de imágenes
    public static final int MAX_IMAGENES_POR_PROPIEDAD = 10;
    public static final int MAX_URL_LENGTH = 500;
    
    // Configuración de texto
    public static final int MIN_TITULO_LENGTH = 5;
    public static final int MAX_TITULO_LENGTH = 200;
    public static final int MIN_DESCRIPCION_LENGTH = 10;
    public static final int MAX_DESCRIPCION_LENGTH = 2000;
    public static final int MIN_COMENTARIO_LENGTH = 10;
    public static final int MAX_COMENTARIO_LENGTH = 1000;
    
    // Configuración de fechas
    public static final int MAX_DIAS_RESERVA = 365;
    public static final int MIN_DIAS_RESERVA = 1;
    
    // Mensajes de error
    public static final String ERROR_RECURSO_NO_ENCONTRADO = "Recurso no encontrado";
    public static final String ERROR_EMAIL_YA_EXISTE = "El email ya está registrado";
    public static final String ERROR_CREDENCIALES_INVALIDAS = "Credenciales inválidas";
    public static final String ERROR_CUENTA_DESACTIVADA = "La cuenta está desactivada";
    public static final String ERROR_PROPIEDAD_NO_DISPONIBLE = "La propiedad no está disponible";
    public static final String ERROR_FECHAS_INVALIDAS = "Las fechas no son válidas";
    public static final String ERROR_CONFLICTO_RESERVA = "Ya existe una reserva en esas fechas";
    public static final String ERROR_USUARIO_NO_PUEDE_RESENAR = "El usuario no puede crear una reseña para esta propiedad";
    public static final String ERROR_YA_EXISTE_RESENA = "Ya existe una reseña de este usuario para esta propiedad";
    
    // Mensajes de éxito
    public static final String SUCCESS_USUARIO_REGISTRADO = "Usuario registrado exitosamente";
    public static final String SUCCESS_PROPIEDAD_CREADA = "Propiedad creada exitosamente";
    public static final String SUCCESS_RESERVA_CREADA = "Reserva creada exitosamente";
    public static final String SUCCESS_RESENA_CREADA = "Reseña creada exitosamente";
    public static final String SUCCESS_RESERVA_CONFIRMADA = "Reserva confirmada exitosamente";
    public static final String SUCCESS_RESERVA_CANCELADA = "Reserva cancelada exitosamente";
    
    // Configuración de CORS
    public static final String[] ALLOWED_ORIGINS = {
        "http://localhost:4200",
        "http://localhost:3000",
        "http://127.0.0.1:4200",
        "http://127.0.0.1:3000"
    };
    
    // Configuración de seguridad
    public static final String[] PUBLIC_ENDPOINTS = {
        "/api/usuarios/register",
        "/api/usuarios/login",
        "/api/propiedades/**",
        "/api/resenas/**",
        "/api/reservas/**"
    };
}
