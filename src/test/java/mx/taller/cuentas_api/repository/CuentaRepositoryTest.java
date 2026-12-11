package mx.taller.cuentas_api.repository;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

import mx.taller.cuentas_api.dto.CuentaRequestDto;
import mx.taller.cuentas_api.model.Cuenta;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;

import java.math.BigDecimal;
import java.util.Optional;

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

    private Cuenta crearCuenta(String numero, String titular, BigDecimal saldoInicial) {
        return new Cuenta(numero, titular, saldoInicial);
    }

    // Fuerza el SQL y vacía la memoria de JPA
    private void flushAndClear() {
        testEntityManager.flush();
        testEntityManager.clear();
    }

    // Prueba que comprueba que al guardar una cuenta, su id ya no es null
    @Test
    void testGuardarCuenta() {
        Cuenta cuenta = cuentaRepository.save(crearCuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        assertNotNull(cuenta.getId());
    }

    // Prueba para buscar por id
    // Comprueba que después de flush() y clear(), findById() devuelve la cuenta con su número, titular, saldo y estatus
    @Test
    void testBuscarPorId() {
        Cuenta cuenta = cuentaRepository.save(crearCuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        flushAndClear();
        
        Optional<Cuenta> cuentaEncontrada = cuentaRepository.findById(cuenta.getId());        
        
        assertTrue(cuentaEncontrada.isPresent());

        Cuenta encontrada = cuentaEncontrada.get();
        assertAll(
            () -> assertEquals(cuenta.getNumero(), encontrada.getNumero()),
            () -> assertEquals(cuenta.getTitular(), encontrada.getTitular()),
            () -> assertEquals(cuenta.getSaldoInicial(), encontrada.getSaldoInicial()),
            () -> assertEquals(cuenta.getEstatus(), encontrada.getEstatus())
        );
    }

    // Prueba para buscar por campo derivado
    // Comprueba que después de flush() y clear(), findByNumero() encuentra una cuenta existente y devuelve vacío con un número que no existe
    @Test
    void testBuscarPorNumero() {
        cuentaRepository.save(crearCuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        flushAndClear();
        boolean cuentaEncontrada = cuentaRepository.findByNumero("10000000").isPresent();
        assertTrue(cuentaEncontrada);
        boolean cuentaNoExistente = cuentaRepository.findByNumero("99999999").isEmpty();
        assertTrue(cuentaNoExistente);
    }

    // Prueba para eliminar
    // Comprueba que después de deleteById (y de flush() y clear()), findById() devuelve vacío
    @Test
    void testEliminarCuenta() {
        Cuenta cuenta = cuentaRepository.save(crearCuenta("10000000", "Brenda Camacho", new BigDecimal("100.00")));
        flushAndClear();
        cuentaRepository.deleteById(cuenta.getId());
        flushAndClear();
        boolean cuentaEliminada = cuentaRepository.findById(cuenta.getId()).isEmpty();
        assertTrue(cuentaEliminada);
    }
}
