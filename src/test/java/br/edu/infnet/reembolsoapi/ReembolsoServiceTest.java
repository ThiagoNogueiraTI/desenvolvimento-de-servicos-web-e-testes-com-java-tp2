package br.edu.infnet.reembolsoapi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.infnet.reembolsoapi.model.domain.AuditoriaSpy;
import br.edu.infnet.reembolsoapi.model.domain.AutorizadorReembolso;
import br.edu.infnet.reembolsoapi.model.domain.Consulta;
import br.edu.infnet.reembolsoapi.model.domain.Paciente;
import br.edu.infnet.reembolsoapi.model.domain.PlanoSaude;
import br.edu.infnet.reembolsoapi.model.domain.PlanoSaude50PorcentoStub;
import br.edu.infnet.reembolsoapi.model.domain.PlanoSaude80PorcentoStub;
import br.edu.infnet.reembolsoapi.model.exception.ReembolsoNaoAutorizadoException;
import br.edu.infnet.reembolsoapi.model.service.ReembolsoService;

public class ReembolsoServiceTest {

	private AuditoriaSpy auditoriaSpy;
	private ReembolsoService reembolsoService;
	
	private AutorizadorReembolso autorizadorReembolsoMock;
	
	@BeforeEach
	void setup() {
		auditoriaSpy = new AuditoriaSpy();
		auditoriaSpy.limpar();
		
		autorizadorReembolsoMock = mock(AutorizadorReembolso.class);
		
		reembolsoService = new ReembolsoService(auditoriaSpy, autorizadorReembolsoMock);
	}
	
	private Consulta criarConsulta(double valor) {
		Consulta consulta = new Consulta();
		consulta.setValor(valor);
		return consulta;
	}
	
	private Paciente criarPacienteDummy() {
		return new Paciente();
	}
	
	private PlanoSaude criarPlanoSaude70PorcentoStub() {
		return new PlanoSaude() {
			@Override
			public double getPercentualCobertura() {
				return 0.70;
			}
		};
	}
	
	private PlanoSaude criarPlanoSaude0PorcentoStub() {
		return new PlanoSaude() {
			@Override
			public double getPercentualCobertura() {
				return 0;
			}
		};
	}
	
	@Test
	@DisplayName("Deve calcular o reembolso para consulta e percentual válidos.")
	void deveCalcularReembolsoParaValoresValidos() {
		//Cenário: uma consulta de 200 reais com 70% de cobertura
		
		double valorConsulta = 200;
		double reembolsoEsperado = 140;
		
		Consulta consulta = criarConsulta(valorConsulta);
		
		Paciente paciente = criarPacienteDummy();

		PlanoSaude planoSaude = criarPlanoSaude70PorcentoStub();
		
		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);
		
		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolso(consulta, paciente, planoSaude);
		
		//Verificação: espera que o reembolso seja 140
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		assertTrue(auditoriaSpy.isRegistrarConsultaChamado()); 
		assertEquals(consulta, auditoriaSpy.getUltimaConsultaRegistrada()); 
		assertEquals(paciente, auditoriaSpy.getUltimoPacienteRegistrado());
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);
	}
	
	@Test
	@DisplayName("Deve calcular o reembolso para consulta e percentual válidos.")
	void deveCalcularReembolsoParaValoresValidosParaZeroCobertura() {
		//Cenário: uma consulta de 200 reais com 70% de cobertura
		
		double valorConsulta = 200;
		double reembolsoEsperado = 0;
		
		Consulta consulta = criarConsulta(valorConsulta);
		
		Paciente paciente = criarPacienteDummy();

		PlanoSaude planoSaude = criarPlanoSaude0PorcentoStub();
		
		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);
		
		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolso(consulta, paciente, planoSaude);
		
		//Verificação: espera que o reembolso seja 0
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		assertTrue(auditoriaSpy.isRegistrarConsultaChamado()); 
		assertEquals(consulta, auditoriaSpy.getUltimaConsultaRegistrada()); 
		assertEquals(paciente, auditoriaSpy.getUltimoPacienteRegistrado());
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);
	}
	
	@Test
	@DisplayName("Deve calcular o reembolso quando o valor exceder o teto.")
	void deveAplicarTetoAoReembolsoQuandoExecederTeto() {
		//Cenário: uma consulta de 300 reais com 70% de cobertura e R$150 de teto
		
		double valorConsulta = 300;
		double valorTeto = 150;
		double reembolsoEsperado = valorTeto;

		Consulta consulta = new Consulta();
		consulta.setValor(valorConsulta);
		
		Paciente paciente = new Paciente();
		
		PlanoSaude planoSaude = criarPlanoSaude70PorcentoStub();

		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);

		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolsoTeto(
				consulta, 
				paciente, 
				planoSaude, 
				valorTeto);
		
		//Verificação: espera que o reembolso seja 150
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);

	}
	
	@Test
	@DisplayName("Não deve aplicar teto quando o valor for menor que o teto.")
	void naoDeveAplicarTetoQuandoMenorQueTeto() {
		//Cenário: uma consulta de 100 reais com 70% de cobertura e R$70 de teto
		
		double valorConsulta = 100;
		double valorTeto = 150;
		double reembolsoEsperado = 70;

		Consulta consulta = new Consulta();
		consulta.setValor(valorConsulta);
		
		Paciente paciente = new Paciente();

		PlanoSaude planoSaude = criarPlanoSaude70PorcentoStub();
		
		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);

		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolsoTeto(consulta, paciente, planoSaude, valorTeto);
		
		//Verificação: espera que o reembolso seja 70
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);

	}
	
	@Test
	@DisplayName("Deve calcular o reembolso para consulta e percentual válidos.")
	void deveCalcularReembolsoParaValoresValidosComPercentual50Porcento() {
		//Cenário: uma consulta de 200 reais com 50% de cobertura
		
		double valorConsulta = 200;
		double reembolsoEsperado = 100;
		
		Consulta consulta = new Consulta();
		consulta.setValor(valorConsulta);
		
		Paciente paciente = new Paciente();
		
		PlanoSaude50PorcentoStub planoSaude = new PlanoSaude50PorcentoStub();
		
		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);

		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolso(consulta, paciente, planoSaude);
		
		//Verificação: espera que o reembolso seja 100
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		assertTrue(auditoriaSpy.isRegistrarConsultaChamado()); 
		assertEquals(consulta, auditoriaSpy.getUltimaConsultaRegistrada()); 
		assertEquals(paciente, auditoriaSpy.getUltimoPacienteRegistrado());
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);

	}
	
	@Test
	@DisplayName("Deve calcular o reembolso para consulta e percentual válidos.")
	void deveCalcularReembolsoParaValoresValidosComPercentual80Porcento() {
		//Cenário: uma consulta de 200 reais com 80% de cobertura
		
		double valorConsulta = 200;
		double reembolsoEsperado = 160;
		
		Consulta consulta = new Consulta();
		consulta.setValor(valorConsulta);
		
		Paciente paciente = new Paciente();
		
		PlanoSaude80PorcentoStub planoSaude = new PlanoSaude80PorcentoStub();
		
		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(true);

		//Ação: chamar o método de cálculo
		double reembolsoCalculado = reembolsoService.calcularReembolso(consulta, paciente, planoSaude);
		
		//Verificação: espera que o reembolso seja 160
		assertEquals(reembolsoEsperado, reembolsoCalculado, 0.001);
		assertTrue(auditoriaSpy.isRegistrarConsultaChamado()); 
		assertEquals(consulta, auditoriaSpy.getUltimaConsultaRegistrada()); 
		assertEquals(paciente, auditoriaSpy.getUltimoPacienteRegistrado());
		verify(autorizadorReembolsoMock, times(1)).isAutorizado(consulta, paciente);

	}
	
	@Test
	@DisplayName("Deve lançar exceção quando consulta não estiver autorizada.")
	void deveLancarExcecaoQuandoConsultaNaoAutorizada() {
		
		String mensagemEsperada = "Reembolso não autorizado para a consulta e o paciente!";
		Consulta consulta = new Consulta();
		Paciente paciente = new Paciente();
		PlanoSaude planoSaude = criarPlanoSaude70PorcentoStub();

		when(autorizadorReembolsoMock.isAutorizado(consulta, paciente)).thenReturn(false);

		ReembolsoNaoAutorizadoException excecao = assertThrows(ReembolsoNaoAutorizadoException.class, 
			() -> {reembolsoService.calcularReembolso(consulta, paciente, planoSaude);},
			"Reembolso não autorizado para a consulta e o paciente!"
			);
		
		assertEquals(mensagemEsperada, excecao.getMessage());
	}
	
}
