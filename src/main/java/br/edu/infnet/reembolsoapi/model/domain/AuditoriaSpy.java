package br.edu.infnet.reembolsoapi.model.domain;

public class AuditoriaSpy implements Auditoria {

	private boolean registrarConsultaChamado;
	private Consulta ultimaConsultaRegistrada;
	private Paciente ultimoPacienteRegistrado;
	
	@Override
	public void registrarConsulta(Consulta consulta, Paciente paciente) {
		registrarConsultaChamado = true;
		ultimaConsultaRegistrada = consulta;
		ultimoPacienteRegistrado = paciente;
	}

	public boolean isRegistrarConsultaChamado() {
		return registrarConsultaChamado;
	}

	public Consulta getUltimaConsultaRegistrada() {
		return ultimaConsultaRegistrada;
	}

	public Paciente getUltimoPacienteRegistrado() {
		return ultimoPacienteRegistrado;
	}
	
	public void limpar() {
		registrarConsultaChamado = false;
		ultimaConsultaRegistrada = null;
		ultimoPacienteRegistrado = null;
	}
}
