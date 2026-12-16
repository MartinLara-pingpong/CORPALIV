package com.corpaliv.usuarioservice.service;

import com.corpaliv.usuarioservice.exception.AccesoDenegadoException;
import com.corpaliv.usuarioservice.model.*;
import com.corpaliv.usuarioservice.repository.EmpresaRepository;
import com.corpaliv.usuarioservice.repository.InvitacionCuentaRepository;
import com.corpaliv.usuarioservice.repository.UsuarioRepository;
import com.corpaliv.usuarioservice.security.AuthUsuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProvisioningServiceTest {
    @Mock UsuarioRepository usuarios;
    @Mock EmpresaRepository empresas;
    @Mock InvitacionCuentaRepository invitaciones;
    @Mock PasswordEncoder passwordEncoder;
    ProvisioningService service;

    @BeforeEach
    void setUp() { service = new ProvisioningService(usuarios, empresas, invitaciones, passwordEncoder); }

    @Test
    void soloAdminPuedeCrearInvitacionesInternas() {
        InvitarCuentaRequest request = new InvitarCuentaRequest();
        request.setNombre("Encargada empresa");
        request.setCorreo("contacto@empresa.cl");
        request.setRol("ENCARGADO_EMPRESA");
        assertThrows(AccesoDenegadoException.class,
                () -> service.invitar(request, new AuthUsuario(4L, "coord@corpaliv.cl", RolUsuario.COORDINADOR)));
        verifyNoInteractions(invitaciones);
    }

    @Test
    void invitacionGuardaHashYAsociaEmpresa() {
        Empresa empresa = new Empresa();
        empresa.setId(7L);
        empresa.setNombre("CORPALIV");
        when(empresas.findByNombreIgnoreCase("CORPALIV")).thenReturn(Optional.of(empresa));
        when(usuarios.findByCorreoIgnoreCase("contacto@empresa.cl")).thenReturn(Optional.empty());
        when(invitaciones.findByCorreoIgnoreCaseAndUsadaFalse("contacto@empresa.cl")).thenReturn(List.of());
        when(invitaciones.save(any(InvitacionCuenta.class))).thenAnswer(call -> call.getArgument(0));

        InvitarCuentaRequest request = new InvitarCuentaRequest();
        request.setNombre(null);
        request.setCorreo("Contacto@Empresa.cl");
        request.setRol("ENCARGADO_EMPRESA");
        InvitacionResponse response = service.invitar(request,
                new AuthUsuario(1L, "admin@corpaliv.cl", RolUsuario.ADMIN));

        ArgumentCaptor<InvitacionCuenta> guardada = ArgumentCaptor.forClass(InvitacionCuenta.class);
        verify(invitaciones).save(guardada.capture());
        assertEquals(RolUsuario.ENCARGADO_EMPRESA, guardada.getValue().getRol());
        assertEquals(empresa, guardada.getValue().getEmpresa());
        assertTrue(response.codigo().matches("[A-HJ-NP-Z2-9]{8}"));
        assertNotEquals(response.codigo(), guardada.getValue().getTokenHash());
        assertTrue(response.venceEn().isAfter(LocalDateTime.now().plusHours(47)));
        assertTrue(response.venceEn().isBefore(LocalDateTime.now().plusHours(49)));
    }

    @Test
    void aceptarInvitacionActivaElRolYAsociaLaEmpresa() throws Exception {
        Empresa empresa = new Empresa();
        empresa.setId(7L);
        InvitacionCuenta invitacion = new InvitacionCuenta();
        invitacion.setTokenHash("irrelevante");
        invitacion.setCorreo("contacto@empresa.cl");
        invitacion.setNombre("Encargada");
        invitacion.setRol(RolUsuario.ENCARGADO_EMPRESA);
        invitacion.setEmpresa(empresa);
        when(invitaciones.findByTokenHashAndUsadaFalseAndVenceEnAfter(anyString(), any(LocalDateTime.class)))
                .thenReturn(Optional.of(invitacion));
        when(usuarios.findByCorreoIgnoreCase("contacto@empresa.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("ClaveSegura123")).thenReturn("hash-seguro");
        when(usuarios.save(any(Usuario.class))).thenAnswer(call -> call.getArgument(0));
        when(invitaciones.save(any(InvitacionCuenta.class))).thenAnswer(call -> call.getArgument(0));

        AceptarInvitacionRequest request = new AceptarInvitacionRequest();
        request.setCodigo("codigo-secreto");
        request.setNombre("Encargada");
        request.setClave("ClaveSegura123");
        request.setDireccion("Av. Central 123");
        Usuario usuario = service.aceptar(request);

        String codigoNormalizado = "CODIGO-SECRETO".replace("-", "");
        String hashEsperado = java.util.HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(codigoNormalizado.getBytes(StandardCharsets.UTF_8)));
        verify(invitaciones).findByTokenHashAndUsadaFalseAndVenceEnAfter(eq(hashEsperado), any(LocalDateTime.class));

        assertEquals(RolUsuario.ENCARGADO_EMPRESA, usuario.getRol());
        assertEquals(empresa, usuario.getEmpresa());
        assertEquals("hash-seguro", usuario.getClaveHash());
        assertTrue(invitacion.getUsada());
    }
}
