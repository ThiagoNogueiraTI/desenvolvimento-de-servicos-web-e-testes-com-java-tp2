package br.edu.infnet.reembolsoapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.infnet.reembolsoapi.model.domain.Consulta;
import br.edu.infnet.reembolsoapi.model.domain.HistoricoConsultasFake;
import br.edu.infnet.reembolsoapi.model.domain.Paciente;

public class HistoricoConsultasFakeTest {

	private HistoricoConsultasFake historicoConsultasFake;
	
	@BeforeEach
	void setup() {
		historicoConsultasFake = new HistoricoConsultasFake();
		historicoConsultasFake.limpar();
	}
		
	@Test
	@DisplayName("Adicionar uma consuta ao histórico de um paciente.")
	void deveIncluirConsultaAoHistorico() {
		
		Paciente paciente = new Paciente();
		
		Consulta primeiraConsulta = new Consulta();
		primeiraConsulta.setValor(100);
		Consulta segundaConsulta = new Consulta();
		segundaConsulta.setValor(200);
		
		int qtdeConsultas = 2;
		
		historicoConsultasFake.incluir(primeiraConsulta, paciente);
		historicoConsultasFake.incluir(segundaConsulta, paciente);
		List<Consulta> consultas = historicoConsultasFake.obterLista(paciente);

		assertEquals(qtdeConsultas, consultas.size());
		assertTrue(consultas.contains(primeiraConsulta));
		assertTrue(consultas.contains(segundaConsulta));

	}
	
}
