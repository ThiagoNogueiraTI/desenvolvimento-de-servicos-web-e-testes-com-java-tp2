package br.edu.infnet.reembolsoapi.model.service;

import br.edu.infnet.reembolsoapi.model.domain.Auditoria;
import br.edu.infnet.reembolsoapi.model.domain.AutorizadorReembolso;
import br.edu.infnet.reembolsoapi.model.domain.Consulta;
import br.edu.infnet.reembolsoapi.model.domain.Paciente;
import br.edu.infnet.reembolsoapi.model.domain.PlanoSaude;
import br.edu.infnet.reembolsoapi.model.exception.ReembolsoNaoAutorizadoException;

public class ReembolsoService {
	
	private Auditoria auditoria;
	private AutorizadorReembolso autorizadorReembolso;
	private CalculadoraReembolso calculadora;	
	
	public ReembolsoService(Auditoria auditoria, AutorizadorReembolso autorizadorReembolso) {
		this.auditoria = auditoria;
		this.autorizadorReembolso = autorizadorReembolso;
		this.calculadora = new CalculadoraReembolso();
	}

	public double calcularReembolso(Consulta consulta, Paciente paciente, PlanoSaude planoSaude) {
		
		if(!autorizadorReembolso.isAutorizado(consulta, paciente)) {
			throw new ReembolsoNaoAutorizadoException("Reembolso não autorizado para a consulta e o paciente!");
		}
		
		double reembolso = calculadora.calcularReembolso(consulta.getValor(), planoSaude.getPercentualCobertura());
		
		auditoria.registrarConsulta(consulta, paciente);
		
		return reembolso;
	}
	
	
	public double calcularReembolsoTeto(Consulta consulta, Paciente paciente, PlanoSaude planoSaude, double teto) { 
		double reembolso = calcularReembolso(consulta, paciente, planoSaude);
		
		return calculadora.aplicarTeto(reembolso, teto);
	}
}
