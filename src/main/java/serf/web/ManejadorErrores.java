package serf.web;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Errores de validación del dominio (stock insuficiente, factura duplicada, filial inexistente...)
 * se muestran como mensaje en la misma pantalla en lugar de una página de error.
 */
@ControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String reglaDeNegocio(RuntimeException e, HttpServletRequest request, RedirectAttributes ra) {
        return volver(e.getMessage(), request, ra);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String datoInvalido(Exception e, HttpServletRequest request, RedirectAttributes ra) {
        return volver("Hay un dato con formato inválido o faltante. Revisa el formulario.", request, ra);
    }

    private String volver(String mensaje, HttpServletRequest request, RedirectAttributes ra) {
        ra.addFlashAttribute("error", mensaje);
        return "redirect:" + rutaDeOrigen(request);
    }

    /** Devuelve la ruta de la pantalla de origen; solo acepta referers de la propia aplicación. */
    private String rutaDeOrigen(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null) {
            return "/";
        }
        try {
            URI uri = URI.create(referer);
            if (uri.getHost() != null && uri.getHost().equalsIgnoreCase(request.getServerName())
                    && uri.getRawPath() != null && uri.getRawPath().startsWith("/")) {
                return uri.getRawPath();
            }
        } catch (IllegalArgumentException ignorada) {
            // referer mal formado: se vuelve al inicio
        }
        return "/";
    }
}
