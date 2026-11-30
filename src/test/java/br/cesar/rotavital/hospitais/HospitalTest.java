package br.cesar.rotavital.hospitais.negocio.dominio;

import br.cesar.rotavital.shared.RegraDeNegocioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class HospitalTest {

    private Hospital hospitalValido() {
        return new Hospital("Hospital Sintetico", "00.000.000/0001-00", "Rua Teste, 1",
                "Recife", "PE", "(81) 0000-0000", "contato@hospital.local", "Responsavel Teste");
    }

    @Test
    void novoHospitalDeveEstarAtivo() {
        assertThat(hospitalValido().isAtivo()).isTrue();
    }

    @Test
    void deveDesativarHospitalAtivo() {
        Hospital hospital = hospitalValido();
        hospital.desativar();
        assertThat(hospital.isAtivo()).isFalse();
    }

    @Test
    void naoDeveDesativarHospitalJaInativo() {
        Hospital hospital = hospitalValido();
        hospital.desativar();
        assertThatThrownBy(hospital::desativar)
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("já está inativo");
    }

    @Test
    void deveReativarHospitalInativo() {
        Hospital hospital = hospitalValido();
        hospital.desativar();
        hospital.reativar();
        assertThat(hospital.isAtivo()).isTrue();
    }

    @Test
    void naoDeveReativarHospitalJaAtivo() {
        Hospital hospital = hospitalValido();
        assertThatThrownBy(hospital::reativar)
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("já está ativo");
    }
}
