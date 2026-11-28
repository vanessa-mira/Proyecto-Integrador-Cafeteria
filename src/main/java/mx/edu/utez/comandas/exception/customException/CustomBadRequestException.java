package mx.edu.utez.comandas.exception.customException;

public class CustomBadRequestException extends RuntimeException { //para que sea una excepcion no verificada
    public CustomBadRequestException(String mensaje) {
        super(mensaje);
    }
}
