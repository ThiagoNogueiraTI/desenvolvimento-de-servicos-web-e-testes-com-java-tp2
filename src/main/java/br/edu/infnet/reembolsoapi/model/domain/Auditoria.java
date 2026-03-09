package br.edu.infnet.reembolsoapi.model.domain;

public interface Auditoria {

	void registrarConsulta(Consulta consulta, Paciente paciente);
}
