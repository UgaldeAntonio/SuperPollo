package com.superpollo.servicio;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Manejo seguro de contrasenas con PBKDF2 (incluido en el JDK).
 * Formato guardado: pbkdf2$iteraciones$sal$hash  (sal y hash en Base64)
 */
public final class SeguridadService {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 120_000;
    private static final int BITS_CLAVE = 256;
    private static final int BYTES_SAL = 16;

    private SeguridadService() {
    }

    public static String generarHash(String contrasena) {

        byte[] sal = new byte[BYTES_SAL];
        new SecureRandom().nextBytes(sal);

        byte[] hash = derivar(
            contrasena.toCharArray(), sal, ITERACIONES
        );

        return "pbkdf2$" + ITERACIONES + "$"
            + Base64.getEncoder().encodeToString(sal) + "$"
            + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificar(String contrasena,
                                    String hashGuardado) {

        if (contrasena == null || hashGuardado == null) {
            return false;
        }

        String[] partes = hashGuardado.split("\\$");

        if (partes.length != 4 || !partes[0].equals("pbkdf2")) {
            return false;
        }

        try {
            int iteraciones = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);

            byte[] calculado = derivar(
                contrasena.toCharArray(), sal, iteraciones
            );

            // Comparacion en tiempo constante
            return MessageDigest.isEqual(esperado, calculado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Minimo 6 caracteres, con al menos una letra y un numero. */
    public static void validarContrasena(String contrasena) {

        if (contrasena == null || contrasena.length() < 6) {
            throw new IllegalArgumentException(
                "La contraseña debe tener al menos 6 caracteres"
            );
        }

        boolean hayLetra = contrasena.chars()
            .anyMatch(Character::isLetter);
        boolean hayNumero = contrasena.chars()
            .anyMatch(Character::isDigit);

        if (!hayLetra || !hayNumero) {
            throw new IllegalArgumentException(
                "La contraseña debe incluir letras y números"
            );
        }
    }

    private static byte[] derivar(char[] contrasena, byte[] sal,
                                  int iteraciones) {

        PBEKeySpec spec = new PBEKeySpec(
            contrasena, sal, iteraciones, BITS_CLAVE
        );

        try {
            return SecretKeyFactory.getInstance(ALGORITMO)
                .generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(
                "No se pudo calcular el hash de la contraseña", e
            );
        } finally {
            spec.clearPassword();
        }
    }
}
