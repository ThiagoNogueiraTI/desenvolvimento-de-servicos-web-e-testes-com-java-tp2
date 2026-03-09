package br.edu.infnet.reembolsoapi.model.domain;

import java.util.List;

public interface HistoricoConsultas {

	void incluir(Consulta consulta, Paciente paciente);
	List<Consulta> obterLista(Paciente paciente);
}
