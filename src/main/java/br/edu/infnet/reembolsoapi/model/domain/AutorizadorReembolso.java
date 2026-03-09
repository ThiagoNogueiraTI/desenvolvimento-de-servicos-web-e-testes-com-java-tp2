package br.edu.infnet.reembolsoapi.model.domain;

public interface AutorizadorReembolso {

	boolean isAutorizado(Consulta consulta, Paciente paciente);
}
