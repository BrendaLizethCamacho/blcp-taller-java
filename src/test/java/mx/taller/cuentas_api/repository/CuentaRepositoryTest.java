package mx.taller.cuentas_api.repository;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import mx.taller.cuentas_api.model.Cuenta;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;

//Carga solo la persistencia, con su propia
@DataJpaTest 
class CuentaRepositoryTest {
    //Recibe CuentaRepository y un TestEntityManager por constructor con @Autowired
    private final CuentaRepository cuentaRepository;
    private final TestEntityManager testEntityManager;

    @Autowired
    CuentaRepositoryTest(CuentaRepository cuentaRepository, TestEntityManager testEntityManager) {
        this.cuentaRepository = cuentaRepository;
        this.testEntityManager = testEntityManager;
    }

    // Prueba que comprueba que al guardar una cuenta, su id ya no es null
    @Test
    void testGuardarCuenta() {
        Cuenta cuenta = cuentaRepository.save(new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        assertNotNull(cuenta.getId());
    }

    // Prueba para buscar por id
    // Comprueba que después de flush() y clear(), findById() devuelve la cuenta con su número, titular, saldo y estatus
    @Test
    void testBuscarPorId() {
        Cuenta cuenta = cuentaRepository.save(new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        testEntityManager.flush();
        testEntityManager.clear();
        Cuenta cuentaEncontrada = cuentaRepository.findById(cuenta.getId()).orElse(null);
        assertNotNull(cuentaEncontrada);
        assertNotNull(cuentaEncontrada.getId());
        assertNotNull(cuentaEncontrada.getNumero());
        assertNotNull(cuentaEncontrada.getTitular());
        assertNotNull(cuentaEncontrada.getSaldoInicial());
        assertNotNull(cuentaEncontrada.getEstatus());
    }

    // Prueba para buscar por campo derivado
    // Comprueba que después de flush() y clear(), findByNumero() encuentra una cuenta existente y devuelve vacío con un número que no existe
    @Test
    void testBuscarPorNumero() {
        cuentaRepository.save(new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        testEntityManager.flush();
        testEntityManager.clear();
        Cuenta cuentaEncontrada = cuentaRepository.findByNumero("10000000").orElse(null);
        assertNotNull(cuentaEncontrada);
        assertNotNull(cuentaEncontrada.getId());
        assertNotNull(cuentaEncontrada.getNumero());
        assertNotNull(cuentaEncontrada.getTitular());
        assertNotNull(cuentaEncontrada.getSaldoInicial());
        assertNotNull(cuentaEncontrada.getEstatus());

        Cuenta cuentaNoExistente = cuentaRepository.findByNumero("99999999").orElse(null);
        assertNull(cuentaNoExistente);
    }

    // Prueba para eliminar
    // Comprueba que después de deleteById (y de flush() y clear()), findById() devuelve vacío
    @Test
    void testEliminarCuenta() {
        Cuenta cuenta = cuentaRepository.save(new Cuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        testEntityManager.flush();
        testEntityManager.clear();
        cuentaRepository.deleteById(cuenta.getId());
        Cuenta cuentaEliminada = cuentaRepository.findById(cuenta.getId()).orElse(null);
        assertNull(cuentaEliminada);
    }

}
