package br.com.spaceconnect.exception;

public class FocoNotFoundException extends RuntimeException {
    public FocoNotFoundException(Long id) {
        super("Foco de incêndio não encontrado com id: " + id);
    }
}
