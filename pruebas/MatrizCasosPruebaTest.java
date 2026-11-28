package com.example.gymtrack_backend.service;

import com.example.gymtrack_backend.dto.AsistenciaCheckinDTO;
import com.example.gymtrack_backend.dto.AsistenciaResponseDTO;
import com.example.gymtrack_backend.entities.Membresia;
import com.example.gymtrack_backend.entities.Socio;
import com.example.gymtrack_backend.entities.TarifaMembresia;
import com.example.gymtrack_backend.entities.enums.EstadoMembresia;
import com.example.gymtrack_backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Matriz de casos de prueba del Dossier de V&V (módulo Socios, membresías e ingreso).
 * Cada test lleva el ID del caso (CP-xx), el requisito (Rx) y la técnica de diseño.
 * Las fechas se calculan a partir de hoy para que el resultado no dependa del día en que se corre.
 */
class MatrizCasosPruebaTest {

    static final LocalDate HOY = LocalDate.now();

    // ────────────── R1 · Alta de socio con datos válidos y DNI único ──────────────
    @Nested
    @DisplayName("R1 · Alta de socio")
    class AltaSocio {
        SocioRepository socioRepo = mock(SocioRepository.class);
        SocioService service = new SocioService();

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(service, "socioRepository", socioRepo);
            when(socioRepo.save(any(Socio.class))).thenAnswer(i -> i.getArgument(0));
        }

        Socio socio(String dni) {
            Socio s = new Socio();
            s.setNombre("Ana"); s.setApellido("Pérez"); s.setDni(dni); s.setTelefono("351 555-1234");
            return s;
        }

        @Test
        @DisplayName("CP-01 · Partición de equivalencias (clase válida): DNI nuevo → se crea activo")
        void cp01_altaValida() {
            when(socioRepo.existsByDni("30456789")).thenReturn(false);
            Socio creado = service.crear(socio("30456789"));
            assertTrue(creado.getActivo());
            verify(socioRepo).save(any(Socio.class));
        }

        @Test
        @DisplayName("CP-02 · Partición de equivalencias (clase inválida): DNI repetido → se rechaza")
        void cp02_dniRepetido() {
            when(socioRepo.existsByDni("30456789")).thenReturn(true);
            RuntimeException e = assertThrows(RuntimeException.class, () -> service.crear(socio("30456789")));
            assertEquals("Ya existe un socio con ese DNI", e.getMessage());
            verify(socioRepo, never()).save(any());
        }

        @ParameterizedTest(name = "DNI de {0} dígitos ({1}) → válido: {2}")
        @CsvSource({"5,12345,false", "6,123456,true", "10,1234567890,true", "11,12345678901,false"})
        @DisplayName("CP-03 · Valores límite: largo del DNI (frontera 6 y 10)")
        void cp03_largoDni(int largo, String dni, boolean valido) {
            if (valido) assertDoesNotThrow(() -> SocioService.validarDatos("Ana", "Pérez", dni, null, null));
            else assertThrows(IllegalArgumentException.class, () -> SocioService.validarDatos("Ana", "Pérez", dni, null, null));
        }
    }

    // ────────────── R2 · PIN de 4 dígitos no obvio ──────────────
    @Nested
    @DisplayName("R2 · PIN de ingreso")
    class Pin {
        PinService pins = new PinService(null, null, null);

        @ParameterizedTest(name = "PIN «{0}» → débil")
        @CsvSource({"1111", "0000", "1234", "9876", "1212", "2580"})
        @DisplayName("CP-04 · Partición de equivalencias (clase inválida): PIN obvio")
        void cp04_pinObvio(String pin) {
            assertTrue(pins.esDebil(pin, null));
        }

        @ParameterizedTest(name = "PIN de {0} dígitos ({1}) → débil: {2}")
        @CsvSource({"3,839,true", "4,8392,false", "5,83921,true"})
        @DisplayName("CP-05 · Valores límite: largo del PIN (3, 4 y 5 dígitos)")
        void cp05_largoPin(int largo, String pin, boolean debil) {
            assertEquals(debil, pins.esDebil(pin, null));
        }

        @Test
        @DisplayName("CP-06 · Partición de equivalencias: PIN igual al inicio o al final del DNI → débil")
        void cp06_pinBordeDni() {
            assertTrue(pins.esDebil("3045", "30456789"));
            assertTrue(pins.esDebil("6789", "30456789"));
            assertFalse(pins.esDebil("8392", "30456789"));
        }

        @Test
        @DisplayName("CP-07 · Partición de equivalencias (clase inválida): PIN con letras → débil")
        void cp07_pinConLetras() {
            assertTrue(pins.esDebil("12a4", null));
        }
    }

    // ────────────── R3/R4 · Cobro, vigencia y estados de la membresía ──────────────
    @Nested
    @DisplayName("R3 y R4 · Membresía")
    class MembresiaEstados {
        MembresiaRepository membresiaRepo = mock(MembresiaRepository.class);
        SocioRepository socioRepo = mock(SocioRepository.class);
        TarifaMembresiaRepository tarifaRepo = mock(TarifaMembresiaRepository.class);
        MembresiaService service = new MembresiaService();
        Socio socio = new Socio();

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(service, "membresiaRepository", membresiaRepo);
            ReflectionTestUtils.setField(service, "socioRepository", socioRepo);
            ReflectionTestUtils.setField(service, "tarifaRepository", tarifaRepo);
            socio.setId(1L); socio.setActivo(true);
            when(socioRepo.findById(1L)).thenReturn(Optional.of(socio));
            TarifaMembresia t = new TarifaMembresia();
            t.setTipo("MENSUAL"); t.setNombre("Mensual"); t.setDuracionDias(30); t.setActivo(true);
            when(tarifaRepo.findById("MENSUAL")).thenReturn(Optional.of(t));
            when(membresiaRepo.save(any(Membresia.class))).thenAnswer(i -> i.getArgument(0));
        }

        Membresia existente(EstadoMembresia estado, LocalDate vence) {
            Membresia m = new Membresia();
            m.setId(9L); m.setSocio(socio); m.setEstadoMembresia(estado);
            m.setFechaInicio(vence.minusDays(30)); m.setFechaVencimiento(vence);
            when(membresiaRepo.findBySocioId(1L)).thenReturn(Optional.of(m));
            return m;
        }

        @Test
        @DisplayName("CP-08 · Transición de estados: (sin membresía) --pago--> ACTIVA, vence hoy + 30")
        void cp08_primerPago() {
            when(membresiaRepo.findBySocioId(1L)).thenReturn(Optional.empty());
            Membresia m = service.renovar(1L, "mensual");
            assertEquals(EstadoMembresia.ACTIVA, m.getEstadoMembresia());
            assertEquals(HOY, m.getFechaInicio());
            assertEquals(HOY.plusDays(30), m.getFechaVencimiento());
        }

        @Test
        @DisplayName("CP-09 · Transición de estados: ACTIVA --pago--> ACTIVA, extiende desde el vencimiento")
        void cp09_renovarVigente() {
            existente(EstadoMembresia.ACTIVA, HOY.plusDays(10));
            Membresia m = service.renovar(1L, "MENSUAL");
            assertEquals(HOY.plusDays(40), m.getFechaVencimiento());
        }

        @Test
        @DisplayName("CP-10 · Transición de estados: VENCIDA --pago--> ACTIVA, arranca hoy")
        void cp10_renovarVencida() {
            existente(EstadoMembresia.VENCIDA, HOY.minusDays(3));
            Membresia m = service.renovar(1L, "MENSUAL");
            assertEquals(EstadoMembresia.ACTIVA, m.getEstadoMembresia());
            assertEquals(HOY, m.getFechaInicio());
            assertEquals(HOY.plusDays(30), m.getFechaVencimiento());
        }

        @Test
        @DisplayName("CP-11 · Transición inválida: socio dado de baja --pago--> se rechaza")
        void cp11_cobrarADadoDeBaja() {
            socio.setActivo(false);
            assertThrows(RuntimeException.class, () -> service.renovar(1L, "MENSUAL"));
            verify(membresiaRepo, never()).save(any());
        }

        @ParameterizedTest(name = "ACTIVA que vence en {0} días → vigente: {1}")
        @CsvSource({"1,true", "0,true", "-1,false"})
        @DisplayName("CP-12 · Valores límite: día de vencimiento (mañana, hoy, ayer)")
        void cp12_bordeVencimiento(int dias, boolean vigente) {
            Membresia m = new Membresia();
            m.setEstadoMembresia(EstadoMembresia.ACTIVA);
            m.setFechaVencimiento(HOY.plusDays(dias));
            assertEquals(vigente, service.estaVigente(m, HOY));
        }

        @Test
        @DisplayName("CP-13 · Transición de estados: CANCELADA con fecha futura → no vigente")
        void cp13_cancelada() {
            Membresia m = new Membresia();
            m.setEstadoMembresia(EstadoMembresia.CANCELADA);
            m.setFechaVencimiento(HOY.plusDays(20));
            assertFalse(service.estaVigente(m, HOY));
        }
    }

    // ────────────── R5/R6 · Ingreso al gimnasio (kiosco) y pases ──────────────
    @Nested
    @DisplayName("R5 y R6 · Ingreso y pases")
    class Ingreso {
        AsistenciaRepository asistenciaRepo = mock(AsistenciaRepository.class);
        SocioRepository socioRepo = mock(SocioRepository.class);
        MembresiaRepository membresiaRepo = mock(MembresiaRepository.class);
        ReservaClaseRepository reservaRepo = mock(ReservaClaseRepository.class);
        MembresiaService membresias = new MembresiaService();
        AsistenciaService service;
        Socio socio = new Socio();

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(membresias, "asistenciaRepository", asistenciaRepo);
            ReflectionTestUtils.setField(membresias, "reservaRepository", reservaRepo);
            service = new AsistenciaService(asistenciaRepo, socioRepo, membresiaRepo, membresias, null, null);
            socio.setId(7L); socio.setDni("30456789"); socio.setActivo(true);
            when(socioRepo.findByDni("30456789")).thenReturn(Optional.of(socio));
        }

        /** Membresía con N pases por mes (null = libre), que vence en `venceEn` días, y `usados` pases ya usados. */
        void membresia(EstadoMembresia estado, int venceEn, Integer pases, int usados) {
            Membresia m = new Membresia();
            m.setSocio(socio); m.setEstadoMembresia(estado);
            m.setFechaInicio(HOY.minusDays(2)); m.setFechaVencimiento(HOY.plusDays(venceEn));
            m.setPasesMensuales(pases);
            when(membresiaRepo.findBySocioId(7L)).thenReturn(Optional.of(m));
            when(asistenciaRepo.countDiasConIngreso(eq(7L), any(), any())).thenReturn((long) usados);
            when(reservaRepo.contarAusentes(eq(7L), any(), any())).thenReturn(0L);
        }

        AsistenciaResponseDTO entrar() {
            AsistenciaCheckinDTO dto = new AsistenciaCheckinDTO();
            dto.setDni("30456789");
            dto.setTipo("ENTRADA");
            return service.registrarCheckin(dto);
        }

        @Test
        @DisplayName("CP-14 · Tabla de decisión R1: socio dado de baja → ROJO")
        void cp14_dadoDeBaja() {
            socio.setActivo(false);
            assertEquals("ROJO", entrar().getEstadoAcceso());
        }

        @Test
        @DisplayName("CP-15 · Tabla de decisión R2: sin membresía → ROJO")
        void cp15_sinMembresia() {
            when(membresiaRepo.findBySocioId(7L)).thenReturn(Optional.empty());
            assertEquals("ROJO", entrar().getEstadoAcceso());
        }

        @Test
        @DisplayName("CP-16 · Tabla de decisión R3: membresía VENCIDA → ROJO y avisa que renueve")
        void cp16_vencida() {
            membresia(EstadoMembresia.VENCIDA, -3, null, 0);
            AsistenciaResponseDTO r = entrar();
            assertEquals("ROJO", r.getEstadoAcceso());
            assertTrue(r.getObservacion().contains("Debe renovar"));
        }

        @Test
        @DisplayName("CP-17 · Tabla de decisión R4: ACTIVA, pase libre, vence en 30 días → VERDE")
        void cp17_verde() {
            membresia(EstadoMembresia.ACTIVA, 30, null, 0);
            assertEquals("VERDE", entrar().getEstadoAcceso());
        }

        @Test
        @DisplayName("CP-18 · Tabla de decisión R5: ACTIVA con los pases del mes agotados → ROJO")
        void cp18_sinPases() {
            membresia(EstadoMembresia.ACTIVA, 30, 8, 8);
            assertEquals("ROJO", entrar().getEstadoAcceso());
        }

        @Test
        @DisplayName("CP-19 · Tabla de decisión R6: pases agotados pero ya ingresó hoy → entra sin consumir")
        void cp19_yaIngresoHoy() {
            membresia(EstadoMembresia.ACTIVA, 30, 8, 8);
            when(asistenciaRepo.existsBySocioIdAndFechaAndTipoAndPermitidoTrue(7L, HOY, "ENTRADA")).thenReturn(true);
            AsistenciaResponseDTO r = entrar();
            assertNotEquals("ROJO", r.getEstadoAcceso());
            assertTrue(r.getObservacion().contains("no consume"));
        }

        @ParameterizedTest(name = "plan de 8 pases con {0} usados → quedan {1} → {2}")
        @CsvSource({"4,3,VERDE", "5,2,AMARILLO", "7,0,AMARILLO"})
        @DisplayName("CP-20 · Valores límite: aviso de pocos pases (frontera: quedan 2)")
        void cp20_bordePases(int usados, int quedan, String esperado) {
            membresia(EstadoMembresia.ACTIVA, 30, 8, usados);
            assertEquals(esperado, entrar().getEstadoAcceso());
        }

        @ParameterizedTest(name = "vence en {0} días → {1}")
        @CsvSource({"6,VERDE", "5,AMARILLO", "0,AMARILLO"})
        @DisplayName("CP-21 · Valores límite: aviso de vencimiento cercano (frontera: 5 días)")
        void cp21_bordeVencimiento(int dias, String esperado) {
            membresia(EstadoMembresia.ACTIVA, dias, null, 0);
            assertEquals(esperado, entrar().getEstadoAcceso());
        }

        @Test
        @DisplayName("CP-22 · Clase inválida: DNI que no existe → error claro")
        void cp22_dniInexistente() {
            AsistenciaCheckinDTO dto = new AsistenciaCheckinDTO();
            dto.setDni("99999999");
            when(socioRepo.findByDni("99999999")).thenReturn(Optional.empty());
            RuntimeException e = assertThrows(RuntimeException.class, () -> service.registrarCheckin(dto));
            assertTrue(e.getMessage().contains("No existe un socio"));
        }

        /**
         * R4/R5: la cuota venció ayer, pero la tarea de las 00:05 todavía no la pasó a VENCIDA.
         * El sistema rechaza bien el ingreso, pero el cartel arma el texto con el estado guardado
         * y dice «membresía activa». Este caso FALLA mientras el defecto BUG-05 siga abierto.
         */
        @Test
        @DisplayName("CP-25 · Valores límite: venció ayer y sigue ACTIVA → ROJO y el cartel dice «vencida» (BUG-05)")
        void cp25_vencidaAyerSinTarea() {
            membresia(EstadoMembresia.ACTIVA, -1, null, 0);
            AsistenciaResponseDTO r = entrar();
            assertEquals("ROJO", r.getEstadoAcceso());
            assertFalse(r.getObservacion().contains("activa"), "BUG-05: el cartel dice: " + r.getObservacion());
        }
    }

    // ────────────── R9 · Baja lógica ──────────────
    @Nested
    @DisplayName("R9 · Baja del socio")
    class Baja {
        SocioRepository socioRepo = mock(SocioRepository.class);
        BajaSocioRepository bajaRepo = mock(BajaSocioRepository.class);
        ReservaService reservas = mock(ReservaService.class);
        SocioService service = new SocioService();
        Socio socio = new Socio();

        @BeforeEach
        void setUp() {
            ReflectionTestUtils.setField(service, "socioRepository", socioRepo);
            ReflectionTestUtils.setField(service, "bajaSocioRepository", bajaRepo);
            ReflectionTestUtils.setField(service, "reservas", reservas);
            socio.setId(3L); socio.setNombre("Ana"); socio.setApellido("Pérez"); socio.setActivo(true);
            when(socioRepo.findById(3L)).thenReturn(Optional.of(socio));
        }

        @Test
        @DisplayName("CP-23 · Transición de estados: activo --baja--> inactivo, sin borrar el registro")
        void cp23_bajaLogica() {
            service.darDeBaja(3L, "mudanza", null, "admin");
            assertFalse(socio.getActivo());
            assertEquals("INACTIVO", socio.getEstado());
            verify(socioRepo).save(socio);
            verify(socioRepo, never()).delete(any());
            verify(socioRepo, never()).deleteById(any());
        }

        @Test
        @DisplayName("CP-24 · Transición inválida: dar de baja a alguien ya dado de baja → se rechaza")
        void cp24_bajaDoble() {
            socio.setActivo(false);
            assertThrows(IllegalStateException.class, () -> service.darDeBaja(3L, "OTRO", null, "admin"));
        }
    }
}
