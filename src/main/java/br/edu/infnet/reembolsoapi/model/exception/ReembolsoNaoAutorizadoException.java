package br.edu.infnet.reembolsoapi.model.exception;

public class ReembolsoNaoAutorizadoException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ReembolsoNaoAutorizadoException(String mensagem) {
		super(mensagem);
	}
}
