package mx.taller.cuentas_api.service.impl;

import java.math.BigDecimal;
import java.util.List;

import mx.taller.cuentas_api.service.NumeroCuentaService;
import org.springframework.stereotype.Service;

import mx.taller.cuentas_api.exception.CuentaConSaldoException;
import mx.taller.cuentas_api.exception.CuentaNoEncontradaException;
import mx.taller.cuentas_api.model.Cuenta;
import mx.taller.cuentas_api.service.CuentaService;
import mx.taller.cuentas_api.repository.CuentaRepository;

// Función: Implementa la lógica de negocio para la gestión de cuentas, incluyendo apertura, consulta, actualización y cierre de cuentas.
// ASO/APX Backend

/**
 * Material base del módulo 6: esqueleto. Cada método se construye con una
 * prueba primero; las dependencias y el constructor llegan con la primera.
 */
@Service
public class CuentaServiceImpl implements CuentaService {

    public final NumeroCuentaService numeroCuentaService;
    public final CuentaRepository cuentaRepository;

    //Inyección de las dependencias NumeroCuentaService y CuentaRepository por el constructor
    public CuentaServiceImpl(NumeroCuentaService numeroCuentaService, 
        CuentaRepository cuentaRepository) {
            this.numeroCuentaService = numeroCuentaService;
            this.cuentaRepository = cuentaRepository;
    }

    @Override
    public Cuenta abrir(String titular, BigDecimal saldoInicial) {
        Cuenta cuenta = new Cuenta(numeroCuentaService.siguiente(),
        titular,saldoInicial);
        Cuenta cuentaRes = cuentaRepository.save(cuenta);
        return cuentaRes;
    }

    @Override
    public Cuenta consultar(Long id) {
        return cuentaRepository.findById(id).orElseThrow(() -> new CuentaNoEncontradaException(id));
    }

    @Override
    public List<Cuenta> listar() {
        return cuentaRepository.findAll();
    }

    @Override
    public Cuenta actualizarTitular(Long id, String titular) {
        Cuenta cuenta = consultar(id);
        cuenta.actualizarTitular(titular);
        return cuentaRepository.save(cuenta);
    }

    @Override
    public void cerrar(Long id) {
        Cuenta cuenta = consultar(id);
        if (cuenta.getSaldoInicial().compareTo(BigDecimal.ZERO) > 0) {
            throw new CuentaConSaldoException("No se puede cerrar la cuenta " + cuenta.getNumero() + ": tiene saldo.");
        }
        cuentaRepository.deleteById(id);
    }
}
