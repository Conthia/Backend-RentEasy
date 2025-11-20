package com.renteasy.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utilidad para obtener información del usuario actual autenticado
 * para propósitos de auditoría
 */
public class AuditoriaUtil {

    /**
     * Obtiene el username del usuario actual autenticado
     * @return username del usuario o "Sistema" si no hay usuario autenticado
     */
    public static String obtenerUsuarioActual() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                return auth.getName();
            }
        } catch (Exception e) {
            // Si no hay usuario autenticado (por ejemplo, al hacer registros iniciales)
        }
        return "Sistema";
    }
}






