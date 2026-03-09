package br.edu.infnet.reembolsoapi.model.service;

public class CalculadoraReembolso {

	public double calcularReembolso(double valorConsulta, double percentualCobertura) {
		return valorConsulta * percentualCobertura;
	}
	
	public double aplicarTeto(double valorReembolso, double teto) {
		if(valorReembolso >  teto) {
			return teto;
		}
		return valorReembolso;
	}
}
